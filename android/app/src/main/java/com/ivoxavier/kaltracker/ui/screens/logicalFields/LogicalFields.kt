/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.logicalFields

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlin.math.round

data class DateUtilsFields(
    val current_date: LocalDate = LocalDate.now(),
    val long_date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
)

data class ApplicationFields(
    val date_utils: DateUtilsFields = DateUtilsFields()
)

data class PlanFields(
    val cal_consumed: Int = 0,
    val cal_remaining: Int = 0
)

data class UserProfileFields(
    val user_goal: Int = 0,
    val type_goal: String = "",
    val user_activity_level: Int = -1,
    val user_sex_at_birth: Int = 0, // 0 for Male, 1 for Female
    val user_age: Int = 25,
    val user_weight: Double = 70.0,
    val user_height: Int = 170,
    val ap_hi: Int = 120, // systolic
    val ap_lo: Int = 80,  // diastolic
    val equation_recommended_calories: Int = 0,
    val plan: PlanFields = PlanFields()
)

data class IngestionFields(
    // Product identification
    val product_name: String = "",
    val brands: String = "",
    val image_url: String = "",
    val quantity: String = "",

    // Classifications
    val nutriscore: String = "a",
    val nova_groups: String = "0",

    // Macros (per 100g/ml)
    val cal: Int = 0,
    val carbo: Double = 0.0,
    val fat: Double = 0.0,
    val protein: Double = 0.0,
    val fiber: Double = 0.0,
    val salt: Double = 0.0,

    // Meal logic
    val meal_type: Int = 0,
    val quantity_portions: Int = 1,
    val size_portions: Double = 1.0
) {
    // Computed totals (exact formulas from LogicalFields.qml)
    val cal_ingested: Int
        get() = ((cal * quantity_portions) * size_portions).roundToInt()

    val carbo_ingested: Double
        get() = round((carbo * quantity_portions) * size_portions * 10.0) / 10.0

    val fat_ingested: Double
        get() = round((fat * quantity_portions) * size_portions * 10.0) / 10.0

    val protein_ingested: Double
        get() = round((protein * quantity_portions) * size_portions * 10.0) / 10.0

    val fiber_ingested: Double
        get() = round((fiber * quantity_portions) * size_portions * 10.0) / 10.0

    val salt_ingested: Double
        get() = round((salt * quantity_portions) * size_portions * 10.0) / 10.0
}

data class MetricsFields(
    val total_cal_breakfast: Int = 0,
    val total_cal_lunch: Int = 0,
    val total_cal_dinner: Int = 0,
    val total_cal_snacks: Int = 0,
    val total_foods_consumed: Int = 0,
    val total_water_cups: Int = 0,
    val total_carbo_consumed: Double = 0.0,
    val total_fat_consumed: Double = 0.0,
    val total_protein_consumed: Double = 0.0
)

data class LogicalFields(
    val application: ApplicationFields = ApplicationFields(),
    val user_profile: UserProfileFields = UserProfileFields(),
    val ingestion: IngestionFields = IngestionFields(),
    val metrics: MetricsFields = MetricsFields()
)
