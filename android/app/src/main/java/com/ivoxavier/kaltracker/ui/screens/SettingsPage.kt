/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.screens.components.ListItemHeader
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ManageDataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(
    mainViewModel: MainViewModel,
    manageDataViewModel: ManageDataViewModel,
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("App Settings", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
            ListItemHeader(title = "Notifications")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Streams:", color = style.labelColor, modifier = Modifier.weight(1f))
                Switch(
                    checked = appSettings.is_streams_enabled,
                    onCheckedChange = {
                        manageDataViewModel.toggleStreams(
                            currentEnabled = appSettings.is_streams_enabled,
                            isTokenSet = appSettings.is_token_set
                        )
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (appSettings.is_streams_enabled) 1f else 0.45f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(" Calories Consumption", color = style.labelColor, modifier = Modifier.weight(1f))
                Checkbox(
                    enabled = appSettings.is_streams_enabled,
                    checked = appSettings.stream_kcal_consumption,
                    onCheckedChange = { manageDataViewModel.setStreamKcalConsumption(it) }
                )
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (appSettings.is_streams_enabled) 1f else 0.45f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(" Days Without Registing", color = style.labelColor, modifier = Modifier.weight(1f))
                Checkbox(
                    enabled = appSettings.is_streams_enabled,
                    checked = appSettings.stream_days_without_reg,
                    onCheckedChange = { manageDataViewModel.setStreamDaysWithoutReg(it) }
                )
            }
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)

            ListItemHeader(title = "Charts")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Animation", color = style.labelColor, modifier = Modifier.weight(1f))
                Switch(
                    checked = appSettings.is_graphs_animation_enabled,
                    onCheckedChange = { manageDataViewModel.setGraphsAnimationEnabled(it) }
                )
            }
        }
    }
}
