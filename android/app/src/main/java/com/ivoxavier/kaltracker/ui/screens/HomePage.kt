/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.ivoxavier.kaltracker.ui.screens.components.AddNoteDialog
import com.ivoxavier.kaltracker.ui.screens.components.CaloriesCircleChart
import com.ivoxavier.kaltracker.ui.screens.components.DateNavigation
import com.ivoxavier.kaltracker.ui.screens.components.MealFilterDialog
import com.ivoxavier.kaltracker.ui.screens.components.MessageDialog
import com.ivoxavier.kaltracker.ui.screens.components.NotifyAutoCleanPop
import com.ivoxavier.kaltracker.ui.screens.components.SlotAddMeal
import com.ivoxavier.kaltracker.ui.screens.components.SlotDashboardIndicators
import com.ivoxavier.kaltracker.ui.screens.components.SlotNutrientProgress
import com.ivoxavier.kaltracker.ui.screens.components.SlotWaterTracker
import com.ivoxavier.kaltracker.ui.screens.components.SvgAssetIcon
import com.ivoxavier.kaltracker.ui.theme.BackgroundStyle
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.getGradeColor
import com.ivoxavier.kaltracker.ui.viewmodel.ChatSupportViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.HomeViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    mainViewModel: MainViewModel,
    homeViewModel: HomeViewModel,
    chatSupportViewModel: ChatSupportViewModel,
    onNavigateMenu: () -> Unit,
    onNavigateNotes: () -> Unit,
    onNavigateQuickListFoods: (mealCategory: Int) -> Unit,
    onNavigateAdminChats: () -> Unit,
    onNavigateChatRoom: (targetEmail: String, targetUsername: String, myEmail: String) -> Unit
) {
    val style = LocalAppStyle.current
    val logicalFields by mainViewModel.logicalFields.collectAsState()
    val appSettings by mainViewModel.appSettingsState.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()
    val chatSession by chatSupportViewModel.sessionState.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showPreviousSheet by remember { mutableStateOf(false) }
    var showMealFilterDialog by remember { mutableStateOf(false) }
    var showIngestionSavedDialog by remember { mutableStateOf(false) }
    var showAutoCleanPop by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (showDatePicker) 180f else 0f,
        label = "date_arrow"
    )

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        mainViewModel.updateDashboardData()
    }

    LaunchedEffect(Unit) {
        mainViewModel.runAutoCleanIfNeeded { showAutoCleanPop = true }
        if (appSettings.is_chat_support_enabled) {
            chatSupportViewModel.refreshSession()
        }
    }

    val userRepo = mainViewModel.container.userRepository
    val planType = appSettings.plan_type
    val fatRatio = logicalFields.metrics.total_fat_consumed / userRepo.getMacroFat(planType).toDouble()
    val carboRatio = logicalFields.metrics.total_carbo_consumed / userRepo.getMacroCarbo(planType).toDouble()
    val proteinRatio = logicalFields.metrics.total_protein_consumed / userRepo.getMacroProtein(planType).toDouble()

    BackgroundStyle {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top icon row: Chat Support (if enabled) + Navigation Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (appSettings.is_chat_support_enabled) {
                    IconButton(onClick = {
                        if (chatSession.isAdmin) {
                            onNavigateAdminChats()
                        } else {
                            onNavigateChatRoom(
                                chatSession.currentEmail,
                                "KalTracker Team",
                                chatSession.currentEmail
                            )
                        }
                    }) {
                        SvgAssetIcon(
                            assetFileName = "chat-support_icon.svg",
                            contentDescription = "Chat Support",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                IconButton(onClick = onNavigateMenu) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = style.labelColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Hero Card (CaloriesCircleChart + Indicators + Macro Progress Bars + Note Button)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = style.shapeColor,
                shadowElevation = 3.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Top-right Add Note circular icon button
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(style.textInputShapeColor)
                            .clickable { showAddNoteDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "Add Note",
                            tint = style.labelColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CaloriesCircleChart(
                            calConsumed = logicalFields.user_profile.plan.cal_consumed,
                            calRemaining = logicalFields.user_profile.plan.cal_remaining,
                            recCal = appSettings.rec_cal,
                            animationEnabled = appSettings.is_graphs_animation_enabled
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SlotDashboardIndicators(
                                slotIndicator = logicalFields.metrics.total_foods_consumed,
                                slotIconLabel = "FOODS",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(style.dividerColor)
                            )
                            SlotDashboardIndicators(
                                slotIndicator = logicalFields.user_profile.plan.cal_consumed,
                                slotIconLabel = "CONSUMED",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = style.dividerColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SlotNutrientProgress(
                                slotIconLabel = "FAT",
                                barColor = style.fatColor,
                                nutrientValue = fatRatio,
                                modifier = Modifier.weight(1f)
                            )
                            SlotNutrientProgress(
                                slotIconLabel = "CARBO",
                                barColor = style.carboColor,
                                nutrientValue = carboRatio,
                                modifier = Modifier.weight(1f)
                            )
                            SlotNutrientProgress(
                                slotIconLabel = "PROTEIN",
                                barColor = style.proteinColor,
                                nutrientValue = proteinRatio,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Date Navigation Row
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Calendar",
                    tint = style.secondaryLabelColor,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = logicalFields.application.date_utils.long_date,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = style.labelColor
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Pick date",
                    tint = style.secondaryLabelColor,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(arrowRotation)
                )
            }

            // Meal Cards
            SlotAddMeal(
                title = "Breakfast",
                subtitle = "${logicalFields.metrics.total_cal_breakfast} calories",
                assetIcon = "breakfast-svgrepo-com.svg",
                onClick = { onNavigateQuickListFoods(0) }
            )
            SlotAddMeal(
                title = "Lunch",
                subtitle = "${logicalFields.metrics.total_cal_lunch} calories",
                assetIcon = "fried-chicken-meal-svgrepo-com.svg",
                onClick = { onNavigateQuickListFoods(1) }
            )
            SlotAddMeal(
                title = "Dinner",
                subtitle = "${logicalFields.metrics.total_cal_dinner} calories",
                assetIcon = "dinner-svgrepo-com.svg",
                onClick = { onNavigateQuickListFoods(2) }
            )
            SlotAddMeal(
                title = "Snacks",
                subtitle = "${logicalFields.metrics.total_cal_snacks} calories",
                assetIcon = "snack-snacks-svgrepo-com.svg",
                onClick = { onNavigateQuickListFoods(3) }
            )

            // Water Tracker Card
            SlotWaterTracker(
                waterCupsDrinked = logicalFields.metrics.total_water_cups * 0.1,
                onAddCup = { mainViewModel.addWaterCup() }
            )

            // BottomEdge handle ("Your Previous Ingestions")
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showPreviousSheet = true },
                shape = RoundedCornerShape(14.dp),
                color = style.shapeColor,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = style.secondaryLabelColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Your Previous Ingestions",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = style.secondaryLabelColor
                    )
                }
            }
        }

        if (showAutoCleanPop) {
            NotifyAutoCleanPop(
                onDismiss = { showAutoCleanPop = false },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            )
        }
    }

    if (showDatePicker) {
        DateNavigation(
            currentDate = logicalFields.application.date_utils.current_date,
            onDateSelected = { mainViewModel.setSelectedDate(it) },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showAddNoteDialog) {
        AddNoteDialog(
            onViewNotes = onNavigateNotes,
            onAddNote = { note -> mainViewModel.saveNote(note) },
            onDismiss = { showAddNoteDialog = false }
        )
    }

    if (showIngestionSavedDialog) {
        MessageDialog(
            msg = "Ingestion Saved!",
            onDismiss = { showIngestionSavedDialog = false }
        )
    }

    if (showPreviousSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPreviousSheet = false },
            sheetState = sheetState,
            containerColor = style.mainViewBackgroundColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Previous Ingestions",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = style.labelColor,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showMealFilterDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = style.labelColor
                        )
                    }
                }

                if (homeState.filteredMeals.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Empty List, Register Ingestions First Or Choose A Filter.",
                            color = style.secondaryLabelColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(homeState.filteredMeals, key = { it.id }) { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        homeViewModel.reIngestPreviousFood(
                                            item = item,
                                            todayDate = logicalFields.application.date_utils.long_date,
                                            onSaved = {
                                                mainViewModel.initDB()
                                                showIngestionSavedDialog = true
                                            }
                                        )
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = style.shapeColor,
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(getGradeColor(item.nutriscore)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.nutriscore.uppercase().ifBlank { "?" },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.SemiBold, color = style.labelColor)
                                        Text("${item.calories} kcal", fontSize = 13.sp, color = style.secondaryLabelColor)
                                    }
                                    IconButton(onClick = { homeViewModel.deletePreviousIngestion(item.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = style.deleteButtonColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMealFilterDialog) {
        MealFilterDialog(
            daysAgo = homeState.amount_of_days_back,
            selectedMeal = homeState.meal_filter,
            onDaysAgoChanged = { homeViewModel.updateDaysBack(it) },
            onMealSelected = {
                homeViewModel.selectMealFilter(it)
                showMealFilterDialog = false
            },
            onDismiss = { showMealFilterDialog = false }
        )
    }
}
