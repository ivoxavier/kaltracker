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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Checkbox
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.ToggleChip
import androidx.wear.compose.material.ToggleChipDefaults
import androidx.wear.input.RemoteInputIntentHelper
import com.ivoxavier.kaltracker.wear.R
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import com.ivoxavier.kaltracker.wearsync.WearMealTypes

private const val KEY_FOOD_NAME = "quick_add_food_name"
private const val KEY_FOOD_CALORIES = "quick_add_food_calories"

private val CalorieCardShape = RoundedCornerShape(18.dp)
private val CaloriePillShape = RoundedCornerShape(10.dp)

@Composable
fun QuickAddScreen(
    onConfirm: (name: String, calories: Int, mealType: Int, saveToMyFoods: Boolean) -> Unit
) {
    val listState = rememberLazyListState()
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

    WatchScreenScaffold(listState = listState) {
        WatchLazyColumn(
            listState = listState,
            verticalSpacing = 6.dp
        ) {
            item(key = "header", contentType = "header") {
                ListHeader {
                    Text(
                        text = "Quick Add",
                        color = WatchPalette.TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item(key = "food_name", contentType = "chip") {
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
                            painter = painterResource(R.drawable.ic_wear_mic),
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

            item(key = "calories_card", contentType = "calories_card") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WatchPalette.Surface, CalorieCardShape)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CaloriePillShape)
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

            item(key = "meals", contentType = "meals") {
                MealSelectorGrid(
                    selectedMeal = selectedMeal,
                    onMealSelected = { selectedMeal = it }
                )
            }

            item(key = "save_toggle", contentType = "toggle") {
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

            item(key = "confirm", contentType = "chip") {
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
private fun CalorieDeltaPill(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(CaloriePillShape)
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
