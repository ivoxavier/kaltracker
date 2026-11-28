/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.screens.components.KalTrackerFab
import com.ivoxavier.kaltracker.ui.screens.components.MessageDialog
import com.ivoxavier.kaltracker.ui.screens.components.StoreIngestionDialog
import com.ivoxavier.kaltracker.ui.screens.plugins.ProductMacros
import com.ivoxavier.kaltracker.ui.screens.plugins.ProductNameCalories
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.viewmodel.FoodFlowViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAdditionPage(
    mainViewModel: MainViewModel,
    foodFlowViewModel: FoodFlowViewModel,
    onBack: () -> Unit,
    onDoneBackToHome: () -> Unit
) {
    val style = LocalAppStyle.current
    val logicalFields by mainViewModel.logicalFields.collectAsState()
    val ingestion = logicalFields.ingestion
    val pagerState = rememberPagerState(pageCount = { 2 })

    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }

    val isValid = ingestion.product_name.trim().isNotEmpty() && ingestion.cal > 0

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (pagerState.currentPage == 0) "Product Details" else "Product Macros",
                        color = style.labelColor,
                        fontWeight = FontWeight.SemiBold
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
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                if (page == 0) {
                    ProductNameCalories(
                        ingestion = ingestion,
                        onProductNameChanged = { name ->
                            mainViewModel.updateIngestionFields { it.copy(product_name = name) }
                        },
                        onCaloriesChanged = { cal ->
                            mainViewModel.updateIngestionFields { it.copy(cal = cal) }
                        },
                        onNutriscoreChanged = { grade ->
                            mainViewModel.updateIngestionFields { it.copy(nutriscore = grade) }
                        }
                    )
                } else {
                    ProductMacros(
                        ingestion = ingestion,
                        onFatChanged = { v -> mainViewModel.updateIngestionFields { it.copy(fat = v) } },
                        onProteinChanged = { v -> mainViewModel.updateIngestionFields { it.copy(protein = v) } },
                        onCarboChanged = { v -> mainViewModel.updateIngestionFields { it.copy(carbo = v) } }
                    )
                }
            }

            // Bottom page indicator pill
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LomiriColors.inkstone.copy(alpha = 0.55f))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(2) { idx ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (pagerState.currentPage == idx) Color.White else Color.White.copy(alpha = 0.4f))
                    )
                }
            }

            KalTrackerFab(
                imageVector = Icons.Default.Check,
                contentDescription = "Save Ingestion",
                enabled = isValid,
                onClick = {
                    foodFlowViewModel.saveQuickAddition(
                        ingestion = ingestion,
                        date = logicalFields.application.date_utils.long_date,
                        onResult = { ok ->
                            if (ok) {
                                mainViewModel.initDB()
                                showSuccessDialog = true
                            } else {
                                showErrorDialog = true
                            }
                        }
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 68.dp)
            )
        }
    }

    if (showSuccessDialog) {
        StoreIngestionDialog(
            msg = "Stored!",
            onContinueRegistering = {
                showSuccessDialog = false
                onBack()
            },
            onDoneForNow = {
                showSuccessDialog = false
                onDoneBackToHome()
            }
        )
    }

    if (showErrorDialog) {
        MessageDialog(
            msg = "Something went wrong. Please, restart the app and try again.",
            onDismiss = { showErrorDialog = false }
        )
    }
}
