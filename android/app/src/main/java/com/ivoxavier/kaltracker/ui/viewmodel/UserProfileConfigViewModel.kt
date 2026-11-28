/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ivoxavier.kaltracker.repository.models.UserModel
import com.ivoxavier.kaltracker.ui.screens.logicalFields.UserProfileFields
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class UserProfileConfigViewModel(private val container: AppContainer) : ViewModel() {

    fun loadExistingUser(onLoaded: (UserModel) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = container.userRepository.getUser()
            if (user != null) {
                withContext(Dispatchers.Main) { onLoaded(user) }
            }
        }
    }

    fun calculateDailyDeficit(periodLevel: Int): Int {
        return container.userRepository.calculateDailyDeficit(periodLevel).toInt()
    }

    fun calculateRecommendedCalories(profile: UserProfileFields): Int {
        val baseCal = container.userRepository.calculateBaseCalories(
            age = profile.user_age,
            weight = profile.user_weight,
            height = profile.user_height,
            sex = profile.user_sex_at_birth,
            activity = profile.user_activity_level.coerceAtLeast(0)
        )
        return container.userRepository.calculateGoalCalories(
            baseCalories = baseCal,
            goalType = profile.type_goal,
            goalValue = profile.user_goal
        )
    }

    fun prepareInitialProfile(profile: UserProfileFields, onReady: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.userRepository.createUserProfile(
                UserModel(
                    id = 1,
                    age = profile.user_age,
                    sexAtBirth = profile.user_sex_at_birth,
                    weight = profile.user_weight,
                    height = profile.user_height,
                    activity = profile.user_activity_level.coerceAtLeast(0),
                    recommendedCalories = 0,
                    diastolicBloodPressure = 80,
                    systolicBloodPressure = 120
                )
            )
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            container.dataAnalysisRepository.saveWeight(profile.user_weight, today)
            container.appSettings.setIsCleanInstall(false)
            withContext(Dispatchers.Main) { onReady() }
        }
    }

    fun confirmRecommendedCalories(
        profile: UserProfileFields,
        finalCalories: Int,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            container.userRepository.updateWeight(profile.user_weight)
            container.userRepository.updateHeight(profile.user_height)
            container.dataAnalysisRepository.saveWeight(profile.user_weight, today)

            container.appSettings.setWaterWeightCalc(profile.user_weight)
            container.appSettings.setPlanType(profile.type_goal)
            container.appSettings.setRecCal(finalCalories)
            container.appSettings.setIsWeightTrackerChartEnabled(true)

            container.userRepository.updateAge(profile.user_age)
            container.userRepository.updateRecCal(finalCalories)
            container.userRepository.updateActivity(profile.user_activity_level.coerceAtLeast(0))

            withContext(Dispatchers.Main) { onComplete() }
        }
    }

    fun updateBloodPressure(apHi: Int, apLo: Int, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.userRepository.updateApHi(apHi)
            container.userRepository.updateApLo(apLo)
            container.appSettings.setIsBloodPressureDefined(true)
            withContext(Dispatchers.Main) { onComplete() }
        }
    }

    fun initializeFreshStorage(profile: UserProfileFields, todayDate: String, onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.localStorage.dropTables()
            container.localStorage.createTables()

            container.userRepository.createUserProfile(
                UserModel(
                    id = 1,
                    age = profile.user_age,
                    sexAtBirth = profile.user_sex_at_birth,
                    weight = profile.user_weight,
                    height = profile.user_height,
                    activity = profile.user_activity_level.coerceAtLeast(0),
                    recommendedCalories = profile.equation_recommended_calories,
                    diastolicBloodPressure = profile.ap_lo,
                    systolicBloodPressure = profile.ap_hi
                )
            )
            container.dataAnalysisRepository.saveWeight(profile.user_weight, todayDate)

            container.appSettings.setWaterWeightCalc(profile.user_weight)
            container.appSettings.setRecCal(profile.equation_recommended_calories)
            container.appSettings.setUsingAppDate(todayDate)
            container.appSettings.setIsCleanInstall(false)

            withContext(Dispatchers.Main) { onDone() }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UserProfileConfigViewModel(container) as T
                }
            }
    }
}
