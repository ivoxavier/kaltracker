/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.plugins

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.logicalFields.IngestionFields
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors

@Composable
fun ProductNameCalories(
    ingestion: IngestionFields,
    onProductNameChanged: (String) -> Unit,
    onCaloriesChanged: (Int) -> Unit,
    onNutriscoreChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    val nutriscoreOptions = listOf(
        "a" to "A: Very Good Nutritional Quality",
        "b" to "B: Good Nutritional Quality",
        "c" to "C: Average Nutritional Quality",
        "d" to "D: Poor Nutritional Quality",
        "e" to "E: Bad Nutritional Quality"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card 1: Product Name + Calories
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Product Name",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor
                )
                OutlinedTextField(
                    value = ingestion.product_name,
                    onValueChange = onProductNameChanged,
                    placeholder = { Text("e.g. Greek Yogurt, Banana...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = style.dividerColor)

                Text(
                    text = "Calories",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = if (ingestion.cal > 0) ingestion.cal.toString() else "",
                        onValueChange = { raw ->
                            val clean = raw.filter(Char::isDigit).take(5)
                            onCaloriesChanged(clean.toIntOrNull() ?: 0)
                        },
                        placeholder = { Text("0") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "kcal",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LomiriColors.ash
                    )
                }
            }
        }

        // Card 2: Nutri-Score Grade
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Nutriscore Grade",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor
                )
                nutriscoreOptions.forEach { (grade, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNutriscoreChanged(grade) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = ingestion.nutriscore.lowercase() == grade,
                            onClick = { onNutriscoreChanged(grade) }
                        )
                        Text(
                            text = label,
                            color = style.labelColor,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}
