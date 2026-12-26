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
import com.ivoxavier.kaltracker.js.Token
import com.ivoxavier.kaltracker.repository.models.NoteModel
import com.ivoxavier.kaltracker.repository.models.TodayIngestionModel
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManageDataViewModel(private val container: AppContainer) : ViewModel() {

    private val _todayIngestions = MutableStateFlow<List<TodayIngestionModel>>(emptyList())
    val todayIngestions: StateFlow<List<TodayIngestionModel>> = _todayIngestions.asStateFlow()

    private val _userFoods = MutableStateFlow<List<UserFoodModel>>(emptyList())
    val userFoods: StateFlow<List<UserFoodModel>> = _userFoods.asStateFlow()

    private val _notes = MutableStateFlow<List<NoteModel>>(emptyList())
    val notes: StateFlow<List<NoteModel>> = _notes.asStateFlow()

    private val _backupDialogMessage = MutableStateFlow<String?>(null)
    val backupDialogMessage: StateFlow<String?> = _backupDialogMessage.asStateFlow()

    // --- Settings ---
    fun toggleStreams(currentEnabled: Boolean, isTokenSet: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isTokenSet) {
                container.appSettings.setToken(Token.generateToken())
            }
            container.appSettings.setIsStreamsEnabled(!currentEnabled)
        }
    }

    fun setStreamKcalConsumption(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.appSettings.setStreamKcalConsumption(enabled) }
    }

    fun setStreamDaysWithoutReg(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.appSettings.setStreamDaysWithoutReg(enabled) }
    }

    fun setGraphsAnimationEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.appSettings.setIsGraphsAnimationEnabled(enabled) }
    }

    fun setAutoCleaning(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.appSettings.setIsAutoCleaning(enabled) }
    }

    // --- Online Sources ---
    fun setOpenFoodFactsEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) { container.appSettings.setIsApiOpenFoodsFactsEnabled(enabled) }
    }

    fun saveGeminiAgentSettings(enabled: Boolean, model: String, apiKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            container.appSettings.setGeminiConfig(enabled, model, apiKey)
        }
    }

    // --- Manage Data ---
    fun deleteTodayIngestions(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.deleteTodayIngestions()
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    fun deleteAllIngestions(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.deleteAllIngestions()
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    fun deleteMonthYearIngestion(month: String, year: String, onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.deleteMonthYearIngestion(month, year)
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    fun deleteAllWaterTracker(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.dataAnalysisRepository.deleteAllWaterTracker()
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    fun deleteAllNotes(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.notesRepository.deleteAllNotes()
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    fun deleteAllWeightTracker(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.dataAnalysisRepository.deleteAllWeightTracker()
            container.appSettings.setIsWeightTrackerChartEnabled(false)
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    // --- Delete Today Ingestion ---
    fun loadTodayIngestions(date: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _todayIngestions.value = container.ingestionRepository.getTodayIngestions(date)
        }
    }

    fun deleteSpecificTodayIngestion(id: Int, onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.deleteSpecificTodayIngestion(id)
            _todayIngestions.value = _todayIngestions.value.filterNot { it.id == id }
            withContext(Dispatchers.Main) { onDone() }
        }
    }

    // --- Manage User Foods List ---
    fun loadUserFoods() {
        viewModelScope.launch(Dispatchers.IO) {
            _userFoods.value = container.ingestionRepository.getUserFoods()
        }
    }

    fun deleteUserFood(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            container.ingestionRepository.deleteUserFood(id)
            _userFoods.value = _userFoods.value.filterNot { it.id == id }
            container.wearSyncManager.syncSnapshotToWatch()
        }
    }

    // --- Notes ---
    fun loadNotes() {
        viewModelScope.launch(Dispatchers.IO) {
            _notes.value = container.notesRepository.getNotes()
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            container.notesRepository.deleteNote(id)
            _notes.value = _notes.value.filterNot { it.id == id }
        }
    }

    // --- Backup & Restore ---
    fun getDisplayExportPath(): String = container.backupRestoreService.getDisplayExportPath()
    fun getDisplayImportPath(): String = container.backupRestoreService.getDisplayImportPath()

    fun exportData() {
        viewModelScope.launch(Dispatchers.IO) {
            val result = container.backupRestoreService.exportData()
            _backupDialogMessage.value = if (result.isSuccess) {
                "Data exported successfully!"
            } else {
                "Something went wrong, please verify Logs"
            }
        }
    }

    fun verifyAndImportData(onSuccessRefresh: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!container.backupRestoreService.verifyImportFiles()) {
                _backupDialogMessage.value = "Verify if files exist in the Import folder."
                return@launch
            }
            val result = container.backupRestoreService.importData()
            if (result.isSuccess) {
                _backupDialogMessage.value = "Data loaded! We recommend restarting the app."
                withContext(Dispatchers.Main) { onSuccessRefresh() }
            } else {
                _backupDialogMessage.value = "Data not loaded, please check logs"
            }
        }
    }

    fun dismissBackupDialog() {
        _backupDialogMessage.value = null
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ManageDataViewModel(container) as T
                }
            }
    }
}
