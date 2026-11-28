/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun KalTrackerFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    assetIcon: String? = null,
    imageVector: ImageVector? = null,
    contentDescription: String? = null,
    backgroundColor: Color = LocalAppStyle.current.actionButtonColor,
    iconColor: Color = Color.White,
    enabled: Boolean = true
) {
    FloatingActionButton(
        onClick = { if (enabled) onClick() },
        modifier = modifier
            .size(58.dp)
            .alpha(if (enabled) 1f else 0.45f),
        shape = CircleShape,
        containerColor = backgroundColor,
        contentColor = iconColor,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
    ) {
        when {
            assetIcon != null -> SvgAssetIcon(
                assetFileName = assetIcon,
                contentDescription = contentDescription,
                modifier = Modifier.size(26.dp),
                tint = iconColor
            )
            imageVector != null -> Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                modifier = Modifier.size(26.dp),
                tint = iconColor
            )
        }
    }
}
