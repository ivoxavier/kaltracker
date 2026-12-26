/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.ivoxavier.kaltracker.wear.tile.KalTrackerTileService
import com.ivoxavier.kaltracker.wearsync.WearPendingIngestion
import com.ivoxavier.kaltracker.wearsync.WearPendingWater
import com.ivoxavier.kaltracker.wearsync.WearSyncCodec
import com.ivoxavier.kaltracker.wearsync.WearSyncContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.round

class WatchSyncRepository(context: Context) {
    private val appContext = context.applicationContext
    val store: WatchLocalStore = WatchLocalStore.getInstance(appContext)

    suspend fun isPhoneConnected(): Boolean = withContext(Dispatchers.IO) {
        try {
            val capInfo = Wearable.getCapabilityClient(appContext)
                .getCapability(WearSyncContract.CAPABILITY_PHONE_APP, CapabilityClient.FILTER_REACHABLE)
                .await()
            if (capInfo.nodes.isNotEmpty()) return@withContext true

            val nodes = Wearable.getNodeClient(appContext).connectedNodes.await()
            nodes.isNotEmpty()
        } catch (e: Exception) {
            Log.d(TAG, "Unable to check phone connection: ${e.message}")
            false
        }
    }

    suspend fun refreshFromDataLayer() = withContext(Dispatchers.IO) {
        try {
            val dataClient = Wearable.getDataClient(appContext)

            // 1. Read latest summary from Data Layer
            val summaryUri = Uri.Builder()
                .scheme(PutDataRequest.WEAR_URI_SCHEME)
                .path(WearSyncContract.PATH_DAILY_SUMMARY)
                .build()
            val summaryBuffer = dataClient.getDataItems(summaryUri, DataClient.FILTER_LITERAL).await()
            try {
                for (item in summaryBuffer) {
                    val json = DataMapItem.fromDataItem(item).dataMap.getString(WearSyncContract.KEY_PAYLOAD_JSON)
                    val decoded = json?.let { WearSyncCodec.decodeSummary(it) }
                    if (decoded != null) {
                        store.saveServerSummary(decoded)
                    }
                }
            } finally {
                summaryBuffer.release()
            }

            // 2. Read latest user saved foods from Data Layer
            val foodsUri = Uri.Builder()
                .scheme(PutDataRequest.WEAR_URI_SCHEME)
                .path(WearSyncContract.PATH_USER_FOODS)
                .build()
            val foodsBuffer = dataClient.getDataItems(foodsUri, DataClient.FILTER_LITERAL).await()
            try {
                for (item in foodsBuffer) {
                    val json = DataMapItem.fromDataItem(item).dataMap.getString(WearSyncContract.KEY_PAYLOAD_JSON)
                    val decoded = json?.let { WearSyncCodec.decodeUserFoods(it) }
                    if (decoded != null) {
                        store.saveUserFoods(decoded.foods)
                    }
                }
            } finally {
                foodsBuffer.release()
            }

            // 3. Reconcile pending queues against Data Layer items not yet deleted by phone
            val activeIngestionIds = mutableSetOf<String>()
            val pendingIngUri = Uri.Builder()
                .scheme(PutDataRequest.WEAR_URI_SCHEME)
                .path(WearSyncContract.PATH_PENDING_INGESTION_PREFIX)
                .build()
            val ingBuffer = dataClient.getDataItems(pendingIngUri, DataClient.FILTER_PREFIX).await()
            try {
                for (item in ingBuffer) {
                    val path = item.uri.path ?: continue
                    val id = path.removePrefix(WearSyncContract.PATH_PENDING_INGESTION_PREFIX)
                    if (id.isNotBlank()) activeIngestionIds.add(id)
                }
            } finally {
                ingBuffer.release()
            }
            store.retainOnlyPendingIngestionIds(activeIngestionIds)

            val activeWaterIds = mutableSetOf<String>()
            val pendingWaterUri = Uri.Builder()
                .scheme(PutDataRequest.WEAR_URI_SCHEME)
                .path(WearSyncContract.PATH_PENDING_WATER_PREFIX)
                .build()
            val waterBuffer = dataClient.getDataItems(pendingWaterUri, DataClient.FILTER_PREFIX).await()
            try {
                for (item in waterBuffer) {
                    val path = item.uri.path ?: continue
                    val id = path.removePrefix(WearSyncContract.PATH_PENDING_WATER_PREFIX)
                    if (id.isNotBlank()) activeWaterIds.add(id)
                }
            } finally {
                waterBuffer.release()
            }
            store.retainOnlyPendingWaterIds(activeWaterIds)

            KalTrackerTileService.requestTileUpdate(appContext)
        } catch (e: Exception) {
            Log.d(TAG, "refreshFromDataLayer failed: ${e.message}")
        }
    }

