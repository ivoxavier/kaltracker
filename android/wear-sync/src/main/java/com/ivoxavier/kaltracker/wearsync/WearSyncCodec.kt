/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wearsync

import com.google.gson.Gson

object WearSyncCodec {
    private val gson = Gson()

    fun encodeSummary(summary: WearDailySummary): String = gson.toJson(summary)

    fun decodeSummary(json: String): WearDailySummary? = runCatching {
        gson.fromJson(json, WearDailySummary::class.java)
    }.getOrNull()

    fun encodeUserFoods(payload: WearUserFoodsPayload): String = gson.toJson(payload)

    fun decodeUserFoods(json: String): WearUserFoodsPayload? = runCatching {
        gson.fromJson(json, WearUserFoodsPayload::class.java)
    }.getOrNull()

    fun encodePendingIngestion(item: WearPendingIngestion): String = gson.toJson(item)

    fun decodePendingIngestion(json: String): WearPendingIngestion? = runCatching {
        gson.fromJson(json, WearPendingIngestion::class.java)
    }.getOrNull()

    fun encodePendingWater(item: WearPendingWater): String = gson.toJson(item)

    fun decodePendingWater(json: String): WearPendingWater? = runCatching {
        gson.fromJson(json, WearPendingWater::class.java)
    }.getOrNull()
}
