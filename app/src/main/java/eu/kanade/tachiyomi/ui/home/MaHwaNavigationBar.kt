package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.motion.LocalMotionReduced
import eu.kanade.tachiyomi.motion.MotionTokens
import eu.kanade.tachiyomi.motion.rememberMotionVelocity
import eu.kanade.tachiyomi.motion.velocityStretch
import kotlin.math.abs
import kotlin.math.roundToInt

private val BarHeight = 72.dp
private val BarSideMargin = 16.dp
private val BarBottomMargin = 4.dp
private val BarContentGap = 16.dp

/** X violet accent for the selected tab indicator. */
private val SelectedAccent = Color(0xFF7856FF)

/**
 * Extra bottom space that home tab content must add to its scroll padding so the
 * last items can scroll above the floating bar. Provided by HomeScreen.
 */
val LocalHomeBottomBarPadding = compositionLocalOf { 0.dp }

/** Shared haze state for the floating home bars (bottom navbar and top app bars). */
val LocalHomeHazeState = compositionLocalOf<dev.chrisbanes.haze.HazeState?> { null }

/** System bottom inset that the bar must stay clear of (navigation bar or gesture zone). */
@Composable
fun homeBottomInset(): Dp {
    return WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
        .union(WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom))
        .asPaddingValues()
        .calculateBottomPadding()
}

/** Total bottom padding tab lists need: pill + margins + system inset + gap. */
@Composable
fun rememberHomeBottomBarPadding(alwaysShowLabel: Boolean = true): Dp {
    val barHeight = if (alwaysShowLabel) BarHeight else 64.dp
    return BarBottomMargin + barHeight + BarContentGap
}

/** Adds the floating home bar space to a screen's original content padding. */
@Composable
fun PaddingValues.withHomeBottomBarPadding(): PaddingValues {
    val extra = LocalHomeBottomBarPadding.current
    if (extra == 0.dp) return this
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection),
        top = calculateTopPadding(),
        end = calculateEndPadding(layoutDirection),
        bottom = calculateBottomPadding() + extra,
    )
}

/**
 * MaHwa floating bottom navigation bar.
 *
 * The bar is a pill. The selected item is a pill
 * indicator that glides between tabs. During pager swipes the indicator follows the page with a
 * velocity-driven liquid stretch. The bar sits close to the bottom edge, above the system
 * gesture zone.
 */
@Composable
fun MaHwaNavigationBar(
    hazeState: HazeState,
    tabs: List<Tab>,
    selectedKey: String,
    indicatorPosition: () -> Float,
    alwaysShowLabel: Boolean,
    onTabClick: (Tab) -> Unit,
    icon: @Composable (Tab) -> Unit,
    modifier: Modifier = Modifier,
    scrolling: Boolean = false,
) {
    val reduced = LocalMotionReduced.current
    val dark = isSystemInDarkTheme()
    val bottomInset = homeBottomInset()
    val barHeight = if (alwaysShowLabel) BarHeight else 64.dp
    val shape = RoundedCornerShape(percent = 50)
    val tint = HazeDefaults.tint(MaterialTheme.colorScheme.surface.copy(alpha = 0.35f))
    val borderBrush = Brush.verticalGradient(
        colors = if (dark) {
            listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.06f))
        } else {
            listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.30f))
        },
    )
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (dark) 0.10f else 0.28f),
            Color.Transparent,
        ),
    )

    var rowSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
            .padding(start = BarSideMargin, end = BarSideMargin, bottom = BarBottomMargin),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .shadow(elevation = 10.dp, shape = shape, clip = false)
                .clip(shape)
                .then(
                    if (scrolling) Modifier else Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            backgroundColor = Color.Transparent,
                            tint = tint,
                            blurRadius = 30.dp,
                        ),
                    ),
                )
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.70f), shape)
                .background(sheenBrush)
                .border(width = 1.dp, brush = borderBrush, shape = shape),
        ) {
            val density = LocalDensity.current
            MaHwaNavIndicator(
                hazeState = hazeState,
                tabs = tabs,
                indicatorPosition = indicatorPosition,
                rowSize = rowSize,
                reduced = reduced,
                borderBrush = borderBrush,
                density = density,
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { rowSize = it },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = tab.key == selectedKey
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && !reduced) 1f + MotionTokens.IconSelectBump else 1f,
                        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(
                            dampingRatio = MotionTokens.DampingStandard,
                            stiffness = MotionTokens.StiffnessMediumHigh,
                        ),
                        label = "navIconScale",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (dark) Color(0xFFF1F2FE) else if (selected) Color(0xFF0F1419) else Color(0xFF71767B),
                        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(
                            dampingRatio = MotionTokens.DampingStandard,
                            stiffness = MotionTokens.StiffnessMediumHigh,
                        ),
                        label = "navContentColor",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onTabClick(tab) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            CompositionLocalProvider(LocalContentColor provides contentColor) {
                                icon(tab)
                            }
                        }
                        if (alwaysShowLabel) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.options.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaHwaNavIndicator(
    hazeState: HazeState,
    tabs: List<Tab>,
    indicatorPosition: () -> Float,
    rowSize: IntSize,
    reduced: Boolean,
    borderBrush: Brush,
    density: Density,
) {
    val count = tabs.size.coerceAtLeast(1)
    val cellWidth = if (rowSize.width > 0) rowSize.width.toFloat() / count else 0f
    val targetPos = indicatorPosition().coerceIn(0f, (count - 1).toFloat())
    val animatedPos = remember { Animatable(targetPos) }
    LaunchedEffect(targetPos) {
        animatedPos.animateTo(targetPos, spring(MotionTokens.DampingTab, MotionTokens.StiffnessHigh))
    }
    val pos = animatedPos.value
    val padX = with(density) { 6.dp.toPx() }
    val padY = with(density) { 8.dp.toPx() }
    val baseWidth = (cellWidth - padX * 2f).coerceAtLeast(0f)
    val stretch = 0f
    val indicatorWidth = (baseWidth * (1f + stretch)).roundToInt().coerceAtLeast(1)
    val center = (pos + 0.5f) * cellWidth
    val left = (center - indicatorWidth / 2f).roundToInt().coerceIn(0, (rowSize.width - indicatorWidth).coerceAtLeast(0))
    val indicatorHeight = (rowSize.height - padY * 2f).roundToInt().coerceAtLeast(1)

    Box(
        modifier = Modifier
            .offset { IntOffset(left, padY.roundToInt()) }
            .size(with(density) { indicatorWidth.toDp() }, with(density) { indicatorHeight.toDp() })
                                .clip(RoundedCornerShape(percent = 50))
                    .background(
                        if (isSystemInDarkTheme()) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.18f),
                        RoundedCornerShape(percent = 50),
                    )
            .border(width = 1.dp, brush = borderBrush, shape = RoundedCornerShape(percent = 50)),
    )
}
