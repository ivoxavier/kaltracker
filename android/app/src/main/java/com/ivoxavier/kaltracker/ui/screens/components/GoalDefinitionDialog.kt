/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun GoalDefinitionDialog(
    typeOfGoal: String,
    onConfirmPeriod: (Int) -> Unit,
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    var selectedPeriod by remember { mutableIntStateOf(0) }
    val options = listOf(
        1 to "0,5kg by week",
        2 to "1kg by week",
        3 to "3kg by month",
        4 to "4kg by month"
    )

    AlertDialog(
        onDismissRequest = onBack,
        containerColor = style.shapeColor,
        title = {
            Text(
                text = "Module your goal",
                color = style.labelColor,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "A healthy $typeOfGoal weight must be distributed among a safe period.",
                    color = style.labelColor,
                    fontSize = 15.sp
                )
                options.forEach { (level, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPeriod = level }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            color = style.labelColor,
                            modifier = Modifier.weight(1f)
                        )
                        RadioButton(
                            selected = selectedPeriod == level,
                            onClick = { selectedPeriod = level }
                        )
                    }
                }
                Button(
                    onClick = { onConfirmPeriod(selectedPeriod) },
                    enabled = selectedPeriod > 0,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = style.confirmButtonColor)
                ) {
                    Text("Confirm", color = Color.White)
                }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back", color = style.labelColor)
                }
            }
        },
        confirmButton = {}
    )
}
