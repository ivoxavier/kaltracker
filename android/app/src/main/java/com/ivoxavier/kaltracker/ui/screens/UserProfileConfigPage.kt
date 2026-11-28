/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.GoalDefinitionDialog
import com.ivoxavier.kaltracker.ui.screens.components.MessageDialog
import com.ivoxavier.kaltracker.ui.screens.components.RecommendedCaloriesDialog
import com.ivoxavier.kaltracker.ui.screens.components.SlotActivity
import com.ivoxavier.kaltracker.ui.screens.components.SlotBirthSex
import com.ivoxavier.kaltracker.ui.screens.components.SlotPlans
import com.ivoxavier.kaltracker.ui.screens.components.UpdateUserBloodPressureDialog
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.UserProfileConfigViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileConfigPage(
    isUpdateMode: Boolean,
    mainViewModel: MainViewModel,
    profileViewModel: UserProfileConfigViewModel,
    onBack: (() -> Unit)? = null,
    onNavigateCreateStorage: () -> Unit,
    onUpdateFinished: () -> Unit
) {
    val style = LocalAppStyle.current
    val logicalFields by mainViewModel.logicalFields.collectAsState()
    val profile = logicalFields.user_profile
    val pagerState = rememberPagerState(pageCount = { 3 })

    var showGoalDialogType by remember { mutableStateOf<String?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showRecommendedDialog by remember { mutableStateOf(false) }
    var calculatedRecCal by remember { mutableIntStateOf(0) }
    var showUpdatingBpDialog by remember { mutableStateOf(false) }

    val isPlanSet = profile.type_goal.isNotEmpty()
    val isActivitySet = profile.user_activity_level >= 0
    val isBodySet = profile.user_weight > 0.0 && profile.user_height > 0
    val isFormComplete = isPlanSet && isActivitySet && isBodySet

    LaunchedEffect(isUpdateMode) {
        if (isUpdateMode) {
            profileViewModel.loadExistingUser { user ->
                mainViewModel.updateUserProfileFields {
                    it.copy(
                        user_age = if (user.age > 0) user.age else 25,
                        user_sex_at_birth = user.sexAtBirth,
                        user_weight = if (user.weight > 0) user.weight else 70.0,
                        user_height = if (user.height > 100) user.height else 170,
                        user_activity_level = user.activity,
                        ap_hi = if (user.systolicBloodPressure > 0) user.systolicBloodPressure else 120,
                        ap_lo = if (user.diastolicBloodPressure > 0) user.diastolicBloodPressure else 80
                    )
                }
            }
        }
    }

    val pageTitle = when (pagerState.currentPage) {
        0 -> "Goal & Activity"
        1 -> "Body Metrics"
        else -> "Health Tracker"
    }

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text(pageTitle, color = style.labelColor, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (isUpdateMode && onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = style.mainViewBackgroundColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> GoalAndActivityStep(
                        typeGoal = profile.type_goal,
                        activityLevel = profile.user_activity_level,
                        onSelectGoal = { goal ->
                            mainViewModel.updateUserProfileFields { it.copy(type_goal = goal) }
                            if (goal == "loose" || goal == "gain") {
                                showGoalDialogType = goal
                            }
                        },
                        onSelectActivity = { level ->
                            mainViewModel.updateUserProfileFields { it.copy(user_activity_level = level) }
                        },
                        onShowHelp = { showHelpDialog = true }
                    )

                    1 -> BodyMetricsStep(
                        sexAtBirth = profile.user_sex_at_birth,
                        age = profile.user_age,
                        height = profile.user_height,
                        weight = profile.user_weight.roundToInt(),
                        onSexChanged = { sex ->
                            mainViewModel.updateUserProfileFields { it.copy(user_sex_at_birth = sex) }
                        },
                        onAgeChanged = { age ->
                            mainViewModel.updateUserProfileFields { it.copy(user_age = age) }
                        },
                        onHeightChanged = { h ->
                            mainViewModel.updateUserProfileFields { it.copy(user_height = h) }
                        },
                        onWeightChanged = { w ->
                            mainViewModel.updateUserProfileFields { it.copy(user_weight = w.toDouble()) }
                        }
                    )

                    else -> HealthTrackerStep(
                        systolic = profile.ap_hi,
                        diastolic = profile.ap_lo,
                        onSystolicChanged = { v ->
                            mainViewModel.updateUserProfileFields { it.copy(ap_hi = v) }
                        },
                        onDiastolicChanged = { v ->
                            mainViewModel.updateUserProfileFields { it.copy(ap_lo = v) }
                        },
                        onUpdateBloodPressure = { showUpdatingBpDialog = true }
                    )
                }
            }

            // Page indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (active) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) style.confirmButtonColor else style.secondaryLabelColor.copy(alpha = 0.4f))
                    )
                }
            }

            // Bottom Coral Gradient CTA Button
            AnimatedVisibility(visible = isFormComplete) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFF9999), Color(0xFFF45C5C))
                            )
                        )
                        .clickable {
                            if (!isUpdateMode) {
                                profileViewModel.prepareInitialProfile(profile) {
                                    calculatedRecCal = profileViewModel.calculateRecommendedCalories(profile)
                                    mainViewModel.updateUserProfileFields {
                                        it.copy(equation_recommended_calories = calculatedRecCal)
                                    }
                                    showRecommendedDialog = true
                                }
                            } else {
                                calculatedRecCal = profileViewModel.calculateRecommendedCalories(profile)
                                mainViewModel.updateUserProfileFields {
                                    it.copy(equation_recommended_calories = calculatedRecCal)
                                }
                                showRecommendedDialog = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUpdateMode) "Update Profile" else "Calculate & Save",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }

    showGoalDialogType?.let { goalType ->
        GoalDefinitionDialog(
            typeOfGoal = goalType,
            onConfirmPeriod = { periodLevel ->
                val deficit = profileViewModel.calculateDailyDeficit(periodLevel)
                mainViewModel.updateUserProfileFields { it.copy(user_goal = deficit) }
                showGoalDialogType = null
            },
            onBack = {
                mainViewModel.updateUserProfileFields { it.copy(type_goal = "") }
                showGoalDialogType = null
            }
        )
    }

    if (showHelpDialog) {
        MessageDialog(
            msg = "Very Light: Driving, Typing, Cooking.\nLight: Walking 5 km, Golf.\nModerate: Walking 6 km, Dancing, Cycling.\nHeavy: Running, Soccer, Basketball.",
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showRecommendedDialog) {
        RecommendedCaloriesDialog(
            equationCalories = calculatedRecCal,
            onConfirm = { finalCalories ->
                mainViewModel.updateUserProfileFields {
                    it.copy(equation_recommended_calories = finalCalories)
                }
                profileViewModel.confirmRecommendedCalories(profile, finalCalories) {
                    mainViewModel.initDB()
                    showRecommendedDialog = false
                    if (isUpdateMode) {
                        onUpdateFinished()
                    } else {
                        onNavigateCreateStorage()
                    }
                }
            },
            onDismiss = { showRecommendedDialog = false }
        )
    }

    if (showUpdatingBpDialog) {
        UpdateUserBloodPressureDialog(
            onPerformUpdate = {
                profileViewModel.updateBloodPressure(profile.ap_hi, profile.ap_lo) {}
            },
            onFinished = {
                showUpdatingBpDialog = false
                mainViewModel.initDB()
                if (isUpdateMode) onUpdateFinished()
            }
        )
    }
}

