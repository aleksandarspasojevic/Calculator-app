package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CalculationError
import com.example.ui.theme.LocalCalculatorKeyPalette

@Composable
fun CalculatorDisplay(
    expression: String,
    livePreview: String,
    error: CalculationError?,
    justEvaluated: Boolean,
    isDegreeMode: Boolean,
    isInverseMode: Boolean,
    isScientificExpanded: Boolean,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorKeyPalette.current
    val scrollState = rememberScrollState()

    LaunchedEffect(expression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val displayShape = RoundedCornerShape(28.dp)
    val surfaceGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    )

    val copyableValue = when {
        error != null -> ""
        livePreview.isNotEmpty() -> livePreview
        justEvaluated && expression.isNotEmpty() -> expression
        expression.isNotEmpty() && expression.all { it.isDigit() || it == '.' || it == '-' || it == '−' } -> expression
        else -> ""
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(displayShape)
            .background(surfaceGradient)
            .border(
                width = 1.dp,
                color = if (error != null) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = displayShape
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Status indicators + copy button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isScientificExpanded) {
                        StatusChip(
                            label = if (isDegreeMode) {
                                stringResource(R.string.degree_mode)
                            } else {
                                stringResource(R.string.radian_mode)
                            },
                            isHighlighted = true
                        )
                    }
                    AnimatedVisibility(visible = isScientificExpanded && isInverseMode) {
                        StatusChip(
                            label = stringResource(R.string.inverse_mode),
                            isHighlighted = true
                        )
                    }
                }

                AnimatedVisibility(
                    visible = copyableValue.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = { onCopyResult(copyableValue) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("copy_result_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.copy_result),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Expression Line
            val primaryFontSize = when {
                expression.length > 18 -> 32.sp
                expression.length > 12 -> 40.sp
                else -> 52.sp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(scrollState)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = expression.ifEmpty { "0" },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = primaryFontSize,
                            lineHeight = (primaryFontSize.value + 8).sp,
                            fontWeight = if (justEvaluated) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = when {
                            error != null -> MaterialTheme.colorScheme.error
                            expression.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("display_expression")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Live Preview / Error Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 32.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                when {
                    error != null -> {
                        val errorText = when (error) {
                            CalculationError.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
                            CalculationError.DOMAIN_ERROR -> stringResource(R.string.error_domain)
                            CalculationError.SYNTAX_ERROR -> stringResource(R.string.error_syntax)
                            CalculationError.OVERFLOW -> stringResource(R.string.error_overflow)
                        }
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("display_error")
                        )
                    }
                    livePreview.isNotEmpty() -> {
                        Text(
                            text = "= $livePreview",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.operatorContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("display_preview")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    isHighlighted: Boolean
) {
    val palette = LocalCalculatorKeyPalette.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isHighlighted) palette.scientificActiveContainer else palette.scientificContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isHighlighted) palette.scientificActiveContent else palette.scientificContent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
