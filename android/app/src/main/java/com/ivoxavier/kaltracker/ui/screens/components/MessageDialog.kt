/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun MessageDialog(
    msg: String,
    onDismiss: () -> Unit
) {
    val style = LocalAppStyle.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = style.shapeColor,
        text = {
            Text(
                text = msg,
                color = style.labelColor,
                fontSize = 16.sp
            )
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back", color = style.labelColor)
            }
        }
    )
}
