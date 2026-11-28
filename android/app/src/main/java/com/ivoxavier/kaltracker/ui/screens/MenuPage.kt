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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.BuildConfig
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPage(
    onBack: () -> Unit,
    onNavigateUserProfile: () -> Unit,
    onNavigateDataAnalysis: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateOnlineSources: () -> Unit,
    onNavigateManageData: () -> Unit,
    onNavigateBackupRestore: () -> Unit,
    onNavigateThirdParty: () -> Unit
) {
    val style = LocalAppStyle.current

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Menu", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // App Logo + Name + Version pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(76.dp)
                ) {
                    SvgAssetIcon(assetFileName = "logo.svg", contentDescription = "KalTracker")
                }
                Text(
                    text = "KalTracker",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(style.textInputShapeColor)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Version ${BuildConfig.BUILD_VERSION}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = style.secondaryLabelColor
                    )
                }
            }

            MenuSectionLabel("USER")
            MenuCard {
                MenuRowItem(
                    title = "Your Profile",
                    subtitle = "Personal data and nutrition goals",
                    icon = Icons.Default.Person,
                    iconTint = style.confirmButtonColor,
                    onClick = onNavigateUserProfile
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                MenuRowItem(
                    title = "Data Analysis",
                    subtitle = "Graphs, BMI and body measures",
                    icon = Icons.Default.BarChart,
                    iconTint = style.confirmButtonColor,
                    onClick = onNavigateDataAnalysis
                )
            }

            Spacer(Modifier.height(4.dp))
            MenuSectionLabel("SETTINGS")
            MenuCard {
                MenuRowItem(
                    title = "App Settings",
                    subtitle = "Preferences, animations and features",
                    icon = Icons.Default.Settings,
                    iconTint = style.actionButtonColor,
                    onClick = onNavigateSettings
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                MenuRowItem(
                    title = "Online Sources",
                    subtitle = "Open Food Facts and external APIs",
                    icon = Icons.Default.Language,
                    iconTint = style.actionButtonColor,
                    onClick = onNavigateOnlineSources
                )
            }

            Spacer(Modifier.height(4.dp))
            MenuSectionLabel("STORAGE")
            MenuCard {
                MenuRowItem(
                    title = "Manage Data",
                    subtitle = "Clean old records and manage database",
                    icon = Icons.Default.Storage,
                    iconTint = style.fatColor,
                    onClick = onNavigateManageData
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                MenuRowItem(
                    title = "Backup & Restore Data",
                    subtitle = "Export or restore your local data",
                    icon = Icons.Default.Save,
                    iconTint = style.fatColor,
                    onClick = onNavigateBackupRestore
                )
            }

            Spacer(Modifier.height(4.dp))
            MenuSectionLabel("ABOUT")
            MenuCard {
                MenuRowItem(
                    title = "Third Party Software",
                    subtitle = "Open-source licenses and credits",
                    icon = Icons.Default.Code,
                    iconTint = style.secondaryLabelColor,
                    onClick = onNavigateThirdParty
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MenuSectionLabel(text: String) {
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
private fun MenuCard(content: @Composable () -> Unit) {
    val style = LocalAppStyle.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = style.shapeColor,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun MenuRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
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
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(style.textInputShapeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = style.labelColor)
            Text(subtitle, fontSize = 12.sp, color = style.secondaryLabelColor)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = style.secondaryLabelColor
        )
    }
}
