/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.screens.plugins.BarCodeReader
import com.ivoxavier.kaltracker.ui.screens.plugins.ManualCodeSearch
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ScanViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanPage(
    mainViewModel: MainViewModel,
    scanViewModel: ScanViewModel,
    onBack: () -> Unit,
    onConfirmNavigateSetFood: () -> Unit
) {
    val style = LocalAppStyle.current
    val state by scanViewModel.uiState.collectAsState()
    val logicalFields by mainViewModel.logicalFields.collectAsState()

    val headerTitle = if (state.showResult) {
        when {
            state.noInternet -> "No Internet"
            state.isCodeEmpty -> "Not Found"
            else -> "Product Found"
        }
    } else {
        if (state.currentTab == 0) "Reading Bar Code..." else "Manual search"
    }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text(headerTitle, color = style.labelColor, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                    }
                },
                actions = {
                    if (!state.showResult) {
                        IconButton(onClick = { scanViewModel.setTab(if (state.currentTab == 0) 1 else 0) }) {
                            Icon(
                                imageVector = if (state.currentTab == 0) Icons.Default.Search else Icons.Default.CameraAlt,
                                contentDescription = if (state.currentTab == 0) "Manual" else "Camera",
                                tint = style.labelColor
                            )
                        }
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
            if (!state.showResult) {
                if (state.currentTab == 0) {
                    BarCodeReader(
                        isReading = !state.showResult && state.currentTab == 0,
                        errorMessage = state.scannerError,
                        onBarcodeScanned = { code ->
                            scanViewModel.processBarcode(code) { product ->
                                mainViewModel.selectScannedProduct(product)
                            }
                        },
                        onScannerError = { scanViewModel.setScannerError(it) },
                        onSwitchToManual = { scanViewModel.setTab(1) }
                    )
                } else {
                    ManualCodeSearch(
                        onSearchBarcode = { code ->
                            scanViewModel.processBarcode(code) { product ->
                                mainViewModel.selectScannedProduct(product)
                            }
                        }
                    )
                }
            } else {
                // Result view
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = style.confirmButtonColor)
                    } else if (!state.isCodeEmpty && !state.noInternet) {
                        val productImageUrl = state.foundProduct?.image_url.orEmpty()
                        val productQuantity = state.foundProduct?.quantity.orEmpty()
                        val ingestion = logicalFields.ingestion

                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .then(
                                    if (productImageUrl.isNotEmpty()) {
                                        Modifier.border(1.dp, LomiriColors.ash, RoundedCornerShape(10.dp))
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (productImageUrl.isNotEmpty()) {
                                AsyncImage(
                                    model = productImageUrl,
                                    contentDescription = ingestion.product_name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(6.dp)
                                )
                            } else {
                                SvgAssetIcon(
                                    assetFileName = "apple-fruit-svgrepo-com.svg",
                                    contentDescription = null,
                                    modifier = Modifier.size(110.dp)
                                )
                            }
                        }

                        Text(
                            text = ingestion.product_name.ifBlank { "Unknown Product Name" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = style.labelColor,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = productQuantity.ifBlank { "N/A" },
                            color = LomiriColors.ash,
                            fontSize = 14.sp
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🔥 ${ingestion.cal} kcal", color = style.labelColor)
                            Text("🥩 ${ingestion.protein.roundToInt()}g", color = style.labelColor)
                            Text("🌾 ${ingestion.carbo.roundToInt()}g", color = style.labelColor)
                        }

                        Text(
                            text = "Code: ${state.bar_code_founded}",
                            color = LomiriColors.ash,
                            fontSize = 12.sp
                        )
                    }

                    if (state.noInternet) {
                        Text(
                            text = "Please check your internet connection and try again.",
                            color = LomiriColors.red,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (state.isCodeEmpty && !state.noInternet) {
                        Text(
                            text = "Product not in OpenFoodFacts database.\nYou can enter the details manually.",
                            color = style.labelColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    if (!state.noInternet && !state.isCodeEmpty && !state.isLoading) {
                        Button(
                            onClick = {
                                scanViewModel.resetScanner()
                                onConfirmNavigateSetFood()
                            },
                            modifier = Modifier.fillMaxWidth(0.85f),
                            colors = ButtonDefaults.buttonColors(containerColor = LomiriColors.green)
                        ) {
                            Text("Confirm & Next", color = Color.White)
                        }
                    }

                    if (state.isCodeEmpty || state.noInternet) {
                        Button(
                            onClick = {
                                scanViewModel.resetScanner()
                                onBack()
                            },
                            modifier = Modifier.fillMaxWidth(0.85f),
                            colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                        ) {
                            Text("Enter Manually", color = Color.White)
                        }
                    }

                    if (!state.isLoading) {
                        TextButton(
                            onClick = { scanViewModel.resetScanner() },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            Text("Scan Again / Cancel", color = style.secondaryLabelColor)
                        }
                    }
                }
            }
        }
    }
}
