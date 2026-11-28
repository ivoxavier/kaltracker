/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.ListItemHeader
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ManageDataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineSourcesPage(
    mainViewModel: MainViewModel,
    manageDataViewModel: ManageDataViewModel,
    onBack: () -> Unit,
    onNavigateManageSubscription: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    var showAgentsDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Online Services", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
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
                .verticalScroll(rememberScrollState())
        ) {
            ListItemHeader(title = "Application Programming Interface")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SvgAssetIcon(
                    assetFileName = "mangifying_glass_barcodes.svg",
                    contentDescription = "OpenFoodFacts",
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("OpenFoodsFacts", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                    Text("Search For Barcode In openfoodsfacts", fontSize = 12.sp, color = style.secondaryLabelColor)
                }
                Switch(
                    checked = appSettings.is_api_openfoodsfacts_enabled,
                    onCheckedChange = { manageDataViewModel.setOpenFoodFactsEnabled(it) }
                )
            }

            ListItemHeader(title = "AI Agents")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAgentsDialog = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SvgAssetIcon(
                    assetFileName = "ai-agent_icon.svg",
                    contentDescription = "AI Agents",
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Agents Keys", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                    Text("Manage Your Agents Keys", fontSize = 12.sp, color = style.secondaryLabelColor)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
            }

            ListItemHeader(title = "Chat Support")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateManageSubscription)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SvgAssetIcon(
                    assetFileName = "chat-support_icon.svg",
                    contentDescription = "Chat Support",
                    modifier = Modifier.size(32.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("KalTracker Team", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                    Text("Talk To Our Team", fontSize = 12.sp, color = style.secondaryLabelColor)
                }
                Text(
                    text = if (appSettings.is_chat_support_enabled) "Active" else "Inactive",
                    color = if (appSettings.is_chat_support_enabled) style.confirmButtonColor else style.secondaryLabelColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
            }
        }
    }

    if (showAgentsDialog) {
        var geminiEnabled by remember { mutableStateOf(appSettings.is_agent_gemini_enabled) }
        var geminiModel by remember { mutableStateOf(appSettings.agent_gemini_model) }
        var geminiKey by remember { mutableStateOf(appSettings.agent_gemini_key) }

        AlertDialog(
            onDismissRequest = { showAgentsDialog = false },
            containerColor = style.shapeColor,
            title = { Text("Manage AI Agents", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gemini", color = style.labelColor, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Switch(checked = geminiEnabled, onCheckedChange = { geminiEnabled = it })
                    }
                    OutlinedTextField(
                        value = geminiModel,
                        onValueChange = { geminiModel = it },
                        placeholder = { Text("Model version (e.g. gemini-1.5-flash)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = geminiKey,
                        onValueChange = { geminiKey = it },
                        placeholder = { Text("Enter Gemini API Key") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            manageDataViewModel.saveGeminiAgentSettings(geminiEnabled, geminiModel, geminiKey)
                            showAgentsDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                    ) {
                        Text("Save", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { showAgentsDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel", color = style.labelColor)
                    }
                }
            },
            confirmButton = {}
        )
    }
}
