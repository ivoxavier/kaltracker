/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SlotActivity(
    text: String,
    assetIcon: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SlotPlans(
        text = text,
        assetIcon = assetIcon,
        selected = selected,
        onClick = onClick,
        modifier = modifier
    )
}
