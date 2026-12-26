/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository

import android.content.ContentValues
import android.util.Log
import com.ivoxavier.kaltracker.repository.models.IngestionModel
import com.ivoxavier.kaltracker.repository.models.MonthFoodModel
import com.ivoxavier.kaltracker.repository.models.MonthlyAverageModel
import com.ivoxavier.kaltracker.repository.models.TodayIngestionModel
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage

class IngestionRepository(
    private val localStorage: LocalStorage = LocalStorage.instance()
) {

    fun saveIngestion(ingestion: IngestionModel): Boolean {
        return saveIngestionReturningId(ingestion) != -1L
    }

    fun saveIngestionReturningId(ingestion: IngestionModel): Long {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id_user", ingestion.userId)
                put("name", ingestion.name)
                put("nutriscore", ingestion.nutriscore)
                put("cal", ingestion.calories)
                put("fat", ingestion.fat)
                put("carbo", ingestion.carbs)
                put("protein", ingestion.protein)
                put("meal", ingestion.mealType)
                put("date", ingestion.date)
            }
            db.insert("ingestions", null, values)
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to save ingestion", e)
            -1L
        }
    }

    fun saveIngestionsList(list: List<UserFoodModel>, mealType: Int, date: String): Boolean {
        var allSuccess = true
        for (item in list) {
            val model = IngestionModel(
                userId = 1,
                name = item.product_name,
                nutriscore = item.nutriscore_grade,
                calories = item.energy_kcal_100g,
                fat = item.fat_100g,
                carbs = item.carbohydrates_100g,
                protein = item.proteins_100g,
                mealType = mealType,
                date = date
            )
            if (!saveIngestion(model)) {
                allSuccess = false
            }
        }
        return allSuccess
    }

    fun deleteAllIngestions(): Boolean {
        return try {
            localStorage.localstorage().execSQL("DELETE FROM ingestions")
            true
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to delete all ingestions", e)
            false
        }
    }

    fun deleteTodayIngestions(): Boolean {
        return try {
            localStorage.localstorage().execSQL("DELETE FROM ingestions WHERE date = date('now', 'localtime')")
            true
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to delete today's ingestions", e)
            false
        }
    }

    fun deleteMonthYearIngestion(month: String, year: String): Boolean {
        return try {
            val formattedMonth = if (month.length == 1) "0$month" else month
            localStorage.localstorage().delete(
                "ingestions",
                "strftime('%m', date) = ? AND strftime('%Y', date) = ?",
                arrayOf(formattedMonth, year)
            )
            true
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to delete month/year ingestions", e)
            false
        }
    }

    fun deleteIngestion(id: Int): Boolean {
        return try {
            localStorage.localstorage().delete("ingestions", "id = ?", arrayOf(id.toString()))
            true
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to delete ingestion", e)
            false
        }
    }

    fun deleteIngestionIfExists(id: Int): Boolean {
        return try {
            localStorage.localstorage().delete("ingestions", "id = ?", arrayOf(id.toString())) > 0
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to delete ingestion", e)
            false
        }
    }

    fun checkOldest(): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COUNT(*) AS oldest FROM ingestions WHERE date < strftime('%Y', date('now'))",
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to check oldest", e)
            0
        }
    }

    fun autoClean(): Boolean {
        return try {
            localStorage.localstorage().execSQL("DELETE FROM ingestions WHERE date < strftime('%Y', date('now'))")
            true
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to auto clean", e)
            false
        }
    }

    fun deleteSpecificTodayIngestion(id: Int): Boolean = deleteIngestion(id)

    fun getTotalCalConsumed(date: String): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COALESCE(SUM(cal), 0) AS totalcal FROM ingestions WHERE date = ?",
                arrayOf(date)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getTotalCalRemaining(date: String): Int {
        return try {
            val db = localStorage.localstorage()
            val recCal = db.rawQuery("SELECT rec_cal FROM user WHERE id = 1", null).use { c ->
                if (c.moveToFirst()) c.getInt(0) else 0
            }
            val consumed = getTotalCalConsumed(date)
            recCal - consumed
        } catch (e: Exception) {
            0
        }
    }

    fun getTotalFoodsConsumed(date: String): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COUNT(id) AS totalFoods FROM ingestions WHERE date = ?",
                arrayOf(date)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getMealCalories(date: String, mealType: Int): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COALESCE(SUM(cal), 0) AS totalcal FROM ingestions WHERE date = ? AND meal = ?",
                arrayOf(date, mealType.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getMacroConsumed(date: String, macroType: String): Double {
        return try {
            val safeMacro = if (macroType == "fat" || macroType == "carbo" || macroType == "protein") macroType else "fat"
            localStorage.localstorage().rawQuery(
                "SELECT COALESCE(SUM(i.$safeMacro), 0.0) AS totalMacro FROM ingestions i, user u WHERE i.id_user = u.id AND i.date = ?",
                arrayOf(date)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    fun getMealIngestions(date: String, mealType: Int): List<IngestionModel> {
        val list = mutableListOf<IngestionModel>()
        try {
            localStorage.localstorage().rawQuery(
                "SELECT id, name, nutriscore, cal, fat, carbo, protein FROM ingestions WHERE date = ? AND meal = ?",
                arrayOf(date, mealType.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        IngestionModel(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                            name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                            nutriscore = cursor.getString(cursor.getColumnIndexOrThrow("nutriscore")) ?: "",
                            calories = cursor.getInt(cursor.getColumnIndexOrThrow("cal")),
                            fat = cursor.getDouble(cursor.getColumnIndexOrThrow("fat")),
                            carbs = cursor.getDouble(cursor.getColumnIndexOrThrow("carbo")),
                            protein = cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                            mealType = mealType,
                            date = date
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get meal ingestions", e)
        }
        return list
    }

    fun getIngestionsForDate(date: String): List<IngestionModel> {
        val list = mutableListOf<IngestionModel>()
        try {
            localStorage.localstorage().rawQuery(
                "SELECT id, name, nutriscore, cal, fat, carbo, protein, meal FROM ingestions WHERE date = ? ORDER BY meal ASC, id ASC",
                arrayOf(date)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        IngestionModel(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                            name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                            nutriscore = cursor.getString(cursor.getColumnIndexOrThrow("nutriscore")) ?: "",
                            calories = cursor.getInt(cursor.getColumnIndexOrThrow("cal")),
                            fat = cursor.getDouble(cursor.getColumnIndexOrThrow("fat")),
                            carbs = cursor.getDouble(cursor.getColumnIndexOrThrow("carbo")),
                            protein = cursor.getDouble(cursor.getColumnIndexOrThrow("protein")),
                            mealType = cursor.getInt(cursor.getColumnIndexOrThrow("meal")),
                            date = date
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get ingestions for date", e)
        }
        return list
    }

    fun getTodayIngestions(date: String): List<TodayIngestionModel> {
        val list = mutableListOf<TodayIngestionModel>()
        try {
            localStorage.localstorage().rawQuery(
                "SELECT id, date, name, cal FROM ingestions WHERE date = ?",
                arrayOf(date)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        TodayIngestionModel(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                            date = cursor.getString(cursor.getColumnIndexOrThrow("date")) ?: "",
                            name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                            cal = cursor.getInt(cursor.getColumnIndexOrThrow("cal"))
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get today ingestions", e)
        }
        return list
    }

    fun getAverageCalories(year: String): List<MonthlyAverageModel> {
        val list = mutableListOf<MonthlyAverageModel>()
        try {
            localStorage.localstorage().rawQuery(
                "SELECT strftime('%m', date) AS month, AVG(cal) AS average FROM ingestions WHERE strftime('%Y', date) = ? GROUP BY month ORDER BY month DESC",
                arrayOf(year)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        MonthlyAverageModel(
                            month = cursor.getString(cursor.getColumnIndexOrThrow("month")) ?: "",
                            average = cursor.getDouble(cursor.getColumnIndexOrThrow("average"))
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get average calories", e)
        }
        return list
    }

    fun getAllFoodsMonth(month: String): List<MonthFoodModel> {
        val list = mutableListOf<MonthFoodModel>()
        try {
            val formattedMonth = if (month.length == 1) "0$month" else month
            localStorage.localstorage().rawQuery(
                "SELECT date, name, cal FROM ingestions WHERE strftime('%m', date) = ?",
                arrayOf(formattedMonth)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        MonthFoodModel(
                            date = cursor.getString(cursor.getColumnIndexOrThrow("date")) ?: "",
                            name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                            cal = cursor.getInt(cursor.getColumnIndexOrThrow("cal"))
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get all foods for month", e)
        }
        return list
    }

    // --- Methods for user_foods_list table ---

    fun saveUserFood(food: UserFoodModel): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id_user", 1)
                put("name", food.product_name)
                put("nutriscore", food.nutriscore_grade)
                put("cal", food.energy_kcal_100g)
                put("fat", food.fat_100g)
                put("carbo", food.carbohydrates_100g)
                put("protein", food.proteins_100g)
            }
            db.insert("user_foods_list", null, values) != -1L
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to save user food", e)
            false
        }
    }

    fun isUniqueUserFood(name: String): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT id FROM user_foods_list WHERE name = ?",
                arrayOf(name)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getUserFoods(): List<UserFoodModel> {
        val list = mutableListOf<UserFoodModel>()
        try {
            localStorage.localstorage().rawQuery(
                "SELECT id, name, nutriscore, cal, fat, carbo, protein FROM user_foods_list",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        UserFoodModel(
                            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                            product_name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                            nutriscore_grade = cursor.getString(cursor.getColumnIndexOrThrow("nutriscore")) ?: "a",
                            energy_kcal_100g = cursor.getInt(cursor.getColumnIndexOrThrow("cal")),
                            fat_100g = cursor.getDouble(cursor.getColumnIndexOrThrow("fat")),
                            carbohydrates_100g = cursor.getDouble(cursor.getColumnIndexOrThrow("carbo")),
                            proteins_100g = cursor.getDouble(cursor.getColumnIndexOrThrow("protein"))
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to get user foods", e)
        }
        return list
    }

    fun deleteUserFood(id: Int): Boolean {
        return try {
            localStorage.localstorage().delete("user_foods_list", "id = ?", arrayOf(id.toString()))
            true
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to delete user food", e)
            false
        }
    }

    fun checkUserFoodExists(productName: String): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT id FROM user_foods_list WHERE name = ?",
                arrayOf(productName)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else -1
            }
        } catch (e: Exception) {
            -1
        }
    }

    fun getUserFoodById(id: Int): UserFoodModel? {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT id, name, nutriscore, cal, fat, carbo, protein FROM user_foods_list WHERE id = ?",
                arrayOf(id.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    UserFoodModel(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        product_name = cursor.getString(cursor.getColumnIndexOrThrow("name")) ?: "",
                        nutriscore_grade = cursor.getString(cursor.getColumnIndexOrThrow("nutriscore")) ?: "a",
                        energy_kcal_100g = cursor.getInt(cursor.getColumnIndexOrThrow("cal")),
                        fat_100g = cursor.getDouble(cursor.getColumnIndexOrThrow("fat")),
                        carbohydrates_100g = cursor.getDouble(cursor.getColumnIndexOrThrow("carbo")),
                        proteins_100g = cursor.getDouble(cursor.getColumnIndexOrThrow("protein"))
                    )
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "IngestionRepository: Failed to get user food by id", e)
            null
        }
    }

    companion object {
        private const val TAG = "IngestionRepository"
    }
}
