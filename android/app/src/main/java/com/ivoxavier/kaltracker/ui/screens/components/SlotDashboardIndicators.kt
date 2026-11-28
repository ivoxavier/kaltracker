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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun SlotDashboardIndicators(
    slotIndicator: Int,
    slotIconLabel: String,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = slotIndicator.toString(),
            fontSize = 21.sp,
            fontWeight = FontWeight.SemiBold,
            color = style.labelColor
        )
        Text(
            text = slotIconLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = style.secondaryLabelColor
        )
    }
}
