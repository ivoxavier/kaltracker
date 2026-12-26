/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.data

import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import com.ivoxavier.kaltracker.wear.tile.KalTrackerTileService
import com.ivoxavier.kaltracker.wearsync.WearSyncCodec
import com.ivoxavier.kaltracker.wearsync.WearSyncContract

/**
 * Receives daily summary & saved foods updates pushed from the phone app,
 * and clears locally tracked pending entries once the phone acknowledges & deletes them.
 */
class WatchWearListenerService : WearableListenerService() {

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val store = WatchLocalStore.getInstance(applicationContext)
        var shouldRefreshTile = false

        for (event in dataEvents) {
            val path = event.dataItem.uri.path ?: continue
            when (event.type) {
                DataEvent.TYPE_CHANGED -> {
                    val json = DataMapItem.fromDataItem(event.dataItem)
                        .dataMap
                        .getString(WearSyncContract.KEY_PAYLOAD_JSON)
                        ?: continue
                    when (path) {
                        WearSyncContract.PATH_DAILY_SUMMARY -> {
                            WearSyncCodec.decodeSummary(json)?.let {
                                store.saveServerSummary(it)
                                shouldRefreshTile = true
                            }
                        }
                        WearSyncContract.PATH_USER_FOODS -> {
                            WearSyncCodec.decodeUserFoods(json)?.let {
                                store.saveUserFoods(it.foods)
                            }
                        }
                    }
                }
                DataEvent.TYPE_DELETED -> {
                    when {
                        path.startsWith(WearSyncContract.PATH_PENDING_INGESTION_PREFIX) -> {
                            val eventId = path.removePrefix(WearSyncContract.PATH_PENDING_INGESTION_PREFIX)
                            if (eventId.isNotBlank()) {
                                store.removePendingIngestion(eventId)
                                shouldRefreshTile = true
                            }
                        }
                        path.startsWith(WearSyncContract.PATH_PENDING_WATER_PREFIX) -> {
                            val eventId = path.removePrefix(WearSyncContract.PATH_PENDING_WATER_PREFIX)
                            if (eventId.isNotBlank()) {
                                store.removePendingWater(eventId)
                                shouldRefreshTile = true
                            }
                        }
                    }
                }
            }
        }

        if (shouldRefreshTile) {
            KalTrackerTileService.requestTileUpdate(applicationContext)
        }
    }
}