@Composable
private fun GoalAndActivityStep(
    typeGoal: String,
    activityLevel: Int,
    onSelectGoal: (String) -> Unit,
    onSelectActivity: (Int) -> Unit,
    onShowHelp: () -> Unit
) {
    val style = LocalAppStyle.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Main Goal", fontWeight = FontWeight.Bold, color = style.labelColor)
                SlotPlans("LOOSE WEIGHT", "shoe-svgrepo-com.svg", typeGoal == "loose", { onSelectGoal("loose") })
                SlotPlans("MAINTAIN WEIGHT", "kilograms-justice-svgrepo-com.svg", typeGoal == "maintain", { onSelectGoal("maintain") })
                SlotPlans("GAIN WEIGHT", "dumbbell-gym-svgrepo-com.svg", typeGoal == "gain", { onSelectGoal("gain") })
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Activity", fontWeight = FontWeight.Bold, color = style.labelColor, modifier = Modifier.weight(1f))
                    IconButton(onClick = onShowHelp, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Info, contentDescription = "Activity Info", tint = style.secondaryLabelColor)
                    }
                }
                SlotActivity("VERY LIGHT", "cooking-stew-svgrepo-com.svg", activityLevel == 0, { onSelectActivity(0) })
                SlotActivity("LIGHT", "walking-the-dog-svgrepo-com.svg", activityLevel == 1, { onSelectActivity(1) })
                SlotActivity("MODERATE", "cycling-color-svgrepo-com.svg", activityLevel == 2, { onSelectActivity(2) })
                SlotActivity("HEAVY", "soccer-svgrepo-com.svg", activityLevel == 3, { onSelectActivity(3) })
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun BodyMetricsStep(
    sexAtBirth: Int,
    age: Int,
    height: Int,
    weight: Int,
    onSexChanged: (Int) -> Unit,
    onAgeChanged: (Int) -> Unit,
    onHeightChanged: (Int) -> Unit,
    onWeightChanged: (Int) -> Unit
) {
    val style = LocalAppStyle.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Sex at Birth", fontWeight = FontWeight.Bold, color = style.labelColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SlotBirthSex(
                        text = "MALE",
                        assetIcon = "male-svgrepo-com.svg",
                        selected = sexAtBirth == 0,
                        onClick = { onSexChanged(0) },
                        modifier = Modifier.weight(1f)
                    )
                    SlotBirthSex(
                        text = "FEMALE",
                        assetIcon = "female-gender-svgrepo-com.svg",
                        selected = sexAtBirth == 1,
                        onClick = { onSexChanged(1) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text("Age", fontWeight = FontWeight.Bold, color = style.labelColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Slider(
                        value = age.coerceIn(10, 100).toFloat(),
                        onValueChange = { onAgeChanged(it.roundToInt()) },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = style.confirmButtonColor,
                            activeTrackColor = style.confirmButtonColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$age years",
                        fontWeight = FontWeight.SemiBold,
                        color = style.labelColor
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Height column
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Height", fontWeight = FontWeight.Bold, color = style.labelColor)
                    Text(
                        text = "${height.coerceIn(100, 250)} cm",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = style.labelColor
                    )
                    Slider(
                        value = height.coerceIn(100, 250).toFloat(),
                        onValueChange = { onHeightChanged(it.roundToInt()) },
                        valueRange = 100f..250f,
                        colors = SliderDefaults.colors(
                            thumbColor = style.actionButtonColor,
                            activeTrackColor = style.actionButtonColor
                        )
                    )
                }

                // Weight stepper card
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Weight", fontWeight = FontWeight.Bold, color = style.labelColor)
                    Text(
                        text = weight.toString(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = style.labelColor
                    )
                    Text("KG", fontWeight = FontWeight.Bold, color = style.secondaryLabelColor)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        CircleStepperButton(label = "-", onClick = { if (weight > 20) onWeightChanged(weight - 1) })
                        CircleStepperButton(label = "+", onClick = { if (weight < 300) onWeightChanged(weight + 1) })
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HealthTrackerStep(
    systolic: Int,
    diastolic: Int,
    onSystolicChanged: (Int) -> Unit,
    onDiastolicChanged: (Int) -> Unit,
    onUpdateBloodPressure: () -> Unit
) {
    val style = LocalAppStyle.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = style.shapeColor,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Systolic Pressure (High)",
                    fontWeight = FontWeight.Bold,
                    color = style.labelColor,
                    modifier = Modifier.align(Alignment.Start)
                )
                Text(
                    text = systolic.toString(),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.labelColor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    CircleStepperButton(label = "-", onClick = { if (systolic > 40) onSystolicChanged(systolic - 1) })
                    CircleStepperButton(label = "+", onClick = { if (systolic < 260) onSystolicChanged(systolic + 1) })
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Diastolic Pressure (Low)",
                    fontWeight = FontWeight.Bold,
                    color = style.labelColor,
                    modifier = Modifier.align(Alignment.Start)
                )
                Text(
                    text = diastolic.toString(),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = style.labelColor
                )
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    CircleStepperButton(label = "-", onClick = { if (diastolic > 30) onDiastolicChanged(diastolic - 1) })
                    CircleStepperButton(label = "+", onClick = { if (diastolic < 200) onDiastolicChanged(diastolic + 1) })
                }

                Spacer(Modifier.height(6.dp))

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onUpdateBloodPressure),
                    shape = RoundedCornerShape(10.dp),
                    color = style.textInputShapeColor
                ) {
                    Text(
                        text = "Update Values",
                        fontWeight = FontWeight.Bold,
                        color = style.labelColor,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CircleStepperButton(label: String, onClick: () -> Unit) {
    val style = LocalAppStyle.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(BorderStroke(1.5.dp, style.labelColor), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = style.labelColor
        )
    }
}
