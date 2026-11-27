package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalCalculatorKeyPalette

enum class KeyRole {
    NUMBER,
    FUNCTION,
    OPERATOR,
    EQUALS,
    CLEAR,
    SCIENTIFIC,
    SCIENTIFIC_ACTIVE
}

@Composable
fun CalculatorKeypad(
    isScientificExpanded: Boolean,
    isDegreeMode: Boolean,
    isInverseMode: Boolean,
    compactHeight: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onParenthesisSmart: () -> Unit,
    onOpenParenthesis: () -> Unit,
    onCloseParenthesis: () -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onPercent: () -> Unit,
    onPostfixOperator: (String) -> Unit,
    onReciprocal: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onToggleInverse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = if (compactHeight) 6.dp else 10.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        AnimatedVisibility(
            visible = isScientificExpanded,
            enter = expandVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(),
            exit = shrinkVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ) + fadeOut()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp),
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                val sciHeight = if (compactHeight) 48.dp else 50.dp
                // Scientific Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    SciKey(
                        label = if (isDegreeMode) stringResource(R.string.degree_mode) else stringResource(R.string.radian_mode),
                        role = KeyRole.SCIENTIFIC_ACTIVE,
                        height = sciHeight,
                        testTag = "key_angle_mode",
                        onClick = onToggleAngleUnit
                    )
                    SciKey(
                        label = stringResource(R.string.inverse_mode),
                        role = if (isInverseMode) KeyRole.SCIENTIFIC_ACTIVE else KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_inverse",
                        onClick = onToggleInverse
                    )
                    SciKey(
                        label = if (isInverseMode) "sin⁻¹" else "sin",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_sin",
                        onClick = { onFunction(if (isInverseMode) "sin⁻¹(" else "sin(") }
                    )
                    SciKey(
                        label = if (isInverseMode) "cos⁻¹" else "cos",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_cos",
                        onClick = { onFunction(if (isInverseMode) "cos⁻¹(" else "cos(") }
                    )
                    SciKey(
                        label = if (isInverseMode) "tan⁻¹" else "tan",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_tan",
                        onClick = { onFunction(if (isInverseMode) "tan⁻¹(" else "tan(") }
                    )
                }

                // Scientific Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    SciKey(
                        label = "ln",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_ln",
                        onClick = { onFunction("ln(") }
                    )
                    SciKey(
                        label = "log",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_log",
                        onClick = { onFunction("log(") }
                    )
                    SciKey(
                        label = if (isInverseMode) "x²" else "√",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_sqrt",
                        onClick = {
                            if (isInverseMode) onPostfixOperator("^2") else onFunction("√(")
                        }
                    )
                    SciKey(
                        label = "xʸ",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_power",
                        onClick = { onOperator("^") }
                    )
                    SciKey(
                        label = "x!",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_factorial",
                        onClick = { onPostfixOperator("!") }
                    )
                }

                // Scientific Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    SciKey(
                        label = "(",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_open_paren",
                        onClick = onOpenParenthesis
                    )
                    SciKey(
                        label = ")",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_close_paren",
                        onClick = onCloseParenthesis
                    )
                    SciKey(
                        label = "π",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_pi",
                        onClick = { onConstant("π") }
                    )
                    SciKey(
                        label = "e",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_e",
                        onClick = { onConstant("e") }
                    )
                    SciKey(
                        label = "1/x",
                        role = KeyRole.SCIENTIFIC,
                        height = sciHeight,
                        testTag = "key_reciprocal",
                        onClick = onReciprocal
                    )
                }
            }
        }

        // Standard 5x4 Keypad
        val mainGridModifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = true)

        Column(
            modifier = mainGridModifier,
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            // Row 1: AC, ± or (), %, ÷
            KeypadRow(gap = gap, modifier = Modifier.weight(1f)) {
                CalcKey(
                    label = "AC",
                    role = KeyRole.CLEAR,
                    fontSize = 20.sp,
                    contentDesc = stringResource(R.string.cd_clear_all),
                    testTag = "key_clear",
                    onClick = onClearAll
                )
                if (isScientificExpanded) {
                    CalcKey(
                        label = "±",
                        role = KeyRole.FUNCTION,
                        fontSize = 24.sp,
                        testTag = "key_toggle_sign",
                        onClick = onToggleSign
                    )
                } else {
                    CalcKey(
                        label = "( )",
                        role = KeyRole.FUNCTION,
                        fontSize = 20.sp,
                        testTag = "key_parens",
                        onClick = onParenthesisSmart
                    )
                }
                CalcKey(
                    label = "%",
                    role = KeyRole.FUNCTION,
                    fontSize = 24.sp,
                    testTag = "key_percent",
                    onClick = onPercent
                )
                CalcKey(
                    label = "÷",
                    role = KeyRole.OPERATOR,
                    fontSize = 28.sp,
                    testTag = "key_divide",
                    onClick = { onOperator("÷") }
                )
            }

            // Row 2: 7, 8, 9, ×
            KeypadRow(gap = gap, modifier = Modifier.weight(1f)) {
                CalcKey(label = "7", role = KeyRole.NUMBER, testTag = "key_7", onClick = { onDigit("7") })
                CalcKey(label = "8", role = KeyRole.NUMBER, testTag = "key_8", onClick = { onDigit("8") })
                CalcKey(label = "9", role = KeyRole.NUMBER, testTag = "key_9", onClick = { onDigit("9") })
                CalcKey(
                    label = "×",
                    role = KeyRole.OPERATOR,
                    fontSize = 28.sp,
                    testTag = "key_multiply",
                    onClick = { onOperator("×") }
                )
            }

            // Row 3: 4, 5, 6, −
            KeypadRow(gap = gap, modifier = Modifier.weight(1f)) {
                CalcKey(label = "4", role = KeyRole.NUMBER, testTag = "key_4", onClick = { onDigit("4") })
                CalcKey(label = "5", role = KeyRole.NUMBER, testTag = "key_5", onClick = { onDigit("5") })
                CalcKey(label = "6", role = KeyRole.NUMBER, testTag = "key_6", onClick = { onDigit("6") })
                CalcKey(
                    label = "−",
                    role = KeyRole.OPERATOR,
                    fontSize = 28.sp,
                    testTag = "key_minus",
                    onClick = { onOperator("−") }
                )
            }

            // Row 4: 1, 2, 3, +
            KeypadRow(gap = gap, modifier = Modifier.weight(1f)) {
                CalcKey(label = "1", role = KeyRole.NUMBER, testTag = "key_1", onClick = { onDigit("1") })
                CalcKey(label = "2", role = KeyRole.NUMBER, testTag = "key_2", onClick = { onDigit("2") })
                CalcKey(label = "3", role = KeyRole.NUMBER, testTag = "key_3", onClick = { onDigit("3") })
                CalcKey(
                    label = "+",
                    role = KeyRole.OPERATOR,
                    fontSize = 28.sp,
                    testTag = "key_plus",
                    onClick = { onOperator("+") }
                )
            }

            // Row 5: 0, ., ⌫, =
            KeypadRow(gap = gap, modifier = Modifier.weight(1f)) {
                CalcKey(label = "0", role = KeyRole.NUMBER, testTag = "key_0", onClick = { onDigit("0") })
                CalcKey(label = ".", role = KeyRole.NUMBER, fontSize = 28.sp, testTag = "key_decimal", onClick = onDecimal)
                CalcKeyIcon(
                    role = KeyRole.FUNCTION,
                    contentDesc = stringResource(R.string.cd_backspace),
                    testTag = "key_backspace",
                    onClick = onBackspace
                ) { tint ->
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                CalcKey(
                    label = "=",
                    role = KeyRole.EQUALS,
                    fontSize = 30.sp,
                    contentDesc = stringResource(R.string.cd_equals),
                    testTag = "key_equals",
                    onClick = onEquals
                )
            }
        }
    }
}

