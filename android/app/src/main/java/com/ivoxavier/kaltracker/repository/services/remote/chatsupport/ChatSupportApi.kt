/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.remote.chatsupport

import com.google.gson.annotations.SerializedName
import com.ivoxavier.kaltracker.repository.models.AdminChatItemModel
import com.ivoxavier.kaltracker.repository.models.ChatMessageModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

data class SupabaseAuthRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class SupabaseAuthResponse(
    @SerializedName("access_token") val access_token: String? = null
)

data class SupabaseUserResponse(
    @SerializedName("email") val email: String? = null
)

data class SupabaseAccountInsert(
    @SerializedName("email") val email: String,
    @SerializedName("user") val user: String,
    @SerializedName("enable") val enable: Boolean = false
)

data class SupabaseAccountRow(
    @SerializedName("user") val user: String? = null,
    @SerializedName("enable") val enable: Boolean = false,
    @SerializedName("is_admin") val is_admin: Boolean = false,
    @SerializedName("payment_pending") val payment_pending: Boolean = false,
    @SerializedName("renewal_date") val renewal_date: String? = null
)

data class SupabaseAppConfigRow(
    @SerializedName("value") val value: String? = null
)

data class SupabaseMessageInsert(
    @SerializedName("user_email") val user_email: String,
    @SerializedName("sender_email") val sender_email: String,
    @SerializedName("message") val message: String
)

interface ChatSupportApi {

    @POST("auth/v1/signup")
    suspend fun signup(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body body: SupabaseAuthRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body body: SupabaseAuthRequest
    ): Response<SupabaseAuthResponse>

    @GET("auth/v1/user")
    suspend fun getUser(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String
    ): Response<SupabaseUserResponse>

    @POST("rest/v1/accounts")
    suspend fun insertAccount(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: SupabaseAccountInsert
    ): Response<List<SupabaseAccountRow>>

    @GET("rest/v1/accounts")
    suspend fun getAccount(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("email") emailFilter: String,
        @Query("select") select: String = "user,enable,is_admin,renewal_date,payment_pending"
    ): Response<List<SupabaseAccountRow>>

    @GET("rest/v1/admin_chat_list")
    suspend fun fetchAdminChatList(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("select") select: String = "*"
    ): Response<List<AdminChatItemModel>>

    @GET("rest/v1/messages")
    suspend fun fetchMessages(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("user_email") userEmailFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.asc"
    ): Response<List<ChatMessageModel>>

    @POST("rest/v1/messages")
    suspend fun sendMessage(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body body: SupabaseMessageInsert
    ): Response<Unit>

    @POST("rest/v1/rpc/request_payment_verification")
    suspend fun requestPaymentVerification(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body emptyBody: Map<String, String> = emptyMap()
    ): Response<Unit>

    @GET("rest/v1/app_config")
    suspend fun fetchSubscriptionPrice(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("key") keyFilter: String = "eq.subscription_price",
        @Query("select") select: String = "value"
    ): Response<List<SupabaseAppConfigRow>>

    @POST("rest/v1/rpc/delete_own_account")
    suspend fun deleteOwnAccount(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body emptyBody: Map<String, String> = emptyMap()
    ): Response<Unit>
}
