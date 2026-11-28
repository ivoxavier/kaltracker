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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.MessageDialog
import com.ivoxavier.kaltracker.ui.screens.components.SlotBackupRestore
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ManageDataViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestorePage(
    mainViewModel: MainViewModel,
    manageDataViewModel: ManageDataViewModel,
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    val dialogMsg by manageDataViewModel.backupDialogMessage.collectAsState()

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Backup & Restore Data", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(style.actionButtonColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    tint = style.actionButtonColor,
                    modifier = Modifier.size(48.dp)
                )
            }

            Text(
                text = "Keep your data safe",
                fontWeight = FontWeight.Light,
                fontSize = 22.sp,
                color = style.labelColor
            )

            SlotBackupRestore(
                assetIcon = "export_icon.svg",
                slotLabel = "Export Data",
                slotPathLabel = manageDataViewModel.getDisplayExportPath(),
                onClick = { manageDataViewModel.exportData() }
            )

            SlotBackupRestore(
                assetIcon = "import_icon.svg",
                slotLabel = "Import Data",
                slotPathLabel = manageDataViewModel.getDisplayImportPath(),
                onClick = {
                    manageDataViewModel.verifyAndImportData {
                        mainViewModel.initDB()
                    }
                }
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Importing Requirements",
                    fontWeight = FontWeight.SemiBold,
                    color = LomiriColors.ash
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = style.shapeColor
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = LomiriColors.ash)
                        Text(
                            text = "Place the files from the ExportData folder into the Import path before restoring.",
                            fontSize = 13.sp,
                            color = style.labelColor
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    dialogMsg?.let { msg ->
        MessageDialog(msg = msg, onDismiss = { manageDataViewModel.dismissBackupDialog() })
    }
}
