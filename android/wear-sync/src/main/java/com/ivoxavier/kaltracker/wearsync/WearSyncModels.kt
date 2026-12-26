/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wearsync

import java.time.LocalTime

object WearMealTypes {
    const val BREAKFAST = 0
    const val LUNCH = 1
    const val DINNER = 2
    const val SNACKS = 3

    val all: List<Int> = listOf(BREAKFAST, LUNCH, DINNER, SNACKS)

    fun label(mealType: Int): String = when (mealType) {
        BREAKFAST -> "Breakfast"
        LUNCH -> "Lunch"
        DINNER -> "Dinner"
        SNACKS -> "Snacks"
        else -> "Snacks"
    }

    fun shortLabel(mealType: Int): String = when (mealType) {
        BREAKFAST -> "Brkfst"
        LUNCH -> "Lunch"
        DINNER -> "Dinner"
        SNACKS -> "Snacks"
        else -> "Snacks"
    }

    fun defaultForTime(time: LocalTime = LocalTime.now()): Int = when (time.hour) {
        in 5..10 -> BREAKFAST
        in 11..15 -> LUNCH
        in 18..22 -> DINNER
        else -> SNACKS
    }
}

data class WearDailySummary(
    val date: String = "",
    val caloriesConsumed: Int = 0,
    val caloriesRemaining: Int = 0,
    val recommendedCalories: Int = 0,
    val totalFoodsCount: Int = 0,
    val breakfastCalories: Int = 0,
    val lunchCalories: Int = 0,
    val dinnerCalories: Int = 0,
    val snacksCalories: Int = 0,
    val fatGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val proteinGrams: Double = 0.0,
    val waterCups: Int = 0,
    val recommendedWaterCups: Double = 0.0,
    val updatedAtMillis: Long = 0L
)

data class WearUserFood(
    val id: Int = 0,
    val name: String = "",
    val nutriscore: String = "a",
    val calories: Int = 0,
    val fat: Double = 0.0,
    val carbs: Double = 0.0,
    val protein: Double = 0.0
)

data class WearUserFoodsPayload(
    val foods: List<WearUserFood> = emptyList(),
    val updatedAtMillis: Long = 0L
)

data class WearPendingIngestion(
    val eventId: String = "",
    val name: String = "",
    val calories: Int = 0,
    val fat: Double = 0.0,
    val carbs: Double = 0.0,
    val protein: Double = 0.0,
    val nutriscore: String = "a",
    val mealType: Int = WearMealTypes.SNACKS,
    val date: String = "",
    val saveToUserFoods: Boolean = false,
    val createdAtMillis: Long = 0L
)

data class WearPendingWater(
    val eventId: String = "",
    val cups: Int = 1,
    val date: String = "",
    val createdAtMillis: Long = 0L
)
