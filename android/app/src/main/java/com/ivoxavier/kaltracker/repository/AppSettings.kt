/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kalTrackerDataStore: DataStore<Preferences> by preferencesDataStore(name = "kaltracker_app_settings")

/**
 * Exact Android Jetpack DataStore counterpart of Ubuntu Touch's AppSettings.qml.
 */
data class AppSettingsState(
    // stores the app configuration
    val is_clean_install: Boolean = true,
    val is_user_created_foods_list_enabled: Boolean = false,
    val is_weight_tracker_chart_enabled: Boolean = false,
    val is_api_openfoodsfacts_enabled: Boolean = false,
    val is_auto_cleaning: Boolean = false,
    val is_graphs_animation_enabled: Boolean = true,
    val is_blood_pressure_defined: Boolean = false,

    // stores
    val water_weight_calc: Double = 0.0,

    // stores the target time for sport activity
    val target_time: Int = 60,

    // stores the user starts using date
    val using_app_date: String = "",
    val last_time_opened: String = "",

    // stores plan type
    val plan_type: String = "",

    // stores recommended calories
    val rec_cal: Int = 0,

    // streams
    val is_streams_enabled: Boolean = false,
    val stream_kcal_consumption: Boolean = false,
    val stream_days_without_reg: Boolean = false,

    // pushNotification Token
    val token: String = "",
    val is_token_set: Boolean = false,

    // stores AI Agents configuration
    val is_agent_gemini_enabled: Boolean = false,
    val agent_gemini_key: String = "",
    val agent_gemini_model: String = "gemini-3.5-flash",

    val is_agent_chatgpt_enabled: Boolean = false,
    val agent_chatgpt_key: String = "",
    val agent_chatgpt_model: String = "",

    val is_agent_claude_enabled: Boolean = false,
    val agent_claude_key: String = "",
    val agent_claude_model: String = "",

    // stores the Chat Support configuration
    val is_chat_support_enabled: Boolean = false,
    val chat_user_email: String = "",
    val chat_username: String = "",
    val is_chat_logged_in: String = "",
    val is_chat_subscribed: Boolean = false,
    val chat_access_token: String = ""
)

class AppSettings(private val context: Context) {

    private object Keys {
        val IS_CLEAN_INSTALL = booleanPreferencesKey("is_clean_install")
        val IS_USER_CREATED_FOODS_LIST_ENABLED = booleanPreferencesKey("is_user_created_foods_list_enabled")
        val IS_WEIGHT_TRACKER_CHART_ENABLED = booleanPreferencesKey("is_weight_tracker_chart_enabled")
        val IS_API_OPENFOODSFACTS_ENABLED = booleanPreferencesKey("is_api_openfoodsfacts_enabled")
        val IS_AUTO_CLEANING = booleanPreferencesKey("is_auto_cleaning")
        val IS_GRAPHS_ANIMATION_ENABLED = booleanPreferencesKey("is_graphs_animation_enabled")
        val IS_BLOOD_PRESSURE_DEFINED = booleanPreferencesKey("is_blood_pressure_defined")

        val WATER_WEIGHT_CALC = doublePreferencesKey("water_weight_calc")
        val TARGET_TIME = intPreferencesKey("target_time")
        val USING_APP_DATE = stringPreferencesKey("using_app_date")
        val LAST_TIME_OPENED = stringPreferencesKey("last_time_opened")
        val PLAN_TYPE = stringPreferencesKey("plan_type")
        val REC_CAL = intPreferencesKey("rec_cal")

        val IS_STREAMS_ENABLED = booleanPreferencesKey("is_streams_enabled")
        val STREAM_KCAL_CONSUMPTION = booleanPreferencesKey("stream_kcal_consumption")
        val STREAM_DAYS_WITHOUT_REG = booleanPreferencesKey("stream_days_without_reg")

        val TOKEN = stringPreferencesKey("token")
        val IS_TOKEN_SET = booleanPreferencesKey("is_token_set")

        val IS_AGENT_GEMINI_ENABLED = booleanPreferencesKey("is_agent_gemini_enabled")
        val AGENT_GEMINI_KEY = stringPreferencesKey("agent_gemini_key")
        val AGENT_GEMINI_MODEL = stringPreferencesKey("agent_gemini_model")

        val IS_AGENT_CHATGPT_ENABLED = booleanPreferencesKey("is_agent_chatgpt_enabled")
        val AGENT_CHATGPT_KEY = stringPreferencesKey("agent_chatgpt_key")
        val AGENT_CHATGPT_MODEL = stringPreferencesKey("agent_chatgpt_model")

        val IS_AGENT_CLAUDE_ENABLED = booleanPreferencesKey("is_agent_claude_enabled")
        val AGENT_CLAUDE_KEY = stringPreferencesKey("agent_claude_key")
        val AGENT_CLAUDE_MODEL = stringPreferencesKey("agent_claude_model")

