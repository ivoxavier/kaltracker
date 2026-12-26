/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui.screens

import android.app.Activity
import android.app.RemoteInput
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import androidx.wear.compose.material.Checkbox
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.scrollAway
import androidx.wear.input.RemoteInputIntentHelper
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import com.ivoxavier.kaltracker.wearsync.WearMealTypes

private const val KEY_FOOD_NAME = "quick_add_food_name"
private const val KEY_FOOD_CALORIES = "quick_add_food_calories"

@Composable
fun QuickAddScreen(
    onConfirm: (name: String, calories: Int, mealType: Int, saveToMyFoods: Boolean) -> Unit
) {
    val listState = rememberScalingLazyListState()
    val haptic = LocalHapticFeedback.current

    var foodName by remember { mutableStateOf("") }
    var calories by remember { mutableIntStateOf(150) }
    var selectedMeal by remember { mutableIntStateOf(WearMealTypes.defaultForTime()) }
    var saveToMyFoods by remember { mutableStateOf(true) }

    val nameLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = RemoteInput.getResultsFromIntent(result.data)
                ?.getCharSequence(KEY_FOOD_NAME)
                ?.toString()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                foodName = spoken
            }
        }
    }

    val caloriesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val raw = RemoteInput.getResultsFromIntent(result.data)
                ?.getCharSequence(KEY_FOOD_CALORIES)
                ?.toString()
                ?.filter { it.isDigit() }
            val parsed = raw?.toIntOrNull()
            if (parsed != null && parsed in 1..10000) {
                calories = parsed
            }
        }
    }

    val canSave = foodName.trim().isNotEmpty() && calories > 0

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
                ListHeader {
                    Text(
                        text = "Quick Add",
                        color = WatchPalette.TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val remoteInputs = listOf(
                            RemoteInput.Builder(KEY_FOOD_NAME)
                                .setLabel("Food name")
                                .build()
                        )
                        val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
                        RemoteInputIntentHelper.putRemoteInputsExtra(intent, remoteInputs)
                        nameLauncher.launch(intent)
                    },
                    label = {
                        Text(
                            text = foodName.ifBlank { "Tap to speak food" },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = if (foodName.isBlank()) "Voice or keyboard" else "Tap to edit",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Dictate food name",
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WatchPalette.Surface)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val remoteInputs = listOf(
                                    RemoteInput.Builder(KEY_FOOD_CALORIES)
                                        .setLabel("Calories (kcal)")
                                        .build()
                                )
                                val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
                                RemoteInputIntentHelper.putRemoteInputsExtra(intent, remoteInputs)
                                caloriesLauncher.launch(intent)
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$calories kcal",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WatchPalette.Emerald
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CalorieDeltaPill("-50", Modifier.weight(1f)) {
                            calories = (calories - 50).coerceAtLeast(10)
                        }
                        CalorieDeltaPill("-10", Modifier.weight(1f)) {
                            calories = (calories - 10).coerceAtLeast(10)
                        }
                        CalorieDeltaPill("+10", Modifier.weight(1f)) {
                            calories = (calories + 10).coerceAtMost(5000)
                        }
                        CalorieDeltaPill("+50", Modifier.weight(1f)) {
                            calories = (calories + 50).coerceAtMost(5000)
                        }
                    }
                }
            }

            item {
                MealSelectorGrid(
                    selectedMeal = selectedMeal,
                    onMealSelected = { selectedMeal = it }
                )
            }

            item {
                ToggleChip(
                    modifier = Modifier.fillMaxWidth(),
                    checked = saveToMyFoods,
                    onCheckedChange = { saveToMyFoods = it },
                    label = {
                        Text(
                            text = "Save to My Foods",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    toggleControl = {
                        Checkbox(checked = saveToMyFoods)
                    },
                    colors = ToggleChipDefaults.toggleChipColors(
                        checkedStartBackgroundColor = WatchPalette.Surface,
                        checkedEndBackgroundColor = WatchPalette.EmeraldDark,
                        uncheckedStartBackgroundColor = WatchPalette.Surface,
                        uncheckedEndBackgroundColor = WatchPalette.Surface
                    )
                )
            }

            item {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSave,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm(foodName.trim(), calories, selectedMeal, saveToMyFoods)
                    },
                    label = {
                        Text(
                            text = "Log Food",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Check,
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
private fun CalorieDeltaPill(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WatchPalette.SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = WatchPalette.TextPrimary
        )
    }
}
