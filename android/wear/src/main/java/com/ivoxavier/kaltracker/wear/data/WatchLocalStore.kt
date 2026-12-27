/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ivoxavier.kaltracker.wearsync.WearDailySummary
import com.ivoxavier.kaltracker.wearsync.WearMealTypes
import com.ivoxavier.kaltracker.wearsync.WearPendingIngestion
import com.ivoxavier.kaltracker.wearsync.WearPendingWater
import com.ivoxavier.kaltracker.wearsync.WearUserFood
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.round

data class WatchCachedState(
    val serverSummary: WearDailySummary? = null,
    val savedFoods: List<WearUserFood> = emptyList(),
    val pendingIngestions: List<WearPendingIngestion> = emptyList(),
    val pendingWater: List<WearPendingWater> = emptyList()
) {
    val pendingCount: Int
        get() = pendingIngestions.size + pendingWater.size

    fun effectiveSummary(today: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)): WearDailySummary {
        val base = serverSummary
        val sameDayBase = if (base != null && base.date == today) {
            base
        } else {
            WearDailySummary(
                date = today,
                recommendedCalories = base?.recommendedCalories ?: 0,
                caloriesRemaining = base?.recommendedCalories ?: 0,
                recommendedWaterCups = base?.recommendedWaterCups ?: 8.0,
                updatedAtMillis = base?.updatedAtMillis ?: 0L
            )
        }

        val todayPendingFoods = pendingIngestions.filter { it.date == today }
        val todayPendingWater = pendingWater.filter { it.date == today }

        val extraCalories = todayPendingFoods.sumOf { it.calories }
        val extraBreakfast = todayPendingFoods.filter { it.mealType == WearMealTypes.BREAKFAST }.sumOf { it.calories }
        val extraLunch = todayPendingFoods.filter { it.mealType == WearMealTypes.LUNCH }.sumOf { it.calories }
        val extraDinner = todayPendingFoods.filter { it.mealType == WearMealTypes.DINNER }.sumOf { it.calories }
        val extraSnacks = todayPendingFoods.filter { it.mealType == WearMealTypes.SNACKS }.sumOf { it.calories }
        val extraFat = todayPendingFoods.sumOf { it.fat }
        val extraCarbs = todayPendingFoods.sumOf { it.carbs }
        val extraProtein = todayPendingFoods.sumOf { it.protein }
        val extraWater = todayPendingWater.sumOf { it.cups }

        val totalConsumed = sameDayBase.caloriesConsumed + extraCalories
        val remaining = if (sameDayBase.recommendedCalories > 0) {
            sameDayBase.recommendedCalories - totalConsumed
        } else {
            sameDayBase.caloriesRemaining - extraCalories
        }

        return sameDayBase.copy(
            date = today,
            caloriesConsumed = totalConsumed,
            caloriesRemaining = remaining,
            totalFoodsCount = sameDayBase.totalFoodsCount + todayPendingFoods.size,
            breakfastCalories = sameDayBase.breakfastCalories + extraBreakfast,
            lunchCalories = sameDayBase.lunchCalories + extraLunch,
            dinnerCalories = sameDayBase.dinnerCalories + extraDinner,
            snacksCalories = sameDayBase.snacksCalories + extraSnacks,
            fatGrams = round((sameDayBase.fatGrams + extraFat) * 10.0) / 10.0,
            carbsGrams = round((sameDayBase.carbsGrams + extraCarbs) * 10.0) / 10.0,
            proteinGrams = round((sameDayBase.proteinGrams + extraProtein) * 10.0) / 10.0,
            waterCups = sameDayBase.waterCups + extraWater
        )
    }

    fun effectiveSavedFoods(): List<WearUserFood> {
        val byLowerName = linkedMapOf<String, WearUserFood>()
        val usedIds = HashSet<Int>(savedFoods.size + pendingIngestions.size)
        var syntheticId = -1

        for (food in savedFoods) {
            val uniqueFood = if (usedIds.add(food.id)) {
                food
            } else {
                while (!usedIds.add(syntheticId)) syntheticId--
                food.copy(id = syntheticId--)
            }
            byLowerName[uniqueFood.name.trim().lowercase()] = uniqueFood
        }
        for (pending in pendingIngestions) {
            if (!pending.saveToUserFoods) continue
            val key = pending.name.trim().lowercase()
            if (key.isNotEmpty() && !byLowerName.containsKey(key)) {
                while (!usedIds.add(syntheticId)) syntheticId--
                byLowerName[key] = WearUserFood(
                    id = syntheticId--,
                    name = pending.name.trim(),
                    nutriscore = pending.nutriscore,
                    calories = pending.calories,
                    fat = pending.fat,
                    carbs = pending.carbs,
                    protein = pending.protein
                )
            }
        }
        return byLowerName.values.sortedBy { it.name.lowercase() }
    }
}

