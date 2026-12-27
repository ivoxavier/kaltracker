/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.ivoxavier.kaltracker.wear.R
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import com.ivoxavier.kaltracker.wearsync.WearMealTypes
import com.ivoxavier.kaltracker.wearsync.WearUserFood
import java.util.Locale
import kotlin.math.roundToInt

private val MealPillShape = RoundedCornerShape(14.dp)

@Composable
fun LogSavedFoodScreen(
    food: WearUserFood,
    onConfirm: (portions: Double, mealType: Int) -> Unit
) {
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current

    var portions by remember { mutableDoubleStateOf(1.0) }
    var selectedMeal by remember { mutableIntStateOf(WearMealTypes.defaultForTime()) }

    val totalCal = (food.calories * portions).roundToInt()
    val portionLabel = if (portions % 1.0 == 0.0) {
        "${portions.toInt()}×"
    } else {
        String.format(Locale.US, "%.1f×", portions)
    }

    WatchScreenScaffold(listState = listState) {
        WatchLazyColumn(
            listState = listState,
            verticalSpacing = 8.dp
        ) {
            item(key = "title", contentType = "title") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.title3,
                        fontWeight = FontWeight.SemiBold,
                        color = WatchPalette.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "$totalCal kcal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = WatchPalette.Emerald
                    )
                }
            }

            item(key = "portions", contentType = "portions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepCircleButton(
                        iconRes = R.drawable.ic_wear_remove,
                        contentDescription = "Decrease portion",
                        enabled = portions > 0.5,
                        onClick = { portions = (portions - 0.5).coerceAtLeast(0.5) }
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = portionLabel,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WatchPalette.TextPrimary
                        )
                        Text(
                            text = "Portion",
                            fontSize = 10.sp,
                            color = WatchPalette.TextSecondary
                        )
                    }
                    StepCircleButton(
                        iconRes = R.drawable.ic_tile_add,
                        contentDescription = "Increase portion",
                        enabled = portions < 6.0,
                        onClick = { portions = (portions + 0.5).coerceAtMost(6.0) }
                    )
                }
            }

            item(key = "meals", contentType = "meals") {
                MealSelectorGrid(
                    selectedMeal = selectedMeal,
                    onMealSelected = { selectedMeal = it }
                )
            }

            item(key = "confirm", contentType = "confirm") {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm(portions, selectedMeal)
                    },
                    label = {
                        Text(
                            text = "Log $totalCal kcal",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_wear_check),
                            contentDescription = "Log food",
                            modifier = Modifier.size(ChipDefaults.IconSize)
                        )
                    },
                    colors = ChipDefaults.primaryChipColors(
                        backgroundColor = WatchPalette.Emerald,
                        contentColor = Color.Black,
                        iconColor = Color.Black
                    )
                )
            }
        }
    }
}

@Composable
internal fun StepCircleButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                if (enabled) WatchPalette.SurfaceElevated else WatchPalette.Surface.copy(alpha = 0.4f)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = if (enabled) WatchPalette.TextPrimary else WatchPalette.TextSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun MealSelectorGrid(
    selectedMeal: Int,
    onMealSelected: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MealPill(
                mealType = WearMealTypes.BREAKFAST,
                selected = selectedMeal == WearMealTypes.BREAKFAST,
                onClick = { onMealSelected(WearMealTypes.BREAKFAST) },
                modifier = Modifier.weight(1f)
            )
            MealPill(
                mealType = WearMealTypes.LUNCH,
                selected = selectedMeal == WearMealTypes.LUNCH,
                onClick = { onMealSelected(WearMealTypes.LUNCH) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MealPill(
                mealType = WearMealTypes.DINNER,
                selected = selectedMeal == WearMealTypes.DINNER,
                onClick = { onMealSelected(WearMealTypes.DINNER) },
                modifier = Modifier.weight(1f)
            )
            MealPill(
                mealType = WearMealTypes.SNACKS,
                selected = selectedMeal == WearMealTypes.SNACKS,
                onClick = { onMealSelected(WearMealTypes.SNACKS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MealPill(
    mealType: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(MealPillShape)
            .background(if (selected) WatchPalette.Emerald else WatchPalette.Surface)
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = WearMealTypes.shortLabel(mealType),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.Black else WatchPalette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
