package tachiyomi.presentation.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme

/**
 * Bespoke KomiKuru Tactile Studio Dialog — NEVER stock Material 3 AlertDialog.
 * 28.dp rounded elevated container, 1.dp crisp hairline border, optional icon well,
 * tight-tracked Plus Jakarta Sans title, spacious content, and aligned full-pill actions.
 */
@Composable
fun KmkDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    buttons: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val kmk = KmkTheme.colors
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .sizeIn(minWidth = 280.dp, maxWidth = 520.dp),
            shape = KmkShapeTokens.Dialog,
            color = kmk.cardElevated,
            contentColor = kmk.textPrimary,
            border = KmkTheme.strongBorderStroke,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .align(Alignment.CenterHorizontally),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides kmk.accent) {
                            icon()
                        }
                    }
                }
                if (title != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        contentAlignment = if (icon != null) Alignment.Center else Alignment.CenterStart,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides kmk.textPrimary) {
                            ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                                title()
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    content = content,
                )
                if (buttons != null) {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        content = buttons,
                    )
                }
            }
        }
    }
}

/**
 * Drop-in bespoke replacement for `androidx.compose.material3.AlertDialog` across the entire app.
 * Renders our custom 28.dp Tactile Studio container with crisp border and full-pill action buttons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KmkAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
) {
    val kmk = KmkTheme.colors
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .sizeIn(minWidth = 280.dp, maxWidth = 520.dp),
            shape = KmkShapeTokens.Dialog,
            color = kmk.cardElevated,
            contentColor = kmk.textPrimary,
            border = KmkTheme.strongBorderStroke,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .align(Alignment.CenterHorizontally),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides kmk.accent) {
                            icon()
                        }
                    }
                }
                if (title != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (text != null) 14.dp else 20.dp),
                        contentAlignment = if (icon != null) Alignment.Center else Alignment.CenterStart,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides kmk.textPrimary) {
                            ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                                title()
                            }
                        }
                    }
                }
                if (text != null) {
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                    ) {
                        CompositionLocalProvider(LocalContentColor provides kmk.textSecondary) {
                            ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                                text()
                            }
                        }
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (dismissButton != null) {
                        CompositionLocalProvider(LocalContentColor provides kmk.textPrimary) {
                            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                                dismissButton()
                            }
                        }
                    }
                    CompositionLocalProvider(LocalContentColor provides kmk.accent) {
                        ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Custom rounded well text input built on [BasicTextField] — NEVER stock M3 OutlinedTextField.
 * Overload for Compose Foundation [TextFieldState].
 */
@Composable
fun KmkTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    showClearButton: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
) {
    val kmk = KmkTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> kmk.accent
            isFocused -> kmk.inkPill
            else -> kmk.border
        },
        animationSpec = tween(150),
        label = "kmkTextFieldBorder",
    )
    val borderWidth = if (isFocused || isError) 1.5.dp else 1.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) kmk.accent else kmk.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .clip(KmkShapeTokens.Input)
                .background(if (enabled) kmk.well else kmk.canvas)
                .border(borderWidth, borderColor, KmkShapeTokens.Input)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingIcon != null) {
                CompositionLocalProvider(LocalContentColor provides kmk.textSecondary) {
                    leadingIcon()
                }
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    state = state,
                    enabled = enabled,
                    readOnly = readOnly,
                    inputTransformation = inputTransformation,
                    lineLimits = lineLimits,
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = onKeyboardAction,
                    interactionSource = interactionSource,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = if (enabled) kmk.textPrimary else kmk.textTertiary,
                    ),
                    cursorBrush = SolidColor(if (isError) kmk.accent else kmk.inkPill),
                    modifier = Modifier.fillMaxWidth(),
                    decorator = { innerTextField ->
                        if (state.text.isEmpty() && !placeholder.isNullOrBlank()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = kmk.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    },
                )
            }
            if (trailingIcon != null) {
                CompositionLocalProvider(LocalContentColor provides kmk.textSecondary) {
                    trailingIcon()
                }
            } else if (showClearButton && enabled && !readOnly && state.text.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(kmk.wellActive)
                        .clickable { state.clearText() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = kmk.textPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) kmk.accent else kmk.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

/**
 * Custom rounded well text input built on [BasicTextField] — NEVER stock M3 OutlinedTextField.
 * Overload for classic `(value: String, onValueChange: (String) -> Unit)`.
 */
@Composable
fun KmkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    showClearButton: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val kmk = KmkTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> kmk.accent
            isFocused -> kmk.inkPill
            else -> kmk.border
        },
        animationSpec = tween(150),
        label = "kmkTextFieldBorder",
    )
    val borderWidth = if (isFocused || isError) 1.5.dp else 1.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isError) kmk.accent else kmk.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .clip(KmkShapeTokens.Input)
                .background(if (enabled) kmk.well else kmk.canvas)
                .border(borderWidth, borderColor, KmkShapeTokens.Input)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingIcon != null) {
                CompositionLocalProvider(LocalContentColor provides kmk.textSecondary) {
                    leadingIcon()
                }
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    readOnly = readOnly,
                    singleLine = singleLine,
                    maxLines = maxLines,
                    minLines = minLines,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    visualTransformation = visualTransformation,
                    interactionSource = interactionSource,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = if (enabled) kmk.textPrimary else kmk.textTertiary,
                    ),
                    cursorBrush = SolidColor(if (isError) kmk.accent else kmk.inkPill),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty() && !placeholder.isNullOrBlank()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = kmk.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    },
                )
            }
            if (trailingIcon != null) {
                CompositionLocalProvider(LocalContentColor provides kmk.textSecondary) {
                    trailingIcon()
                }
            } else if (showClearButton && enabled && !readOnly && value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(kmk.wellActive)
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = kmk.textPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) kmk.accent else kmk.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

