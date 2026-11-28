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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun DeleteByMonthPop(
    onDelete: (month: String, year: String) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppStyle.current
    var monthText by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }
    var confirmed by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = style.shapeColor,
        title = { Text("Enter Month & Year", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Confirm Operation With: YES", color = style.labelColor)
                OutlinedTextField(
                    value = monthText,
                    onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                    placeholder = { Text("Month From 1 to 12") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                    placeholder = { Text("Year") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ConfirmPicker(
                    selectedIndex = confirmed,
                    onSelectedIndexChanged = { confirmed = it }
                )
                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = style.errorLabelColor)
                }
                Button(
                    onClick = {
                        if (confirmed == 2 && monthText.isNotEmpty() && yearText.isNotEmpty()) {
                            val mInt = monthText.toIntOrNull() ?: 0
                            val formattedMonth = if (mInt in 1..9) "0$mInt" else monthText
                            onDismiss()
                            onDelete(formattedMonth, yearText)
                        } else {
                            errorMsg = "Wrong Answer, Try Again"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = style.deleteButtonColor)
                ) {
                    Text("Delete", color = Color.White)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel", color = style.labelColor)
                }
            }
        },
        confirmButton = {}
    )
}
