/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.remote.aiagent

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

sealed class AiAgentResult {
    data class ResponseReceived(val response: String) : AiAgentResult()
    data class ErrorOccurred(val error: String) : AiAgentResult()
}

class AskYourAgent {

    private val api: AskYourAgentApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AskYourAgentApi::class.java)
    }

    suspend fun sendMessage(
        provider: String,
        apiKey: String,
        modelName: String,
        systemPrompt: String,
        userMessage: String
    ): AiAgentResult {
        val currentProvider = provider.lowercase().trim()
        val cleanKey = apiKey.trim()
        val cleanModel = modelName.trim().ifEmpty { "gemini-3.5-flash" }

        if (currentProvider != "gemini") {
            return AiAgentResult.ErrorOccurred("Model not supported")
        }

        return try {
            val payload = GeminiRequest(
                system_instruction = GeminiSystemInstruction(
                    parts = listOf(GeminiPart(text = systemPrompt))
                ),
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(text = userMessage))
                    )
                )
            )

            val response = api.generateContent(cleanModel, cleanKey, payload)
            if (!response.isSuccessful) {
                val errBody = response.errorBody()?.string() ?: response.message()
                return AiAgentResult.ErrorOccurred("HTTP ${response.code()}: $errBody")
            }

            val answer = response.body()
                ?.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                .orEmpty()

            if (answer.isEmpty()) {
                AiAgentResult.ErrorOccurred("Error while processing API request.")
            } else {
                AiAgentResult.ResponseReceived(answer)
            }
        } catch (e: Exception) {
            AiAgentResult.ErrorOccurred(e.message ?: "Error while processing API request.")
        }
    }
}
