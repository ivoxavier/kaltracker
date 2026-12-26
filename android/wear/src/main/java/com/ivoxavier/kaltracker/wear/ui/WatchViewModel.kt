/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ivoxavier.kaltracker.wear.data.WatchSyncRepository
import com.ivoxavier.kaltracker.wearsync.WearDailySummary
import com.ivoxavier.kaltracker.wearsync.WearUserFood
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.round
import kotlin.math.roundToInt

data class WatchUiState(
    val summary: WearDailySummary = WearDailySummary(),
    val savedFoods: List<WearUserFood> = emptyList(),
    val pendingCount: Int = 0,
    val hasSyncedOnce: Boolean = false,
    val isPhoneConnected: Boolean = false,
    val isSyncing: Boolean = false,
    val confirmationMessage: String? = null
)

class WatchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WatchSyncRepository(application)

    private val _isPhoneConnected = MutableStateFlow(false)
    private val _isSyncing = MutableStateFlow(false)
    private val _confirmationMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WatchUiState> = combine(
        repository.store.state,
        _isPhoneConnected,
        _isSyncing,
        _confirmationMessage
    ) { cached, connected, syncing, confirmation ->
        WatchUiState(
            summary = cached.effectiveSummary(),
            savedFoods = cached.effectiveSavedFoods(),
            pendingCount = cached.pendingCount,
            hasSyncedOnce = cached.serverSummary != null || cached.savedFoods.isNotEmpty(),
            isPhoneConnected = connected,
            isSyncing = syncing,
            confirmationMessage = confirmation
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = WatchUiState(
            summary = repository.store.state.value.effectiveSummary(),
            savedFoods = repository.store.state.value.effectiveSavedFoods(),
            pendingCount = repository.store.state.value.pendingCount,
            hasSyncedOnce = repository.store.state.value.serverSummary != null
        )
    )

    init {
        refreshAndSync()
    }

    fun refreshAndSync() {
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
        return uiState.value.savedFoods.firstOrNull { it.id == foodId }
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
}
