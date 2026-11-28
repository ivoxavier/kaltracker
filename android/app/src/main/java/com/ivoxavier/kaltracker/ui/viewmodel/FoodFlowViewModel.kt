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
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import com.ivoxavier.kaltracker.ui.screens.logicalFields.IngestionFields
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuickListFoodsUiState(
    val allFoods: List<UserFoodModel> = emptyList(),
    val filteredFoods: List<UserFoodModel> = emptyList(),
    val searchQuery: String = "",
    val isSelectMode: Boolean = false,
    val selectedIds: Set<Int> = emptySet()
) {
    val selectionCount: Int get() = selectedIds.size

    fun getCalSelection(): Int {
        return filteredFoods.filter { it.id in selectedIds }.sumOf { it.energy_kcal_100g }
    }

    fun getSelection(): List<UserFoodModel> {
        return filteredFoods.filter { it.id in selectedIds }
    }
}

class FoodFlowViewModel(private val container: AppContainer) : ViewModel() {

    private val _quickListState = MutableStateFlow(QuickListFoodsUiState())
    val quickListState: StateFlow<QuickListFoodsUiState> = _quickListState.asStateFlow()

    fun loadUserFoods() {
        viewModelScope.launch(Dispatchers.IO) {
            val foods = container.ingestionRepository.getUserFoods()
                .sortedBy { it.product_name.lowercase() }
            val query = _quickListState.value.searchQuery
            _quickListState.value = _quickListState.value.copy(
                allFoods = foods,
                filteredFoods = filterFoods(foods, query)
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val current = _quickListState.value
        _quickListState.value = current.copy(
            searchQuery = query,
            filteredFoods = filterFoods(current.allFoods, query)
        )
    }

    private fun filterFoods(foods: List<UserFoodModel>, query: String): List<UserFoodModel> {
        val q = query.trim()
        if (q.isEmpty()) return foods
        return foods.filter { it.product_name.contains(q, ignoreCase = true) }
    }

    fun toggleSelectMode(initialFoodId: Int) {
        val current = _quickListState.value
        if (!current.isSelectMode) {
            _quickListState.value = current.copy(
                isSelectMode = true,
                selectedIds = setOf(initialFoodId)
            )
        } else {
            toggleFoodSelection(initialFoodId)
        }
    }

    fun toggleFoodSelection(foodId: Int) {
        val current = _quickListState.value
        val next = current.selectedIds.toMutableSet()
        if (foodId in next) next.remove(foodId) else next.add(foodId)
        _quickListState.value = current.copy(
            selectedIds = next,
            isSelectMode = next.isNotEmpty()
        )
    }

    fun clearSelection() {
        _quickListState.value = _quickListState.value.copy(
            isSelectMode = false,
            selectedIds = emptySet()
        )
    }

    fun saveSelectedIngestions(mealType: Int, date: String, onDone: () -> Unit) {
        val selected = _quickListState.value.getSelection()
        if (selected.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.saveIngestionsList(selected, mealType, date)
            withContext(Dispatchers.Main) {
                clearSelection()
                onDone()
            }
        }
    }

    fun saveQuickAddition(
        ingestion: IngestionFields,
        date: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = try {
                val repo = container.ingestionRepository
                if (repo.checkUserFoodExists(ingestion.product_name) < 1) {
                    repo.saveUserFood(
                        UserFoodModel(
                            product_name = ingestion.product_name,
                            nutriscore_grade = ingestion.nutriscore,
                            energy_kcal_100g = ingestion.cal,
                            fat_100g = ingestion.fat,
                            carbohydrates_100g = ingestion.carbo,
                            proteins_100g = ingestion.protein
                        )
                    )
                }
                repo.saveIngestion(
                    IngestionModel(
                        name = ingestion.product_name,
                        nutriscore = ingestion.nutriscore,
                        calories = ingestion.cal,
                        fat = ingestion.fat,
                        carbs = ingestion.carbo,
                        protein = ingestion.protein,
                        mealType = ingestion.meal_type,
                        date = date
                    )
                )
            } catch (_: Exception) {
                false
            }
            withContext(Dispatchers.Main) {
                if (ok) loadUserFoods()
                onResult(ok)
            }
        }
    }

    fun saveSetFoodIngestion(
        ingestion: IngestionFields,
        date: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = try {
                val repo = container.ingestionRepository
                if (repo.checkUserFoodExists(ingestion.product_name) < 1) {
                    repo.saveUserFood(
                        UserFoodModel(
                            product_name = ingestion.product_name,
                            nutriscore_grade = ingestion.nutriscore,
                            energy_kcal_100g = ingestion.cal,
                            fat_100g = ingestion.fat,
                            carbohydrates_100g = ingestion.carbo,
                            proteins_100g = ingestion.protein
                        )
                    )
                }
                repo.saveIngestion(
                    IngestionModel(
                        name = ingestion.product_name,
                        nutriscore = ingestion.nutriscore,
                        calories = ingestion.cal_ingested,
                        fat = ingestion.fat_ingested,
                        carbs = ingestion.carbo_ingested,
                        protein = ingestion.protein_ingested,
                        mealType = ingestion.meal_type,
                        date = date
                    )
                )
            } catch (_: Exception) {
                false
            }
            withContext(Dispatchers.Main) {
                if (ok) loadUserFoods()
                onResult(ok)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FoodFlowViewModel(container) as T
                }
            }
    }
}
