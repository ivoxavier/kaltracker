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
import com.ivoxavier.kaltracker.repository.models.IngestionModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class HomeUiState(
    val amount_of_days_back: Int = 1,
    val meal_filter: Int = -1,
    val yesterday_formated_date: String = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE),
    val filteredMeals: List<IngestionModel> = emptyList()
)

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun updateDaysBack(days: Int) {
        val safeDays = days.coerceAtLeast(1)
        val targetDate = LocalDate.now().minusDays(safeDays.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
        _uiState.value = _uiState.value.copy(
            amount_of_days_back = safeDays,
            yesterday_formated_date = targetDate
        )
        if (_uiState.value.meal_filter >= 0) {
            loadPreviousIngestions(targetDate, _uiState.value.meal_filter)
        }
    }

    fun selectMealFilter(mealFilter: Int) {
        _uiState.value = _uiState.value.copy(meal_filter = mealFilter)
        loadPreviousIngestions(_uiState.value.yesterday_formated_date, mealFilter)
    }

    private fun loadPreviousIngestions(date: String, mealType: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val meals = container.ingestionRepository.getMealIngestions(date, mealType)
            _uiState.value = _uiState.value.copy(filteredMeals = meals)
        }
    }

    fun deletePreviousIngestion(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.deleteIngestion(id)
            _uiState.value = _uiState.value.copy(
                filteredMeals = _uiState.value.filteredMeals.filterNot { it.id == id }
            )
        }
    }

    fun reIngestPreviousFood(item: IngestionModel, todayDate: String, onSaved: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val mealFilter = if (_uiState.value.meal_filter >= 0) _uiState.value.meal_filter else item.mealType
            container.ingestionRepository.saveIngestion(
                item.copy(
                    id = -1,
                    mealType = mealFilter,
                    date = todayDate
                )
            )
            withContext(Dispatchers.Main) {
                onSaved()
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(container) as T
                }
            }
    }
}
