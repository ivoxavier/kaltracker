/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui.screens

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.ivoxavier.kaltracker.wear.R
import com.ivoxavier.kaltracker.wear.ui.WatchHomeUiState
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import kotlin.math.roundToInt

private val MacroPillShape = RoundedCornerShape(10.dp)

@Composable
fun HomeScreen(
    uiState: WatchHomeUiState,
    onOpenSavedFoods: () -> Unit,
    onOpenQuickAdd: () -> Unit,
    onAddWater: () -> Unit,
    onRequestSync: () -> Unit
) {
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val summary = uiState.summary

    WatchScreenScaffold(listState = listState) {
        WatchLazyColumn(
            listState = listState,
            verticalSpacing = 6.dp
        ) {
            item(key = "summary_ring", contentType = "summary_ring") {
                CalorieRingSummary(
                    consumed = summary.caloriesConsumed,
                    remaining = summary.caloriesRemaining,
                    recommended = summary.recommendedCalories,
                    proteinGrams = summary.proteinGrams,
                    carbsGrams = summary.carbsGrams,
                    fatGrams = summary.fatGrams
                )
            }

            item(key = "my_foods", contentType = "action_chip") {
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
                            text = if (uiState.savedFoodsCount == 0) {
                                "Sync list from phone"
                            } else {
                                "${uiState.savedFoodsCount} saved"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_tile_foods),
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

            item(key = "quick_add", contentType = "action_chip") {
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
                            painter = painterResource(R.drawable.ic_wear_add_circle),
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

            item(key = "water", contentType = "action_chip") {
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
                            painter = painterResource(R.drawable.ic_tile_water),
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

            item(key = "sync_status", contentType = "sync_chip") {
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
                            painter = painterResource(
                                if (uiState.isPhoneConnected) {
                                    R.drawable.ic_wear_sync
                                } else {
                                    R.drawable.ic_wear_cloud_off
                                }
                            ),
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
            .padding(top = 2.dp, bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier.size(112.dp),
            contentAlignment = Alignment.Center
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val strokeWidth = 8.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)
                        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        val sweep = 260f * progress

                        onDrawBehind {
                            drawArc(
                                color = WatchPalette.Track,
                                startAngle = 140f,
                                sweepAngle = 260f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = stroke
                            )
                            if (sweep > 0f) {
                                drawArc(
                                    color = ringColor,
                                    startAngle = 140f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke
                                )
                            }
                        }
                    }
            )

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
            MacroPill(label = "P", grams = proteinGrams.roundToInt(), tint = WatchPalette.Protein)
            MacroPill(label = "C", grams = carbsGrams.roundToInt(), tint = WatchPalette.Carbs)
            MacroPill(label = "F", grams = fatGrams.roundToInt(), tint = WatchPalette.Fat)
        }
    }
}

@Composable
private fun MacroPill(
    label: String,
    grams: Int,
    tint: Color
) {
    Row(
        modifier = Modifier
            .background(WatchPalette.Surface, MacroPillShape)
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
            text = "${grams}g",
            fontSize = 10.sp,
            color = WatchPalette.TextPrimary
        )
    }
}
