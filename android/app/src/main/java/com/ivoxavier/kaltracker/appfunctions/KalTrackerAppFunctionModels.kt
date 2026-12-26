/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.appfunctions

import androidx.appfunctions.AppFunctionIntValueConstraint
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionStringValueConstraint
import java.time.LocalDate

/**
 * Daily summary of calorie consumption, macronutrients, meal breakdown, and water intake.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class DailyNutritionSummary(
    /** The calendar date for this nutrition summary. */
    val date: LocalDate,
    /** Total calories consumed on this date, in kcal. */
    val caloriesConsumed: Int,
    /** Remaining calories for this date relative to the daily target (negative if exceeded). */
    val caloriesRemaining: Int,
    /** User's daily recommended calorie target, in kcal. */
    val recommendedCalories: Int,
    /** Total number of food ingestions logged on this date. */
    val totalFoodsCount: Int,
    /** Calories consumed for Breakfast (mealType 0), in kcal. */
    val breakfastCalories: Int,
    /** Calories consumed for Lunch (mealType 1), in kcal. */
    val lunchCalories: Int,
    /** Calories consumed for Dinner (mealType 2), in kcal. */
    val dinnerCalories: Int,
    /** Calories consumed for Snacks (mealType 3), in kcal. */
    val snacksCalories: Int,
    /** Total fat consumed on this date, in grams. */
    val fatConsumedGrams: Double,
    /** Total carbohydrates consumed on this date, in grams. */
    val carbsConsumedGrams: Double,
    /** Total protein consumed on this date, in grams. */
    val proteinConsumedGrams: Double,
    /** Daily fat target based on the user's goal plan, in grams. */
    val fatTargetGrams: Int,
    /** Daily carbohydrates target based on the user's goal plan, in grams. */
    val carbsTargetGrams: Int,
    /** Daily protein target based on the user's goal plan, in grams. */
    val proteinTargetGrams: Int,
    /** Number of 250 ml cups of water logged on this date. */
    val waterCupsConsumed: Int,
    /** Recommended daily number of 250 ml cups of water based on the user's weight. */
    val recommendedWaterCups: Double,
    /** Recommended daily water intake in liters based on the user's weight. */
    val recommendedWaterLiters: Double
)

/**
 * A logged food ingestion record in KalTracker.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class FoodIngestionItem(
    /** Unique database identifier of this logged ingestion. */
    val id: Int,
    /** Name of the consumed food or beverage. */
    val name: String,
    /** Energy value of this ingestion, in kcal. */
    val calories: Int,
    /** Fat content of this ingestion, in grams. */
    val fatGrams: Double,
    /** Carbohydrate content of this ingestion, in grams. */
    val carbsGrams: Double,
    /** Protein content of this ingestion, in grams. */
    val proteinGrams: Double,
    /** Nutri-Score grade from "a" (best) to "e" (worst). */
    @property:AppFunctionStringValueConstraint(enumValues = ["a", "b", "c", "d", "e"])
    val nutriscore: String,
    /** Meal category code: 0 = Breakfast, 1 = Lunch, 2 = Dinner, 3 = Snacks. */
    @property:AppFunctionIntValueConstraint(enumValues = [0, 1, 2, 3])
    val mealType: Int,
    /** Human-readable meal category name ("Breakfast", "Lunch", "Dinner", or "Snacks"). */
    val mealName: String,
    /** Calendar date when this food was consumed. */
    val date: LocalDate
)

/**
 * Result returned after logging a food ingestion in KalTracker.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class LogFoodResult(
    /** The newly saved food ingestion record. */
    val savedIngestion: FoodIngestionItem,
    /** Whether the food was also added to the user's reusable saved foods list. */
    val savedToUserFoods: Boolean,
    /** Updated total calories consumed on the ingestion's date, in kcal. */
    val dailyCaloriesConsumed: Int,
    /** Updated remaining calories for the ingestion's date, in kcal. */
    val dailyCaloriesRemaining: Int
)

/**
 * A reusable food entry from the user's saved foods list ("My Foods").
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class UserFoodItem(
    /** Unique database identifier of this saved food item. */
    val id: Int,
    /** Name of the saved food item. */
    val name: String,
    /** Calories per standard serving or 100g, in kcal. */
    val caloriesPer100g: Int,
    /** Fat per standard serving or 100g, in grams. */
    val fatPer100g: Double,
    /** Carbohydrates per standard serving or 100g, in grams. */
    val carbsPer100g: Double,
    /** Protein per standard serving or 100g, in grams. */
    val proteinPer100g: Double,
    /** Nutri-Score grade from "a" (best) to "e" (worst). */
    @property:AppFunctionStringValueConstraint(enumValues = ["a", "b", "c", "d", "e"])
    val nutriscore: String
)

