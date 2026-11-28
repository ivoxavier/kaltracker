/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.MessageDialog
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.viewmodel.DataAnalysisViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyMeasuresPage(
    mainViewModel: MainViewModel,
    dataAnalysisViewModel: DataAnalysisViewModel,
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val state by dataAnalysisViewModel.bodyMeasuresState.collectAsState()
    var showBmiInfo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        dataAnalysisViewModel.loadBodyMeasures()
    }

    fun getBmiLabel(idx: Int): String = when (idx) {
        1 -> "Underweight"
        2 -> "Normal Weight"
        3 -> "Overweight"
        4 -> "Pre-Obesity"
        else -> "Obesity"
    }

    fun getBmiColor(idx: Int): Color = when (idx) {
        1 -> Color(0xFF4A90E2)
        2 -> Color(0xFF2ECC71)
        3 -> Color(0xFFF1C40F)
        4 -> LomiriColors.orange
        else -> LomiriColors.red
    }

    fun getBpLabel(idx: Int): String = when (idx) {
        0 -> "Normal"
        1 -> "Elevated"
        2 -> "High Blood Pressure Stage I"
        3 -> "High Blood Pressure Stage II"
        else -> "Hypertensive Crisis"
    }

    fun getBpColor(idx: Int): Color = when (idx) {
        0 -> Color(0xFF2ECC71)
        1 -> Color(0xFFF1C40F)
        2 -> LomiriColors.orange
        else -> LomiriColors.red
    }

    val normalizedBmi = ((state.user_bmi - 15.0) / 25.0).toFloat().coerceIn(0f, 1f)
    val animatedBmiPos by animateFloatAsState(
        targetValue = normalizedBmi,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "bmi_marker"
    )

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Body Measures", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: BMI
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
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Body Mass Index (BMI)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = style.labelColor,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showBmiInfo = true }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Info, contentDescription = "BMI Info", tint = LomiriColors.ash)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f", state.user_bmi),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = style.labelColor
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(getBmiColor(state.bmiIndex))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = getBmiLabel(state.bmiIndex),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    // BMI color segments bar + animated thumb
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(Modifier.weight(0.14f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF4A90E2)))
                            Box(Modifier.weight(0.26f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF2ECC71)))
                            Box(Modifier.weight(0.20f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFF1C40F)))
                            Box(Modifier.weight(0.20f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(LomiriColors.orange))
                            Box(Modifier.weight(0.20f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(LomiriColors.red))
                        }

                        val thumbSize = 18.dp
                        val maxOffset = (maxWidth - thumbSize).coerceAtLeast(0.dp)
                        Box(
                            modifier = Modifier
                                .offset(x = maxOffset * animatedBmiPos)
                                .size(thumbSize)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(3.dp, getBmiColor(state.bmiIndex), CircleShape)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("15", fontSize = 11.sp, color = LomiriColors.ash, modifier = Modifier.weight(1f))
                        Text("18.5", fontSize = 11.sp, color = LomiriColors.ash, modifier = Modifier.weight(1f))
                        Text("25", fontSize = 11.sp, color = LomiriColors.ash, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        Text("30", fontSize = 11.sp, color = LomiriColors.ash, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text("40", fontSize = 11.sp, color = LomiriColors.ash, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    }
                }
            }

            // Card 2: Weight Overview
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SvgAssetIcon(assetFileName = "balance_icon.svg", contentDescription = null, modifier = Modifier.size(26.dp))
                        Text("Weight Overview", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = style.labelColor)
                    }

                    HorizontalDivider(color = style.dividerColor)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Current", fontSize = 12.sp, color = LomiriColors.ash)
                            Text(
                                text = "${String.format(Locale.US, "%.1f", state.user_weight)} kg",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = style.labelColor
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(42.dp)
                                .background(style.dividerColor)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ideal", fontSize = 12.sp, color = LomiriColors.ash)
                            Text(
                                text = "${String.format(Locale.US, "%.1f", state.user_ideal_weight)} kg",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2ECC71)
                            )
                        }
                    }

                    if (state.user_ideal_weight > 0) {
                        val diff = state.user_weight - state.user_ideal_weight
                        val msg = when {
                            abs(diff) < 0.5 -> "You are right on your ideal weight!"
                            diff > 0 -> "${String.format(Locale.US, "%.1f", diff)} kg above ideal weight"
                            else -> "${String.format(Locale.US, "%.1f", abs(diff))} kg below ideal weight"
                        }
                        Text(msg, fontSize = 13.sp, color = LomiriColors.ash)
                    }
                }
            }

            // Card 3: Blood Pressure (visible when blood pressure is defined)
            if (appSettings.is_blood_pressure_defined) {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SvgAssetIcon(assetFileName = "blood_icon.svg", contentDescription = null, modifier = Modifier.size(26.dp))
                            Text("Blood Pressure", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = style.labelColor)
                        }

                        HorizontalDivider(color = style.dividerColor)

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${state.user_ap_hi} / ${state.user_ap_lo}",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = style.labelColor
                            )
                            Text(
                                text = "mmHg",
                                fontSize = 14.sp,
                                color = LomiriColors.ash,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(getBpColor(state.bpIndex))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = getBpLabel(state.bpIndex),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBmiInfo) {
        MessageDialog(
            msg = "KalTracker does not take muscle mass into consideration. This value is only a reference.",
            onDismiss = { showBmiInfo = false }
        )
    }
}
