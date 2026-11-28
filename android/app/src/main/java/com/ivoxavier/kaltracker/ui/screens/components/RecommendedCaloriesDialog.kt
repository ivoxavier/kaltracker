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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors

@Composable
fun RecommendedCaloriesDialog(
    equationCalories: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppStyle.current
    var isManualEdit by remember { mutableStateOf(false) }
    var manualText by remember(equationCalories) { mutableStateOf(equationCalories.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = style.shapeColor,
        title = {
            Text(
                text = "Recommended Calories",
                color = style.labelColor,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$equationCalories Calories",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.labelColor,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Calculated Using St. Mifflin Jeor Equation",
                    fontSize = 13.sp,
                    color = style.secondaryLabelColor,
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = { isManualEdit = !isManualEdit }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Calories",
                        tint = style.actionButtonColor
                    )
                }
                if (isManualEdit) {
                    OutlinedTextField(
                        value = manualText,
                        onValueChange = { manualText = it.filter(Char::isDigit).take(5) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Button(
                    onClick = {
                        val finalVal = if (isManualEdit) {
                            manualText.toIntOrNull() ?: equationCalories
                        } else {
                            equationCalories
                        }
                        onConfirm(finalVal)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LomiriColors.green)
                ) {
                    Text("Confirm", color = Color.White)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back", color = style.labelColor)
                }
            }
        },
        confirmButton = {}
    )
}