        val IS_CHAT_SUPPORT_ENABLED = booleanPreferencesKey("is_chat_support_enabled")
        val CHAT_USER_EMAIL = stringPreferencesKey("chat_user_email")
        val CHAT_USERNAME = stringPreferencesKey("chat_username")
        val IS_CHAT_LOGGED_IN = stringPreferencesKey("is_chat_logged_in")
        val IS_CHAT_SUBSCRIBED = booleanPreferencesKey("is_chat_subscribed")
        val CHAT_ACCESS_TOKEN = stringPreferencesKey("chat_access_token")
    }

    val settingsFlow: Flow<AppSettingsState> = context.kalTrackerDataStore.data.map { prefs ->
        AppSettingsState(
            is_clean_install = prefs[Keys.IS_CLEAN_INSTALL] ?: true,
            is_user_created_foods_list_enabled = prefs[Keys.IS_USER_CREATED_FOODS_LIST_ENABLED] ?: false,
            is_weight_tracker_chart_enabled = prefs[Keys.IS_WEIGHT_TRACKER_CHART_ENABLED] ?: false,
            is_api_openfoodsfacts_enabled = prefs[Keys.IS_API_OPENFOODSFACTS_ENABLED] ?: false,
            is_auto_cleaning = prefs[Keys.IS_AUTO_CLEANING] ?: false,
            is_graphs_animation_enabled = prefs[Keys.IS_GRAPHS_ANIMATION_ENABLED] ?: true,
            is_blood_pressure_defined = prefs[Keys.IS_BLOOD_PRESSURE_DEFINED] ?: false,
            water_weight_calc = prefs[Keys.WATER_WEIGHT_CALC] ?: 0.0,
            target_time = prefs[Keys.TARGET_TIME] ?: 60,
            using_app_date = prefs[Keys.USING_APP_DATE] ?: "",
            last_time_opened = prefs[Keys.LAST_TIME_OPENED] ?: "",
            plan_type = prefs[Keys.PLAN_TYPE] ?: "",
            rec_cal = prefs[Keys.REC_CAL] ?: 0,
            is_streams_enabled = prefs[Keys.IS_STREAMS_ENABLED] ?: false,
            stream_kcal_consumption = prefs[Keys.STREAM_KCAL_CONSUMPTION] ?: false,
            stream_days_without_reg = prefs[Keys.STREAM_DAYS_WITHOUT_REG] ?: false,
            token = prefs[Keys.TOKEN] ?: "",
            is_token_set = prefs[Keys.IS_TOKEN_SET] ?: false,
            is_agent_gemini_enabled = prefs[Keys.IS_AGENT_GEMINI_ENABLED] ?: false,
            agent_gemini_key = prefs[Keys.AGENT_GEMINI_KEY] ?: "",
            agent_gemini_model = prefs[Keys.AGENT_GEMINI_MODEL] ?: "gemini-3.5-flash",
            is_agent_chatgpt_enabled = prefs[Keys.IS_AGENT_CHATGPT_ENABLED] ?: false,
            agent_chatgpt_key = prefs[Keys.AGENT_CHATGPT_KEY] ?: "",
            agent_chatgpt_model = prefs[Keys.AGENT_CHATGPT_MODEL] ?: "",
            is_agent_claude_enabled = prefs[Keys.IS_AGENT_CLAUDE_ENABLED] ?: false,
            agent_claude_key = prefs[Keys.AGENT_CLAUDE_KEY] ?: "",
            agent_claude_model = prefs[Keys.AGENT_CLAUDE_MODEL] ?: "",
            is_chat_support_enabled = prefs[Keys.IS_CHAT_SUPPORT_ENABLED] ?: false,
            chat_user_email = prefs[Keys.CHAT_USER_EMAIL] ?: "",
            chat_username = prefs[Keys.CHAT_USERNAME] ?: "",
            is_chat_logged_in = prefs[Keys.IS_CHAT_LOGGED_IN] ?: "",
            is_chat_subscribed = prefs[Keys.IS_CHAT_SUBSCRIBED] ?: false,
            chat_access_token = prefs[Keys.CHAT_ACCESS_TOKEN] ?: ""
        )
    }

    suspend fun currentSettings(): AppSettingsState = settingsFlow.first()

