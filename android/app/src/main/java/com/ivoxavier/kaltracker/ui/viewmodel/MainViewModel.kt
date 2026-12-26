/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ivoxavier.kaltracker.repository.AppSettingsState
import com.ivoxavier.kaltracker.repository.models.ProductData
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import com.ivoxavier.kaltracker.repository.services.local.streams.StreamNotification
import com.ivoxavier.kaltracker.ui.screens.logicalFields.IngestionFields
import com.ivoxavier.kaltracker.ui.screens.logicalFields.LogicalFields
import com.ivoxavier.kaltracker.ui.screens.logicalFields.MetricsFields
import com.ivoxavier.kaltracker.ui.screens.logicalFields.PlanFields
import com.ivoxavier.kaltracker.ui.screens.logicalFields.UserProfileFields
import com.ivoxavier.kaltracker.wear.WearSyncEvents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

class MainViewModel(val container: AppContainer) : ViewModel() {

    val appSettingsState: StateFlow<AppSettingsState> = container.appSettings.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettingsState())

    private val _logicalFields = MutableStateFlow(LogicalFields())
    val logicalFields: StateFlow<LogicalFields> = _logicalFields.asStateFlow()

    private val _hasUserProfile = MutableStateFlow<Boolean?>(null)
    val hasUserProfile: StateFlow<Boolean?> = _hasUserProfile.asStateFlow()

    private val _dbRefreshTrigger = MutableStateFlow(0)
    val dbRefreshTrigger: StateFlow<Int> = _dbRefreshTrigger.asStateFlow()

    private val _activeStreamNotification = MutableStateFlow<StreamNotification?>(null)
    val activeStreamNotification: StateFlow<StreamNotification?> = _activeStreamNotification.asStateFlow()

    init {
        checkInitialUser()
        observeStreams()
        observeWearSyncUpdates()
    }

    private fun observeWearSyncUpdates() {
        viewModelScope.launch {
            WearSyncEvents.databaseUpdated.collect {
                initDB()
            }
        }
    }

    private fun checkInitialUser() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = container.userRepository.getUser()
            if (user != null && user.id == 1) {
                container.appSettings.setIsCleanInstall(false)
                if (container.appSettings.currentSettings().rec_cal <= 0 && user.recommendedCalories > 0) {
                    container.appSettings.setRecCal(user.recommendedCalories)
                }
                _logicalFields.update { current ->
                    current.copy(
                        user_profile = current.user_profile.copy(
                            user_age = user.age,
                            user_sex_at_birth = user.sexAtBirth,
                            user_weight = user.weight,
                            user_height = user.height,
                            user_activity_level = user.activity,
                            ap_hi = user.systolicBloodPressure,
                            ap_lo = user.diastolicBloodPressure,
                            equation_recommended_calories = user.recommendedCalories
                        )
                    )
                }
                _hasUserProfile.value = true
                updateDashboardData()
                container.wearSyncManager.drainPendingItemsAndSync(forceSnapshot = true)
            } else {
                _hasUserProfile.value = false
            }
        }
    }

    private fun observeStreams() {
        viewModelScope.launch {
            container.streamsService.notifications.collect { notif ->
                _activeStreamNotification.value = notif
                container.pushNotifications.sendPush(notif.title, notif.subtitle)
            }
        }
        viewModelScope.launch {
            appSettingsState.collect { settings ->
                val streamsActive = settings.is_streams_enabled && !settings.is_clean_install
                if (streamsActive) {
                    val today = _logicalFields.value.application.date_utils.long_date
                    val checkKcal = settings.stream_kcal_consumption && (settings.using_app_date != today)
                    val checkDays = settings.stream_days_without_reg
                    container.streamsService.startMonitoring(viewModelScope, checkKcal, checkDays)
                } else {
                    container.streamsService.stopMonitoring()
                }
            }
        }
    }

    fun dismissStreamNotification() {
        _activeStreamNotification.value = null
    }

    fun initDB() {
        updateDashboardData()
        _dbRefreshTrigger.update { it + 1 }
    }

    fun updateDashboardData() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentDate = _logicalFields.value.application.date_utils.long_date
            val repo = container.ingestionRepository
            val analysisRepo = container.dataAnalysisRepository

            val calConsumed = repo.getTotalCalConsumed(currentDate)
            val calRemaining = repo.getTotalCalRemaining(currentDate)
            val totalFoods = repo.getTotalFoodsConsumed(currentDate)
            val breakfast = repo.getMealCalories(currentDate, 0)
            val lunch = repo.getMealCalories(currentDate, 1)
            val dinner = repo.getMealCalories(currentDate, 2)
            val snacks = repo.getMealCalories(currentDate, 3)
            val carbo = repo.getMacroConsumed(currentDate, "carbo")
            val fat = repo.getMacroConsumed(currentDate, "fat")
            val protein = repo.getMacroConsumed(currentDate, "protein")
            val waterCups = analysisRepo.getCups(currentDate)

            _logicalFields.update { current ->
                current.copy(
                    user_profile = current.user_profile.copy(
                        plan = PlanFields(
                            cal_consumed = calConsumed,
                            cal_remaining = calRemaining
                        )
                    ),
                    metrics = MetricsFields(
                        total_cal_breakfast = breakfast,
                        total_cal_lunch = lunch,
                        total_cal_dinner = dinner,
                        total_cal_snacks = snacks,
                        total_foods_consumed = totalFoods,
                        total_water_cups = waterCups,
                        total_carbo_consumed = carbo,
                        total_fat_consumed = fat,
                        total_protein_consumed = protein
                    )
                )
            }

            container.wearSyncManager.syncSnapshotToWatch()
        }
    }

    fun setSelectedDate(date: LocalDate) {
        val formatted = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        _logicalFields.update { current ->
            current.copy(
                application = current.application.copy(
                    date_utils = current.application.date_utils.copy(
                        current_date = date,
                        long_date = formatted
                    )
                )
            )
        }
        initDB()
    }

    fun updateUserProfileFields(transform: (UserProfileFields) -> UserProfileFields) {
        _logicalFields.update { it.copy(user_profile = transform(it.user_profile)) }
    }

    fun updateIngestionFields(transform: (IngestionFields) -> IngestionFields) {
        _logicalFields.update { it.copy(ingestion = transform(it.ingestion)) }
    }

    fun setMealType(mealType: Int) {
        _logicalFields.update {
            it.copy(
                ingestion = IngestionFields(meal_type = mealType)
            )
        }
    }

    fun selectFoodForSetFood(food: UserFoodModel) {
        _logicalFields.update { current ->
            current.copy(
                ingestion = current.ingestion.copy(
                    product_name = food.product_name,
                    brands = "",
                    image_url = "",
                    quantity = "",
                    cal = food.energy_kcal_100g,
                    carbo = food.carbohydrates_100g,
                    fat = food.fat_100g,
                    protein = food.proteins_100g,
                    nutriscore = food.nutriscore_grade.lowercase().ifBlank { "a" },
                    nova_groups = "0",
                    quantity_portions = 1,
                    size_portions = 1.0
                )
            )
        }
    }

    fun selectScannedProduct(product: ProductData, grams: Double = 100.0) {
        val validGrams = if (grams.isFinite() && grams > 0.0 && grams <= 100000.0) grams else 0.0
        val factor = validGrams / 100.0
        val formattedGrams = if (validGrams > 0.0) {
            if (abs(validGrams - round(validGrams)) < 0.05) {
                round(validGrams).toInt().toString()
            } else {
                String.format(Locale.US, "%.1f", validGrams)
            }
        } else {
            ""
        }

        _logicalFields.update { current ->
            current.copy(
                ingestion = current.ingestion.copy(
                    product_name = product.product_name,
                    brands = product.brands,
                    image_url = product.image_url,
                    quantity = if (formattedGrams.isNotEmpty()) "$formattedGrams g" else product.quantity,
                    nutriscore = product.nutriscore.lowercase().ifBlank { "a" },
                    nova_groups = product.nova_groups.ifBlank { "0" },
                    cal = (product.cal * factor).roundToInt(),
                    fat = round(product.fat * factor * 10.0) / 10.0,
                    protein = round(product.protein * factor * 10.0) / 10.0,
                    carbo = round(product.carbo * factor * 10.0) / 10.0,
                    fiber = round(product.fiber * factor * 10.0) / 10.0,
                    salt = round(product.salt * factor * 10.0) / 10.0,
                    quantity_portions = 1,
                    size_portions = 1.0
                )
            )
        }
    }

    fun markUserProfileCreated() {
        _hasUserProfile.value = true
    }

    fun saveLastTimeOpened() {
        viewModelScope.launch(Dispatchers.IO) {
            container.appSettings.setLastTimeOpened(_logicalFields.value.application.date_utils.long_date)
        }
    }

    fun addWaterCup() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentDate = _logicalFields.value.application.date_utils.long_date
            container.dataAnalysisRepository.saveCup(currentDate)
            withContext(Dispatchers.Main) {
                initDB()
            }
        }
    }

    fun saveNote(noteText: String) {
        if (noteText.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val currentDate = _logicalFields.value.application.date_utils.long_date
            container.notesRepository.saveNote(noteText.trim(), currentDate)
        }
    }

    fun runAutoCleanIfNeeded(onTriggerPop: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val settings = container.appSettings.currentSettings()
            if (settings.is_auto_cleaning && settings.using_app_date.isNotBlank()) {
                try {
                    val installedYear = LocalDate.parse(settings.using_app_date).year
                    val currentYear = _logicalFields.value.application.date_utils.current_date.year
                    if (currentYear - installedYear >= 1) {
                        container.ingestionRepository.autoClean()
                        withContext(Dispatchers.Main) {
                            onTriggerPop()
                            initDB()
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(container) as T
                }
            }
    }
}
