/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.appfunctions

import androidx.appfunctions.AppFunctionAppUnknownException
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import com.ivoxavier.kaltracker.repository.models.IngestionModel
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import com.ivoxavier.kaltracker.repository.services.remote.openfoodfacts.OpenFoodFactsResult
import com.ivoxavier.kaltracker.ui.viewmodel.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.round
import kotlin.math.roundToInt

/**
 * Executes KalTracker domain operations backing Jetpack AppFunctions declarations.
 */
class KalTrackerAppFunctionHandler(
    private val container: AppContainer
) {

    suspend fun getDailyNutritionSummary(date: LocalDate?): DailyNutritionSummary =
        withContext(Dispatchers.IO) {
            val targetDate = date ?: LocalDate.now()
            val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

            val ingestionRepo = container.ingestionRepository
            val userRepo = container.userRepository
            val analysisRepo = container.dataAnalysisRepository
            val settings = container.appSettings.currentSettings()
            val user = userRepo.getUser()

            val recommendedCalories = when {
                user != null && user.recommendedCalories > 0 -> user.recommendedCalories
                settings.rec_cal > 0 -> settings.rec_cal
                else -> 0
            }
            val consumed = ingestionRepo.getTotalCalConsumed(formattedDate)
            val remaining = recommendedCalories - consumed

            val planType = settings.plan_type.ifBlank { "maintain" }
            val weight = user?.weight?.takeIf { it > 0.0 } ?: settings.water_weight_calc
            val waterLiters = if (weight > 0.0) round1(userRepo.calculateWaterLiters(weight)) else 0.0
            val waterCups = if (weight > 0.0) userRepo.calculateWaterGlasses(weight) else 0.0

            DailyNutritionSummary(
                date = targetDate,
                caloriesConsumed = consumed,
                caloriesRemaining = remaining,
                recommendedCalories = recommendedCalories,
                totalFoodsCount = ingestionRepo.getTotalFoodsConsumed(formattedDate),
                breakfastCalories = ingestionRepo.getMealCalories(formattedDate, MEAL_BREAKFAST),
                lunchCalories = ingestionRepo.getMealCalories(formattedDate, MEAL_LUNCH),
                dinnerCalories = ingestionRepo.getMealCalories(formattedDate, MEAL_DINNER),
                snacksCalories = ingestionRepo.getMealCalories(formattedDate, MEAL_SNACKS),
                fatConsumedGrams = round1(ingestionRepo.getMacroConsumed(formattedDate, "fat")),
                carbsConsumedGrams = round1(ingestionRepo.getMacroConsumed(formattedDate, "carbo")),
                proteinConsumedGrams = round1(ingestionRepo.getMacroConsumed(formattedDate, "protein")),
                fatTargetGrams = userRepo.getMacroFat(planType),
                carbsTargetGrams = userRepo.getMacroCarbo(planType),
                proteinTargetGrams = userRepo.getMacroProtein(planType),
                waterCupsConsumed = analysisRepo.getCups(formattedDate),
                recommendedWaterCups = waterCups,
                recommendedWaterLiters = waterLiters
            )
        }

    suspend fun getIngestions(date: LocalDate?, mealType: Int?): List<FoodIngestionItem> =
        withContext(Dispatchers.IO) {
            if (mealType != null) {
                validateMealType(mealType)
            }
            val targetDate = date ?: LocalDate.now()
            val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

            val models = if (mealType != null) {
                container.ingestionRepository.getMealIngestions(formattedDate, mealType)
            } else {
                container.ingestionRepository.getIngestionsForDate(formattedDate)
            }

            models.map { it.toFoodIngestionItem(targetDate) }
        }

    suspend fun logFoodIngestion(
        name: String,
        calories: Int,
        mealType: Int,
        fatGrams: Double,
        carbsGrams: Double,
        proteinGrams: Double,
        nutriscore: String?,
        date: LocalDate?,
        saveToMyFoods: Boolean
    ): LogFoodResult = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            throw AppFunctionInvalidArgumentException("Food name must not be blank.")
        }
        if (calories < 0) {
            throw AppFunctionInvalidArgumentException("Calories must be zero or greater.")
        }
        if (fatGrams < 0.0 || carbsGrams < 0.0 || proteinGrams < 0.0) {
            throw AppFunctionInvalidArgumentException("Macronutrient values (fat, carbs, protein) must be zero or greater.")
        }
        validateMealType(mealType)
        val normalizedNutriscore = normalizeNutriscore(nutriscore)

        val targetDate = date ?: LocalDate.now()
        val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val repo = container.ingestionRepository

        var addedToUserFoods = false
        if (saveToMyFoods && repo.checkUserFoodExists(cleanName) < 1) {
            addedToUserFoods = repo.saveUserFood(
                UserFoodModel(
                    product_name = cleanName,
                    nutriscore_grade = normalizedNutriscore,
                    energy_kcal_100g = calories,
                    fat_100g = round1(fatGrams),
                    carbohydrates_100g = round1(carbsGrams),
                    proteins_100g = round1(proteinGrams)
                )
            )
        }

        val model = IngestionModel(
            userId = 1,
            name = cleanName,
            nutriscore = normalizedNutriscore,
            calories = calories,
            fat = round1(fatGrams),
            carbs = round1(carbsGrams),
            protein = round1(proteinGrams),
            mealType = mealType,
            date = formattedDate
        )
        val insertedId = repo.saveIngestionReturningId(model)
        if (insertedId == -1L) {
            throw AppFunctionAppUnknownException("Failed to save food ingestion to KalTracker database.")
        }

        val savedItem = model.copy(id = insertedId.toInt()).toFoodIngestionItem(targetDate)
        val consumed = repo.getTotalCalConsumed(formattedDate)
        val remaining = repo.getTotalCalRemaining(formattedDate)
        container.wearSyncManager.syncSnapshotToWatch()

        LogFoodResult(
            savedIngestion = savedItem,
            savedToUserFoods = addedToUserFoods,
            dailyCaloriesConsumed = consumed,
            dailyCaloriesRemaining = remaining
        )
    }

    suspend fun deleteFoodIngestion(ingestionId: Int): Boolean = withContext(Dispatchers.IO) {
        if (ingestionId <= 0) {
            throw AppFunctionInvalidArgumentException("ingestionId must be a positive integer.")
        }
        val deleted = container.ingestionRepository.deleteIngestionIfExists(ingestionId)
        if (!deleted) {
            throw AppFunctionElementNotFoundException("No food ingestion found with id=$ingestionId.")
        }
        container.wearSyncManager.syncSnapshotToWatch()
        true
    }

    suspend fun searchUserFoods(query: String?): List<UserFoodItem> = withContext(Dispatchers.IO) {
        val cleanQuery = query?.trim().orEmpty()
        val foods = container.ingestionRepository.getUserFoods()
            .sortedBy { it.product_name.lowercase() }
        val filtered = if (cleanQuery.isEmpty()) {
            foods
        } else {
            foods.filter { it.product_name.contains(cleanQuery, ignoreCase = true) }
        }
        filtered.map { food ->
            UserFoodItem(
                id = food.id,
                name = food.product_name,
                caloriesPer100g = food.energy_kcal_100g,
                fatPer100g = round1(food.fat_100g),
                carbsPer100g = round1(food.carbohydrates_100g),
                proteinPer100g = round1(food.proteins_100g),
                nutriscore = normalizeNutriscore(food.nutriscore_grade)
            )
        }
    }

    suspend fun logSavedUserFood(
        foodId: Int,
        mealType: Int,
        portions: Double?,
        date: LocalDate?
    ): LogFoodResult = withContext(Dispatchers.IO) {
        if (foodId <= 0) {
            throw AppFunctionInvalidArgumentException("foodId must be a positive integer.")
        }
        validateMealType(mealType)
        val multiplier = portions ?: 1.0
        if (!multiplier.isFinite() || multiplier <= 0.0) {
            throw AppFunctionInvalidArgumentException("portions must be greater than zero.")
        }

        val repo = container.ingestionRepository
        val food = repo.getUserFoodById(foodId)
            ?: throw AppFunctionElementNotFoundException("No saved user food found with id=$foodId.")

        val targetDate = date ?: LocalDate.now()
        val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

        val model = IngestionModel(
            userId = 1,
            name = food.product_name,
            nutriscore = normalizeNutriscore(food.nutriscore_grade),
            calories = (food.energy_kcal_100g * multiplier).roundToInt(),
            fat = round1(food.fat_100g * multiplier),
            carbs = round1(food.carbohydrates_100g * multiplier),
            protein = round1(food.proteins_100g * multiplier),
            mealType = mealType,
            date = formattedDate
        )
        val insertedId = repo.saveIngestionReturningId(model)
        if (insertedId == -1L) {
            throw AppFunctionAppUnknownException("Failed to log saved user food in KalTracker database.")
        }
        container.wearSyncManager.syncSnapshotToWatch()

        LogFoodResult(
            savedIngestion = model.copy(id = insertedId.toInt()).toFoodIngestionItem(targetDate),
            savedToUserFoods = false,
            dailyCaloriesConsumed = repo.getTotalCalConsumed(formattedDate),
            dailyCaloriesRemaining = repo.getTotalCalRemaining(formattedDate)
        )
    }

    suspend fun lookupFoodByBarcode(barcode: String): BarcodeProductInfo =
        withContext(Dispatchers.IO) {
            val cleanBarcode = barcode.trim()
            if (cleanBarcode.isEmpty()) {
                throw AppFunctionInvalidArgumentException("Barcode must not be blank.")
            }
            when (val result = container.openFoodFactsService.fetchProduct(cleanBarcode)) {
                is OpenFoodFactsResult.ProductFound -> {
                    val p = result.productData
                    BarcodeProductInfo(
                        barcode = cleanBarcode,
                        productName = p.product_name,
                        brands = p.brands,
                        quantity = p.quantity,
                        caloriesPer100g = round1(p.cal),
                        fatPer100g = round1(p.fat),
                        carbsPer100g = round1(p.carbo),
                        proteinPer100g = round1(p.protein),
                        fiberPer100g = round1(p.fiber),
                        saltPer100g = round1(p.salt),
                        nutriscore = normalizeNutriscore(p.nutriscore),
                        novaGroup = p.nova_groups.ifBlank { "0" }
                    )
                }
                is OpenFoodFactsResult.ProductNotFound -> {
                    throw AppFunctionElementNotFoundException("No product found on OpenFoodFacts for barcode '$cleanBarcode'.")
                }
                is OpenFoodFactsResult.NetworkError -> {
                    throw AppFunctionAppUnknownException("Failed to query OpenFoodFacts: ${result.errorString}")
                }
            }
        }

    suspend fun addWaterCups(cups: Int?, date: LocalDate?): WaterLogResult =
        withContext(Dispatchers.IO) {
            val count = cups ?: 1
            if (count <= 0 || count > 50) {
                throw AppFunctionInvalidArgumentException("cups must be between 1 and 50.")
            }
            val targetDate = date ?: LocalDate.now()
            val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val analysisRepo = container.dataAnalysisRepository
            val userRepo = container.userRepository

            repeat(count) {
                if (!analysisRepo.saveCup(formattedDate)) {
                    throw AppFunctionAppUnknownException("Failed to save water cup to KalTracker database.")
                }
            }

            val totalCups = analysisRepo.getCups(formattedDate)
            container.wearSyncManager.syncSnapshotToWatch()
            val settings = container.appSettings.currentSettings()
            val weight = userRepo.getUser()?.weight?.takeIf { it > 0.0 } ?: settings.water_weight_calc
            val recommendedLiters = if (weight > 0.0) round1(userRepo.calculateWaterLiters(weight)) else 0.0
            val recommendedCups = if (weight > 0.0) userRepo.calculateWaterGlasses(weight) else 0.0

            WaterLogResult(
                date = targetDate,
                cupsAdded = count,
                totalCupsConsumed = totalCups,
                recommendedCups = recommendedCups,
                recommendedLiters = recommendedLiters
            )
        }

    suspend fun getUserHealthProfile(): UserHealthProfile = withContext(Dispatchers.IO) {
        val userRepo = container.userRepository
        val user = userRepo.getUser()
            ?: throw AppFunctionElementNotFoundException("No user profile has been configured in KalTracker yet.")
        val settings = container.appSettings.currentSettings()

        val bmi = if (user.height > 0) userRepo.getBmi(user.height, user.weight) else 0.0
        val idealWeight = if (user.height > 0) userRepo.getIdealWeight(user.sexAtBirth, user.height) else 0.0
        val bmiCategory = bmiCategoryLabel(userRepo.getBmiIndex(bmi))
        val bpCategory = bloodPressureLabel(
            userRepo.getBloodPressureIndex(user.systolicBloodPressure, user.diastolicBloodPressure)
        )
        val recCal = user.recommendedCalories.takeIf { it > 0 } ?: settings.rec_cal

        UserHealthProfile(
            age = user.age,
            sex = if (user.sexAtBirth == 0) "Male" else "Female",
            weightKg = round1(user.weight),
            heightCm = user.height,
            bmi = bmi,
            bmiCategory = bmiCategory,
            idealWeightKg = idealWeight,
            activityLevel = activityLevelLabel(user.activity),
            recommendedCalories = recCal,
            planType = settings.plan_type.ifBlank { "maintain" },
            systolicBloodPressure = user.systolicBloodPressure,
            diastolicBloodPressure = user.diastolicBloodPressure,
            bloodPressureCategory = bpCategory,
            recommendedWaterLiters = round1(userRepo.calculateWaterLiters(user.weight)),
            recommendedWaterCups = userRepo.calculateWaterGlasses(user.weight)
        )
    }

    suspend fun logWeight(weightKg: Double, date: LocalDate?): LogWeightResult =
        withContext(Dispatchers.IO) {
            if (!weightKg.isFinite() || weightKg <= 0.0 || weightKg > 500.0) {
                throw AppFunctionInvalidArgumentException("weightKg must be between 0.1 and 500.0 kg.")
            }
            val roundedWeight = round1(weightKg)
            val targetDate = date ?: LocalDate.now()
            val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

            val userRepo = container.userRepository
            val analysisRepo = container.dataAnalysisRepository

            val savedTracker = analysisRepo.saveWeight(roundedWeight, formattedDate)
            if (!savedTracker) {
                throw AppFunctionAppUnknownException("Failed to save weight entry to KalTracker database.")
            }

            userRepo.updateWeight(roundedWeight)
            container.appSettings.setWaterWeightCalc(roundedWeight)
            container.appSettings.setIsWeightTrackerChartEnabled(true)

            val user = userRepo.getUser()
            val bmi = if (user != null && user.height > 0) {
                userRepo.getBmi(user.height, roundedWeight)
            } else {
                0.0
            }
            val bmiCategory = if (bmi > 0.0) bmiCategoryLabel(userRepo.getBmiIndex(bmi)) else "Unknown"

            LogWeightResult(
                date = targetDate,
                weightKg = roundedWeight,
                bmi = bmi,
                bmiCategory = bmiCategory,
                recommendedWaterLiters = round1(userRepo.calculateWaterLiters(roundedWeight))
            )
        }

    suspend fun getWeightHistory(dateFrom: LocalDate?, dateTo: LocalDate?): List<WeightEntry> =
        withContext(Dispatchers.IO) {
            if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
                throw AppFunctionInvalidArgumentException("dateFrom must not be after dateTo.")
            }
            val fromStr = dateFrom?.format(DateTimeFormatter.ISO_LOCAL_DATE).orEmpty()
            val toStr = dateTo?.format(DateTimeFormatter.ISO_LOCAL_DATE).orEmpty()

            val analysisRepo = container.dataAnalysisRepository
            val dates = analysisRepo.getXWeightTracker(fromStr, toStr)
            val weights = analysisRepo.getYWeightTracker(fromStr, toStr)

            dates.zip(weights).mapNotNull { (dateStr, weightVal) ->
                val parsed = parseLocalDateOrNull(dateStr) ?: return@mapNotNull null
                if (dateFrom != null && parsed.isBefore(dateFrom)) return@mapNotNull null
                if (dateTo != null && parsed.isAfter(dateTo)) return@mapNotNull null
                WeightEntry(
                    date = parsed,
                    weightKg = round1(weightVal)
                )
            }
        }

    suspend fun updateBloodPressure(systolic: Int, diastolic: Int): BloodPressureResult =
        withContext(Dispatchers.IO) {
            if (systolic !in 50..300) {
                throw AppFunctionInvalidArgumentException("Systolic blood pressure must be between 50 and 300 mmHg.")
            }
            if (diastolic !in 30..200) {
                throw AppFunctionInvalidArgumentException("Diastolic blood pressure must be between 30 and 200 mmHg.")
            }
            val userRepo = container.userRepository
            if (userRepo.getUser() == null) {
                throw AppFunctionElementNotFoundException("No user profile has been configured in KalTracker yet.")
            }
            val okHi = userRepo.updateApHi(systolic)
            val okLo = userRepo.updateApLo(diastolic)
            if (!okHi || !okLo) {
                throw AppFunctionAppUnknownException("Failed to update blood pressure in KalTracker database.")
            }
            container.appSettings.setIsBloodPressureDefined(true)

            BloodPressureResult(
                systolic = systolic,
                diastolic = diastolic,
                category = bloodPressureLabel(userRepo.getBloodPressureIndex(systolic, diastolic))
            )
        }

    suspend fun addNote(content: String, date: LocalDate?): NutritionNote =
        withContext(Dispatchers.IO) {
            val cleanContent = content.trim()
            if (cleanContent.isEmpty()) {
                throw AppFunctionInvalidArgumentException("Note content must not be blank.")
            }
            val targetDate = date ?: LocalDate.now()
            val formattedDate = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val insertedId = container.notesRepository.saveNoteReturningId(cleanContent, formattedDate)
            if (insertedId == -1L) {
                throw AppFunctionAppUnknownException("Failed to save note to KalTracker database.")
            }
            NutritionNote(
                id = insertedId.toInt(),
                content = cleanContent,
                date = targetDate
            )
        }

    suspend fun getNotes(date: LocalDate?): List<NutritionNote> = withContext(Dispatchers.IO) {
        val dateStr = date?.format(DateTimeFormatter.ISO_LOCAL_DATE).orEmpty()
        container.notesRepository.getNotes(dateStr).map { note ->
            NutritionNote(
                id = note.id,
                content = note.note,
                date = parseLocalDateOrNull(note.date) ?: date ?: LocalDate.now()
            )
        }
    }

    suspend fun deleteNote(noteId: Int): Boolean = withContext(Dispatchers.IO) {
        if (noteId <= 0) {
            throw AppFunctionInvalidArgumentException("noteId must be a positive integer.")
        }
        val deleted = container.notesRepository.deleteNoteIfExists(noteId)
        if (!deleted) {
            throw AppFunctionElementNotFoundException("No note found with id=$noteId.")
        }
        true
    }

    suspend fun getMonthlyAverageCalories(year: Int?): List<MonthlyCalorieAverage> =
        withContext(Dispatchers.IO) {
            val targetYear = year ?: LocalDate.now().year
            if (targetYear !in 1970..2100) {
                throw AppFunctionInvalidArgumentException("year must be between 1970 and 2100.")
            }
            container.ingestionRepository.getAverageCalories(targetYear.toString()).map { avg ->
                MonthlyCalorieAverage(
                    year = targetYear,
                    month = avg.month,
                    averageCalories = round1(avg.average)
                )
            }
        }

    private fun IngestionModel.toFoodIngestionItem(fallbackDate: LocalDate): FoodIngestionItem {
        return FoodIngestionItem(
            id = id,
            name = name,
            calories = calories,
            fatGrams = round1(fat),
            carbsGrams = round1(carbs),
            proteinGrams = round1(protein),
            nutriscore = normalizeNutriscore(nutriscore),
            mealType = mealType.coerceIn(MEAL_BREAKFAST, MEAL_SNACKS),
            mealName = mealTypeName(mealType),
            date = parseLocalDateOrNull(date) ?: fallbackDate
        )
    }

    private fun validateMealType(mealType: Int) {
        if (mealType !in MEAL_BREAKFAST..MEAL_SNACKS) {
            throw AppFunctionInvalidArgumentException(
                "Invalid mealType '$mealType'. Use 0 (Breakfast), 1 (Lunch), 2 (Dinner), or 3 (Snacks)."
            )
        }
    }

    private fun normalizeNutriscore(raw: String?): String {
        val clean = raw?.trim()?.lowercase().orEmpty()
        if (clean.isEmpty()) return "a"
        if (clean !in VALID_NUTRISCORES) {
            throw AppFunctionInvalidArgumentException(
                "Invalid nutriscore '$raw'. Expected one of: a, b, c, d, e."
            )
        }
        return clean
    }

    private fun mealTypeName(mealType: Int): String = when (mealType) {
        MEAL_BREAKFAST -> "Breakfast"
        MEAL_LUNCH -> "Lunch"
        MEAL_DINNER -> "Dinner"
        MEAL_SNACKS -> "Snacks"
        else -> "Snacks"
    }

    private fun activityLevelLabel(activity: Int): String = when (activity) {
        0 -> "Very Light"
        1 -> "Light"
        2 -> "Moderate"
        else -> "Heavy"
    }

    private fun bmiCategoryLabel(bmiIndex: Int): String = when (bmiIndex) {
        1 -> "Underweight"
        2 -> "Normal"
        3 -> "Borderline Overweight"
        4 -> "Overweight"
        else -> "Obese"
    }

    private fun bloodPressureLabel(bpIndex: Int): String = when (bpIndex) {
        0 -> "Normal"
        1 -> "Elevated"
        2 -> "Stage I"
        3 -> "Stage II"
        else -> "Hypertensive Crisis"
    }

    private fun parseLocalDateOrNull(raw: String): LocalDate? {
        return try {
            LocalDate.parse(raw.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            null
        }
    }

    private fun round1(value: Double): Double = round(value * 10.0) / 10.0

    companion object {
        const val MEAL_BREAKFAST = 0
        const val MEAL_LUNCH = 1
        const val MEAL_DINNER = 2
        const val MEAL_SNACKS = 3

        private val VALID_NUTRISCORES = setOf("a", "b", "c", "d", "e")
    }
}
