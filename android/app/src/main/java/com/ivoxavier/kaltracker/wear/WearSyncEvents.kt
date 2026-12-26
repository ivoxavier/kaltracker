/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Process-wide signal emitted when the Wear OS listener writes food or water data to SQLite,
 * so an open phone UI refreshes immediately.
 */
object WearSyncEvents {
    private val _databaseUpdated = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val databaseUpdated: SharedFlow<Unit> = _databaseUpdated.asSharedFlow()

    fun notifyDatabaseUpdated() {
        _databaseUpdated.tryEmit(Unit)
    }
}
