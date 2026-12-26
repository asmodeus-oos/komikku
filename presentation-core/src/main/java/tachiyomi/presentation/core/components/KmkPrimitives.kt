package tachiyomi.presentation.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular

/**
 * Standard studio card with a crisp 1.dp hairline border and zero blurry shadow.
 */
@Composable
fun KmkCard(
    modifier: Modifier = Modifier,
    shape: Shape = KmkShapeTokens.Card,
    color: Color = KmkTheme.colors.card,
    contentColor: Color = KmkTheme.colors.textPrimary,
    border: BorderStroke? = KmkTheme.borderStroke,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            onClick = onClick ?: {},
            onLongClick = onLongClick,
        )
    } else {
        Modifier
    }
    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickableModifier),
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

/**
 * Grouped bento surface container for settings, menus, and sheets (22.dp radius, 1.dp border).
 */
@Composable
fun KmkSurfaceContainer(
    modifier: Modifier = Modifier,
    shape: Shape = KmkShapeTokens.CardLarge,
    color: Color = KmkTheme.colors.card,
    contentColor: Color = KmkTheme.colors.textPrimary,
    border: BorderStroke? = KmkTheme.borderStroke,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

/**
 * Crisp 1.dp opaque structural hairline divider with horizontal inset.
 */
@Composable
fun KmkHairlineDivider(
    modifier: Modifier = Modifier,
    horizontalInset: Dp = 16.dp,
    color: Color = KmkTheme.colors.border,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalInset)
            .height(1.dp)
            .background(color),
    )
}

/**
 * Solid tactile circular icon button (40.dp default, 1.dp border), modeled on reference pins #14, #33, #66.
 */
@Composable
fun KmkCircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    containerColor: Color = KmkTheme.colors.card,
    contentColor: Color = KmkTheme.colors.textPrimary,
    border: BorderStroke? = KmkTheme.borderStroke,
    content: @Composable () -> Unit,
) {
    val kmk = KmkTheme.colors
    val resolvedContainer = if (enabled) containerColor else kmk.well
    val resolvedContent = if (enabled) contentColor else kmk.textTertiary
    Surface(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = CircleShape,
        color = resolvedContainer,
        contentColor = resolvedContent,
        border = border,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides resolvedContent) {
                content()
            }
        }
    }
}

/**
 * Squircle icon well (36.dp default for rows, 72.dp for empty states).
 */
@Composable
fun KmkIconWell(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    cornerRadius: Dp = 12.dp,
    containerColor: Color = KmkTheme.colors.well,
    contentColor: Color = KmkTheme.colors.textPrimary,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor)
            .then(if (border != null) Modifier.border(border, shape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/**
 * Squircle quick-action tile with icon + compact label, modeled on reference pins #05 and #14.
 */
@Composable
fun KmkActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    active: Boolean = false,
    accentActive: Boolean = false,
    iconTint: Color? = null,
    enabled: Boolean = true,
) {
    val kmk = KmkTheme.colors
    val containerColor = when {
        !enabled -> kmk.well
        active && accentActive -> kmk.accentSoft
        active -> kmk.inkPill
        else -> kmk.card
    }
    val contentColor = when {
        !enabled -> kmk.textTertiary
        active && accentActive -> kmk.accent
        active -> kmk.onInkPill
        else -> kmk.textPrimary
    }
    val resolvedBorder = when {
        active && accentActive -> KmkTheme.accentBorderStroke(1.dp)
        active -> BorderStroke(1.dp, kmk.inkPill)
        else -> KmkTheme.borderStroke
    }
    val shape = KmkShapeTokens.Tile
    Surface(
        modifier = modifier
            .clip(shape)
            .combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = resolvedBorder,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint ?: contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * High-contrast inverted ink full-pill primary CTA (obsidian ink in light mode, pure white in dark mode).
 */
@Composable
fun KmkInkButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val kmk = KmkTheme.colors
    val shape = KmkShapeTokens.Pill
    val bg = if (enabled) kmk.inkPill else kmk.well
    val fg = if (enabled) kmk.onInkPill else kmk.textTertiary
    Surface(
        modifier = modifier
            .clip(shape)
            .combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
        color = bg,
        contentColor = fg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(contentPadding),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

/**
 * Secondary solid full-pill tonal button with subtle hairline border.
 */
@Composable
fun KmkTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val kmk = KmkTheme.colors
    val shape = KmkShapeTokens.Pill
    val bg = if (enabled) kmk.well else kmk.canvas
    val fg = if (enabled) kmk.textPrimary else kmk.textTertiary
    Surface(
        modifier = modifier
            .clip(shape)
            .combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
        color = bg,
        contentColor = fg,
        border = KmkTheme.borderStroke,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(contentPadding),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

/**
 * Data item for [KmkPillTabRow].
 */
@Immutable
data class KmkPillTabItem(
    val label: String,
    val badgeCount: Int? = null,
)

/**
 * Horizontally scrollable solid pill tab row replacing generic M3 underline tab rows.
 * Modeled on reference pins #33, #49, #52.
 */
@Composable
fun KmkPillTabRow(
    tabs: List<KmkPillTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
) {
    val kmk = KmkTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            val shape = KmkShapeTokens.Pill
            val containerColor = if (selected) kmk.inkPill else kmk.card
            val contentColor = if (selected) kmk.onInkPill else kmk.textPrimary
            val border = if (selected) BorderStroke(1.dp, kmk.inkPill) else KmkTheme.borderStroke

            Surface(
                modifier = Modifier
                    .clip(shape)
                    .combinedClickable(onClick = { onTabSelected(index) }),
                shape = shape,
                color = containerColor,
                contentColor = contentColor,
                border = border,
                shadowElevation = 0.dp,
                tonalElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (tab.badgeCount != null) {
                        val badgeBg = if (selected) kmk.onInkPill else kmk.well
                        val badgeFg = if (selected) kmk.inkPill else kmk.textSecondary
                        Box(
                            modifier = Modifier
                                .clip(KmkShapeTokens.Pill)
                                .background(badgeBg)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.badgeCount.toString(),
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = badgeFg,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tactile solid segmented control modeled on reference pins #49 and #62.
 */
@Composable
fun KmkSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val kmk = KmkTheme.colors
    val outerShape = KmkShapeTokens.Pill
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(kmk.well)
            .border(KmkTheme.borderStroke, outerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val itemShape = KmkShapeTokens.Pill
            val bg = if (selected) kmk.inkPill else kmk.well
            val fg = if (selected) kmk.onInkPill else kmk.textSecondary
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(bg)
                    .combinedClickable(onClick = { onOptionSelected(index) })
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Compact solid badge pill with tabular bold numerals.
 */
@Composable
fun KmkCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = KmkTheme.colors.accent,
    contentColor: Color = KmkTheme.colors.onAccent,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 20.dp, minHeight = 18.dp)
            .clip(KmkShapeTokens.Pill)
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.tabular(),
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
        )
    }
}

/**
 * Compact section header row with optional count badge and trailing slot.
 */
@Composable
fun KmkSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val kmk = KmkTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = kmk.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            KmkCountBadge(
                count = count,
                containerColor = kmk.well,
                contentColor = kmk.textSecondary,
            )
        }
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}
