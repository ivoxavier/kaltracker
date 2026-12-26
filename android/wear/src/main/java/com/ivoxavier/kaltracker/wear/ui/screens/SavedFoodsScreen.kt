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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.AutoCenteringParams
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.scrollAway
import androidx.wear.input.RemoteInputIntentHelper
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import com.ivoxavier.kaltracker.wearsync.WearUserFood

private const val KEY_SEARCH_QUERY = "search_food_query"

@Composable
fun SavedFoodsScreen(
    foods: List<WearUserFood>,
    isSyncing: Boolean,
    onFoodSelected: (WearUserFood) -> Unit,
    onOpenQuickAdd: () -> Unit,
    onRequestSync: () -> Unit
) {
    val listState = rememberScalingLazyListState()
    var searchQuery by remember { mutableStateOf("") }

    val searchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = RemoteInput.getResultsFromIntent(result.data)
                ?.getCharSequence(KEY_SEARCH_QUERY)
                ?.toString()
                ?.trim()
                .orEmpty()
            searchQuery = text
        }
    }

    val filteredFoods = remember(foods, searchQuery) {
        if (searchQuery.isBlank()) {
            foods
        } else {
            foods.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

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
                        text = "My Foods",
                        color = WatchPalette.TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (foods.isNotEmpty()) {
                item {
                    if (searchQuery.isBlank()) {
                        CompactChip(
                            onClick = {
                                val remoteInputs = listOf(
                                    RemoteInput.Builder(KEY_SEARCH_QUERY)
                                        .setLabel("Search food")
                                        .build()
                                )
                                val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
                                RemoteInputIntentHelper.putRemoteInputsExtra(intent, remoteInputs)
                                searchLauncher.launch(intent)
                            },
                            label = { Text("Search") },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search foods",
                                    modifier = Modifier.size(ChipDefaults.SmallIconSize)
                                )
                            },
                            colors = ChipDefaults.secondaryChipColors(
                                backgroundColor = WatchPalette.SurfaceElevated,
                                contentColor = WatchPalette.TextPrimary
                            )
                        )
                    } else {
                        CompactChip(
                            onClick = { searchQuery = "" },
                            label = {
                                Text(
                                    text = "\"$searchQuery\"",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(ChipDefaults.SmallIconSize)
                                )
                            },
                            colors = ChipDefaults.secondaryChipColors(
                                backgroundColor = WatchPalette.EmeraldDark,
                                contentColor = WatchPalette.TextPrimary,
                                iconColor = WatchPalette.Emerald
                            )
                        )
                    }
                }
            }

            if (filteredFoods.isEmpty()) {
                item {
                    Text(
                        text = if (foods.isEmpty()) {
                            "No foods synced yet.\nOpen KalTracker on your phone or use Quick Add."
                        } else {
                            "No matches for \"$searchQuery\"."
                        },
                        style = MaterialTheme.typography.body2,
                        color = WatchPalette.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                item {
                    CompactChip(
                        onClick = onRequestSync,
                        label = { Text(if (isSyncing) "Syncing..." else "Sync now") },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync",
                                modifier = Modifier.size(ChipDefaults.SmallIconSize)
                            )
                        },
                        colors = ChipDefaults.secondaryChipColors(
                            backgroundColor = WatchPalette.Surface,
                            contentColor = WatchPalette.Emerald
                        )
                    )
                }
                item {
                    CompactChip(
                        onClick = onOpenQuickAdd,
                        label = { Text("Quick Add") },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AddCircle,
                                contentDescription = "Quick Add",
                                modifier = Modifier.size(ChipDefaults.SmallIconSize)
                            )
                        },
                        colors = ChipDefaults.primaryChipColors(
                            backgroundColor = WatchPalette.Emerald,
                            contentColor = Color.Black
                        )
                    )
                }
            } else {
                items(filteredFoods, key = { "${it.id}_${it.name}" }) { food ->
                    Chip(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onFoodSelected(food) },
                        label = {
                            Text(
                                text = food.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        secondaryLabel = {
                            Text(
                                text = "${food.calories} kcal",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(WatchPalette.nutriscoreColor(food.nutriscore)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = food.nutriscore.uppercase().take(1),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        },
                        colors = ChipDefaults.secondaryChipColors(
                            backgroundColor = WatchPalette.Surface,
                            contentColor = WatchPalette.TextPrimary,
                            secondaryContentColor = WatchPalette.TextSecondary
                        )
                    )
                }
            }
        }
    }
}
