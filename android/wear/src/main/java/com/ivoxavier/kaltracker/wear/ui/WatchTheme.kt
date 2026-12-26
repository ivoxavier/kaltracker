/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

object WatchPalette {
    val Emerald = Color(0xFF10B981)
    val EmeraldDark = Color(0xFF064E3B)
    val Water = Color(0xFF38BDF8)
    val WaterDark = Color(0xFF0C2D48)
    val Fat = Color(0xFFF59E0B)
    val Carbs = Color(0xFF3B82F6)
    val Protein = Color(0xFF10B981)
    val Red = Color(0xFFEF4444)
    val Surface = Color(0xFF1C1C20)
    val SurfaceElevated = Color(0xFF27272A)
    val TextPrimary = Color(0xFFF4F4F5)
    val TextSecondary = Color(0xFFA1A1AA)
    val Track = Color(0xFF27272A)

    fun nutriscoreColor(grade: String): Color = when (grade.trim().lowercase()) {
        "a" -> Color(0xFF3EB34F)
        "b" -> Color(0xFF09B227)
        "c" -> Color(0xFFCBA000)
        "d" -> Color(0xFFE57A01)
        "e" -> Color(0xFFED3146)
        else -> Color(0xFF888888)
    }
}

private val KalTrackerWearColors = Colors(
    primary = WatchPalette.Emerald,
    primaryVariant = WatchPalette.EmeraldDark,
    secondary = WatchPalette.Water,
    secondaryVariant = WatchPalette.WaterDark,
    background = Color.Black,
    surface = WatchPalette.Surface,
    error = WatchPalette.Red,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = WatchPalette.TextPrimary,
    onSurface = WatchPalette.TextPrimary,
    onSurfaceVariant = WatchPalette.TextSecondary,
    onError = Color.White
)

@Composable
fun KalTrackerWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = KalTrackerWearColors,
        content = content
    )
}
