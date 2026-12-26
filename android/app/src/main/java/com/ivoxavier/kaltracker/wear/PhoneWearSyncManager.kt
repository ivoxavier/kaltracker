/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.ivoxavier.kaltracker.repository.AppSettings
import com.ivoxavier.kaltracker.repository.DataAnalysisRepository
import com.ivoxavier.kaltracker.repository.IngestionRepository
import com.ivoxavier.kaltracker.repository.UserRepository
import com.ivoxavier.kaltracker.repository.models.IngestionModel
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage
import com.ivoxavier.kaltracker.wearsync.WearDailySummary
import com.ivoxavier.kaltracker.wearsync.WearMealTypes
import com.ivoxavier.kaltracker.wearsync.WearPendingIngestion
import com.ivoxavier.kaltracker.wearsync.WearPendingWater
import com.ivoxavier.kaltracker.wearsync.WearSyncCodec
import com.ivoxavier.kaltracker.wearsync.WearSyncContract
import com.ivoxavier.kaltracker.wearsync.WearUserFood
import com.ivoxavier.kaltracker.wearsync.WearUserFoodsPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.round

class PhoneWearSyncManager(
    context: Context,
    private val appSettings: AppSettings,
    private val ingestionRepository: IngestionRepository,
    private val userRepository: UserRepository,
    private val dataAnalysisRepository: DataAnalysisRepository
) {
    private val appContext = context.applicationContext
    private val prefs by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    @Volatile
    private var lastSummarySignature: String? = null

    @Volatile
    private var lastFoodsSignature: String? = null

    suspend fun syncSnapshotToWatch(force: Boolean = false) = withContext(Dispatchers.IO) {
        try {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val summary = buildDailySummary(today)
            val foodsPayload = buildUserFoodsPayload()

            val dataClient = Wearable.getDataClient(appContext)

            val summarySignature = summary.copy(updatedAtMillis = 0L).toString()
            if (force || summarySignature != lastSummarySignature) {
                val summaryRequest = PutDataMapRequest.create(WearSyncContract.PATH_DAILY_SUMMARY).apply {
                    dataMap.putString(
                        WearSyncContract.KEY_PAYLOAD_JSON,
                        WearSyncCodec.encodeSummary(summary)
                    )
                    dataMap.putLong(WearSyncContract.KEY_TIMESTAMP, summary.updatedAtMillis)
                }.asPutDataRequest().setUrgent()
                dataClient.putDataItem(summaryRequest).await()
                lastSummarySignature = summarySignature
            }

            val foodsSignature = foodsPayload.copy(updatedAtMillis = 0L).toString()
            if (force || foodsSignature != lastFoodsSignature) {
                val foodsRequest = PutDataMapRequest.create(WearSyncContract.PATH_USER_FOODS).apply {
                    dataMap.putString(
                        WearSyncContract.KEY_PAYLOAD_JSON,
                        WearSyncCodec.encodeUserFoods(foodsPayload)
                    )
                    dataMap.putLong(WearSyncContract.KEY_TIMESTAMP, foodsPayload.updatedAtMillis)
                }.asPutDataRequest().setUrgent()
                dataClient.putDataItem(foodsRequest).await()
                lastFoodsSignature = foodsSignature
            }
        } catch (e: Exception) {
            Log.d(TAG, "Wear sync skipped or unavailable: ${e.message}")
        }
    }

    suspend fun handlePendingIngestion(
        item: WearPendingIngestion,
        dataItemUri: Uri?
    ): Boolean = withContext(Dispatchers.IO) {
        val eventId = item.eventId.trim()
        if (eventId.isEmpty()) return@withContext false

        var saved = false
        val alreadyProcessed = isEventProcessed(eventId)
        if (!alreadyProcessed) {
            val cleanName = item.name.trim()
            if (cleanName.isNotEmpty() && item.calories >= 0) {
                val normalizedNutriscore = item.nutriscore.trim().lowercase().takeIf {
                    it in setOf("a", "b", "c", "d", "e")
                } ?: "a"
                val mealType = item.mealType.coerceIn(WearMealTypes.BREAKFAST, WearMealTypes.SNACKS)
                val targetDate = normalizeDate(item.date)

                if (item.saveToUserFoods && ingestionRepository.checkUserFoodExists(cleanName) < 1) {
                    ingestionRepository.saveUserFood(
                        UserFoodModel(
                            product_name = cleanName,
                            nutriscore_grade = normalizedNutriscore,
                            energy_kcal_100g = item.calories,
                            fat_100g = round1(item.fat.coerceAtLeast(0.0)),
                            carbohydrates_100g = round1(item.carbs.coerceAtLeast(0.0)),
                            proteins_100g = round1(item.protein.coerceAtLeast(0.0))
                        )
                    )
                }

                val inserted = ingestionRepository.saveIngestion(
                    IngestionModel(
                        userId = 1,
                        name = cleanName,
                        nutriscore = normalizedNutriscore,
                        calories = item.calories,
                        fat = round1(item.fat.coerceAtLeast(0.0)),
                        carbs = round1(item.carbs.coerceAtLeast(0.0)),
                        protein = round1(item.protein.coerceAtLeast(0.0)),
                        mealType = mealType,
                        date = targetDate
                    )
                )
                if (inserted) {
                    markEventProcessed(eventId)
                    saved = true
                    Log.i(TAG, "Saved Wear ingestion '$cleanName' (${item.calories} kcal) for $targetDate")
                }
            } else {
                // Invalid payload; mark processed so it doesn't loop forever.
                markEventProcessed(eventId)
            }
        }

        if (saved || alreadyProcessed) {
            deleteDataItemSafely(dataItemUri, WearSyncContract.pendingIngestionPath(eventId))
        }
        if (saved) {
            WearSyncEvents.notifyDatabaseUpdated()
            syncSnapshotToWatch(force = true)
        }
        saved
    }

    suspend fun handlePendingWater(
        item: WearPendingWater,
        dataItemUri: Uri?
    ): Boolean = withContext(Dispatchers.IO) {
        val eventId = item.eventId.trim()
        if (eventId.isEmpty()) return@withContext false

        var saved = false
        val alreadyProcessed = isEventProcessed(eventId)
        if (!alreadyProcessed) {
            val targetDate = normalizeDate(item.date)
            val cupsCount = item.cups.coerceIn(1, 20)
            var allOk = true
            repeat(cupsCount) {
                if (!dataAnalysisRepository.saveCup(targetDate)) {
                    allOk = false
                }
            }
            if (allOk) {
                markEventProcessed(eventId)
                saved = true
                Log.i(TAG, "Saved Wear water (+$cupsCount cup) for $targetDate")
            }
        }

        if (saved || alreadyProcessed) {
            deleteDataItemSafely(dataItemUri, WearSyncContract.pendingWaterPath(eventId))
        }
        if (saved) {
            WearSyncEvents.notifyDatabaseUpdated()
            syncSnapshotToWatch(force = true)
        }
        saved
    }

    suspend fun drainPendingItemsAndSync(forceSnapshot: Boolean = false) = withContext(Dispatchers.IO) {
        try {
            val dataClient = Wearable.getDataClient(appContext)
            var drainedAny = false

            // 1. Drain any pending food ingestions sent by the watch
            val ingestionPrefixUri = Uri.Builder()
                .scheme(PutDataRequest.WEAR_URI_SCHEME)
                .path(WearSyncContract.PATH_PENDING_INGESTION_PREFIX)
                .build()
            val pendingIngestions = mutableListOf<Pair<WearPendingIngestion, Uri>>()
            val ingestionBuffer = dataClient
                .getDataItems(ingestionPrefixUri, DataClient.FILTER_PREFIX)
                .await()
            try {
                for (dataItem in ingestionBuffer) {
                    val json = DataMapItem.fromDataItem(dataItem)
                        .dataMap
                        .getString(WearSyncContract.KEY_PAYLOAD_JSON)
                        ?: continue
                    val parsed = WearSyncCodec.decodePendingIngestion(json) ?: continue
                    pendingIngestions.add(parsed to dataItem.uri)
                }
            } finally {
                ingestionBuffer.release()
            }
            for ((item, uri) in pendingIngestions) {
                if (handlePendingIngestion(item, uri)) {
                    drainedAny = true
                }
            }

            // 2. Drain any pending water logs sent by the watch
            val waterPrefixUri = Uri.Builder()
                .scheme(PutDataRequest.WEAR_URI_SCHEME)
                .path(WearSyncContract.PATH_PENDING_WATER_PREFIX)
                .build()
            val pendingWater = mutableListOf<Pair<WearPendingWater, Uri>>()
            val waterBuffer = dataClient
                .getDataItems(waterPrefixUri, DataClient.FILTER_PREFIX)
                .await()
            try {
                for (dataItem in waterBuffer) {
                    val json = DataMapItem.fromDataItem(dataItem)
                        .dataMap
                        .getString(WearSyncContract.KEY_PAYLOAD_JSON)
                        ?: continue
                    val parsed = WearSyncCodec.decodePendingWater(json) ?: continue
                    pendingWater.add(parsed to dataItem.uri)
                }
            } finally {
                waterBuffer.release()
            }
            for ((item, uri) in pendingWater) {
                if (handlePendingWater(item, uri)) {
                    drainedAny = true
                }
            }

            syncSnapshotToWatch(force = forceSnapshot || drainedAny)
        } catch (e: Exception) {
            Log.d(TAG, "Wear drainPendingItemsAndSync skipped: ${e.message}")
        }
    }

    private suspend fun deleteDataItemSafely(uri: Uri?, fallbackPath: String) {
        try {
            val dataClient = Wearable.getDataClient(appContext)
            if (uri != null) {
                dataClient.deleteDataItems(uri).await()
            } else {
                val fallbackUri = Uri.Builder()
                    .scheme(PutDataRequest.WEAR_URI_SCHEME)
                    .path(fallbackPath)
                    .build()
                dataClient.deleteDataItems(fallbackUri, DataClient.FILTER_LITERAL).await()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to delete processed Wear DataItem: ${e.message}")
        }
    }

    private suspend fun buildDailySummary(date: String): WearDailySummary {
        val settings = appSettings.currentSettings()
        val user = userRepository.getUser()
        val recCal = when {
            user != null && user.recommendedCalories > 0 -> user.recommendedCalories
            settings.rec_cal > 0 -> settings.rec_cal
            else -> 0
        }
        val consumed = ingestionRepository.getTotalCalConsumed(date)
        val remaining = recCal - consumed
        val weight = user?.weight?.takeIf { it > 0.0 } ?: settings.water_weight_calc
        val recommendedWaterCups = if (weight > 0.0) {
            userRepository.calculateWaterGlasses(weight)
        } else {
            8.0
        }

        return WearDailySummary(
            date = date,
            caloriesConsumed = consumed,
            caloriesRemaining = remaining,
            recommendedCalories = recCal,
            totalFoodsCount = ingestionRepository.getTotalFoodsConsumed(date),
            breakfastCalories = ingestionRepository.getMealCalories(date, WearMealTypes.BREAKFAST),
            lunchCalories = ingestionRepository.getMealCalories(date, WearMealTypes.LUNCH),
            dinnerCalories = ingestionRepository.getMealCalories(date, WearMealTypes.DINNER),
            snacksCalories = ingestionRepository.getMealCalories(date, WearMealTypes.SNACKS),
            fatGrams = round1(ingestionRepository.getMacroConsumed(date, "fat")),
            carbsGrams = round1(ingestionRepository.getMacroConsumed(date, "carbo")),
            proteinGrams = round1(ingestionRepository.getMacroConsumed(date, "protein")),
            waterCups = dataAnalysisRepository.getCups(date),
            recommendedWaterCups = recommendedWaterCups,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    private fun buildUserFoodsPayload(): WearUserFoodsPayload {
        val foods = ingestionRepository.getUserFoods()
            .sortedBy { it.product_name.lowercase() }
            .map { food ->
                WearUserFood(
                    id = food.id,
                    name = food.product_name,
                    nutriscore = food.nutriscore_grade.lowercase().ifBlank { "a" },
                    calories = food.energy_kcal_100g,
                    fat = round1(food.fat_100g),
                    carbs = round1(food.carbohydrates_100g),
                    protein = round1(food.proteins_100g)
                )
            }
        return WearUserFoodsPayload(
            foods = foods,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    @Synchronized
    private fun isEventProcessed(eventId: String): Boolean {
        val stored = prefs.getString(KEY_PROCESSED_IDS, "").orEmpty()
        if (stored.isEmpty()) return false
        return stored.split(',').contains(eventId)
    }

    @Synchronized
    private fun markEventProcessed(eventId: String) {
        val existing = prefs.getString(KEY_PROCESSED_IDS, "")
            .orEmpty()
            .split(',')
            .filter { it.isNotBlank() }
            .toMutableList()
        if (!existing.contains(eventId)) {
            existing.add(eventId)
            val trimmed = if (existing.size > MAX_PROCESSED_IDS) {
                existing.takeLast(MAX_PROCESSED_IDS)
            } else {
                existing
            }
            prefs.edit().putString(KEY_PROCESSED_IDS, trimmed.joinToString(",")).apply()
        }
    }

    private fun normalizeDate(raw: String): String {
        return try {
            LocalDate.parse(raw.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
                .format(DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    private fun round1(value: Double): Double = round(value * 10.0) / 10.0

    companion object {
        private const val TAG = "PhoneWearSyncManager"
        private const val PREFS_NAME = "kaltracker_wear_processed_events"
        private const val KEY_PROCESSED_IDS = "processed_event_ids"
        private const val MAX_PROCESSED_IDS = 400

        fun fromBackgroundContext(context: Context): PhoneWearSyncManager {
            val appContext = context.applicationContext
            val localStorage = LocalStorage.init(appContext).apply { initialize() }
            return PhoneWearSyncManager(
                context = appContext,
                appSettings = AppSettings(appContext),
                ingestionRepository = IngestionRepository(localStorage),
                userRepository = UserRepository(localStorage),
                dataAnalysisRepository = DataAnalysisRepository(localStorage)
            )
        }
    }
}
