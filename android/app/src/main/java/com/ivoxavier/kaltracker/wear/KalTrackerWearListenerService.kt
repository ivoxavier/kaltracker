/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear

import android.net.Uri
import android.util.Log
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.ivoxavier.kaltracker.wearsync.WearSyncCodec
import com.ivoxavier.kaltracker.wearsync.WearSyncContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Receives food & water logs sent by the Google Pixel Watch / Wear OS companion app
 * even when KalTracker is closed, persists them to SQLite, and pushes back an updated snapshot.
 */
class KalTrackerWearListenerService : WearableListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val pendingPayloads = mutableListOf<Triple<String, Uri, String>>()
        for (event in dataEvents) {
            if (event.type != DataEvent.TYPE_CHANGED) continue
            val item = event.dataItem
            val path = item.uri.path ?: continue
            if (
                path.startsWith(WearSyncContract.PATH_PENDING_INGESTION_PREFIX) ||
                path.startsWith(WearSyncContract.PATH_PENDING_WATER_PREFIX)
            ) {
                val json = DataMapItem.fromDataItem(item)
                    .dataMap
                    .getString(WearSyncContract.KEY_PAYLOAD_JSON)
                    ?: continue
                pendingPayloads.add(Triple(path, item.uri, json))
            }
        }

        if (pendingPayloads.isEmpty()) return

        serviceScope.launch {
            val manager = PhoneWearSyncManager.fromBackgroundContext(applicationContext)
            for ((path, uri, json) in pendingPayloads) {
                try {
                    when {
                        path.startsWith(WearSyncContract.PATH_PENDING_INGESTION_PREFIX) -> {
                            val ingestion = WearSyncCodec.decodePendingIngestion(json)
                            if (ingestion != null) {
                                manager.handlePendingIngestion(ingestion, uri)
                            }
                        }
                        path.startsWith(WearSyncContract.PATH_PENDING_WATER_PREFIX) -> {
                            val water = WearSyncCodec.decodePendingWater(json)
                            if (water != null) {
                                manager.handlePendingWater(water, uri)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed handling Wear payload at $path", e)
                }
            }
        }
    }

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == WearSyncContract.PATH_REQUEST_SYNC) {
            serviceScope.launch {
                try {
                    PhoneWearSyncManager.fromBackgroundContext(applicationContext)
                        .drainPendingItemsAndSync(forceSnapshot = true)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed handling Wear sync request", e)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val TAG = "KalTrackerWearListener"
    }
}
