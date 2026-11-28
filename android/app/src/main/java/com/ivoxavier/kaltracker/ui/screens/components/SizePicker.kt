/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun SizePicker(
    selectedIndex: Int,
    onSelectedIndexChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    val options = listOf("1/1", "1/2", "1/3", "1/4", "1/5", "1/6")

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = selectedIndex == idx
            FilterChip(
                selected = selected,
                onClick = { onSelectedIndexChanged(idx) },
                label = {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Color.White else style.labelColor
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = style.confirmButtonColor
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
