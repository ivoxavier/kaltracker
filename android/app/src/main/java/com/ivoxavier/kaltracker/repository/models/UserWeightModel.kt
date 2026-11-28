/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.models

data class UserWeightModel(
    val id_user: Int = -1,
    val date: String = "",
    val weight: Double = 0.0
)
