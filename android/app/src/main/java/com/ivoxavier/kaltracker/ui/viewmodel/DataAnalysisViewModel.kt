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
import com.ivoxavier.kaltracker.repository.models.ChartBarData
import com.ivoxavier.kaltracker.repository.models.ChartLineData
import com.ivoxavier.kaltracker.repository.models.MonthFoodModel
import com.ivoxavier.kaltracker.repository.models.MonthlyAverageModel
import com.ivoxavier.kaltracker.repository.services.remote.aiagent.AiAgentResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class BodyMeasuresUiState(
    val user_height: Int = 0,
    val user_weight: Double = 0.0,
    val user_sex_at_birth: Int = 0,
    val user_bmi: Double = 0.0,
    val user_ideal_weight: Double = 0.0,
    val user_ap_hi: Int = 0,
    val user_ap_lo: Int = 0,
    val bmiIndex: Int = 2,
    val bpIndex: Int = 0
)

data class GraphsUiState(
    val lineData: ChartLineData = ChartLineData(),
    val barData: ChartBarData = ChartBarData()
)

data class AiChatMessage(
    val role: String, // "user", "agent", "agent_loading"
    val text: String
)

class DataAnalysisViewModel(private val container: AppContainer) : ViewModel() {

    private val _averageCalories = MutableStateFlow<List<MonthlyAverageModel>>(emptyList())
    val averageCalories: StateFlow<List<MonthlyAverageModel>> = _averageCalories.asStateFlow()

    private val _monthFoods = MutableStateFlow<List<MonthFoodModel>>(emptyList())
    val monthFoods: StateFlow<List<MonthFoodModel>> = _monthFoods.asStateFlow()

    private val _graphsState = MutableStateFlow(GraphsUiState())
    val graphsState: StateFlow<GraphsUiState> = _graphsState.asStateFlow()

    private val _bodyMeasuresState = MutableStateFlow(BodyMeasuresUiState())
    val bodyMeasuresState: StateFlow<BodyMeasuresUiState> = _bodyMeasuresState.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private var aiPrompt: String = ""

    fun loadAverageCalories(year: String = LocalDate.now().year.toString()) {
        viewModelScope.launch(Dispatchers.IO) {
            _averageCalories.value = container.ingestionRepository.getAverageCalories(year)
        }
    }

    fun loadFoodsForMonth(month: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _monthFoods.value = container.ingestionRepository.getAllFoodsMonth(month)
        }
    }

    fun reloadCharts(dateFrom: String, dateTo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val line = container.dataAnalysisRepository.getChartLineData(dateFrom, dateTo)
            val bar = container.dataAnalysisRepository.getChartBarData()
            _graphsState.value = GraphsUiState(lineData = line, barData = bar)
        }
    }

    fun loadBodyMeasures() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = container.userRepository.getUser() ?: return@launch
            val bmi = if (user.height > 0) container.userRepository.getBmi(user.height, user.weight) else 0.0
            val ideal = if (user.height > 0) container.userRepository.getIdealWeight(user.sexAtBirth, user.height) else 0.0
            val bmiIdx = container.userRepository.getBmiIndex(bmi)
            val bpIdx = container.userRepository.getBloodPressureIndex(user.systolicBloodPressure, user.diastolicBloodPressure)

            _bodyMeasuresState.value = BodyMeasuresUiState(
                user_height = user.height,
                user_weight = user.weight,
                user_sex_at_birth = user.sexAtBirth,
                user_bmi = bmi,
                user_ideal_weight = ideal,
                user_ap_hi = user.systolicBloodPressure,
                user_ap_lo = user.diastolicBloodPressure,
                bmiIndex = bmiIdx,
                bpIndex = bpIdx
            )
        }
    }

    fun initAiAgentSession() {
        if (_aiChatMessages.value.isNotEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            getUserProfileContext()
            _aiChatMessages.value = listOf(
                AiChatMessage(
                    role = "agent",
                    text = "Hello! I have analyzed your health and nutrition data. What would you like to know today?"
                )
            )
        }
    }

    private fun getUserProfileContext() {
        val user = container.userRepository.getUser()
        val sex = if (user?.sexAtBirth == 0) "M" else "W"
        val age = user?.age ?: 0
        val goal = user?.recommendedCalories ?: 0
        val weight = user?.weight ?: 0.0
        val height = user?.height ?: 0
        val activity = when (user?.activity) {
            0 -> "Very Light"
            1 -> "Light"
            2 -> "Moderate"
            else -> "Heavy"
        }
        val apHi = user?.systolicBloodPressure ?: 0
        val apLo = user?.diastolicBloodPressure ?: 0
        val weightHistory = container.dataAnalysisRepository.getWeightTracker()

        aiPrompt = "You are a health and nutrition AI assistant inside the Kaltracker app. " +
            "Here is the user's current data context:\n" +
            "- Sex: $sex\n" +
            "- Age: $age years\n" +
            "- Height: $height cm\n" +
            "- Current Weight: $weight kg\n" +
            "- Activity Level: $activity\n" +
            "- Target Daily Calories: $goal kcal\n" +
            "- Blood Pressure (Sys/Dia): $apHi/$apLo\n" +
            "- Weight History over time (kg): ${weightHistory.joinToString(", ")}\n\n" +
            "Answer the user's questions taking these metrics into account. Keep answers concise and helpful."
    }

    fun sendAiMessage(userText: String) {
        val clean = userText.trim()
        if (clean.isEmpty()) return

        _aiChatMessages.value = _aiChatMessages.value +
            AiChatMessage("user", clean) +
            AiChatMessage("agent_loading", "Thinking...")

        viewModelScope.launch(Dispatchers.IO) {
            val connected = container.internetChecker.checkInternetConnection()
            if (!connected) {
                replaceLoadingWith("Error: No internet connection. Please check your network and try again.")
                return@launch
            }
            val settings = container.appSettings.currentSettings()
            val result = container.askYourAgent.sendMessage(
                provider = "gemini",
                apiKey = settings.agent_gemini_key,
                modelName = settings.agent_gemini_model,
                systemPrompt = aiPrompt,
                userMessage = clean
            )
            when (result) {
                is AiAgentResult.ResponseReceived -> replaceLoadingWith(result.response)
                is AiAgentResult.ErrorOccurred -> replaceLoadingWith("Error: ${result.error}")
            }
        }
    }

    private fun replaceLoadingWith(agentText: String) {
        val current = _aiChatMessages.value.toMutableList()
        if (current.isNotEmpty() && current.last().role == "agent_loading") {
            current.removeAt(current.lastIndex)
        }
        current.add(AiChatMessage("agent", agentText))
        _aiChatMessages.value = current
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DataAnalysisViewModel(container) as T
                }
            }
    }
}
