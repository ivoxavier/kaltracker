/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.plugins

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.SlotProductGrades
import com.ivoxavier.kaltracker.ui.screens.logicalFields.IngestionFields
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.theme.getGradeColor

@Composable
fun ProductDetails(
    ingestion: IngestionFields,
    animationEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current

    val nutriscoreSubject = when (ingestion.nutriscore.lowercase()) {
        "a" -> "Very good nutritional quality"
        "b" -> "Good nutritional quality"
        "c" -> "Average nutritional quality"
        "d" -> "Poor nutritional quality"
        "e" -> "Bad nutritional quality"
        else -> "Unknown"
    }

    val novaSubject = when (ingestion.nova_groups) {
        "1" -> "Unprocessed or minimally processed"
        "2" -> "Processed culinary ingredients"
        "3" -> "Processed foods"
        "4" -> "Ultra-processed foods"
        else -> "Unknown"
    }

    var targetAnim by remember { mutableFloatStateOf(if (animationEnabled) 0f else 1f) }
    LaunchedEffect(Unit) { targetAnim = 1f }
    val animFraction by animateFloatAsState(
        targetValue = targetAnim,
        animationSpec = if (animationEnabled) tween(900, easing = FastOutSlowInEasing) else tween(0),
        label = "pie_anim"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Macros",
                fontWeight = FontWeight.SemiBold,
                color = LomiriColors.ash,
                modifier = Modifier.padding(start = 6.dp)
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                val fat = ingestion.fat_ingested.toFloat().coerceAtLeast(0f)
                val protein = ingestion.protein_ingested.toFloat().coerceAtLeast(0f)
                val carbs = ingestion.carbo_ingested.toFloat().coerceAtLeast(0f)
                val total = (fat + protein + carbs).coerceAtLeast(0.0001f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Canvas(modifier = Modifier.size(148.dp)) {
                        val diameter = size.minDimension
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val pieSize = Size(diameter, diameter)

                        if (fat + protein + carbs <= 0f) {
                            drawArc(
                                color = style.progressBarBackgroundColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = true,
                                topLeft = topLeft,
                                size = pieSize
                            )
                        } else {
                            val slices = listOf(
                                fat to style.fatColor,
                                protein to style.proteinColor,
                                carbs to style.carboColor
                            )
                            var start = -90f
                            slices.forEach { (value, color) ->
                                val sweep = (value / total) * 360f * animFraction
                                if (sweep > 0f) {
                                    drawArc(
                                        color = color,
                                        startAngle = start,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = topLeft,
                                        size = pieSize
                                    )
                                    start += sweep
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PieLegendItem("Fat/100g", "${ingestion.fat_ingested}g", style.fatColor)
                        PieLegendItem("Protein/100g", "${ingestion.protein_ingested}g", style.proteinColor)
                        PieLegendItem("Carbo/100g", "${ingestion.carbo_ingested}g", style.carboColor)
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Classified as",
                fontWeight = FontWeight.SemiBold,
                color = LomiriColors.ash,
                modifier = Modifier.padding(start = 6.dp)
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SlotProductGrades(
                        grade = ingestion.nutriscore,
                        subject = nutriscoreSubject,
                        color = getGradeColor(ingestion.nutriscore),
                        modifier = Modifier.weight(1f)
                    )
                    SlotProductGrades(
                        grade = ingestion.nova_groups,
                        subject = novaSubject,
                        color = getGradeColor(ingestion.nova_groups),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PieLegendItem(label: String, value: String, color: Color) {
    val style = LocalAppStyle.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(label, fontSize = 12.sp, color = style.secondaryLabelColor)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = style.labelColor)
        }
    }
}