    suspend fun requestPhoneSync(): Boolean = withContext(Dispatchers.IO) {
        try {
            val targetNodes = findPhoneNodeIds()
            if (targetNodes.isEmpty()) return@withContext false

            val messageClient = Wearable.getMessageClient(appContext)
            var sentAny = false
            for (nodeId in targetNodes) {
                try {
                    messageClient.sendMessage(nodeId, WearSyncContract.PATH_REQUEST_SYNC, ByteArray(0)).await()
                    sentAny = true
                } catch (e: Exception) {
                    Log.w(TAG, "Failed requesting sync from node $nodeId: ${e.message}")
                }
            }
            sentAny
        } catch (e: Exception) {
            Log.d(TAG, "requestPhoneSync failed: ${e.message}")
            false
        }
    }

    suspend fun queueFoodIngestion(
        name: String,
        calories: Int,
        fat: Double = 0.0,
        carbs: Double = 0.0,
        protein: Double = 0.0,
        nutriscore: String = "a",
        mealType: Int,
        saveToUserFoods: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || calories < 0) return@withContext false

        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val eventId = UUID.randomUUID().toString()
        val payload = WearPendingIngestion(
            eventId = eventId,
            name = cleanName,
            calories = calories,
            fat = round1(fat.coerceAtLeast(0.0)),
            carbs = round1(carbs.coerceAtLeast(0.0)),
            protein = round1(protein.coerceAtLeast(0.0)),
            nutriscore = nutriscore.trim().lowercase().ifBlank { "a" },
            mealType = mealType,
            date = today,
            saveToUserFoods = saveToUserFoods,
            createdAtMillis = System.currentTimeMillis()
        )

        store.addPendingIngestion(payload)
        KalTrackerTileService.requestTileUpdate(appContext)

        try {
            val request = PutDataMapRequest.create(WearSyncContract.pendingIngestionPath(eventId)).apply {
                dataMap.putString(
                    WearSyncContract.KEY_PAYLOAD_JSON,
                    WearSyncCodec.encodePendingIngestion(payload)
                )
                dataMap.putLong(WearSyncContract.KEY_TIMESTAMP, payload.createdAtMillis)
            }.asPutDataRequest().setUrgent()

            Wearable.getDataClient(appContext).putDataItem(request).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing pending ingestion to Data Layer", e)
            false
        }
    }

    suspend fun queueWaterCup(cups: Int = 1): Boolean = withContext(Dispatchers.IO) {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val eventId = UUID.randomUUID().toString()
        val payload = WearPendingWater(
            eventId = eventId,
            cups = cups.coerceIn(1, 20),
            date = today,
            createdAtMillis = System.currentTimeMillis()
        )

        store.addPendingWater(payload)
        KalTrackerTileService.requestTileUpdate(appContext)

        try {
            val request = PutDataMapRequest.create(WearSyncContract.pendingWaterPath(eventId)).apply {
                dataMap.putString(
                    WearSyncContract.KEY_PAYLOAD_JSON,
                    WearSyncCodec.encodePendingWater(payload)
                )
                dataMap.putLong(WearSyncContract.KEY_TIMESTAMP, payload.createdAtMillis)
            }.asPutDataRequest().setUrgent()

            Wearable.getDataClient(appContext).putDataItem(request).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing pending water to Data Layer", e)
            false
        }
    }

    private suspend fun findPhoneNodeIds(): List<String> {
        val capInfo = runCatching {
            Wearable.getCapabilityClient(appContext)
                .getCapability(WearSyncContract.CAPABILITY_PHONE_APP, CapabilityClient.FILTER_REACHABLE)
                .await()
        }.getOrNull()
        val capableIds = capInfo?.nodes?.map { it.id }.orEmpty()
        if (capableIds.isNotEmpty()) return capableIds

        return runCatching {
            Wearable.getNodeClient(appContext).connectedNodes.await().map { it.id }
        }.getOrDefault(emptyList())
    }

    private fun round1(value: Double): Double = round(value * 10.0) / 10.0

    companion object {
        private const val TAG = "WatchSyncRepository"
    }
}
