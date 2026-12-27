/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.ivoxavier.kaltracker.wear.R
import com.ivoxavier.kaltracker.wear.ui.screens.HomeScreen
import com.ivoxavier.kaltracker.wear.ui.screens.LogSavedFoodScreen
import com.ivoxavier.kaltracker.wear.ui.screens.QuickAddScreen
import com.ivoxavier.kaltracker.wear.ui.screens.SavedFoodsScreen
import kotlinx.coroutines.flow.StateFlow

object WatchRoutes {
    const val HOME = "home"
    const val SAVED_FOODS = "saved_foods"
    const val QUICK_ADD = "quick_add"
    const val LOG_SAVED_FOOD = "log_saved_food/{foodId}"

    fun logSavedFood(foodId: Int): String = "log_saved_food/$foodId"
}

@Composable
fun KalTrackerWatchApp(
    viewModel: WatchViewModel,
    requestedRoute: String?,
    onRouteConsumed: () -> Unit
) {
    val navController = rememberSwipeDismissableNavController()

    LaunchedEffect(requestedRoute) {
        if (!requestedRoute.isNullOrBlank() && requestedRoute != WatchRoutes.HOME) {
            navController.navigate(requestedRoute) {
                popUpTo(WatchRoutes.HOME) { inclusive = false }
                launchSingleTop = true
            }
            onRouteConsumed()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        SwipeDismissableNavHost(
            navController = navController,
            startDestination = WatchRoutes.HOME
        ) {
            composable(WatchRoutes.HOME) {
                val homeState by viewModel.homeState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = homeState,
                    onOpenSavedFoods = { navController.navigate(WatchRoutes.SAVED_FOODS) },
                    onOpenQuickAdd = { navController.navigate(WatchRoutes.QUICK_ADD) },
                    onAddWater = { viewModel.logWaterCup() },
                    onRequestSync = { viewModel.refreshAndSync(force = true) }
                )
            }

            composable(WatchRoutes.SAVED_FOODS) {
                val savedFoodsState by viewModel.savedFoodsState.collectAsStateWithLifecycle()
                SavedFoodsScreen(
                    foods = savedFoodsState.foods,
                    isSyncing = savedFoodsState.isSyncing,
                    onFoodSelected = { foodId ->
                        navController.navigate(WatchRoutes.logSavedFood(foodId))
                    },
                    onOpenQuickAdd = { navController.navigate(WatchRoutes.QUICK_ADD) },
                    onRequestSync = { viewModel.refreshAndSync(force = true) }
                )
            }

            composable(
                route = WatchRoutes.LOG_SAVED_FOOD,
                arguments = listOf(navArgument("foodId") { type = NavType.IntType })
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getInt("foodId") ?: 0
                val food = remember(foodId) { viewModel.findFoodById(foodId) }
                if (food != null) {
                    LogSavedFoodScreen(
                        food = food,
                        onConfirm = { portions, mealType ->
                            viewModel.logSavedFood(food, portions, mealType) {
                                navController.popBackStack(WatchRoutes.HOME, inclusive = false)
                            }
                        }
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }

            composable(WatchRoutes.QUICK_ADD) {
                QuickAddScreen(
                    onConfirm = { name, calories, mealType, saveToMyFoods ->
                        viewModel.logQuickAdd(name, calories, mealType, saveToMyFoods) {
                            navController.popBackStack(WatchRoutes.HOME, inclusive = false)
                        }
                    }
                )
            }
        }

        ConfirmationOverlay(confirmationMessageFlow = viewModel.confirmationMessage)
    }
}

@Composable
private fun ConfirmationOverlay(
    confirmationMessageFlow: StateFlow<String?>
) {
    val confirmationMessage by confirmationMessageFlow.collectAsStateWithLifecycle()

    AnimatedVisibility(
        visible = confirmationMessage != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(WatchPalette.Emerald, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_wear_check),
                        contentDescription = "Logged",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = confirmationMessage.orEmpty(),
                    style = MaterialTheme.typography.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = WatchPalette.TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
