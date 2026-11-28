/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import kotlinx.coroutines.delay

@Composable
fun UpdateUserBloodPressureDialog(
    onPerformUpdate: () -> Unit,
    onFinished: () -> Unit
) {
    val style = LocalAppStyle.current

    LaunchedEffect(Unit) {
        onPerformUpdate()
        delay(1500L)
        onFinished()
    }

    AlertDialog(
        onDismissRequest = {},
        containerColor = style.shapeColor,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Updating Blood Pressure", color = style.labelColor)
                CircularProgressIndicator(color = style.confirmButtonColor)
            }
        },
        confirmButton = {}
    )
}
