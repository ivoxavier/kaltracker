/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.UserProfileConfigViewModel
import kotlinx.coroutines.delay

@Composable
fun CreateStoragePage(
    mainViewModel: MainViewModel,
    profileViewModel: UserProfileConfigViewModel,
    onSetupComplete: () -> Unit
) {
    val logicalFields by mainViewModel.logicalFields.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "create_storage")
    val pulse1Scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse1_scale"
    )
    val pulse1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse1_alpha"
    )
    val pulse2Scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse2_scale"
    )
    val pulse2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse2_alpha"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "logo_float"
    )
    val textAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "text_alpha"
    )

    LaunchedEffect(Unit) {
        profileViewModel.initializeFreshStorage(
            profile = logicalFields.user_profile,
            todayDate = logicalFields.application.date_utils.long_date,
            onDone = {
                mainViewModel.markUserProfileCreated()
                mainViewModel.initDB()
            }
        )
        delay(3500L)
        onSetupComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF9999), Color(0xFFF45C5C))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(pulse1Scale)
                        .alpha(pulse1Alpha)
                        .background(Color.White, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(pulse2Scale)
                        .alpha(pulse2Alpha)
                        .background(Color.White, CircleShape)
                )
                SvgAssetIcon(
                    assetFileName = "logo.svg",
                    contentDescription = "KalTracker Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .offset(y = floatOffset.dp)
                )
            }

            Spacer(Modifier.height(36.dp))

            Text(
                text = "Setting up your journey...",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.alpha(textAlpha)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Preparing your KalTracker profile",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp
            )
        }
    }
}
