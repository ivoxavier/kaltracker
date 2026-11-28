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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import kotlinx.coroutines.delay

@Composable
fun NotifyAutoCleanPop(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    LaunchedEffect(Unit) {
        delay(2000L)
        onDismiss()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(14.dp),
        color = style.shapeColor,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = null,
                tint = style.actionButtonColor
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Deleting Old Ingestions",
                    fontWeight = FontWeight.Bold,
                    color = style.labelColor,
                    fontSize = 14.sp
                )
                Text(
                    text = "Please, wait this notify dissapears",
                    color = style.secondaryLabelColor,
                    fontSize = 13.sp
                )
            }
        }
    }
}
