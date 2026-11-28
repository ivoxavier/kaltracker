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
import com.ivoxavier.kaltracker.repository.models.ChartBarData
import com.ivoxavier.kaltracker.repository.models.ChartLineData
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage

class DataAnalysisRepository(
    private val localStorage: LocalStorage = LocalStorage.instance()
) {

    fun getCups(date: String): Int {
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COALESCE(SUM(cups), 0) AS totalCups FROM water_tracker WHERE date = ?",
                arrayOf(date)
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getWeightTracker(): List<Double> {
        val list = mutableListOf<Double>()
        try {
            localStorage.localstorage().rawQuery(
                "SELECT weight FROM weight_tracker ORDER BY date ASC",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(cursor.getDouble(0))
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get weight tracker", e)
        }
        return list
    }

    fun getYWeightTracker(dateFrom: String, dateTo: String): List<Double> {
        val list = mutableListOf<Double>()
        try {
            val db = localStorage.localstorage()
            val cursor = if (dateFrom.isNotBlank() && dateTo.isNotBlank()) {
                db.rawQuery(
                    "SELECT weight FROM weight_tracker WHERE date(date) >= date(?) AND date(date) <= date(?) ORDER BY date ASC",
                    arrayOf(dateFrom, dateTo)
                )
            } else {
                db.rawQuery("SELECT weight FROM weight_tracker ORDER BY date ASC", null)
            }
            cursor.use { c ->
                while (c.moveToNext()) list.add(c.getDouble(0))
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get Y weight tracker", e)
        }
        return list
    }

    fun getXWeightTracker(dateFrom: String, dateTo: String): List<String> {
        val list = mutableListOf<String>()
        try {
            val db = localStorage.localstorage()
            val cursor = if (dateFrom.isNotBlank() && dateTo.isNotBlank()) {
                db.rawQuery(
                    "SELECT date FROM weight_tracker WHERE date(date) >= date(?) AND date(date) <= date(?) ORDER BY date ASC",
                    arrayOf(dateFrom, dateTo)
                )
            } else {
                db.rawQuery("SELECT date FROM weight_tracker ORDER BY date ASC", null)
            }
            cursor.use { c ->
                while (c.moveToNext()) list.add(c.getString(0) ?: "")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get X weight tracker", e)
        }
        return list
    }

    fun getYNutriscore(): List<Int> {
        val counts = linkedMapOf("a" to 0, "b" to 0, "c" to 0, "d" to 0, "e" to 0)
        try {
            localStorage.localstorage().rawQuery(
                "SELECT LOWER(nutriscore) AS grade, COUNT(nutriscore) AS nutriscore_count FROM ingestions GROUP BY LOWER(nutriscore)",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val grade = cursor.getString(0)?.lowercase() ?: ""
                    val count = cursor.getInt(1)
                    if (counts.containsKey(grade)) {
                        counts[grade] = count
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get nutriscore counts", e)
        }
        return if (counts.values.all { it == 0 }) emptyList() else counts.values.toList()
    }

    fun saveWeight(weight: Double, date: String): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id_user", 1)
                put("weight", weight)
                put("date", date)
            }
            db.insert("weight_tracker", null, values) != -1L
        } catch (e: Exception) {
            Log.w(TAG, "DataAnalysisRepository: Failed to save weight", e)
            false
        }
    }

    fun deleteAllWeightTracker(): Boolean {
        return try {
            localStorage.localstorage().execSQL("DELETE FROM weight_tracker")
            true
        } catch (e: Exception) {
            Log.w(TAG, "DataAnalysisRepository: Failed to delete all weight data", e)
            false
        }
    }

    fun saveCup(date: String): Boolean {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id_user", 1)
                put("cups", 1)
                put("date", date)
            }
            db.insert("water_tracker", null, values) != -1L
        } catch (e: Exception) {
            Log.w(TAG, "DataAnalysisRepository: Failed to save cup of water", e)
            false
        }
    }

    fun deleteAllWaterTracker(): Boolean {
        return try {
            localStorage.localstorage().execSQL("DELETE FROM water_tracker")
            true
        } catch (e: Exception) {
            Log.w(TAG, "DataAnalysisRepository: Failed to delete all water data", e)
            false
        }
    }

    fun getChartLineData(dateFrom: String, dateTo: String): ChartLineData {
        return ChartLineData(
            labels = getXWeightTracker(dateFrom, dateTo),
            data = getYWeightTracker(dateFrom, dateTo),
            label = "Weight Progress"
        )
    }

    fun getChartBarData(): ChartBarData {
        val counts = getYNutriscore()
        return ChartBarData(
            labels = if (counts.isEmpty()) emptyList() else listOf("A", "B", "C", "D", "E"),
            data = counts,
            label = "Nutriscore Distribution"
        )
    }

    companion object {
        private const val TAG = "DataAnalysisRepository"
    }
}
