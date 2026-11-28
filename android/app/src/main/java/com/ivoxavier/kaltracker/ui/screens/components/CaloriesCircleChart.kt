/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CaloriesCircleChart(
    calConsumed: Int,
    calRemaining: Int,
    recCal: Int,
    animationEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    // 0: Remaining | 1: Consumed | 2: Percentage
    var displayMode by remember { mutableIntStateOf(0) }

    val isExceeded = calRemaining < 0
    val rawPercentage = if (recCal > 0) (calConsumed.toFloat() / recCal.toFloat()) * 100f else 0f
    val isWarning = !isExceeded && rawPercentage >= 85f
    val targetValue = rawPercentage.coerceIn(0f, 100f)

    val targetDisplayValue = when (displayMode) {
        0 -> abs(calRemaining).toFloat()
        1 -> calConsumed.toFloat()
        else -> rawPercentage
    }

    val currentValue by animateFloatAsState(
        targetValue = targetValue,
        animationSpec = if (animationEnabled) tween(900, easing = FastOutSlowInEasing) else tween(0),
        label = "calories_arc"
    )

    val animatedValue by animateFloatAsState(
        targetValue = targetDisplayValue,
        animationSpec = if (animationEnabled) tween(600, easing = FastOutSlowInEasing) else tween(0),
        label = "calories_text"
    )

    val trackColor = style.caloriesInColor
    val progressColor = style.caloriesOutColor
    val mainNumberColor = when {
        isExceeded -> LomiriColors.red
        isWarning -> LomiriColors.orange
        else -> style.labelColor
    }
    val subLabelColor = when {
        isExceeded -> LomiriColors.red
        isWarning -> LomiriColors.orange
        else -> LomiriColors.ash
    }

    Box(
        modifier = modifier
            .size(196.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                displayMode = (displayMode + 1) % 3
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(196.dp)) {
            val strokeWidth = 12.dp.toPx()
            val radius = (size.minDimension / 2f) - strokeWidth
            val topLeft = Offset((size.width - radius * 2) / 2f, (size.height - radius * 2) / 2f)
            val arcSize = Size(radius * 2, radius * 2)

            // Background track
            drawArc(
                color = trackColor.copy(alpha = 0.25f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (currentValue > 0.5f) {
                val sweep = (currentValue / 100f) * 360f
                val gradientColors = when {
                    isExceeded -> listOf(LomiriColors.orange, LomiriColors.red)
                    isWarning -> listOf(Color(0xFFF5B041), LomiriColors.orange)
                    else -> listOf(lerp(progressColor, Color.White, 0.25f), progressColor)
                }

                drawArc(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // White tip dot at end of arc
                val endRad = Math.toRadians((-90f + sweep).toDouble())
                val center = Offset(size.width / 2f, size.height / 2f)
                val tipX = center.x + radius * cos(endRad).toFloat()
                val tipY = center.y + radius * sin(endRad).toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = strokeWidth * 0.28f,
                    center = Offset(tipX, tipY)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (displayMode == 2) "${animatedValue.roundToInt()}%" else "${animatedValue.roundToInt()}",
                fontSize = 36.sp,
                fontWeight = FontWeight.SemiBold,
                color = mainNumberColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = when (displayMode) {
                    0 -> if (isExceeded) "EXCEEDED" else "REMAINING"
                    1 -> "CONSUMED"
                    else -> "OF GOAL"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                color = subLabelColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (displayMode == 2) "daily" else "kcal",
                fontSize = 12.sp,
                color = LomiriColors.ash.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}
