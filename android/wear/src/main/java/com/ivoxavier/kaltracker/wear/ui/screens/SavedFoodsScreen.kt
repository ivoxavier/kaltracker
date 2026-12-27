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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.input.RemoteInputIntentHelper
import com.ivoxavier.kaltracker.wear.R
import com.ivoxavier.kaltracker.wear.ui.SavedFoodUiItem
import com.ivoxavier.kaltracker.wear.ui.WatchPalette
import java.util.Locale

private const val KEY_SEARCH_QUERY = "search_food_query"
private val FoodRowShape = RoundedCornerShape(26.dp)

@Composable
fun SavedFoodsScreen(
    foods: List<SavedFoodUiItem>,
    isSyncing: Boolean,
    onFoodSelected: (foodId: Int) -> Unit,
    onOpenQuickAdd: () -> Unit,
    onRequestSync: () -> Unit
) {
    val listState = rememberLazyListState()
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
            val query = searchQuery.lowercase(Locale.getDefault())
            foods.filter { it.searchKey.contains(query) }
        }
    }

    WatchScreenScaffold(listState = listState) {
        WatchLazyColumn(
            listState = listState,
            verticalSpacing = 6.dp
        ) {
            item(key = "header", contentType = "header") {
                ListHeader {
                    Text(
                        text = "My Foods",
                        color = WatchPalette.TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (foods.isNotEmpty()) {
                item(key = "search", contentType = "search") {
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
                                    painter = painterResource(R.drawable.ic_wear_search),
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
                                    painter = painterResource(R.drawable.ic_wear_close),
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
                item(key = "empty_message", contentType = "empty_message") {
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
                item(key = "sync_now", contentType = "empty_action") {
                    CompactChip(
                        onClick = onRequestSync,
                        label = { Text(if (isSyncing) "Syncing..." else "Sync now") },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_wear_sync),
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
                item(key = "quick_add", contentType = "empty_action") {
                    CompactChip(
                        onClick = onOpenQuickAdd,
                        label = { Text("Quick Add") },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_wear_add_circle),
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
                items(
                    items = filteredFoods,
                    key = { it.id },
                    contentType = { "food_row" }
                ) { item ->
                    SavedFoodRow(
                        item = item,
                        onClick = { onFoodSelected(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedFoodRow(
    item: SavedFoodUiItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(FoodRowShape)
            .background(WatchPalette.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(item.gradeColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.gradeText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.button,
                color = WatchPalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.caloriesText,
                style = MaterialTheme.typography.caption2,
                color = WatchPalette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
