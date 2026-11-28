/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.remote.openfoodfacts

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

data class OpenFoodFactsResponse(
    @SerializedName("status") val status: Int = 0,
    @SerializedName("product") val product: OpenFoodFactsProduct? = null
)

data class OpenFoodFactsProduct(
    @SerializedName("product_name") val product_name: String? = null,
    @SerializedName("brands") val brands: String? = null,
    @SerializedName("image_front_url") val image_front_url: String? = null,
    @SerializedName("quantity") val quantity: String? = null,
    @SerializedName("nutriscore_grade") val nutriscore_grade: String? = null,
    @SerializedName("nova_groups") val nova_groups: JsonElement? = null,
    @SerializedName("nutriments") val nutriments: OpenFoodFactsNutriments? = null
)

data class OpenFoodFactsNutriments(
    @SerializedName("energy-kcal_100g") val energy_kcal_100g: Double? = null,
    @SerializedName("energy_100g") val energy_100g: Double? = null,
    @SerializedName("fat_100g") val fat_100g: Double? = null,
    @SerializedName("proteins_100g") val proteins_100g: Double? = null,
    @SerializedName("carbohydrates_100g") val carbohydrates_100g: Double? = null,
    @SerializedName("fiber_100g") val fiber_100g: Double? = null,
    @SerializedName("salt_100g") val salt_100g: Double? = null
)

interface OpenFoodFactsApi {
    @Headers("User-Agent: Kaltracker/1.0 (Android)")
    @GET("api/v0/product/{barcode}.json")
    suspend fun fetchProduct(@Path("barcode") barcode: String): Response<OpenFoodFactsResponse>
}
