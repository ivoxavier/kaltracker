/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ivoxavier.kaltracker.wear.data.WatchSyncRepository
import com.ivoxavier.kaltracker.wearsync.WearDailySummary
import com.ivoxavier.kaltracker.wearsync.WearUserFood
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.round
import kotlin.math.roundToInt

@Immutable
data class SavedFoodUiItem(
    val id: Int,
    val name: String,
    val searchKey: String,
    val caloriesText: String,
    val gradeText: String,
    val gradeColor: Color,
    val food: WearUserFood
)

@Immutable
data class WatchHomeUiState(
    val summary: WearDailySummary = WearDailySummary(),
    val savedFoodsCount: Int = 0,
    val pendingCount: Int = 0,
    val hasSyncedOnce: Boolean = false,
    val isPhoneConnected: Boolean = false,
    val isSyncing: Boolean = false
)

@Immutable
data class WatchSavedFoodsUiState(
    val foods: List<SavedFoodUiItem> = emptyList(),
    val isSyncing: Boolean = false
)

class WatchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WatchSyncRepository(application)

    private val _isPhoneConnected = MutableStateFlow(false)
    private val _isSyncing = MutableStateFlow(false)
    private val _confirmationMessage = MutableStateFlow<String?>(null)
    val confirmationMessage: StateFlow<String?> = _confirmationMessage.asStateFlow()

    @Volatile
    private var lastSyncStartedElapsedMs: Long = 0L

    private val derivedSavedFoods: StateFlow<List<SavedFoodUiItem>> = repository.store.state
        .distinctUntilChanged { old, new ->
            old.savedFoods == new.savedFoods && old.pendingIngestions == new.pendingIngestions
        }
        .map { cached ->
            cached.effectiveSavedFoods().map { food ->
                val grade = food.nutriscore.trim()
                SavedFoodUiItem(
                    id = food.id,
                    name = food.name,
                    searchKey = food.name.lowercase(Locale.getDefault()),
                    caloriesText = "${food.calories} kcal",
                    gradeText = grade.uppercase(Locale.US).take(1).ifEmpty { "?" },
                    gradeColor = WatchPalette.nutriscoreColor(grade),
                    food = food
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val derivedSummary: StateFlow<Pair<WearDailySummary, Triple<Int, Int, Boolean>>> =
        repository.store.state
            .map { cached ->
                Triple(
                    cached.effectiveSummary(),
                    cached.pendingCount,
                    cached.serverSummary != null || cached.savedFoods.isNotEmpty()
                )
            }
            .distinctUntilChanged()
            .combine(derivedSavedFoods.map { it.size }.distinctUntilChanged()) { (summary, pendingCount, hasSyncedOnce), foodsCount ->
                summary to Triple(foodsCount, pendingCount, hasSyncedOnce)
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = repository.store.state.value.let { cached ->
                    cached.effectiveSummary() to Triple(
                        cached.savedFoods.size,
                        cached.pendingCount,
                        cached.serverSummary != null || cached.savedFoods.isNotEmpty()
                    )
                }
            )

    val homeState: StateFlow<WatchHomeUiState> = combine(
        derivedSummary,
        _isPhoneConnected,
        _isSyncing
    ) { (summary, meta), connected, syncing ->
        WatchHomeUiState(
            summary = summary,
            savedFoodsCount = meta.first,
            pendingCount = meta.second,
            hasSyncedOnce = meta.third,
            isPhoneConnected = connected,
            isSyncing = syncing
        )
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = WatchHomeUiState(
            summary = derivedSummary.value.first,
            savedFoodsCount = derivedSummary.value.second.first,
            pendingCount = derivedSummary.value.second.second,
            hasSyncedOnce = derivedSummary.value.second.third
        )
    )

    val savedFoodsState: StateFlow<WatchSavedFoodsUiState> = combine(
        derivedSavedFoods,
        _isSyncing
    ) { foods, syncing ->
        WatchSavedFoodsUiState(
            foods = foods,
            isSyncing = syncing
        )
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = WatchSavedFoodsUiState(foods = derivedSavedFoods.value)
    )

    fun refreshAndSync(force: Boolean = false) {
        val now = SystemClock.elapsedRealtime()
        if (_isSyncing.value) return
        if (!force && lastSyncStartedElapsedMs != 0L && (now - lastSyncStartedElapsedMs) < SYNC_COOLDOWN_MS) {
            return
        }
        lastSyncStartedElapsedMs = now

        viewModelScope.launch {
            _isSyncing.value = true
            try {
                repository.refreshFromDataLayer()
                val connected = repository.isPhoneConnected()
                _isPhoneConnected.value = connected
                if (connected) {
                    repository.requestPhoneSync()
                }
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun findFoodById(foodId: Int): WearUserFood? {
        return derivedSavedFoods.value.firstOrNull { it.id == foodId }?.food
            ?: repository.store.state.value.effectiveSavedFoods().firstOrNull { it.id == foodId }
    }

    fun logSavedFood(
        food: WearUserFood,
        portions: Double,
        mealType: Int,
        onQueued: () -> Unit
    ) {
        viewModelScope.launch {
            val multiplier = portions.coerceIn(0.25, 10.0)
            val totalCal = (food.calories * multiplier).roundToInt()
            val totalFat = round(food.fat * multiplier * 10.0) / 10.0
            val totalCarbs = round(food.carbs * multiplier * 10.0) / 10.0
            val totalProtein = round(food.protein * multiplier * 10.0) / 10.0

            val queued = repository.queueFoodIngestion(
                name = food.name,
                calories = totalCal,
                fat = totalFat,
                carbs = totalCarbs,
                protein = totalProtein,
                nutriscore = food.nutriscore,
                mealType = mealType,
                saveToUserFoods = false
            )
            if (queued) {
                val connected = repository.isPhoneConnected()
                _isPhoneConnected.value = connected
                showConfirmation(if (connected) "Sent to phone" else "Queued offline")
                onQueued()
            }
        }
    }

    fun logQuickAdd(
        name: String,
        calories: Int,
        mealType: Int,
        saveToUserFoods: Boolean,
        onQueued: () -> Unit
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || calories <= 0) return

        viewModelScope.launch {
            val queued = repository.queueFoodIngestion(
                name = cleanName,
                calories = calories,
                mealType = mealType,
                saveToUserFoods = saveToUserFoods
            )
            if (queued) {
                val connected = repository.isPhoneConnected()
                _isPhoneConnected.value = connected
                showConfirmation(if (connected) "Sent to phone" else "Queued offline")
                onQueued()
            }
        }
    }

    fun logWaterCup() {
        viewModelScope.launch {
            val queued = repository.queueWaterCup(1)
            if (queued) {
                val connected = repository.isPhoneConnected()
                _isPhoneConnected.value = connected
                showConfirmation(if (connected) "+1 water sent" else "+1 water queued")
            }
        }
    }

    fun clearConfirmation() {
        _confirmationMessage.value = null
    }

    private fun showConfirmation(message: String) {
        _confirmationMessage.value = message
        viewModelScope.launch {
            delay(1600L)
            if (_confirmationMessage.value == message) {
                _confirmationMessage.value = null
            }
        }
    }

    companion object {
        private const val SYNC_COOLDOWN_MS = 2500L
    }
}