class WatchLocalStore private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _state = MutableStateFlow(loadFromDisk())
    val state: StateFlow<WatchCachedState> = _state.asStateFlow()

    @Synchronized
    fun saveServerSummary(summary: WearDailySummary) {
        if (_state.value.serverSummary == summary) return
        prefs.edit().putString(KEY_SUMMARY, gson.toJson(summary)).apply()
        _state.value = _state.value.copy(serverSummary = summary)
    }

    @Synchronized
    fun saveUserFoods(foods: List<WearUserFood>) {
        if (_state.value.savedFoods == foods) return
        prefs.edit().putString(KEY_FOODS, gson.toJson(foods)).apply()
        _state.value = _state.value.copy(savedFoods = foods)
    }

    @Synchronized
    fun addPendingIngestion(item: WearPendingIngestion) {
        val updated = (_state.value.pendingIngestions.filterNot { it.eventId == item.eventId } + item)
        prefs.edit().putString(KEY_PENDING_INGESTIONS, gson.toJson(updated)).apply()
        _state.value = _state.value.copy(pendingIngestions = updated)
    }

    @Synchronized
    fun removePendingIngestion(eventId: String) {
        val current = _state.value.pendingIngestions
        val updated = current.filterNot { it.eventId == eventId }
        if (updated.size != current.size) {
            prefs.edit().putString(KEY_PENDING_INGESTIONS, gson.toJson(updated)).apply()
            _state.value = _state.value.copy(pendingIngestions = updated)
        }
    }

    @Synchronized
    fun retainOnlyPendingIngestionIds(activeIds: Set<String>) {
        val current = _state.value.pendingIngestions
        val updated = current.filter { it.eventId in activeIds }
        if (updated.size != current.size) {
            prefs.edit().putString(KEY_PENDING_INGESTIONS, gson.toJson(updated)).apply()
            _state.value = _state.value.copy(pendingIngestions = updated)
        }
    }

    @Synchronized
    fun addPendingWater(item: WearPendingWater) {
        val updated = (_state.value.pendingWater.filterNot { it.eventId == item.eventId } + item)
        prefs.edit().putString(KEY_PENDING_WATER, gson.toJson(updated)).apply()
        _state.value = _state.value.copy(pendingWater = updated)
    }

    @Synchronized
    fun removePendingWater(eventId: String) {
        val current = _state.value.pendingWater
        val updated = current.filterNot { it.eventId == eventId }
        if (updated.size != current.size) {
            prefs.edit().putString(KEY_PENDING_WATER, gson.toJson(updated)).apply()
            _state.value = _state.value.copy(pendingWater = updated)
        }
    }

    @Synchronized
    fun retainOnlyPendingWaterIds(activeIds: Set<String>) {
        val current = _state.value.pendingWater
        val updated = current.filter { it.eventId in activeIds }
        if (updated.size != current.size) {
            prefs.edit().putString(KEY_PENDING_WATER, gson.toJson(updated)).apply()
            _state.value = _state.value.copy(pendingWater = updated)
        }
    }

    private fun loadFromDisk(): WatchCachedState {
        val summary = prefs.getString(KEY_SUMMARY, null)?.let { json ->
            runCatching { gson.fromJson(json, WearDailySummary::class.java) }.getOrNull()
        }
        val foods = prefs.getString(KEY_FOODS, null)?.let { json ->
            runCatching {
                val type = object : TypeToken<List<WearUserFood>>() {}.type
                gson.fromJson<List<WearUserFood>>(json, type)
            }.getOrNull()
        }.orEmpty()
        val pendingIngestions = prefs.getString(KEY_PENDING_INGESTIONS, null)?.let { json ->
            runCatching {
                val type = object : TypeToken<List<WearPendingIngestion>>() {}.type
                gson.fromJson<List<WearPendingIngestion>>(json, type)
            }.getOrNull()
        }.orEmpty()
        val pendingWater = prefs.getString(KEY_PENDING_WATER, null)?.let { json ->
            runCatching {
                val type = object : TypeToken<List<WearPendingWater>>() {}.type
                gson.fromJson<List<WearPendingWater>>(json, type)
            }.getOrNull()
        }.orEmpty()

        return WatchCachedState(
            serverSummary = summary,
            savedFoods = foods,
            pendingIngestions = pendingIngestions,
            pendingWater = pendingWater
        )
    }

    companion object {
        private const val PREFS_NAME = "kaltracker_wear_cache"
        private const val KEY_SUMMARY = "server_summary"
        private const val KEY_FOODS = "saved_foods"
        private const val KEY_PENDING_INGESTIONS = "pending_ingestions"
        private const val KEY_PENDING_WATER = "pending_water"

        @Volatile
        private var INSTANCE: WatchLocalStore? = null

        fun getInstance(context: Context): WatchLocalStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: WatchLocalStore(context).also { INSTANCE = it }
            }
        }
    }
}
