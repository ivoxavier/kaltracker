/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.remote.openfoodfacts

import com.ivoxavier.kaltracker.repository.models.ProductData
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

sealed class OpenFoodFactsResult {
    data class ProductFound(val productData: ProductData) : OpenFoodFactsResult()
    data object ProductNotFound : OpenFoodFactsResult()
    data class NetworkError(val errorString: String) : OpenFoodFactsResult()
}

class OpenFoodFactsService {

    private val api: OpenFoodFactsApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    suspend fun fetchProduct(barcode: String): OpenFoodFactsResult {
        return try {
            val response = api.fetchProduct(barcode.trim())
            if (!response.isSuccessful) {
                return OpenFoodFactsResult.NetworkError("HTTP ${response.code()}: ${response.message()}")
            }

            val body = response.body() ?: return OpenFoodFactsResult.ProductNotFound
            // Status 1 = Found, Status 0 = Not Found
            if (body.status != 1 || body.product == null) {
                return OpenFoodFactsResult.ProductNotFound
            }

            val productObj = body.product
            val nutriments = productObj.nutriments

            val kcal = when {
                nutriments?.energy_kcal_100g != null -> nutriments.energy_kcal_100g
                nutriments?.energy_100g != null -> nutriments.energy_100g / 4.184 // Converts kJ to kcal
                else -> 0.0
            }

            val novaStr = try {
                val elem = productObj.nova_groups
                when {
                    elem == null || elem.isJsonNull -> "0"
                    elem.isJsonPrimitive -> elem.asString.ifBlank { "0" }
                    else -> "0"
                }
            } catch (_: Exception) {
                "0"
            }

            val productData = ProductData(
                product_name = productObj.product_name ?: "",
                brands = productObj.brands ?: "",
                image_url = productObj.image_front_url ?: "",
                quantity = productObj.quantity ?: "",
                cal = kcal,
                fat = nutriments?.fat_100g ?: 0.0,
                protein = nutriments?.proteins_100g ?: 0.0,
                carbo = nutriments?.carbohydrates_100g ?: 0.0,
                fiber = nutriments?.fiber_100g ?: 0.0,
                salt = nutriments?.salt_100g ?: 0.0,
                nutriscore = productObj.nutriscore_grade?.lowercase()?.ifBlank { "a" } ?: "a",
                nova_groups = novaStr
            )
            OpenFoodFactsResult.ProductFound(productData)
        } catch (e: Exception) {
            OpenFoodFactsResult.NetworkError(e.message ?: "Network error")
        }
    }
}
