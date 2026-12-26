/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.appfunctions

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionIntValueConstraint
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.appfunctions.AppFunctionStringValueConstraint
import com.ivoxavier.kaltracker.ui.viewmodel.AppContainer
import java.time.LocalDate

/**
 * Jetpack AppFunctions service entry point exposing KalTracker's calorie, nutrition,
 * water, weight, blood pressure, and note-tracking capabilities to on-device AI agents.
 */
@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AppFunctionServiceEntryPoint(
    serviceName = "KalTrackerAppFunctionService",
    appFunctionXmlFileName = "kaltracker_app_functions"
)
abstract class BaseKalTrackerAppFunctionService : AppFunctionService() {

    private val handler: KalTrackerAppFunctionHandler by lazy {
        KalTrackerAppFunctionHandler(AppContainer(applicationContext))
    }

    /**
     * Gets the daily nutrition summary for a given date, including calories consumed and remaining,
     * daily calorie goal, meal-by-meal calories, macronutrients consumed vs. targets, and water intake.
     *
     * @param date Optional calendar date for the summary. Defaults to today if omitted.
     * @return The daily nutrition and hydration summary for the requested date.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getDailyNutritionSummary(
        date: LocalDate? = null
    ): DailyNutritionSummary = handler.getDailyNutritionSummary(date)

    /**
     * Lists food ingestions logged in KalTracker for a given date, optionally filtered by meal.
     *
     * @param date Optional calendar date to query. Defaults to today if omitted.
     * @param mealType Optional meal filter: 0 = Breakfast, 1 = Lunch, 2 = Dinner, 3 = Snacks.
     * @return List of logged food ingestion items matching the query.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getIngestions(
        date: LocalDate? = null,
        @AppFunctionIntValueConstraint(enumValues = [0, 1, 2, 3])
        mealType: Int? = null
    ): List<FoodIngestionItem> = handler.getIngestions(date, mealType)

    /**
     * Logs a food or beverage ingestion to KalTracker for a specific meal and date.
     *
     * @param name Name of the food or beverage consumed.
     * @param calories Total calories of the consumed portion, in kcal.
     * @param mealType Meal category: 0 = Breakfast, 1 = Lunch, 2 = Dinner, 3 = Snacks.
     * @param fatGrams Fat content in grams. Defaults to 0.0.
     * @param carbsGrams Carbohydrate content in grams. Defaults to 0.0.
     * @param proteinGrams Protein content in grams. Defaults to 0.0.
     * @param nutriscore Optional Nutri-Score grade ("a", "b", "c", "d", or "e"). Defaults to "a".
     * @param date Optional calendar date when the food was eaten. Defaults to today if omitted.
     * @param saveToMyFoods If true, also saves this food to the user's reusable saved foods list if not already present.
     * @return The saved ingestion details along with updated daily calorie totals.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun logFoodIngestion(
        name: String,
        calories: Int,
        @AppFunctionIntValueConstraint(enumValues = [0, 1, 2, 3])
        mealType: Int,
        fatGrams: Double = 0.0,
        carbsGrams: Double = 0.0,
        proteinGrams: Double = 0.0,
        @AppFunctionStringValueConstraint(enumValues = ["a", "b", "c", "d", "e"])
        nutriscore: String? = null,
        date: LocalDate? = null,
        saveToMyFoods: Boolean = false
    ): LogFoodResult = handler.logFoodIngestion(
        name = name,
        calories = calories,
        mealType = mealType,
        fatGrams = fatGrams,
        carbsGrams = carbsGrams,
        proteinGrams = proteinGrams,
        nutriscore = nutriscore,
        date = date,
        saveToMyFoods = saveToMyFoods
    )

    /**
     * Deletes a previously logged food ingestion by its unique ID. Call getIngestions first to find the ID.
     *
     * @param ingestionId Unique ID of the food ingestion to delete.
     * @return True if the food ingestion was deleted.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun deleteFoodIngestion(
        ingestionId: Int
    ): Boolean = handler.deleteFoodIngestion(ingestionId)

    /**
     * Searches the user's reusable saved foods list ("My Foods") by name.
     *
     * @param query Optional case-insensitive search text to filter foods by name. Returns all saved foods if omitted.
     * @return Matching saved food items with their IDs and nutrition facts.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun searchUserFoods(
        query: String? = null
    ): List<UserFoodItem> = handler.searchUserFoods(query)

    /**
     * Logs a food from the user's saved foods list ("My Foods") into a meal, scaled by portion size.
     * Call searchUserFoods first to obtain the foodId.
     *
     * @param foodId Unique ID of the saved food item from searchUserFoods.
     * @param mealType Meal category: 0 = Breakfast, 1 = Lunch, 2 = Dinner, 3 = Snacks.
     * @param portions Optional portion multiplier (for example, 0.5 for half a serving or 2.0 for two servings). Defaults to 1.0.
     * @param date Optional calendar date for the ingestion. Defaults to today if omitted.
     * @return The saved ingestion details along with updated daily calorie totals.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun logSavedUserFood(
        foodId: Int,
        @AppFunctionIntValueConstraint(enumValues = [0, 1, 2, 3])
        mealType: Int,
        portions: Double? = null,
        date: LocalDate? = null
    ): LogFoodResult = handler.logSavedUserFood(
        foodId = foodId,
        mealType = mealType,
        portions = portions,
        date = date
    )

    /**
     * Looks up a packaged food product's nutrition information on OpenFoodFacts using its barcode.
     *
     * @param barcode Product barcode (such as EAN-13 or UPC).
     * @return Product details and nutrition facts per 100g/100ml from OpenFoodFacts.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun lookupFoodByBarcode(
        barcode: String
    ): BarcodeProductInfo = handler.lookupFoodByBarcode(barcode)

    /**
     * Adds one or more 250 ml cups of water to the user's hydration log.
     *
     * @param cups Optional number of 250 ml cups to add (between 1 and 50). Defaults to 1 if omitted.
     * @param date Optional calendar date for the water entry. Defaults to today if omitted.
     * @return Updated water intake totals and daily hydration goal for the date.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun addWaterCups(
        cups: Int? = null,
        date: LocalDate? = null
    ): WaterLogResult = handler.addWaterCups(cups, date)

    /**
     * Retrieves the user's health profile, body measurements (weight, height, BMI, ideal weight),
     * calorie goal, activity level, blood pressure, and daily water target.
     *
     * @return The user's current health and nutrition profile.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getUserHealthProfile(): UserHealthProfile = handler.getUserHealthProfile()

    /**
     * Logs a new body weight measurement in kilograms and updates the user's current weight and water target.
     *
     * @param weightKg Body weight in kilograms (between 0.1 and 500.0).
     * @param date Optional calendar date for the measurement. Defaults to today if omitted.
     * @return Updated weight record, recalculated BMI, and updated water recommendation.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun logWeight(
        weightKg: Double,
        date: LocalDate? = null
    ): LogWeightResult = handler.logWeight(weightKg, date)

    /**
     * Retrieves the user's recorded body weight history, optionally bounded by a date range.
     *
     * @param dateFrom Optional inclusive start date filter.
     * @param dateTo Optional inclusive end date filter.
     * @return Chronological list of weight tracker entries.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getWeightHistory(
        dateFrom: LocalDate? = null,
        dateTo: LocalDate? = null
    ): List<WeightEntry> = handler.getWeightHistory(dateFrom, dateTo)

    /**
     * Updates the user's systolic and diastolic blood pressure readings in mmHg.
     *
     * @param systolic Systolic blood pressure reading in mmHg (between 50 and 300).
     * @param diastolic Diastolic blood pressure reading in mmHg (between 30 and 200).
     * @return The saved blood pressure readings and their clinical category.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun updateBloodPressure(
        systolic: Int,
        diastolic: Int
    ): BloodPressureResult = handler.updateBloodPressure(systolic, diastolic)

    /**
     * Saves a personal nutrition or health note in KalTracker.
     *
     * @param content Text content of the note.
     * @param date Optional calendar date associated with the note. Defaults to today if omitted.
     * @return The saved note with its assigned ID.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun addNote(
        content: String,
        date: LocalDate? = null
    ): NutritionNote = handler.addNote(content, date)

    /**
     * Retrieves personal nutrition or health notes stored in KalTracker.
     *
     * @param date Optional calendar date filter. Returns all notes if omitted.
     * @return List of stored notes ordered from newest to oldest.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getNotes(
        date: LocalDate? = null
    ): List<NutritionNote> = handler.getNotes(date)

    /**
     * Deletes a personal note by its unique ID. Call getNotes first to find the note ID.
     *
     * @param noteId Unique ID of the note to delete.
     * @return True if the note was deleted.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun deleteNote(
        noteId: Int
    ): Boolean = handler.deleteNote(noteId)

    /**
     * Gets monthly average calories for a given year.
     *
     * @param year Optional four-digit year (e.g., 2026). Defaults to the current year if omitted.
     * @return Monthly calorie averages for months that have logged food ingestions.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getMonthlyAverageCalories(
        year: Int? = null
    ): List<MonthlyCalorieAverage> = handler.getMonthlyAverageCalories(year)
}