@Composable
private fun KeypadRow(
    gap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        content = content
    )
}

@Composable
private fun RowScope.SciKey(
    label: String,
    role: KeyRole,
    height: Dp,
    testTag: String,
    onClick: () -> Unit
) {
    TactileKeySurface(
        role = role,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .weight(1f)
            .height(height)
            .testTag(testTag),
        onClick = onClick
    ) { contentColor ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun RowScope.CalcKey(
    label: String,
    role: KeyRole,
    testTag: String,
    fontSize: TextUnit = 26.sp,
    contentDesc: String? = null,
    onClick: () -> Unit
) {
    val shape = when (role) {
        KeyRole.EQUALS -> RoundedCornerShape(24.dp)
        KeyRole.OPERATOR -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(20.dp)
    }

    TactileKeySurface(
        role = role,
        shape = shape,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(
                if (contentDesc != null) {
                    Modifier.semantics { contentDescription = contentDesc }
                } else {
                    Modifier
                }
            )
            .testTag(testTag),
        onClick = onClick
    ) { contentColor ->
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = fontSize,
                fontWeight = if (role == KeyRole.EQUALS || role == KeyRole.OPERATOR || role == KeyRole.CLEAR) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                }
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun RowScope.CalcKeyIcon(
    role: KeyRole,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable (Color) -> Unit
) {
    TactileKeySurface(
        role = role,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .semantics { contentDescription = contentDesc }
            .testTag(testTag),
        onClick = onClick
    ) { contentColor ->
        iconContent(contentColor)
    }
}

@Composable
private fun TactileKeySurface(
    role: KeyRole,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable (Color) -> Unit
) {
    val palette = LocalCalculatorKeyPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val targetContainer = when (role) {
        KeyRole.NUMBER -> palette.numberContainer
        KeyRole.FUNCTION -> palette.functionContainer
        KeyRole.OPERATOR -> palette.operatorContainer
        KeyRole.EQUALS -> palette.equalsContainer
        KeyRole.CLEAR -> palette.clearContainer
        KeyRole.SCIENTIFIC -> palette.scientificContainer
        KeyRole.SCIENTIFIC_ACTIVE -> palette.scientificActiveContainer
    }

    val targetContent = when (role) {
        KeyRole.NUMBER -> palette.numberContent
        KeyRole.FUNCTION -> palette.functionContent
        KeyRole.OPERATOR -> palette.operatorContent
        KeyRole.EQUALS -> palette.equalsContent
        KeyRole.CLEAR -> palette.clearContent
        KeyRole.SCIENTIFIC -> palette.scientificContent
        KeyRole.SCIENTIFIC_ACTIVE -> palette.scientificActiveContent
    }

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) targetContainer.copy(alpha = 0.82f) else targetContainer,
        label = "keyColor"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "keyScale"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        tonalElevation = if (role == KeyRole.NUMBER) 1.dp else 0.dp,
        shadowElevation = if (role == KeyRole.EQUALS) 4.dp else 0.dp,
        modifier = modifier.scale(scale)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            content(targetContent)
        }
    }
}
