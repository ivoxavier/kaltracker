/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.local.streams

import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StreamNotification(
    val title: String,
    val subtitle: String
)

class StreamsService(
    private val localStorage: LocalStorage = LocalStorage.instance()
) {

    private val _notifications = MutableSharedFlow<StreamNotification>(extraBufferCapacity = 4)
    val notifications: SharedFlow<StreamNotification> = _notifications.asSharedFlow()

    private var monitorJob: Job? = null
    private var checkKcal = false
    private var checkDays = false
    private var hasExecutedKcal = false
    private var hasExecutedDays = false

    fun startMonitoring(scope: CoroutineScope, checkKcal: Boolean, checkDays: Boolean) {
        this.checkKcal = checkKcal
        this.checkDays = checkDays

        if (!checkKcal && !checkDays) return

        if (monitorJob?.isActive != true) {
            monitorJob = scope.launch(Dispatchers.IO) {
                while (isActive) {
                    delay(9000L) // 9 seconds (exact match with Ubuntu Touch StreamsService)
                    performChecks()
                    if (hasExecutedKcal && hasExecutedDays) {
                        stopMonitoring()
                        break
                    }
                }
            }
        }
    }

    fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
    }

    private fun isDatabaseOpen(): Boolean = localStorage.isOpen()

    private fun getTotalKcalConsumption(): Int {
        if (!isDatabaseOpen()) return 0
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COALESCE(SUM(cal), 0) FROM ingestions",
                null
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        } catch (e: Exception) {
            0
        }
    }

    private fun getDaysWithoutRegistration(): Int {
        if (!isDatabaseOpen()) return 1
        return try {
            localStorage.localstorage().rawQuery(
                "SELECT COUNT(*) FROM ingestions WHERE DATE(date) > DATE('now', '-5 day')",
                null
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        } catch (e: Exception) {
            1
        }
    }

    private suspend fun performChecks() {
        if (checkKcal && !hasExecutedKcal) {
            val totalKcal = getTotalKcalConsumption()
            _notifications.emit(
                StreamNotification(
                    title = "Total Calories Registed In The Kaltracker",
                    subtitle = totalKcal.toString()
                )
            )
            hasExecutedKcal = true
        }

        if (checkDays && !hasExecutedDays) {
            val daysCount = getDaysWithoutRegistration()
            if (daysCount == 0) {
                delay(3000L)
                _notifications.emit(
                    StreamNotification(
                        title = "You Haven't Registed Foods In The Last 5 Days",
                        subtitle = " "
                    )
                )
            }
            hasExecutedDays = true
        }
    }
}
