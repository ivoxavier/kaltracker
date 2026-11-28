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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataAnalysisPage(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateAverageCalories: () -> Unit,
    onNavigateGraphs: () -> Unit,
    onNavigateBodyMeasures: () -> Unit,
    onNavigateAiAgent: () -> Unit,
    onNavigateOnlineSources: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    var showNoAgentDialog by remember { mutableStateOf(false) }

    val isAnyAgentActive = appSettings.is_agent_gemini_enabled ||
        appSettings.is_agent_chatgpt_enabled ||
        appSettings.is_agent_claude_enabled

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Data Analysis", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionTitle("INGESTIONS")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                Column {
                    AnalysisRowItem(
                        title = "Average Calories Consumption",
                        subtitle = "Monthly calorie intake overview",
                        assetIcon = "average_icon.svg",
                        onClick = onNavigateAverageCalories
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                    AnalysisRowItem(
                        title = "Charts",
                        subtitle = "Weight progress and Nutri-Score distribution",
                        assetIcon = "graphs_icon.svg",
                        onClick = onNavigateGraphs
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            SectionTitle("BODY MEASUREMENTS")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                AnalysisRowItem(
                    title = "Indexes",
                    subtitle = "BMI, ideal weight and blood pressure",
                    assetIcon = "body_icon.svg",
                    onClick = onNavigateBodyMeasures
                )
            }

            Spacer(Modifier.height(6.dp))
            SectionTitle("AGENT ANALYSIS")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                AnalysisRowItem(
                    title = "Ask Your Agent",
                    subtitle = if (isAnyAgentActive) "AI-powered nutrition insights" else "Not configured — tap to set up",
                    subtitleColor = if (isAnyAgentActive) style.secondaryLabelColor else style.fatColor,
                    assetIcon = "ai-agent_icon.svg",
                    onClick = {
                        if (isAnyAgentActive) onNavigateAiAgent() else showNoAgentDialog = true
                    }
                )
            }
        }
    }

    if (showNoAgentDialog) {
        AlertDialog(
            onDismissRequest = { showNoAgentDialog = false },
            containerColor = style.shapeColor,
            title = { Text("Agent Not Configured", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Please activate and configure at least one AI Agent in the API settings before using this feature.",
                        color = style.labelColor
                    )
                    Button(
                        onClick = {
                            showNoAgentDialog = false
                            onNavigateOnlineSources()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                    ) {
                        Text("Open Online Sources", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { showNoAgentDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close", color = style.labelColor)
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    val style = LocalAppStyle.current
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = style.secondaryLabelColor,
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
private fun AnalysisRowItem(
    title: String,
    subtitle: String,
    assetIcon: String,
    subtitleColor: Color = LocalAppStyle.current.secondaryLabelColor,
    onClick: () -> Unit
) {
    val style = LocalAppStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(style.textInputShapeColor),
            contentAlignment = Alignment.Center
        ) {
            SvgAssetIcon(assetFileName = assetIcon, contentDescription = title, modifier = Modifier.size(26.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = style.labelColor)
            Text(subtitle, fontSize = 12.sp, color = subtitleColor)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
    }
}
