package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.HistorySupportingPane
import com.example.ui.theme.LocalCalculatorKeyPalette
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }

    val copiedMessage = stringResource(R.string.copied_to_clipboard)
    val copyToClipboard: (String) -> Unit = { value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Kalkulator rezultat", value))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            val isExpandedWidth = maxWidth >= 720.dp
            val isCompactHeight = maxHeight < 640.dp

            if (isExpandedWidth) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalculatorTopBar(
                            isScientificExpanded = uiState.isScientificExpanded,
                            themeMode = uiState.themeMode,
                            historyCount = uiState.history.size,
                            showHistoryButton = false,
                            onToggleScientific = viewModel::onToggleScientific,
                            onOpenHistory = { showHistorySheet = true },
                            onCycleTheme = viewModel::onCycleTheme
                        )

                        CalculatorDisplay(
                            expression = uiState.expression,
                            livePreview = uiState.livePreview,
                            error = uiState.error,
                            justEvaluated = uiState.justEvaluated,
                            isDegreeMode = uiState.isDegreeMode,
                            isInverseMode = uiState.isInverseMode,
                            isScientificExpanded = uiState.isScientificExpanded,
                            onCopyResult = copyToClipboard
                        )

                        CalculatorKeypad(
                            isScientificExpanded = uiState.isScientificExpanded,
                            isDegreeMode = uiState.isDegreeMode,
                            isInverseMode = uiState.isInverseMode,
                            compactHeight = isCompactHeight,
                            onDigit = viewModel::onDigit,
                            onDecimal = viewModel::onDecimal,
                            onOperator = viewModel::onOperator,
                            onParenthesisSmart = viewModel::onParenthesisSmart,
                            onOpenParenthesis = viewModel::onOpenParenthesis,
                            onCloseParenthesis = viewModel::onCloseParenthesis,
                            onFunction = viewModel::onFunction,
                            onConstant = viewModel::onConstant,
                            onPercent = viewModel::onPercent,
                            onPostfixOperator = viewModel::onPostfixOperator,
                            onReciprocal = viewModel::onReciprocal,
                            onToggleSign = viewModel::onToggleSign,
                            onBackspace = viewModel::onBackspace,
                            onClearAll = viewModel::onClearAll,
                            onEquals = viewModel::onEquals,
                            onToggleAngleUnit = viewModel::onToggleAngleUnit,
                            onToggleInverse = viewModel::onToggleInverse,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HistorySupportingPane(
                        history = uiState.history,
                        onInsertItem = viewModel::onInsertHistoryItem,
                        onCopyResult = copyToClipboard,
                        onClearHistory = viewModel::onClearHistory,
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                        .align(Alignment.Center),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
                ) {
                    CalculatorTopBar(
                        isScientificExpanded = uiState.isScientificExpanded,
                        themeMode = uiState.themeMode,
                        historyCount = uiState.history.size,
                        showHistoryButton = true,
                        onToggleScientific = viewModel::onToggleScientific,
                        onOpenHistory = { showHistorySheet = true },
                        onCycleTheme = viewModel::onCycleTheme
                    )

                    CalculatorDisplay(
                        expression = uiState.expression,
                        livePreview = uiState.livePreview,
                        error = uiState.error,
                        justEvaluated = uiState.justEvaluated,
                        isDegreeMode = uiState.isDegreeMode,
                        isInverseMode = uiState.isInverseMode,
                        isScientificExpanded = uiState.isScientificExpanded,
                        onCopyResult = copyToClipboard
                    )

                    CalculatorKeypad(
                        isScientificExpanded = uiState.isScientificExpanded,
                        isDegreeMode = uiState.isDegreeMode,
                        isInverseMode = uiState.isInverseMode,
                        compactHeight = isCompactHeight,
                        onDigit = viewModel::onDigit,
                        onDecimal = viewModel::onDecimal,
                        onOperator = viewModel::onOperator,
                        onParenthesisSmart = viewModel::onParenthesisSmart,
                        onOpenParenthesis = viewModel::onOpenParenthesis,
                        onCloseParenthesis = viewModel::onCloseParenthesis,
                        onFunction = viewModel::onFunction,
                        onConstant = viewModel::onConstant,
                        onPercent = viewModel::onPercent,
                        onPostfixOperator = viewModel::onPostfixOperator,
                        onReciprocal = viewModel::onReciprocal,
                        onToggleSign = viewModel::onToggleSign,
                        onBackspace = viewModel::onBackspace,
                        onClearAll = viewModel::onClearAll,
                        onEquals = viewModel::onEquals,
                        onToggleAngleUnit = viewModel::onToggleAngleUnit,
                        onToggleInverse = viewModel::onToggleInverse,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showHistorySheet) {
        HistoryBottomSheet(
            history = uiState.history,
            onDismiss = { showHistorySheet = false },
            onInsertItem = viewModel::onInsertHistoryItem,
            onCopyResult = copyToClipboard,
            onClearHistory = viewModel::onClearHistory
        )
    }
}

@Composable
private fun CalculatorTopBar(
    isScientificExpanded: Boolean,
    themeMode: ThemeMode,
    historyCount: Int,
    showHistoryButton: Boolean,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onCycleTheme: () -> Unit
) {
    val palette = LocalCalculatorKeyPalette.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = isScientificExpanded,
                onClick = onToggleScientific,
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.scientificActiveContainer,
                    selectedLabelColor = palette.scientificActiveContent,
                    selectedLeadingIconColor = palette.scientificActiveContent
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Functions,
                        contentDescription = stringResource(R.string.cd_toggle_scientific),
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = {
                    Text(
                        text = if (isScientificExpanded) {
                            stringResource(R.string.basic_mode)
                        } else {
                            stringResource(R.string.scientific_mode)
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                modifier = Modifier.testTag("toggle_scientific_chip")
            )

            if (showHistoryButton) {
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("history_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (historyCount > 0) {
                                Badge {
                                    Text(text = if (historyCount > 99) "99+" else historyCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = stringResource(R.string.cd_history),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            IconButton(
                onClick = onCycleTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("theme_toggle_button")
            ) {
                val themeIcon = when (themeMode) {
                    ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                    ThemeMode.DARK -> Icons.Rounded.DarkMode
                    ThemeMode.LIGHT -> Icons.Rounded.LightMode
                }
                Icon(
                    imageVector = themeIcon,
                    contentDescription = stringResource(R.string.theme_toggle),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