/**
 * Bespoke animated spring pill toggle — NEVER stock M3 Switch.
 * Crisp contrast in both Light and Pure Dark AMOLED modes.
 */
@Composable
fun KmkSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val kmk = KmkTheme.colors
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> kmk.well
            checked -> kmk.inkPill
            else -> kmk.wellActive
        },
        animationSpec = tween(160),
        label = "kmkSwitchTrack",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> kmk.border
            checked -> kmk.inkPill
            else -> kmk.borderStrong
        },
        animationSpec = tween(160),
        label = "kmkSwitchBorder",
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> kmk.textTertiary
            checked -> kmk.onInkPill
            else -> kmk.textPrimary
        },
        animationSpec = tween(160),
        label = "kmkSwitchThumb",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "kmkSwitchOffset",
    )
    val clickModifier = if (onCheckedChange != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Switch,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { onCheckedChange(!checked) },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(clickModifier)
            .size(width = 48.dp, height = 28.dp)
            .clip(KmkShapeTokens.Pill)
            .background(trackColor)
            .border(1.dp, borderColor, KmkShapeTokens.Pill),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor),
        )
    }
}

/**
 * Bespoke rounded squircle checkbox — NEVER stock M3 Checkbox.
 */
@Composable
fun KmkCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    KmkTriStateCheckbox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        onClick = if (onCheckedChange != null) {
            { onCheckedChange(!checked) }
        } else {
            null
        },
        modifier = modifier,
        enabled = enabled,
    )
}

/**
 * Bespoke rounded squircle tri-state checkbox — NEVER stock M3 TriStateCheckbox.
 */
@Composable
fun KmkTriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val kmk = KmkTheme.colors
    val fill by animateColorAsState(
        targetValue = when {
            !enabled -> kmk.well
            state == ToggleableState.On -> kmk.inkPill
            state == ToggleableState.Indeterminate -> kmk.accentSoft
            else -> kmk.well
        },
        animationSpec = tween(140),
        label = "kmkCheckFill",
    )
    val border by animateColorAsState(
        targetValue = when {
            !enabled -> kmk.border
            state == ToggleableState.On -> kmk.inkPill
            state == ToggleableState.Indeterminate -> kmk.accent
            else -> kmk.borderStrong
        },
        animationSpec = tween(140),
        label = "kmkCheckBorder",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (state == ToggleableState.Off) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "kmkCheckScale",
    )
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(clickModifier)
            .size(22.dp)
            .clip(KmkShapeTokens.Checkbox)
            .background(fill)
            .border(1.5.dp, border, KmkShapeTokens.Checkbox),
        contentAlignment = Alignment.Center,
    ) {
        if (state != ToggleableState.Off) {
            Icon(
                imageVector = if (state == ToggleableState.On) Icons.Rounded.Check else Icons.Rounded.Remove,
                contentDescription = null,
                tint = when {
                    !enabled -> kmk.textTertiary
                    state == ToggleableState.On -> kmk.onInkPill
                    else -> kmk.accent
                },
                modifier = Modifier
                    .size(15.dp)
                    .scale(iconScale),
            )
        }
    }
}

