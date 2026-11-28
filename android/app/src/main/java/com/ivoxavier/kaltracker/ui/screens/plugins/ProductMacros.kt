/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.plugins

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.NutrientIcon
import com.ivoxavier.kaltracker.ui.screens.logicalFields.IngestionFields
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import java.util.Locale
import kotlin.math.round
import kotlin.math.roundToInt

@Composable
fun ProductMacros(
    ingestion: IngestionFields,
    onFatChanged: (Double) -> Unit,
    onProteinChanged: (Double) -> Unit,
    onCarboChanged: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    val fatVal = ingestion.fat.coerceAtLeast(0.0)
    val proteinVal = ingestion.protein.coerceAtLeast(0.0)
    val carboVal = ingestion.carbo.coerceAtLeast(0.0)
    val totalGrams = fatVal + proteinVal + carboVal
    val estimatedKcal = ((fatVal * 9.0) + (proteinVal * 4.0) + (carboVal * 4.0)).roundToInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary + stacked bar card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Macro Distribution",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = style.labelColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "~ $estimatedKcal kcal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LomiriColors.ash
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(style.progressBarBackgroundColor)
                ) {
                    if (totalGrams > 0.0) {
                        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                            val fatW = (fatVal / totalGrams).toFloat()
                            val protW = (proteinVal / totalGrams).toFloat()
                            val carbW = (carboVal / totalGrams).toFloat()
                            if (fatW > 0f) Box(Modifier.weight(fatW).fillMaxHeight().background(style.fatColor))
                            if (protW > 0f) Box(Modifier.weight(protW).fillMaxHeight().background(style.proteinColor))
                            if (carbW > 0f) Box(Modifier.weight(carbW).fillMaxHeight().background(style.carboColor))
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    val fatPct = if (totalGrams > 0) ((fatVal / totalGrams) * 100).roundToInt() else 0
                    val protPct = if (totalGrams > 0) ((proteinVal / totalGrams) * 100).roundToInt() else 0
                    val carbPct = if (totalGrams > 0) ((carboVal / totalGrams) * 100).roundToInt() else 0

                    Text("Fat $fatPct%", fontSize = 12.sp, color = style.fatColor, modifier = Modifier.weight(1f))
                    Text("Protein $protPct%", fontSize = 12.sp, color = style.proteinColor, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    Text("Carbo $carbPct%", fontSize = 12.sp, color = style.carboColor, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
            }
        }

        MacroSliderCard(
            label = "Fat",
            assetIcon = "olive-oil-svgrepo-com.svg",
            accent = style.fatColor,
            value = fatVal,
            onValueChange = onFatChanged
        )

        MacroSliderCard(
            label = "Protein",
            assetIcon = "cheese-svgrepo-com.svg",
            accent = style.proteinColor,
            value = proteinVal,
            onValueChange = onProteinChanged
        )

        MacroSliderCard(
            label = "Carbo",
            assetIcon = "bread-svgrepo-com.svg",
            accent = style.carboColor,
            value = carboVal,
            onValueChange = onCarboChanged
        )

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun MacroSliderCard(
    label: String,
    assetIcon: String,
    accent: Color,
    value: Double,
    onValueChange: (Double) -> Unit
) {
    val style = LocalAppStyle.current
    var textValue by remember(value) { mutableStateOf(String.format(Locale.US, "%.1f", value)) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = style.shapeColor,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NutrientIcon(assetIcon = assetIcon)
                Text(
                    text = label,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { raw ->
                        textValue = raw
                        val parsed = raw.replace(",", ".").toDoubleOrNull()
                        if (parsed != null) {
                            val clamped = parsed.coerceIn(0.0, 100.0)
                            onValueChange(round(clamped * 10.0) / 10.0)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(84.dp)
                )
                Text("g", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = LomiriColors.ash)
            }

            Slider(
                value = value.toFloat().coerceIn(0f, 100f),
                onValueChange = { sliderVal ->
                    val rounded = round(sliderVal.toDouble() * 10.0) / 10.0
                    onValueChange(rounded)
                },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent
                )
            )
        }
    }
}
