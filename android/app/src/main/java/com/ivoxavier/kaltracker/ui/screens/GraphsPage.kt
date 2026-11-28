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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inbox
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.LomiriColors
import com.ivoxavier.kaltracker.ui.viewmodel.DataAnalysisViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphsPage(
    mainViewModel: MainViewModel,
    dataAnalysisViewModel: DataAnalysisViewModel,
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val logicalFields by mainViewModel.logicalFields.collectAsState()
    val graphsState by dataAnalysisViewModel.graphsState.collectAsState()

    LaunchedEffect(Unit) {
        dataAnalysisViewModel.reloadCharts(
            dateFrom = appSettings.using_app_date,
            dateTo = logicalFields.application.date_utils.long_date
        )
    }

    var animTarget by remember { mutableFloatStateOf(if (appSettings.is_graphs_animation_enabled) 0f else 1f) }
    LaunchedEffect(graphsState) { animTarget = 1f }
    val animProgress by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = if (appSettings.is_graphs_animation_enabled) tween(800, easing = FastOutSlowInEasing) else tween(0),
        label = "graphs_anim"
    )

    val hasLineData = graphsState.lineData.labels.isNotEmpty() && graphsState.lineData.data.isNotEmpty()
    val hasBarData = graphsState.barData.labels.isNotEmpty() && graphsState.barData.data.isNotEmpty()

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Graphs", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Card 1: Weight Progress Line Chart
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
                            text = "Weight Progress",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = style.labelColor,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasLineData) {
                            Text(
                                text = "${appSettings.using_app_date} → ${logicalFields.application.date_utils.long_date}",
                                fontSize = 11.sp,
                                color = LomiriColors.ash
                            )
                        }
                    }
                    HorizontalDivider(color = style.dividerColor)

                    if (hasLineData) {
                        val weights = graphsState.lineData.data
                        val labels = graphsState.lineData.labels
                        val minW = (weights.minOrNull() ?: 0.0) - 2.0
                        val maxW = (weights.maxOrNull() ?: 100.0) + 2.0
                        val range = (maxW - minW).coerceAtLeast(1.0)

                        Column {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            ) {
                                val stepX = if (weights.size > 1) size.width / (weights.size - 1) else size.width / 2f
                                val points = weights.mapIndexed { idx, w ->
                                    val x = if (weights.size > 1) idx * stepX else size.width / 2f
                                    val normY = ((w - minW) / range).toFloat()
                                    val y = size.height - (normY * size.height * animProgress)
                                    Offset(x, y)
                                }

                                // Horizontal grid lines
                                for (i in 0..4) {
                                    val y = size.height * (i / 4f)
                                    drawLine(
                                        color = style.dividerColor,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                if (points.size > 1) {
                                    val fillPath = Path().apply {
                                        moveTo(points.first().x, size.height)
                                        points.forEach { lineTo(it.x, it.y) }
                                        lineTo(points.last().x, size.height)
                                        close()
                                    }
                                    drawPath(path = fillPath, color = style.lineFillColor)

                                    val linePath = Path().apply {
                                        moveTo(points.first().x, points.first().y)
                                        points.drop(1).forEach { lineTo(it.x, it.y) }
                                    }
                                    drawPath(
                                        path = linePath,
                                        color = style.lineStrokeColor,
                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }

                                points.forEach { pt ->
                                    drawCircle(color = style.lineStrokeColor, radius = 5.dp.toPx(), center = pt)
                                    drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = pt)
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${labels.first()} (${String.format(Locale.US, "%.1f", weights.first())} kg)",
                                    fontSize = 11.sp,
                                    color = style.secondaryLabelColor
                                )
                                if (labels.size > 1) {
                                    Text(
                                        text = "${labels.last()} (${String.format(Locale.US, "%.1f", weights.last())} kg)",
                                        fontSize = 11.sp,
                                        color = style.secondaryLabelColor
                                    )
                                }
                            }
                        }
                    } else {
                        EmptyChartState("No weight records yet.")
                    }
                }
            }

            // Card 2: Nutri-Score Bar Chart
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
                        text = "Foods Distribution By Nutriscore",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = style.labelColor
                    )
                    HorizontalDivider(color = style.dividerColor)

                    if (hasBarData) {
                        val barColors = listOf(
                            Color(0xFF008B4C),
                            Color(0xFF85BB2F),
                            Color(0xFFFECB02),
                            Color(0xFFEE8100),
                            Color(0xFFE63E11)
                        )
                        val counts = graphsState.barData.data
                        val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                for (i in 0..4) {
                                    val y = size.height * (i / 4f)
                                    drawLine(
                                        color = style.dividerColor,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                val slotW = size.width / counts.size
                                val barW = slotW * 0.55f
                                counts.forEachIndexed { idx, value ->
                                    val barH = (value.toFloat() / maxCount.toFloat()) * size.height * animProgress
                                    val left = idx * slotW + (slotW - barW) / 2f
                                    val top = size.height - barH
                                    drawRoundRect(
                                        color = barColors.getOrElse(idx) { style.barStrokeColor },
                                        topLeft = Offset(left, top),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth()) {
                                graphsState.barData.labels.forEachIndexed { idx, grade ->
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(grade, fontWeight = FontWeight.Bold, color = style.labelColor, fontSize = 13.sp)
                                        Text("${counts.getOrElse(idx) { 0 }}", color = style.secondaryLabelColor, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        EmptyChartState("No food records yet.")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyChartState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = null,
                tint = LomiriColors.ash.copy(alpha = 0.5f),
                modifier = Modifier.size(44.dp)
            )
            Text(message, color = LomiriColors.ash, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}
