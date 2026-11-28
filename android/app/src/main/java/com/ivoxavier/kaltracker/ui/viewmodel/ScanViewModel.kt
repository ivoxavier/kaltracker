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
import com.ivoxavier.kaltracker.repository.models.ProductData
import com.ivoxavier.kaltracker.repository.services.remote.openfoodfacts.OpenFoodFactsResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ScanUiState(
    val currentTab: Int = 0, // 0: Google Code Scanner, 1: Manual Search
    val showResult: Boolean = false,
    val isLoading: Boolean = false,
    val isCodeEmpty: Boolean = false,
    val noInternet: Boolean = false,
    val bar_code_founded: String = "",
    val foundProduct: ProductData? = null,
    val scannerError: String? = null
)

class ScanViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun setTab(index: Int) {
        _uiState.value = _uiState.value.copy(currentTab = index, scannerError = null)
    }

    fun setScannerError(message: String?) {
        _uiState.value = _uiState.value.copy(scannerError = message)
    }

    fun processBarcode(code: String, onProductFound: (ProductData) -> Unit) {
        val cleanCode = code.trim()
        if (cleanCode.isEmpty()) return

        _uiState.value = _uiState.value.copy(
            bar_code_founded = cleanCode,
            showResult = true,
            isLoading = true,
            noInternet = false,
            isCodeEmpty = false,
            foundProduct = null,
            scannerError = null
        )

        viewModelScope.launch(Dispatchers.IO) {
            val isConnected = container.internetChecker.checkInternetConnection()
            if (!isConnected) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    noInternet = true
                )
                return@launch
            }

            when (val result = container.openFoodFactsService.fetchProduct(cleanCode)) {
                is OpenFoodFactsResult.ProductFound -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isCodeEmpty = false,
                        noInternet = false,
                        foundProduct = result.productData
                    )
                    withContext(Dispatchers.Main) {
                        onProductFound(result.productData)
                    }
                }
                is OpenFoodFactsResult.ProductNotFound -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isCodeEmpty = true,
                        noInternet = false
                    )
                }
                is OpenFoodFactsResult.NetworkError -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        noInternet = true
                    )
                }
            }
        }
    }

    fun resetScanner() {
        _uiState.value = _uiState.value.copy(
            showResult = false,
            isLoading = false,
            isCodeEmpty = false,
            noInternet = false,
            scannerError = null
        )
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScanViewModel(container) as T
                }
            }
    }
}
