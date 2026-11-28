/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.models

data class IngestionModel(
    val id: Int = -1,
    val userId: Int = 1,
    val name: String = "",
    val nutriscore: String = "",
    val calories: Int = 0,
    val fat: Double = 0.0,
    val carbs: Double = 0.0,
    val protein: Double = 0.0,
    val mealType: Int = 0,
    val date: String = ""
)

data class UserFoodModel(
    val id: Int = -1,
    val product_name: String = "",
    val nutriscore_grade: String = "a",
    val energy_kcal_100g: Int = 0,
    val fat_100g: Double = 0.0,
    val carbohydrates_100g: Double = 0.0,
    val proteins_100g: Double = 0.0
)

data class NoteModel(
    val id: Int = -1,
    val note: String = "",
    val date: String = ""
)

data class MonthlyAverageModel(
    val month: String = "",
    val average: Double = 0.0
)

data class TodayIngestionModel(
    val id: Int = -1,
    val date: String = "",
    val name: String = "",
    val cal: Int = 0
)

data class MonthFoodModel(
    val date: String = "",
    val name: String = "",
    val cal: Int = 0
)

data class ProductData(
    val product_name: String = "",
    val brands: String = "",
    val image_url: String = "",
    val quantity: String = "",
    val cal: Double = 0.0,
    val fat: Double = 0.0,
    val protein: Double = 0.0,
    val carbo: Double = 0.0,
    val fiber: Double = 0.0,
    val salt: Double = 0.0,
    val nutriscore: String = "a",
    val nova_groups: String = "0"
)

data class ChartLineData(
    val labels: List<String> = emptyList(),
    val data: List<Double> = emptyList(),
    val label: String = "Weight Progress"
)

data class ChartBarData(
    val labels: List<String> = listOf("A", "B", "C", "D", "E"),
    val data: List<Int> = emptyList(),
    val label: String = "Nutriscore Distribution"
)

data class ChatMessageModel(
    val id: Long = 0L,
    val user_email: String = "",
    val sender_email: String = "",
    val message: String = "",
    val created_at: String = ""
)

data class AdminChatItemModel(
    val user_email: String = "",
    val username: String = "",
    val is_subscribed: Boolean = false,
    val last_message: String = "",
    val last_sender: String = ""
)
