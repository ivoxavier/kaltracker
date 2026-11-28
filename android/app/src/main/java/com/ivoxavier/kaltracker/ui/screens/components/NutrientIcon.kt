/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@Composable
fun NutrientIcon(
    assetIcon: String,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current
    Surface(
        modifier = modifier.size(44.dp),
        shape = RoundedCornerShape(10.dp),
        color = style.textInputShapeColor,
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            SvgAssetIcon(
                assetFileName = assetIcon,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
