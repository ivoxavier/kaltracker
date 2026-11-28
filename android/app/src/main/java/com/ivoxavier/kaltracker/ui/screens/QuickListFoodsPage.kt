/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.KalTrackerFab
import com.ivoxavier.kaltracker.ui.screens.components.ListViewFoods
import com.ivoxavier.kaltracker.ui.screens.components.SlotMultiAddition
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.FoodFlowViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickListFoodsPage(
    mainViewModel: MainViewModel,
    foodFlowViewModel: FoodFlowViewModel,
    onBack: () -> Unit,
    onNavigateSetFood: () -> Unit,
    onNavigateQuickAddition: () -> Unit,
    onNavigateScan: () -> Unit
) {
    val style = LocalAppStyle.current
    val state by foodFlowViewModel.quickListState.collectAsState()
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val logicalFields by mainViewModel.logicalFields.collectAsState()
    val refreshTrigger by mainViewModel.dbRefreshTrigger.collectAsState()

    val isSearching = state.searchQuery.trim().isNotEmpty()

    LaunchedEffect(refreshTrigger) {
        foodFlowViewModel.loadUserFoods()
    }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { foodFlowViewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search foods...") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = style.secondaryLabelColor)
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { foodFlowViewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = style.mainViewBackgroundColor)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.filteredFoods.isNotEmpty()) {
                ListViewFoods(
                    foods = state.filteredFoods,
                    isSelectMode = state.isSelectMode,
                    selectedIds = state.selectedIds,
                    onFoodClick = { food ->
                        if (state.isSelectMode) {
                            foodFlowViewModel.toggleFoodSelection(food.id)
                        } else {
                            mainViewModel.selectFoodForSetFood(food)
                            onNavigateSetFood()
                        }
                    },
                    onFoodLongClick = { food ->
                        foodFlowViewModel.toggleSelectMode(food.id)
                    }
                )
            } else {
                // Empty state
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(style.textInputShapeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSearching) Icons.Default.Search else Icons.Default.Inbox,
                            contentDescription = null,
                            tint = style.secondaryLabelColor,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Text(
                        text = if (isSearching) "No results for \"${state.searchQuery.trim()}\"" else "No foods registered yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = style.labelColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isSearching) {
                            "You can add it as a new product right away."
                        } else {
                            "Tap the buttons below to add a food manually or scan a barcode."
                        },
                        fontSize = 14.sp,
                        color = style.secondaryLabelColor,
                        textAlign = TextAlign.Center
                    )
                    if (isSearching) {
                        Button(
                            onClick = {
                                mainViewModel.updateIngestionFields {
                                    it.copy(product_name = state.searchQuery.trim())
                                }
                                onNavigateQuickAddition()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = style.confirmButtonColor)
                        ) {
                            Text("Add \"${state.searchQuery.trim()}\"", color = Color.White)
                        }
                    }
                }
            }

            // Multi-addition confirmation bar
            AnimatedVisibility(
                visible = state.selectionCount > 0,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                SlotMultiAddition(
                    selectCountText = "Total item selected ${state.selectionCount}",
                    selectSumText = "${state.getCalSelection()} calories",
                    onConfirm = {
                        foodFlowViewModel.saveSelectedIngestions(
                            mealType = logicalFields.ingestion.meal_type,
                            date = logicalFields.application.date_utils.long_date,
                            onDone = {
                                mainViewModel.initDB()
                                onBack()
                            }
                        )
                    }
                )
            }

            // Floating Action Buttons (Barcode + Manual Apple)
            if (state.selectionCount == 0) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (appSettings.is_api_openfoodsfacts_enabled) {
                        KalTrackerFab(
                            assetIcon = "barcode_icon.svg",
                            contentDescription = "Scan Barcode",
                            onClick = onNavigateScan
                        )
                    }
                    KalTrackerFab(
                        assetIcon = "apple-fruit-svgrepo-com.svg",
                        contentDescription = "Quick Addition",
                        onClick = {
                            mainViewModel.updateIngestionFields {
                                it.copy(
                                    product_name = "",
                                    cal = 0,
                                    fat = 0.0,
                                    protein = 0.0,
                                    carbo = 0.0,
                                    nutriscore = "a"
                                )
                            }
                            onNavigateQuickAddition()
                        }
                    )
                }
            }
        }
    }
}
