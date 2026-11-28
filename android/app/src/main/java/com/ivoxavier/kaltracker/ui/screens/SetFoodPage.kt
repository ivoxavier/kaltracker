/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ivoxavier.kaltracker.ui.screens.components.MessageDialog
import com.ivoxavier.kaltracker.ui.screens.components.StoreIngestionDialog
import com.ivoxavier.kaltracker.ui.screens.plugins.IngestionConfig
import com.ivoxavier.kaltracker.ui.screens.plugins.ProductDetails
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.FoodFlowViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetFoodPage(
    mainViewModel: MainViewModel,
    foodFlowViewModel: FoodFlowViewModel,
    onBack: () -> Unit,
    onDoneBackToHome: () -> Unit
) {
    val style = LocalAppStyle.current
    val logicalFields by mainViewModel.logicalFields.collectAsState()
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val ingestion = logicalFields.ingestion

    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    var selectedSizeIndex by remember { mutableIntStateOf(0) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }

    val portionValues = listOf(1.0, 0.50, 0.33, 0.25, 0.20, 0.17)

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (pagerState.currentPage == 0) "Set Your Ingestion" else "Product Details",
                        color = style.labelColor,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        foodFlowViewModel.saveSetFoodIngestion(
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
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Save", tint = style.confirmButtonColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = style.mainViewBackgroundColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Hero Header Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .height(92.dp),
                shape = RoundedCornerShape(16.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (ingestion.image_url.isEmpty()) style.actionButtonColor else style.textInputShapeColor
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ingestion.image_url.isEmpty()) {
                            Text(
                                text = ingestion.product_name.firstOrNull()?.uppercase() ?: "?",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        } else {
                            AsyncImage(
                                model = ingestion.image_url,
                                contentDescription = ingestion.product_name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ingestion.product_name.ifBlank { "Unknown Product Name" },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = style.labelColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (ingestion.quantity.isNotEmpty()) {
                            Text(
                                text = ingestion.quantity,
                                fontSize = 13.sp,
                                color = style.secondaryLabelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(style.textInputShapeColor)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${ingestion.cal_ingested} kcal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = style.caloriesOutColor
                        )
                    }
                }
            }

            // Segmented Tab Bar (Ingestion | Details)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(style.textInputShapeColor)
                    .padding(4.dp)
            ) {
                listOf("Ingestion", "Details").forEachIndexed { idx, title ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) style.shapeColor else Color.Transparent)
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontSize = 14.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) style.labelColor else style.secondaryLabelColor
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                if (page == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        IngestionConfig(
                            ingestion = ingestion,
                            selectedSizeIndex = selectedSizeIndex,
                            onSizeIndexChanged = { idx ->
                                selectedSizeIndex = idx
                                val sizeVal = portionValues.getOrElse(idx) { 0.17 }
                                mainViewModel.updateIngestionFields { it.copy(size_portions = sizeVal) }
                            },
                            onQuantityDecrease = {
                                if (ingestion.quantity_portions > 1) {
                                    mainViewModel.updateIngestionFields {
                                        it.copy(quantity_portions = it.quantity_portions - 1)
                                    }
                                }
                            },
                            onQuantityIncrease = {
                                mainViewModel.updateIngestionFields {
                                    it.copy(quantity_portions = it.quantity_portions + 1)
                                }
                            }
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ProductDetails(
                            ingestion = ingestion,
                            animationEnabled = appSettings.is_graphs_animation_enabled
                        )
                    }
                }
            }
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