    suspend fun setIsCleanInstall(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_CLEAN_INSTALL] = value }
    }

    suspend fun setIsUserCreatedFoodsListEnabled(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_USER_CREATED_FOODS_LIST_ENABLED] = value }
    }

    suspend fun setIsWeightTrackerChartEnabled(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_WEIGHT_TRACKER_CHART_ENABLED] = value }
    }

    suspend fun setIsApiOpenFoodsFactsEnabled(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_API_OPENFOODSFACTS_ENABLED] = value }
    }

    suspend fun setIsAutoCleaning(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_AUTO_CLEANING] = value }
    }

    suspend fun setIsGraphsAnimationEnabled(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_GRAPHS_ANIMATION_ENABLED] = value }
    }

    suspend fun setIsBloodPressureDefined(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_BLOOD_PRESSURE_DEFINED] = value }
    }

    suspend fun setWaterWeightCalc(value: Double) {
        context.kalTrackerDataStore.edit { it[Keys.WATER_WEIGHT_CALC] = value }
    }

    suspend fun setTargetTime(value: Int) {
        context.kalTrackerDataStore.edit { it[Keys.TARGET_TIME] = value }
    }

    suspend fun setUsingAppDate(value: String) {
        context.kalTrackerDataStore.edit { it[Keys.USING_APP_DATE] = value }
    }

    suspend fun setLastTimeOpened(value: String) {
        context.kalTrackerDataStore.edit { it[Keys.LAST_TIME_OPENED] = value }
    }

    suspend fun setPlanType(value: String) {
        context.kalTrackerDataStore.edit { it[Keys.PLAN_TYPE] = value }
    }

    suspend fun setRecCal(value: Int) {
        context.kalTrackerDataStore.edit { it[Keys.REC_CAL] = value }
    }

    suspend fun setIsStreamsEnabled(value: Boolean) {
        context.kalTrackerDataStore.edit {
            it[Keys.IS_STREAMS_ENABLED] = value
            if (!value) {
                it[Keys.STREAM_KCAL_CONSUMPTION] = false
                it[Keys.STREAM_DAYS_WITHOUT_REG] = false
            }
        }
    }

    suspend fun setStreamKcalConsumption(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.STREAM_KCAL_CONSUMPTION] = value }
    }

    suspend fun setStreamDaysWithoutReg(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.STREAM_DAYS_WITHOUT_REG] = value }
    }

    suspend fun setToken(value: String) {
        context.kalTrackerDataStore.edit {
            it[Keys.TOKEN] = value
            it[Keys.IS_TOKEN_SET] = value.isNotEmpty()
        }
    }

    suspend fun setGeminiConfig(enabled: Boolean, model: String, key: String) {
        context.kalTrackerDataStore.edit {
            it[Keys.IS_AGENT_GEMINI_ENABLED] = enabled
            it[Keys.AGENT_GEMINI_MODEL] = model
            it[Keys.AGENT_GEMINI_KEY] = key
        }
    }

    suspend fun setChatGptConfig(enabled: Boolean, model: String, key: String) {
        context.kalTrackerDataStore.edit {
            it[Keys.IS_AGENT_CHATGPT_ENABLED] = enabled
            it[Keys.AGENT_CHATGPT_MODEL] = model
            it[Keys.AGENT_CHATGPT_KEY] = key
        }
    }

    suspend fun setClaudeConfig(enabled: Boolean, model: String, key: String) {
        context.kalTrackerDataStore.edit {
            it[Keys.IS_AGENT_CLAUDE_ENABLED] = enabled
            it[Keys.AGENT_CLAUDE_MODEL] = model
            it[Keys.AGENT_CLAUDE_KEY] = key
        }
    }

    suspend fun setIsChatSupportEnabled(value: Boolean) {
        context.kalTrackerDataStore.edit { it[Keys.IS_CHAT_SUPPORT_ENABLED] = value }
    }

    suspend fun setChatSession(
        accessToken: String,
        email: String = "",
        username: String = "",
        subscribed: Boolean = false
    ) {
        context.kalTrackerDataStore.edit {
            it[Keys.CHAT_ACCESS_TOKEN] = accessToken
            it[Keys.CHAT_USER_EMAIL] = email
            it[Keys.CHAT_USERNAME] = username
            it[Keys.IS_CHAT_LOGGED_IN] = if (accessToken.isNotEmpty()) "true" else ""
            it[Keys.IS_CHAT_SUBSCRIBED] = subscribed
        }
    }

    suspend fun setChatAccessToken(token: String) {
        context.kalTrackerDataStore.edit { it[Keys.CHAT_ACCESS_TOKEN] = token }
    }

    suspend fun getChatAccessToken(): String = settingsFlow.first().chat_access_token

    suspend fun clearChatSession() {
        context.kalTrackerDataStore.edit {
            it[Keys.CHAT_ACCESS_TOKEN] = ""
            it[Keys.CHAT_USER_EMAIL] = ""
            it[Keys.CHAT_USERNAME] = ""
            it[Keys.IS_CHAT_LOGGED_IN] = ""
            it[Keys.IS_CHAT_SUBSCRIBED] = false
            it[Keys.IS_CHAT_SUPPORT_ENABLED] = false
        }
    }
}
