/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.rememberActiveFocusRequester
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.scrollAway

/**
 * Lightweight Wear OS scaffold without full-screen Vignette bitmap overdraw.
 */
@Composable
internal fun WatchScreenScaffold(
    listState: LazyListState,
    content: @Composable () -> Unit
) {
    Scaffold(
        timeText = { TimeText(modifier = Modifier.scrollAway(listState)) },
        positionIndicator = { PositionIndicator(lazyListState = listState) },
        content = content
    )
}

/**
 * Fast rotary-enabled LazyColumn tailored for round & square Wear OS displays.
 * Avoids ScalingLazyColumn's per-frame fisheye graphicsLayer alpha/scale saveLayers
 * while preserving native crown/bezel rotary scrolling and round-bezel safe insets.
 */
@OptIn(ExperimentalWearFoundationApi::class)
@Composable
internal fun WatchLazyColumn(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    verticalSpacing: Dp = 6.dp,
    topPaddingExtra: Dp = 0.dp,
    bottomPaddingExtra: Dp = 0.dp,
    content: LazyListScope.() -> Unit
) {
    val config = LocalConfiguration.current
    val isRound = config.isScreenRound
    val screenWidthDp = config.screenWidthDp
    val contentPadding = remember(isRound, screenWidthDp, topPaddingExtra, bottomPaddingExtra) {
        val horizontal = if (isRound) (screenWidthDp * 0.06f).dp.coerceIn(10.dp, 16.dp) else 8.dp
        val top = (if (isRound) 26.dp else 20.dp) + topPaddingExtra
        val bottom = (if (isRound) 44.dp else 24.dp) + bottomPaddingExtra
        PaddingValues(start = horizontal, end = horizontal, top = top, bottom = bottom)
    }

    val focusRequester = rememberActiveFocusRequester()
    val rotaryBehavior = RotaryScrollableDefaults.behavior(scrollableState = listState)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .rotaryScrollable(
                behavior = rotaryBehavior,
                focusRequester = focusRequester
            ),
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}
