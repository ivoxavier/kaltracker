/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.scrollAway
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import com.ivoxavier.kaltracker.wear.ui.WatchUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: WatchUiState,
    onOpenSavedFoods: () -> Unit,
    onOpenQuickAdd: () -> Unit,
    onAddWater: () -> Unit,
    onRequestSync: () -> Unit
) {
    val listState = rememberScalingLazyListState(initialCenterItemIndex = 0)
    val haptic = LocalHapticFeedback.current
    val summary = uiState.summary

    Scaffold(
        timeText = { TimeText(modifier = Modifier.scrollAway(listState)) },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            autoCentering = AutoCenteringParams(itemIndex = 0),
            rotaryScrollableBehavior = RotaryScrollableDefaults.behavior(scrollableState = listState),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                CalorieRingSummary(
                    consumed = summary.caloriesConsumed,
                    remaining = summary.caloriesRemaining,
                    recommended = summary.recommendedCalories,
                    proteinGrams = summary.proteinGrams,
                    carbsGrams = summary.carbsGrams,
                    fatGrams = summary.fatGrams
                )
            }

            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenSavedFoods,
                    label = {
                        Text(
                            text = "My Foods",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = if (uiState.savedFoods.isEmpty()) {
                                "Sync list from phone"
                            } else {
                                "${uiState.savedFoods.size} saved"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = "My Foods",
                            modifier = Modifier.size(ChipDefaults.IconSize)
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(
                        backgroundColor = WatchPalette.Emerald,
                        contentColor = Color.Black,
                        secondaryContentColor = Color.Black.copy(alpha = 0.78f),
                        iconColor = Color.Black
                    )
                )
            }

            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenQuickAdd,
                    label = {
                        Text(
                            text = "Quick Add",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = "Voice or manual",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Quick Add",
                            modifier = Modifier.size(ChipDefaults.IconSize)
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(
                        backgroundColor = WatchPalette.Surface,
                        contentColor = WatchPalette.TextPrimary,
                        secondaryContentColor = WatchPalette.TextSecondary,
                        iconColor = WatchPalette.Emerald
                    )
                )
            }

            item {
                val recCups = summary.recommendedWaterCups.roundToInt().coerceAtLeast(1)
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddWater()
                    },
                    label = {
                        Text(
                            text = "+1 Water Cup",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = "${summary.waterCups} / $recCups cups today",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = "Add Water",
                            modifier = Modifier.size(ChipDefaults.IconSize)
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(
                        backgroundColor = WatchPalette.WaterDark,
                        contentColor = WatchPalette.TextPrimary,
                        secondaryContentColor = WatchPalette.Water,
                        iconColor = WatchPalette.Water
                    )
                )
            }

            item {
                val statusLabel = when {
                    uiState.isSyncing -> "Syncing..."
                    uiState.pendingCount > 0 -> "${uiState.pendingCount} pending • Sync"
                    !uiState.isPhoneConnected -> "Phone offline"
                    !uiState.hasSyncedOnce -> "Tap to sync"
                    else -> "Synced"
                }
                CompactChip(
                    onClick = onRequestSync,
                    label = {
                        Text(
                            text = statusLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = if (uiState.isPhoneConnected) {
                                Icons.Default.Sync
                            } else {
                                Icons.Default.CloudOff
                            },
                            contentDescription = "Sync status",
                            modifier = Modifier.size(ChipDefaults.SmallIconSize)
                        )
                    },
                    colors = ChipDefaults.secondaryChipColors(
                        backgroundColor = WatchPalette.Surface,
                        contentColor = if (uiState.pendingCount > 0) {
                            WatchPalette.Fat
                        } else {
                            WatchPalette.TextSecondary
                        },
                        iconColor = if (uiState.pendingCount > 0) {
                            WatchPalette.Fat
                        } else if (uiState.isPhoneConnected) {
                            WatchPalette.Emerald
                        } else {
                            WatchPalette.TextSecondary
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun CalorieRingSummary(
    consumed: Int,
    remaining: Int,
    recommended: Int,
    proteinGrams: Double,
    carbsGrams: Double,
    fatGrams: Double
) {
    val hasGoal = recommended > 0
    val isOverGoal = hasGoal && remaining < 0
    val progress = if (hasGoal) {
        (consumed.toFloat() / recommended.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val ringColor = if (isOverGoal) WatchPalette.Red else WatchPalette.Emerald

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier.size(112.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 8.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = WatchPalette.Track,
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                if (progress > 0f) {
                    drawArc(
                        color = ringColor,
                        startAngle = 140f,
                        sweepAngle = 260f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (hasGoal) {
                        if (isOverGoal) "+${-remaining}" else "$remaining"
                    } else {
                        "$consumed"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOverGoal) WatchPalette.Red else WatchPalette.TextPrimary
                )
                Text(
                    text = if (hasGoal) {
                        if (isOverGoal) "kcal over" else "kcal left"
                    } else {
                        "kcal today"
                    },
                    style = MaterialTheme.typography.caption3,
                    color = WatchPalette.TextSecondary
                )
                if (hasGoal) {
                    Text(
                        text = "$consumed / $recommended",
                        fontSize = 10.sp,
                        color = WatchPalette.TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MacroPill(label = "P", grams = proteinGrams, tint = WatchPalette.Protein)
            MacroPill(label = "C", grams = carbsGrams, tint = WatchPalette.Carbs)
            MacroPill(label = "F", grams = fatGrams, tint = WatchPalette.Fat)
        }
    }
}

@Composable
private fun MacroPill(
    label: String,
    grams: Double,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WatchPalette.Surface)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = tint
        )
        Text(
            text = "${grams.roundToInt()}g",
            fontSize = 10.sp,
            color = WatchPalette.TextPrimary
        )
    }
}
