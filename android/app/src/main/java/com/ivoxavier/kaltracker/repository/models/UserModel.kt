/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.models

data class UserModel(
    val id: Int = -1,
    val age: Int = 0,
    val sexAtBirth: Int = 0,
    val weight: Double = 0.0,
    val height: Int = 0,
    val activity: Int = 0,
    val recommendedCalories: Int = 0,
    val diastolicBloodPressure: Int = 0,
    val systolicBloodPressure: Int = 0
)
