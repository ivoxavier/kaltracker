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
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.ConfirmDeleteDialog
import com.ivoxavier.kaltracker.ui.screens.components.DeleteByMonthPop
import com.ivoxavier.kaltracker.ui.screens.components.OperationResultPopOver
import com.ivoxavier.kaltracker.ui.screens.components.RemoveRecordsDialog
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ManageDataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageDataPage(
    mainViewModel: MainViewModel,
    manageDataViewModel: ManageDataViewModel,
    onBack: () -> Unit,
    onNavigateDeleteTodayIngestion: () -> Unit,
    onNavigateManageUserFoods: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()

    var removeRecordsType by remember { mutableStateOf<String?>(null) }
    var showMonthYearDialog by remember { mutableStateOf(false) }
    var confirmDialogState by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var showSuccessPop by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Manage Data", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "INGESTIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.secondaryLabelColor,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = style.shapeColor,
                    shadowElevation = 2.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { manageDataViewModel.setAutoCleaning(!appSettings.is_auto_cleaning) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            LeadingBadgeIcon(Icons.Default.Schedule, style.actionButtonColor)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto Delete Ingestions", fontWeight = FontWeight.SemiBold, color = style.labelColor)
                                Text("Deletes all previous year ingestions", fontSize = 12.sp, color = style.secondaryLabelColor)
                            }
                            Switch(
                                checked = appSettings.is_auto_cleaning,
                                onCheckedChange = { manageDataViewModel.setAutoCleaning(it) }
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                        ManageNavRow(
                            title = "From a Month & To Year",
                            subtitle = "Remove ingestions by date range",
                            icon = Icons.Default.CalendarMonth,
                            tint = style.fatColor,
                            onClick = { showMonthYearDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                        ManageNavRow(
                            title = "Specific Today's Ingestion",
                            subtitle = "Pick individual items to remove",
                            icon = Icons.AutoMirrored.Filled.List,
                            tint = style.fatColor,
                            onClick = onNavigateDeleteTodayIngestion
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "USER FOODS LIST",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.secondaryLabelColor,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = style.shapeColor,
                    shadowElevation = 2.dp
                ) {
                    ManageNavRow(
                        title = "User Created Foods List",
                        subtitle = "Edit or delete your custom foods",
                        icon = Icons.Default.Description,
                        tint = style.confirmButtonColor,
                        onClick = onNavigateManageUserFoods
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "CLEAR RECORDS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.deleteButtonColor,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = style.shapeColor,
                    shadowElevation = 2.dp
                ) {
                    Column {
                        DangerDeleteRow(
                            title = "Today's Ingestions",
                            subtitle = "Clear all meals logged today",
                            onDeleteClick = { removeRecordsType = "today" }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                        DangerDeleteRow(
                            title = "All Ingestions",
                            subtitle = "Permanently remove entire history",
                            onDeleteClick = { removeRecordsType = "all" }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                        DangerDeleteRow(
                            title = "Water Records",
                            subtitle = "Clear all hydration history",
                            onDeleteClick = {
                                confirmDialogState = "Delete Water Records" to {
                                    manageDataViewModel.deleteAllWaterTracker {
                                        mainViewModel.initDB()
                                        showSuccessPop = true
                                    }
                                }
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                        DangerDeleteRow(
                            title = "Notes",
                            subtitle = "Delete all saved notes",
                            onDeleteClick = {
                                confirmDialogState = "Delete Notes" to {
                                    manageDataViewModel.deleteAllNotes {
                                        mainViewModel.initDB()
                                        showSuccessPop = true
                                    }
                                }
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = style.dividerColor)
                        DangerDeleteRow(
                            title = "Weight Tracker",
                            subtitle = "Delete all weight records",
                            onDeleteClick = {
                                confirmDialogState = "Delete Weight Tracker Records" to {
                                    manageDataViewModel.deleteAllWeightTracker {
                                        mainViewModel.initDB()
                                        showSuccessPop = true
                                    }
                                }
                            }
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
            }

            if (showSuccessPop) {
                OperationResultPopOver(
                    onDismiss = { showSuccessPop = false },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }

    removeRecordsType?.let { type ->
        RemoveRecordsDialog(
            msg = type,
            onConfirmDelete = {
                if (type == "today") {
                    manageDataViewModel.deleteTodayIngestions {
                        mainViewModel.initDB()
                        showSuccessPop = true
                    }
                } else {
                    manageDataViewModel.deleteAllIngestions {
                        mainViewModel.initDB()
                        showSuccessPop = true
                    }
                }
            },
            onDismiss = { removeRecordsType = null }
        )
    }

    if (showMonthYearDialog) {
        DeleteByMonthPop(
            onDelete = { month, year ->
                manageDataViewModel.deleteMonthYearIngestion(month, year) {
                    mainViewModel.initDB()
                    showSuccessPop = true
                }
            },
            onDismiss = { showMonthYearDialog = false }
        )
    }

    confirmDialogState?.let { (title, action) ->
        ConfirmDeleteDialog(
            title = title,
            onConfirm = action,
            onDismiss = { confirmDialogState = null }
        )
    }
}

@Composable
private fun LeadingBadgeIcon(icon: ImageVector, tint: Color) {
    val style = LocalAppStyle.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(style.textInputShapeColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun ManageNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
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
        LeadingBadgeIcon(icon, tint)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = style.labelColor)
            Text(subtitle, fontSize = 12.sp, color = style.secondaryLabelColor)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
    }
}

@Composable
private fun DangerDeleteRow(
    title: String,
    subtitle: String,
    onDeleteClick: () -> Unit
) {
    val style = LocalAppStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = style.labelColor)
            Text(subtitle, fontSize = 12.sp, color = style.secondaryLabelColor)
        }
        Button(
            onClick = onDeleteClick,
            colors = ButtonDefaults.buttonColors(containerColor = style.deleteButtonColor),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Delete", color = Color.White, fontSize = 13.sp)
        }
    }
}
