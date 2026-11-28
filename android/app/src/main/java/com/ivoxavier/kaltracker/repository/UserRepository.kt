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
import com.ivoxavier.kaltracker.repository.models.UserModel
import com.ivoxavier.kaltracker.repository.models.UserWeightModel
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage
import kotlin.math.round

class UserRepository(
    private val localStorage: LocalStorage = LocalStorage.instance()
) {

    fun createUserProfile(user: UserModel): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id", user.id)
                put("age", user.age)
                put("sex_at_birth", user.sexAtBirth)
                put("weight", user.weight)
                put("height", user.height)
                put("activity", user.activity)
                put("rec_cal", user.recommendedCalories)
                put("ap_lo", user.diastolicBloodPressure)
                put("ap_hi", user.systolicBloodPressure)
            }
            val rowId = db.insertWithOnConflict(
                "user",
                null,
                values,
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
            )
            rowId != -1L
        } catch (e: Exception) {
            Log.w(TAG, "UserRepository: Failed to create user profile", e)
            false
        }
    }

    fun updateUser(user: UserModel): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("age", user.age)
                put("sex_at_birth", user.sexAtBirth)
                put("weight", user.weight)
                put("height", user.height)
                put("activity", user.activity)
                put("rec_cal", user.recommendedCalories)
                put("ap_lo", user.diastolicBloodPressure)
                put("ap_hi", user.systolicBloodPressure)
            }
            db.update("user", values, "id = ?", arrayOf(user.id.toString())) > 0
        } catch (e: Exception) {
            Log.w(TAG, "UserRepository: Failed to update user", e)
            false
        }
    }

    fun updateAge(age: Int): Boolean {
        return updateSingleField("age", age)
    }

    fun updateHeight(height: Int): Boolean {
        return updateSingleField("height", height)
    }

    fun updateRecCal(recCal: Int): Boolean {
        return updateSingleField("rec_cal", recCal)
    }

    fun updateActivity(activity: Int): Boolean {
        return updateSingleField("activity", activity)
    }

    fun updateApHi(apHi: Int): Boolean {
        return updateSingleField("ap_hi", apHi)
    }

    fun updateApLo(apLo: Int): Boolean {
        return updateSingleField("ap_lo", apLo)
    }

    fun updateWeight(newWeight: Double): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply { put("weight", newWeight) }
            db.update("user", values, "id = 1", null) >= 0
        } catch (e: Exception) {
            Log.w(TAG, "UserRepository: Failed to update weight", e)
            false
        }
    }

    private fun updateSingleField(column: String, value: Int): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply { put(column, value) }
            db.update("user", values, "id = 1", null) > 0
        } catch (e: Exception) {
            Log.w(TAG, "UserRepository: Failed to update $column", e)
            false
        }
    }

    fun saveWeight(userWeight: UserWeightModel): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id_user", userWeight.id_user)
                put("weight", userWeight.weight)
                put("date", userWeight.date)
            }
            db.insert("weight_tracker", null, values) != -1L
        } catch (e: Exception) {
            Log.w(TAG, "UserRepository: Failed to save user weight", e)
            false
        }
    }

    fun getUser(id: Int = 1): UserModel? {
        return try {
            val db = localStorage.localstorage()
            db.rawQuery(
                "SELECT id, age, sex_at_birth, weight, height, activity, rec_cal, ap_lo, ap_hi FROM user WHERE id = ?",
                arrayOf(id.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    UserModel(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        age = cursor.getInt(cursor.getColumnIndexOrThrow("age")),
                        sexAtBirth = cursor.getInt(cursor.getColumnIndexOrThrow("sex_at_birth")),
                        weight = cursor.getDouble(cursor.getColumnIndexOrThrow("weight")),
                        height = cursor.getInt(cursor.getColumnIndexOrThrow("height")),
                        activity = cursor.getInt(cursor.getColumnIndexOrThrow("activity")),
                        recommendedCalories = cursor.getInt(cursor.getColumnIndexOrThrow("rec_cal")),
                        diastolicBloodPressure = cursor.getInt(cursor.getColumnIndexOrThrow("ap_lo")),
                        systolicBloodPressure = cursor.getInt(cursor.getColumnIndexOrThrow("ap_hi"))
                    )
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "UserRepository: Failed to retrieve user", e)
            null
        }
    }

    fun calculateWaterLiters(weight: Double): Double {
        return weight / 30.0
    }

    fun calculateWaterGlasses(weight: Double): Double {
        val liters = calculateWaterLiters(weight)
        val glassMl = 0.250
        return round((liters / glassMl) * 10.0) / 10.0
    }

    // Mifflin-St Jeor Equation
    fun calculateBaseCalories(age: Int, weight: Double, height: Int, sex: Int, activity: Int): Int {
        val af = when (activity) {
            0 -> 1.3
            1 -> 1.5
            2 -> 1.6
            3 -> 1.9
            else -> 1.3
        }
        val bmr = if (sex == 0) { // Male
            (10.0 * weight) + (6.25 * height) - (5.0 * age) + 5.0
        } else { // Female
            (10.0 * weight) + (6.25 * height) - (5.0 * age) - 161.0
        }
        return round(bmr * af).toInt()
    }

    fun getMacroCarbo(plan: String): Int {
        if (plan == "loose") return 130
        if (plan == "gain") return 172
        return 150
    }

    fun getMacroProtein(plan: String): Int {
        if (plan == "loose") return 50
        if (plan == "gain") return 130
        return 100
    }

    fun getMacroFat(plan: String): Int {
        if (plan == "loose") return 41
        if (plan == "gain") return 50
        return 45
    }

    fun calculateDailyDeficit(periodLevel: Int): Double {
        val adiposeTissue1Kg = 7700.0
        return when (periodLevel) {
            1 -> (adiposeTissue1Kg * 0.5) / 7.0   // 0.5kg per week
            2 -> (adiposeTissue1Kg * 1.0) / 7.0   // 1.0kg per week
            3 -> (adiposeTissue1Kg * 3.0) / 30.0  // 3.0kg per month
            4 -> (adiposeTissue1Kg * 4.0) / 30.0  // 4.0kg per month
            else -> 0.0
        }
    }

    fun getBloodPressureIndex(apHi: Int, apLo: Int): Int {
        return if (apHi < 120 && apLo < 80) {
            0 // Normal
        } else if (apHi in 120 until 129 && apLo < 80) {
            1 // Elevated
        } else if ((apHi in 130 until 139) || (apLo in 80 until 89)) {
            2 // Stage I
        } else if (apHi >= 140 || apLo >= 90) {
            3 // Stage II
        } else {
            4 // Hypertensive Crisis
        }
    }

    fun getBmi(height: Int, weight: Double): Double {
        if (height <= 0) return 0.0
        val heightInMeters = height / 100.0
        return round((weight / (heightInMeters * heightInMeters)) * 10.0) / 10.0
    }

    fun getBmiIndex(bmi: Double): Int {
        if (bmi < 18.5) return 1
        if (bmi >= 18.5 && bmi <= 24.9) return 2
        if (bmi == 25.0) return 3
        if (bmi > 25.0 && bmi <= 29.9) return 4
        return 5
    }

    fun getIdealWeight(sexAtBirth: Int, height: Int): Double {
        val multiplier = if (sexAtBirth > 0) 1.5 else 0.9
        val idealWt = (height - 100) * multiplier
        return round(idealWt * 10.0) / 10.0
    }

    fun calculateGoalCalories(baseCalories: Int, goalType: String, goalValue: Int): Int {
        val goalAdjustment = when (goalType) {
            "loose" -> -goalValue
            "gain" -> goalValue
            else -> 0
        }
        return baseCalories + goalAdjustment
    }

    companion object {
        private const val TAG = "UserRepository"
    }
}
