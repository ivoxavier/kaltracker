/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object LomiriColors {
    val green = Color(0xFF3EB34F)
    val red = Color(0xFFED3146)
    val orange = Color(0xFFE95420)
    val ash = Color(0xFF888888)
    val inkstone = Color(0xFF3B3B3B)
    val porcelain = Color(0xFFF7F7F7)
}

@Immutable
data class Style(
    val isLight: Boolean,
    val mainViewBackgroundColor: Color,
    val labelColor: Color,
    val secondaryLabelColor: Color,
    val errorLabelColor: Color,
    val confirmButtonColor: Color,
    val actionButtonColor: Color,
    val deleteButtonColor: Color,
    val abstractButtonColor: Color,
    val abstractIconColor: Color,
    val shapeColor: Color,
    val textInputShapeColor: Color,
    val sliderNutrientShapeColor: Color,
    val fatColor: Color,
    val carboColor: Color,
    val proteinColor: Color,
    val progressBarBackgroundColor: Color,
    val waterProgressColor: Color,
    val caloriesOutColor: Color,
    val caloriesInColor: Color,
    val pieHighlightColor: Color,
    val barFillColor: Color,
    val barStrokeColor: Color,
    val lineFillColor: Color,
    val lineStrokeColor: Color,
    val dividerColor: Color
) {
    companion object {
        fun from(isLight: Boolean): Style = Style(
            isLight = isLight,
            mainViewBackgroundColor = if (isLight) Color(0xFFF4F5F7) else Color(0xFF121214),
            labelColor = if (isLight) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
            secondaryLabelColor = if (isLight) Color(0xFF6E6E73) else Color(0xFF98989D),
            errorLabelColor = Color(0xFFEF4444),
            confirmButtonColor = Color(0xFF10B981),
            actionButtonColor = Color(0xFF3B82F6),
            deleteButtonColor = Color(0xFFEF4444),
            abstractButtonColor = Color(0xFF10B981),
            abstractIconColor = Color.White,
            shapeColor = if (isLight) Color(0xFFFFFFFF) else Color(0xFF1E1E22),
            textInputShapeColor = if (isLight) Color(0xFFF0F1F3) else Color(0xFF2A2A2F),
            sliderNutrientShapeColor = if (isLight) Color(0xFFFFFFFF) else Color(0xFF1E1E22),
            fatColor = Color(0xFFF59E0B),
            carboColor = Color(0xFF3B82F6),
            proteinColor = Color(0xFF10B981),
            progressBarBackgroundColor = if (isLight) Color(0xFFE5E7EB) else Color(0xFF2C2C32),
            waterProgressColor = Color(0xFF38BDF8),
            caloriesOutColor = if (isLight) Color(0xFF10B981) else Color(0xFF34D399),
            caloriesInColor = if (isLight) Color(0xFFD1D5DB) else Color(0xFF3F3F46),
            pieHighlightColor = Color(0xFF8B5CF6),
            barFillColor = if (isLight) Color(0x4010B981) else Color(0x4034D399),
            barStrokeColor = if (isLight) Color(0xFF10B981) else Color(0xFF34D399),
            lineFillColor = if (isLight) Color(0x333B82F6) else Color(0x3360A5FA),
            lineStrokeColor = if (isLight) Color(0xFF3B82F6) else Color(0xFF60A5FA),
            dividerColor = Color(0x26808080)
        )
    }
}

val LocalAppStyle = staticCompositionLocalOf { Style.from(isLight = true) }

fun getGradeColor(grade: String): Color {
    return when (grade.lowercase().trim()) {
        "a", "1" -> LomiriColors.green
        "b", "2" -> Color(0xFF09B227)
        "c", "3" -> Color(0xFFCBA000)
        "d", "4" -> Color(0xFFE57A01)
        "e" -> LomiriColors.red
        else -> LomiriColors.ash
    }
}

@Composable
fun KalTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val style = Style.from(isLight = !darkTheme)
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = style.confirmButtonColor,
            secondary = style.actionButtonColor,
            background = style.mainViewBackgroundColor,
            surface = style.shapeColor,
            onBackground = style.labelColor,
            onSurface = style.labelColor,
            error = style.deleteButtonColor
        )
    } else {
        lightColorScheme(
            primary = style.confirmButtonColor,
            secondary = style.actionButtonColor,
            background = style.mainViewBackgroundColor,
            surface = style.shapeColor,
            onBackground = style.labelColor,
            onSurface = style.labelColor,
            error = style.deleteButtonColor
        )
    }

    CompositionLocalProvider(LocalAppStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