/**
 * Bespoke concentric tactile radio button — NEVER stock M3 RadioButton.
 */
@Composable
fun KmkRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val kmk = KmkTheme.colors
    val ringColor by animateColorAsState(
        targetValue = when {
            !enabled -> kmk.border
            selected -> kmk.inkPill
            else -> kmk.borderStrong
        },
        animationSpec = tween(140),
        label = "kmkRadioRing",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "kmkRadioDot",
    )
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(clickModifier)
            .size(22.dp)
            .clip(CircleShape)
            .background(kmk.well)
            .border(if (selected) 2.dp else 1.5.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (dotScale > 0.01f) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .scale(dotScale)
                    .clip(CircleShape)
                    .background(if (enabled) kmk.inkPill else kmk.textTertiary),
            )
        }
    }
}

/**
 * Bespoke full-pill filter chip — NEVER stock M3 FilterChip.
 */
@Composable
fun KmkFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    accentSelected: Boolean = false,
) {
    val kmk = KmkTheme.colors
    val containerColor = when {
        !enabled -> kmk.well
        selected && accentSelected -> kmk.accentSoft
        selected -> kmk.inkPill
        else -> kmk.card
    }
    val contentColor = when {
        !enabled -> kmk.textTertiary
        selected && accentSelected -> kmk.accent
        selected -> kmk.onInkPill
        else -> kmk.textPrimary
    }
    val border = when {
        selected && accentSelected -> KmkTheme.accentBorderStroke(1.dp)
        selected -> BorderStroke(1.dp, kmk.inkPill)
        else -> KmkTheme.borderStroke
    }
    Surface(
        modifier = modifier
            .clip(KmkShapeTokens.Pill)
            .clickable(enabled = enabled, onClick = onClick),
        shape = KmkShapeTokens.Pill,
        color = containerColor,
        contentColor = contentColor,
        border = border,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    leadingIcon?.invoke()
                    label()
                    trailingIcon?.invoke()
                }
            }
        }
    }
}

/**
 * Bespoke dialog action pill button helpers.
 */
@Composable
fun KmkDialogIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = KmkTheme.colors.accent,
    containerColor: Color = KmkTheme.colors.accentSoft,
) {
    KmkIconWell(
        modifier = modifier,
        size = 48.dp,
        cornerRadius = 16.dp,
        containerColor = containerColor,
        contentColor = tint,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * Minimalist rounded-cap linear progress indicator — NEVER stock M3 progress bar.
 */
@Composable
fun KmkLinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = KmkTheme.colors.accent,
    trackColor: Color = KmkTheme.colors.wellActive,
    height: Dp = 5.dp,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(KmkShapeTokens.Pill),
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = radius)
        val clamped = progress().coerceIn(0f, 1f)
        if (clamped > 0f) {
            drawRoundRect(
                color = color,
                size = Size(size.width * clamped, size.height),
                cornerRadius = radius,
            )
        }
    }
}

/**
 * Minimalist rounded-cap indeterminate arc spinner — NEVER stock M3 spinner.
 */
@Composable
fun KmkCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 2.5.dp,
    color: Color = KmkTheme.colors.inkPill,
    trackColor: Color = KmkTheme.colors.wellActive,
) {
    val transition = rememberInfiniteTransition(label = "kmkSpinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "kmkSpinnerAngle",
    )
    Canvas(modifier = modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = rotation,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}

/**
 * Compact status pill badge (e.g. "Connected", "Active", "Error").
 */
@Composable
fun KmkStatusPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = KmkTheme.colors.accentSoft,
    contentColor: Color = KmkTheme.colors.accent,
    icon: ImageVector? = null,
    paddingValues: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
) {
    Row(
        modifier = modifier
            .clip(KmkShapeTokens.Pill)
            .background(containerColor)
            .padding(paddingValues),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
