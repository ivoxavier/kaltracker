/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.plugins

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors

/**
 * Android counterpart of Ubuntu Touch's BarCodeReader.qml.
 * Uses Google & Android's standard barcode scanning API: Google Code Scanner (GmsBarcodeScanning / ML Kit),
 * providing native camera preview, torch control, and auto-zoom without requiring camera permissions.
 */
@Composable
fun BarCodeReader(
    isReading: Boolean,
    errorMessage: String?,
    onBarcodeScanned: (String) -> Unit,
    onScannerError: (String?) -> Unit,
    onSwitchToManual: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    val context = LocalContext.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var hasAutoLaunched by rememberSaveable { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }

    fun startGoogleCodeScanner() {
        if (isScanning) return
        isScanning = true
        onScannerError(null)
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_ITF
                )
                .enableAutoZoom()
                .build()

            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    isScanning = false
                    val raw = barcode.rawValue
                    if (!raw.isNullOrBlank()) {
                        onBarcodeScanned(raw)
                    } else {
                        onScannerError("Could not read barcode value. Please try again.")
                    }
                }
                .addOnCanceledListener {
                    isScanning = false
                    // User dismissed Google Code Scanner; keep scanner screen ready to re-launch
                }
                .addOnFailureListener { e ->
                    isScanning = false
                    onScannerError(e.localizedMessage ?: "Google Code Scanner unavailable. Use manual search.")
                }
        } catch (e: Exception) {
            isScanning = false
            onScannerError(e.localizedMessage ?: "Google Code Scanner unavailable. Use manual search.")
        }
    }

    LaunchedEffect(isReading, lifecycleState) {
        if (!isReading) {
            hasAutoLaunched = false
        } else if (!hasAutoLaunched && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
            hasAutoLaunched = true
            startGoogleCodeScanner()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121214)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Viewfinder frame mirroring BarCodeReader.qml's scan zone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .border(2.dp, style.confirmButtonColor, RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SvgAssetIcon(
                        assetFileName = "barcode_icon.svg",
                        contentDescription = "Barcode Scanner",
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Reading Bar Code...",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Powered by Google Code Scanner",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.sp
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    color = LomiriColors.orange,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { startGoogleCodeScanner() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = style.confirmButtonColor)
            ) {
                Text(
                    text = "Scan Barcode",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            OutlinedButton(
                onClick = onSwitchToManual,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Manual search",
                    color = Color.White,
                    fontSize = 15.sp
                )
            }
        }
    }
}
