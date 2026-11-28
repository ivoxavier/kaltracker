/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.remote.chatsupport

import android.content.Context
import android.util.Log
import com.ivoxavier.kaltracker.repository.AppSettings
import com.ivoxavier.kaltracker.repository.models.AdminChatItemModel
import com.ivoxavier.kaltracker.repository.models.ChatMessageModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class ChatSupportSessionState(
    val currentEmail: String = "",
    val currentUsername: String = "",
    val isAdmin: Boolean = false,
    val isSubscribed: Boolean = false,
    val renewalDate: String = "",
    val isAuthenticated: Boolean = false,
    val isPaymentPending: Boolean = false,
    val paypalPaymentUrl: String = "",
    val subscriptionPrice: String = "..."
)

data class ChatOperationResult(
    val success: Boolean,
    val message: String
)

class ChatSupport(
    private val context: Context,
    private val appSettings: AppSettings
) {

    private var baseUrl: String = ""
    private var apiKey: String = ""
    private var paypalPaymentUrl: String = ""
    private var accessToken: String = ""

    private var api: ChatSupportApi? = null

    private val _sessionState = MutableStateFlow(ChatSupportSessionState())
    val sessionState: StateFlow<ChatSupportSessionState> = _sessionState.asStateFlow()

    init {
        loadEnvConfig()
        _sessionState.value = _sessionState.value.copy(paypalPaymentUrl = paypalPaymentUrl)
    }

    private fun loadEnvConfig() {
        try {
            val stream = context.assets.open(".env")
            stream.bufferedReader().useLines { lines ->
                lines.forEach { rawLine ->
                    val line = rawLine.trim()
                    if (line.isEmpty() || line.startsWith("#")) return@forEach
                    val idx = line.indexOf('=')
                    if (idx != -1) {
                        val key = line.substring(0, idx).trim()
                        var value = line.substring(idx + 1).trim()
                        if (value.startsWith("\"") && value.endsWith("\"") && value.length >= 2) {
                            value = value.substring(1, value.length - 1)
                        }
                        when (key) {
                            "SUPABASE_URL" -> baseUrl = value.trimEnd('/')
                            "SUPABASE_KEY" -> apiKey = value
                            "PAYPAL_PAYMENT_URL" -> paypalPaymentUrl = value
                        }
                    }
                }
            }
        } catch (_: Exception) {
            Log.w(TAG, "No .env found in assets; ChatSupport remote config inactive until configured.")
        }
    }

    private fun getApi(): ChatSupportApi? {
        if (baseUrl.isEmpty() || apiKey.isEmpty()) return null
        if (api == null) {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            api = Retrofit.Builder()
                .baseUrl("$baseUrl/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ChatSupportApi::class.java)
        }
        return api
    }

    private suspend fun bearerHeader(): String {
        if (accessToken.isEmpty()) {
            accessToken = appSettings.getChatAccessToken()
        }
        val token = accessToken.ifEmpty { apiKey }
        return "Bearer $token"
    }

    suspend fun createAccount(email: String, username: String, password: String): ChatOperationResult {
        val service = getApi() ?: return ChatOperationResult(false, "CONFIG_ERROR")
        return try {
            val authResp = service.signup(
                apiKey = apiKey,
                auth = bearerHeader(),
                body = SupabaseAuthRequest(email, password)
            )
            if (authResp.isSuccessful) {
                accessToken = authResp.body()?.access_token.orEmpty()
                if (accessToken.isNotEmpty()) {
                    appSettings.setChatAccessToken(accessToken)
                }
                val dbResp = service.insertAccount(
                    apiKey = apiKey,
                    auth = bearerHeader(),
                    body = SupabaseAccountInsert(email = email, user = username, enable = false)
                )
                if (dbResp.isSuccessful) {
                    verifySession()
                    ChatOperationResult(true, "ACCOUNT_CREATED")
                } else {
                    ChatOperationResult(false, "SERVER_ERROR")
                }
            } else {
                val errBody = authResp.errorBody()?.string().orEmpty()
                when {
                    errBody.contains("already registered", true) || errBody.contains("already exists", true) ->
                        ChatOperationResult(false, "EMAIL_ALREADY_EXISTS")
                    errBody.contains("password", true) ->
                        ChatOperationResult(false, "WEAK_PASSWORD")
                    else -> ChatOperationResult(false, "REGISTRATION_FAILED")
                }
            }
        } catch (e: Exception) {
            if (e is UnknownHostException || e is SocketTimeoutException || e is IOException) {
                ChatOperationResult(false, "NETWORK_ERROR")
            } else {
                ChatOperationResult(false, "REGISTRATION_FAILED")
            }
        }
    }

    suspend fun login(email: String, password: String): ChatOperationResult {
        val service = getApi() ?: return ChatOperationResult(false, "CONFIG_ERROR")
        return try {
            val resp = service.login(
                apiKey = apiKey,
                auth = bearerHeader(),
                body = SupabaseAuthRequest(email, password)
            )
            if (resp.isSuccessful) {
                accessToken = resp.body()?.access_token.orEmpty()
                if (accessToken.isNotEmpty()) {
                    appSettings.setChatAccessToken(accessToken)
                }
                verifySession()
                ChatOperationResult(true, "LOGIN_SUCCESS")
            } else {
                val errBody = resp.errorBody()?.string().orEmpty()
                when {
                    errBody.contains("Invalid login credentials", true) ->
                        ChatOperationResult(false, "INVALID_CREDENTIALS")
                    errBody.contains("Email not confirmed", true) ->
                        ChatOperationResult(false, "EMAIL_NOT_CONFIRMED")
                    else -> ChatOperationResult(false, "AUTH_ERROR")
                }
            }
        } catch (e: Exception) {
            if (e is UnknownHostException || e is SocketTimeoutException || e is IOException) {
                ChatOperationResult(false, "NETWORK_ERROR")
            } else {
                ChatOperationResult(false, "AUTH_ERROR")
            }
        }
    }

    suspend fun logout() {
        accessToken = ""
        appSettings.clearChatSession()
        _sessionState.value = ChatSupportSessionState(
            paypalPaymentUrl = paypalPaymentUrl,
            subscriptionPrice = _sessionState.value.subscriptionPrice
        )
    }

    suspend fun verifySession() {
        accessToken = appSettings.getChatAccessToken()
        if (accessToken.isEmpty()) {
            _sessionState.value = _sessionState.value.copy(
                currentEmail = "",
                currentUsername = "",
                isAdmin = false,
                isSubscribed = false,
                renewalDate = "",
                isAuthenticated = false,
                isPaymentPending = false
            )
            return
        }

        val service = getApi() ?: return
        try {
            val userResp = service.getUser(apiKey = apiKey, auth = bearerHeader())
            if (!userResp.isSuccessful) {
                logout()
                return
            }
            val email = userResp.body()?.email.orEmpty()
            val accResp = service.getAccount(
                apiKey = apiKey,
                auth = bearerHeader(),
                emailFilter = "eq.$email"
            )
            val row = accResp.body()?.firstOrNull()
            val username = row?.user.orEmpty()
            val subscribed = row?.enable == true
            val isAdmin = row?.is_admin == true
            val pending = row?.payment_pending == true
            val renewal = row?.renewal_date.orEmpty()

            appSettings.setChatSession(accessToken, email, username, subscribed)
            if (!subscribed) {
                appSettings.setIsChatSupportEnabled(false)
            }

            _sessionState.value = _sessionState.value.copy(
                currentEmail = email,
                currentUsername = username,
                isAdmin = isAdmin,
                isSubscribed = subscribed,
                renewalDate = renewal,
                isAuthenticated = accessToken.isNotEmpty() && email.isNotEmpty(),
                isPaymentPending = pending
            )
        } catch (e: Exception) {
            Log.w(TAG, "verifySession failed", e)
        }
    }

    suspend fun fetchAdminChatList(): List<AdminChatItemModel> {
        val service = getApi() ?: return emptyList()
        return try {
            val resp = service.fetchAdminChatList(apiKey = apiKey, auth = bearerHeader())
            if (resp.isSuccessful) resp.body().orEmpty() else emptyList()
        } catch (e: Exception) {
            Log.w(TAG, "fetchAdminChatList failed", e)
            emptyList()
        }
    }

    suspend fun fetchMessages(targetUserEmail: String): List<ChatMessageModel> {
        val service = getApi() ?: return emptyList()
        return try {
            val resp = service.fetchMessages(
                apiKey = apiKey,
                auth = bearerHeader(),
                userEmailFilter = "eq.$targetUserEmail"
            )
            if (resp.isSuccessful) resp.body().orEmpty() else emptyList()
        } catch (e: Exception) {
            Log.w(TAG, "fetchMessages failed", e)
            emptyList()
        }
    }

    suspend fun sendMessage(targetUserEmail: String, senderEmail: String, messageText: String): Boolean {
        val service = getApi() ?: return false
        return try {
            val resp = service.sendMessage(
                apiKey = apiKey,
                auth = bearerHeader(),
                body = SupabaseMessageInsert(
                    user_email = targetUserEmail,
                    sender_email = senderEmail,
                    message = messageText
                )
            )
            resp.isSuccessful
        } catch (e: Exception) {
            Log.w(TAG, "sendMessage failed", e)
            false
        }
    }

    suspend fun requestPaymentVerification(): Boolean {
        val service = getApi() ?: return false
        return try {
            val resp = service.requestPaymentVerification(apiKey = apiKey, auth = bearerHeader())
            if (resp.isSuccessful) {
                _sessionState.value = _sessionState.value.copy(isPaymentPending = true)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchSubscriptionPrice() {
        val service = getApi() ?: return
        try {
            val resp = service.fetchSubscriptionPrice(apiKey = apiKey, auth = bearerHeader())
            val price = resp.body()?.firstOrNull()?.value
            if (!price.isNullOrEmpty()) {
                _sessionState.value = _sessionState.value.copy(subscriptionPrice = price)
            }
        } catch (e: Exception) {
            Log.w(TAG, "fetchSubscriptionPrice failed", e)
        }
    }

    suspend fun deleteAccount(): ChatOperationResult {
        val service = getApi() ?: return ChatOperationResult(false, "CONFIG_ERROR")
        return try {
            val resp = service.deleteOwnAccount(apiKey = apiKey, auth = bearerHeader())
            if (resp.isSuccessful) {
                logout()
                ChatOperationResult(true, "ACCOUNT_DELETED")
            } else {
                ChatOperationResult(false, "DELETE_FAILED")
            }
        } catch (e: Exception) {
            ChatOperationResult(false, "DELETE_FAILED")
        }
    }

    companion object {
        private const val TAG = "ChatSupport"
    }
}
