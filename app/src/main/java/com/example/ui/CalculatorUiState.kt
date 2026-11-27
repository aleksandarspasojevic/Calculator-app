package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.domain.CalculationError

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
data class CalculationHistoryItem(
    val id: Long,
    val expression: String,
    val result: String,
    val isDegreeMode: Boolean
)

@Immutable
data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val error: CalculationError? = null,
    val justEvaluated: Boolean = false,
    val isScientificExpanded: Boolean = false,
    val isDegreeMode: Boolean = true,
    val isInverseMode: Boolean = false,
    val history: List<CalculationHistoryItem> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)
