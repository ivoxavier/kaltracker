/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wearsync

object WearSyncContract {
    // Capability identifiers declared in phone & watch res/values/wear.xml
    const val CAPABILITY_PHONE_APP = "kaltracker_phone_app"
    const val CAPABILITY_WEAR_APP = "kaltracker_wear_app"

    // Phone -> Watch Data Layer paths
    const val PATH_DAILY_SUMMARY = "/kaltracker/daily_summary"
    const val PATH_USER_FOODS = "/kaltracker/user_foods"

    // Watch -> Phone Data Layer paths (unique eventId suffix for offline-safe queuing)
    const val PATH_PENDING_INGESTION_PREFIX = "/kaltracker/pending_ingestion/"
    const val PATH_PENDING_WATER_PREFIX = "/kaltracker/pending_water/"

    // Watch -> Phone MessageClient path to ask for an immediate fresh snapshot
    const val PATH_REQUEST_SYNC = "/kaltracker/request_sync"

    // DataMap keys
    const val KEY_PAYLOAD_JSON = "payload_json"
    const val KEY_TIMESTAMP = "timestamp"

    fun pendingIngestionPath(eventId: String): String = "$PATH_PENDING_INGESTION_PREFIX$eventId"

    fun pendingWaterPath(eventId: String): String = "$PATH_PENDING_WATER_PREFIX$eventId"
}