/**
 * Nutritional information for a packaged food product fetched from OpenFoodFacts by barcode.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class BarcodeProductInfo(
    /** The barcode that was queried. */
    val barcode: String,
    /** Product name from OpenFoodFacts. */
    val productName: String,
    /** Brand name(s) associated with the product. */
    val brands: String,
    /** Package quantity description (e.g., "500 g", "1 L"). */
    val quantity: String,
    /** Energy per 100g/100ml, in kcal. */
    val caloriesPer100g: Double,
    /** Fat per 100g/100ml, in grams. */
    val fatPer100g: Double,
    /** Carbohydrates per 100g/100ml, in grams. */
    val carbsPer100g: Double,
    /** Protein per 100g/100ml, in grams. */
    val proteinPer100g: Double,
    /** Dietary fiber per 100g/100ml, in grams. */
    val fiberPer100g: Double,
    /** Salt per 100g/100ml, in grams. */
    val saltPer100g: Double,
    /** Nutri-Score grade from "a" to "e". */
    val nutriscore: String,
    /** NOVA food processing classification group ("1" to "4", or "0" if unknown). */
    val novaGroup: String
)

/**
 * Result returned after logging water intake in KalTracker.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class WaterLogResult(
    /** Date for which the water intake was recorded. */
    val date: LocalDate,
    /** Number of 250 ml cups added in this request. */
    val cupsAdded: Int,
    /** Updated total number of 250 ml cups consumed on this date. */
    val totalCupsConsumed: Int,
    /** Recommended daily number of 250 ml cups based on the user's weight. */
    val recommendedCups: Double,
    /** Recommended daily water intake in liters based on the user's weight. */
    val recommendedLiters: Double
)

/**
 * User's stored health profile, body measurements, calorie goal, and blood pressure status.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class UserHealthProfile(
    /** User's age in years. */
    val age: Int,
    /** Sex at birth ("Male" or "Female"). */
    val sex: String,
    /** Current body weight in kilograms. */
    val weightKg: Double,
    /** Height in centimeters. */
    val heightCm: Int,
    /** Calculated Body Mass Index (BMI). */
    val bmi: Double,
    /** BMI classification category (e.g., "Underweight", "Normal", "Overweight", "Obese"). */
    val bmiCategory: String,
    /** Estimated ideal weight in kilograms. */
    val idealWeightKg: Double,
    /** Physical activity level ("Very Light", "Light", "Moderate", or "Heavy"). */
    val activityLevel: String,
    /** Recommended daily calorie target in kcal. */
    val recommendedCalories: Int,
    /** Active nutrition plan type ("loose", "gain", or "maintain"). */
    val planType: String,
    /** Last recorded systolic blood pressure in mmHg. */
    val systolicBloodPressure: Int,
    /** Last recorded diastolic blood pressure in mmHg. */
    val diastolicBloodPressure: Int,
    /** Blood pressure category ("Normal", "Elevated", "Stage I", "Stage II", or "Hypertensive Crisis"). */
    val bloodPressureCategory: String,
    /** Recommended daily water intake in liters. */
    val recommendedWaterLiters: Double,
    /** Recommended daily water intake in 250 ml cups. */
    val recommendedWaterCups: Double
)

/**
 * A single recorded body weight entry in the weight tracker.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class WeightEntry(
    /** Date when the weight measurement was logged. */
    val date: LocalDate,
    /** Recorded body weight in kilograms. */
    val weightKg: Double
)

/**
 * Result returned after recording a new body weight entry.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class LogWeightResult(
    /** Date for which the weight was logged. */
    val date: LocalDate,
    /** Recorded body weight in kilograms. */
    val weightKg: Double,
    /** Updated Body Mass Index (BMI) based on the user's height and new weight. */
    val bmi: Double,
    /** Updated BMI classification category. */
    val bmiCategory: String,
    /** Updated recommended daily water intake in liters. */
    val recommendedWaterLiters: Double
)

/**
 * Result returned after updating blood pressure measurements.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class BloodPressureResult(
    /** Systolic blood pressure in mmHg. */
    val systolic: Int,
    /** Diastolic blood pressure in mmHg. */
    val diastolic: Int,
    /** Blood pressure classification category. */
    val category: String
)

/**
 * A personal nutrition or health note stored in KalTracker.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class NutritionNote(
    /** Unique database identifier of the note. */
    val id: Int,
    /** Text content of the note. */
    val content: String,
    /** Calendar date associated with the note. */
    val date: LocalDate
)

/**
 * Average calories per logged food item for a specific month of a year.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class MonthlyCalorieAverage(
    /** Four-digit year. */
    val year: Int,
    /** Two-digit month number ("01" to "12"). */
    val month: String,
    /** Average calories for that month, in kcal. */
    val averageCalories: Double
)
