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
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

data class ScanUiState(
    val currentTab: Int = 0, // 0: Google Code Scanner, 1: Manual Search
    val showResult: Boolean = false,
    val isLoading: Boolean = false,
    val isCodeEmpty: Boolean = false,
    val noInternet: Boolean = false,
    val bar_code_founded: String = "",
    val foundProduct: ProductData? = null,
    val scannerError: String? = null,
    val gramsInput: String = "100",
    val currentGrams: Double = 100.0,
    val isGramsValid: Boolean = true,
    val parsedPackageGrams: Double? = null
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

    fun updateGramsInput(rawInput: String, onApplyScaled: (ProductData, Double) -> Unit) {
        val filtered = sanitizeGramsInput(rawInput) ?: return
        val normalized = filtered.replace(",", ".").trim()
        val parsed = normalized.toDoubleOrNull()
        val valid = parsed != null && parsed.isFinite() && parsed > 0.0 && parsed <= 100000.0
        val effectiveGrams = if (valid) parsed!! else 0.0

        _uiState.value = _uiState.value.copy(
            gramsInput = filtered,
            currentGrams = effectiveGrams,
            isGramsValid = valid
        )
        _uiState.value.foundProduct?.let { product ->
            onApplyScaled(product, effectiveGrams)
        }
    }

    fun applyGramsPreset(grams: Double, onApplyScaled: (ProductData, Double) -> Unit) {
        if (!grams.isFinite() || grams <= 0.0 || grams > 100000.0) return
        val formatted = formatGramsValue(grams)
        _uiState.value = _uiState.value.copy(
            gramsInput = formatted,
            currentGrams = grams,
            isGramsValid = true
        )
        _uiState.value.foundProduct?.let { product ->
            onApplyScaled(product, grams)
        }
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
            scannerError = null,
            gramsInput = "100",
            currentGrams = 100.0,
            isGramsValid = true,
            parsedPackageGrams = null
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
                    val packageGrams = parsePackageGrams(result.productData.quantity)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isCodeEmpty = false,
                        noInternet = false,
                        foundProduct = result.productData,
                        gramsInput = "100",
                        currentGrams = 100.0,
                        isGramsValid = true,
                        parsedPackageGrams = packageGrams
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
            foundProduct = null,
            scannerError = null,
            gramsInput = "100",
            currentGrams = 100.0,
            isGramsValid = true,
            parsedPackageGrams = null
        )
    }

    companion object {
        private val GRAMS_INPUT_REGEX = Regex("^\\d{0,5}([.,]\\d{0,2})?$")
        private val QUANTITY_REGEX = Regex(
            "(?:^|[\\s,(x×])(\\d+(?:[.,]\\d+)?)\\s*(kg|g|gr|ml|cl|l)(?=$|[\\s,);/])",
            RegexOption.IGNORE_CASE
        )

        internal fun sanitizeGramsInput(raw: String): String? {
            return if (GRAMS_INPUT_REGEX.matches(raw)) raw else null
        }

        internal fun parsePackageGrams(quantityStr: String?): Double? {
            if (quantityStr.isNullOrBlank()) return null
            val match = QUANTITY_REGEX.find(quantityStr) ?: return null
            val value = match.groupValues[1].replace(",", ".").toDoubleOrNull() ?: return null
            if (!value.isFinite() || value <= 0.0) return null
            val grams = when (match.groupValues[2].lowercase(Locale.US)) {
                "kg", "l" -> value * 1000.0
                "cl" -> value * 10.0
                else -> value
            }
            if (grams <= 0.0 || grams > 100000.0) return null
            return round(grams * 10.0) / 10.0
        }

        fun formatGramsValue(value: Double): String {
            if (!value.isFinite() || value <= 0.0) return ""
            return if (abs(value - round(value)) < 0.05) {
                round(value).toInt().toString()
            } else {
                String.format(Locale.US, "%.1f", value)
            }
        }

        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScanViewModel(container) as T
                }
            }
    }
}
