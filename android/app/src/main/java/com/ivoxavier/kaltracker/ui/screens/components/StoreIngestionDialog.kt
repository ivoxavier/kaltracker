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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun StoreIngestionDialog(
    msg: String = "Stored!",
    onContinueRegistering: () -> Unit,
    onDoneForNow: () -> Unit
) {
    val style = LocalAppStyle.current
    AlertDialog(
        onDismissRequest = onContinueRegistering,
        containerColor = style.shapeColor,
        title = {
            Text(text = msg, color = style.labelColor, fontWeight = FontWeight.SemiBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onContinueRegistering,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = style.actionButtonColor)
                ) {
                    Text("Continue registering...", color = Color.White)
                }
                OutlinedButton(
                    onClick = onDoneForNow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("It's ok for now", color = style.labelColor)
                }
            }
        },
        confirmButton = {}
    )
}
