/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.plugins

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.SizePicker
import com.ivoxavier.kaltracker.ui.screens.logicalFields.IngestionFields
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import java.util.Locale

@Composable
fun IngestionConfig(
    ingestion: IngestionFields,
    selectedSizeIndex: Int,
    onSizeIndexChanged: (Int) -> Unit,
    onQuantityDecrease: () -> Unit,
    onQuantityIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "NUTRITIONAL BREAKDOWN",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = style.secondaryLabelColor,
            modifier = Modifier.padding(start = 6.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp),
            shape = RoundedCornerShape(16.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MacroBreakdownColumn(
                    accent = style.fatColor,
                    value = String.format(Locale.US, "%.1fg", ingestion.fat_ingested),
                    label = "Fat",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(style.dividerColor)
                )
                MacroBreakdownColumn(
                    accent = style.carboColor,
                    value = String.format(Locale.US, "%.1fg", ingestion.carbo_ingested),
                    label = "Carbs",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(style.dividerColor)
                )
                MacroBreakdownColumn(
                    accent = style.proteinColor,
                    value = String.format(Locale.US, "%.1fg", ingestion.protein_ingested),
                    label = "Protein",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = "SIZE PORTION",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = style.secondaryLabelColor,
            modifier = Modifier.padding(start = 6.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
                SizePicker(
                    selectedIndex = selectedSizeIndex,
                    onSelectedIndexChanged = onSizeIndexChanged
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = "QUANTITY",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = style.secondaryLabelColor,
            modifier = Modifier.padding(start = 6.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            shape = RoundedCornerShape(16.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(style.textInputShapeColor)
                        .alpha(if (ingestion.quantity_portions > 1) 1f else 0.4f)
                        .clickable(enabled = ingestion.quantity_portions > 1, onClick = onQuantityDecrease),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease quantity",
                        tint = style.labelColor
                    )
                }

                Text(
                    text = ingestion.quantity_portions.toString(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(style.textInputShapeColor)
                        .clickable(onClick = onQuantityIncrease),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase quantity",
                        tint = style.confirmButtonColor
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroBreakdownColumn(
    accent: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent)
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = style.labelColor
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = style.secondaryLabelColor
        )
    }
}
