package eu.kanade.tachiyomi.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

/**
 * Press feedback: scale to 0.97 over 80 ms, release springs back with damping 0.8.
 * Reduced motion: 120 ms fade, no scale.
 */
@Composable
fun Modifier.pressMotion(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = MotionTokens.ButtonPressScale,
): Modifier {
    val reduced = LocalMotionReduced.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (reduced) {
            tween(MotionTokens.DurationReduced)
        } else if (pressed) {
            tween(MotionTokens.DurationPress)
        } else {
            spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh)
        },
        label = "pressMotion",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

/** Custom toggle. Track colour and thumb position animate on one spring. */
@Composable
fun MotionToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val reduced = LocalMotionReduced.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val thumb = remember { Animatable(if (checked) 1f else 0f) }
    val velocity = rememberMotionVelocity { thumb.value }
    LaunchedEffect(checked, reduced) {
        val target = if (checked) 1f else 0f
        if (reduced) thumb.snapTo(target) else thumb.animateTo(
            targetValue = target,
            animationSpec = spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
            initialVelocity = thumb.velocity,
        )
    }
    val stretch = if (reduced) 0f else velocityStretch(velocity.value, 0.03f, MotionTokens.ThumbStretch)
    val pressScale = if (pressed) 1f + MotionTokens.ThumbPressExpand else 1f
    val trackColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
        label = "toggleTrack",
    )
    val density = LocalDensity.current
    val trackWidth = 52.dp
    val trackHeight = 30.dp
    val thumbSize = 22.dp
    val padding = 4.dp
    val travel = with(density) { (trackWidth - thumbSize - padding * 2).toPx() }

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .clip(RoundedCornerShape(MotionTokens.RadiusMd))
            .background(trackColor)
            .toggleable(value = checked, onValueChange = onCheckedChange, enabled = enabled, role = Role.Switch, interactionSource = interaction),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (with(density) { padding.toPx() } + thumb.value * travel).roundToInt(),
                        with(density) { padding.toPx() }.roundToInt(),
                    )
                }
                .size(thumbSize)
                .graphicsLayer {
                    scaleX = pressScale * (1f + stretch)
                    scaleY = pressScale * (1f + stretch * 0.3f)
                }
                .background(MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(MotionTokens.RadiusSm)),
        )
    }
}

/** Slider: thumb follows the finger, settles on release, label fades in and out. */
@Composable
fun MotionSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
) {
    val reduced = LocalMotionReduced.current
    val scope = rememberCoroutineScope()
    var widthPx by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var showLabel by remember { mutableStateOf(false) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentRange by rememberUpdatedState(valueRange)
    val settle = remember { Animatable(0f) }
    val hideJob = remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    LaunchedEffect(dragging) {
        if (!dragging) {
            settle.snapTo(1f)
            settle.animateTo(0f, spring(MotionTokens.DampingDragRelease, MotionTokens.StiffnessMedium))
        }
    }

    val density = LocalDensity.current
    val thumbSize = 20.dp
    val thumbPx = with(density) { thumbSize.toPx() }
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)

    fun updateFrom(x: Float) {
        val usable = (widthPx - thumbPx).coerceAtLeast(1f)
        val f = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
        currentOnValueChange(currentRange.start + f * (currentRange.endInclusive - currentRange.start))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    dragging = true
                    showLabel = true
                    hideJob.value?.cancel()
                    updateFrom(down.position.x)
                    drag(down.id) { change ->
                        updateFrom(change.position.x)
                        change.consume()
                    }
                    dragging = false
                    hideJob.value = scope.launch {
                        delay(MotionTokens.DurationValueLabelHideDelay.toLong())
                        showLabel = false
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(MotionTokens.RadiusXs))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusXs)),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset((fraction * (widthPx - thumbPx)).roundToInt(), 0) }
                .size(thumbSize)
                .graphicsLayer {
                    val scale = 1f + if (dragging) 0.08f else 0.12f * settle.value
                    scaleX = scale
                    scaleY = scale
                }
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusSm)),
        )
        AnimatedVisibility(
            visible = showLabel,
            enter = fadeIn(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort)) +
                scaleIn(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort), initialScale = 0.8f),
            exit = fadeOut(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset { IntOffset((fraction * (widthPx - thumbPx)).roundToInt(), 0) },
        ) {
            Text(
                text = "%.2f".format(value),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(MotionTokens.RadiusXs))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

/** Dropdown: expands from the anchor edge, items stagger, chevron rotates. */
@Composable
fun MotionDropdown(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalMotionReduced.current
    var expanded by remember { mutableStateOf(false) }
    var revealedCount by remember { mutableIntStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow),
        label = "dropdownChevron",
    )
    LaunchedEffect(expanded, reduced) {
        if (expanded) {
            if (reduced) {
                revealedCount = options.size
            } else {
                revealedCount = 0
                val limit = minOf(options.size, MotionTokens.StaggerMaxItems)
                for (i in 0 until limit) {
                    if (i > 0) delay(MotionTokens.StaggerFast.toLong())
                    revealedCount = i + 1
                }
                revealedCount = options.size
            }
        } else {
            revealedCount = options.size
        }
    }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(MotionTokens.RadiusMd))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = label, style = MaterialTheme.typography.bodyMedium)
                Box(modifier = Modifier.graphicsLayer { rotationZ = rotation }) {
                    IconLikeChevron()
                }
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (reduced) {
                fadeIn(tween(MotionTokens.DurationReduced))
            } else {
                expandVertically(
                    animationSpec = spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow),
                    expandFrom = Alignment.Top,
                ) + fadeIn(tween(MotionTokens.DurationShort))
            },
            exit = shrinkVertically(tween(MotionTokens.DurationShort)) + fadeOut(tween(MotionTokens.DurationShort)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(MotionTokens.RadiusMd))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(vertical = 4.dp),
            ) {
                options.forEachIndexed { index, option ->
                    val visible = reduced || index < revealedCount
                    val alpha by animateFloatAsState(
                        targetValue = if (visible) 1f else 0f,
                        animationSpec = tween(if (reduced) MotionTokens.DurationReduced else MotionTokens.StaggerFast),
                        label = "dropdownItem",
                    )
                    val offset by animateDpAsState(
                        targetValue = if (visible) 0.dp else 8.dp,
                        animationSpec = tween(if (reduced) MotionTokens.DurationReduced else MotionTokens.StaggerFast),
                        label = "dropdownItemOffset",
                    )
                    if (visible || !reduced) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { this.alpha = alpha; translationY = offset.toPx() }
                                .clickable {
                                    onSelect(index)
                                    expanded = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (index == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconLikeChevron() {
    val color = MaterialTheme.colorScheme.onSurface
    Canvas(modifier = Modifier.size(16.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.72f)
            lineTo(size.width * 0.82f, size.height * 0.35f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Checkbox: box fills, checkmark draws stroke by stroke, press scales inward. */
@Composable
fun MotionCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val reduced = LocalMotionReduced.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked, reduced) {
        val target = if (checked) 1f else 0f
        if (reduced) progress.snapTo(target) else progress.animateTo(target, tween(if (checked) MotionTokens.DurationCheckStroke else MotionTokens.DurationCheckFill))
    }
    val boxColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(if (reduced) MotionTokens.DurationReduced else MotionTokens.DurationCheckFill),
        label = "checkboxFill",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) MotionTokens.CheckboxPressScale else 1f,
        animationSpec = if (pressed) tween(MotionTokens.DurationPress) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
        label = "checkboxPress",
    )
    Box(
        modifier = modifier
            .size(24.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(MotionTokens.RadiusSm))
            .background(boxColor)
            .toggleable(value = checked, onValueChange = onCheckedChange, enabled = enabled, role = Role.Checkbox, interactionSource = interaction),
        contentAlignment = Alignment.Center,
    ) {
        val checkColor = MaterialTheme.colorScheme.onPrimary
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val p = progress.value
            if (p > 0f) {
                val start = Offset(size.width * 0.18f, size.height * 0.52f)
                val mid = Offset(size.width * 0.40f, size.height * 0.74f)
                val end = Offset(size.width * 0.82f, size.height * 0.26f)
                val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val color = checkColor
                if (p <= 0.4f) {
                    val t = p / 0.4f
                    drawLine(color, start, Offset(start.x + (mid.x - start.x) * t, start.y + (mid.y - start.y) * t), strokeWidth = stroke.width, cap = StrokeCap.Round)
                } else {
                    drawLine(color, start, mid, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    val t = (p - 0.4f) / 0.6f
                    drawLine(color, mid, Offset(mid.x + (end.x - mid.x) * t, mid.y + (end.y - mid.y) * t), strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }
        }
    }
}

/** Radio: rounded square indicator grows from the centre. */
@Composable
fun MotionRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val reduced = LocalMotionReduced.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
        label = "radioIndicator",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
        label = "radioBorder",
    )
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(RoundedCornerShape(MotionTokens.RadiusSm))
            .background(MaterialTheme.colorScheme.surface)
            .then(
                Modifier.borderLike(borderColor)
            )
            .selectable(selected = selected, onClick = onClick, enabled = enabled, role = Role.RadioButton),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusXs)),
        )
    }
}

// Small helper to avoid extra import churn.
private fun Modifier.borderLike(color: Color): Modifier = this.then(
    border(width = 2.dp, color = color, shape = RoundedCornerShape(MotionTokens.RadiusSm)),
)

/** Stepper with vertical slide, hold-to-repeat and boundary shake. */
@Composable
fun MotionStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val reduced = LocalMotionReduced.current
    val scope = rememberCoroutineScope()
    var currentValue by remember { mutableStateOf(value) }
    LaunchedEffect(value) { currentValue = value }
    val canDec = currentValue > range.first
    val canInc = currentValue < range.last
    val shake = remember { Animatable(0f) }
    var boundaryFlash by remember { mutableStateOf(false) }

    fun triggerBoundary() {
        boundaryFlash = true
        scope.launch {
            if (reduced) {
                delay(MotionTokens.DurationShort.toLong())
            } else {
                shake.snapTo(1f)
                shake.animateTo(0f, tween(MotionTokens.DurationShort))
            }
            boundaryFlash = false
        }
    }

    fun step(delta: Int) {
        val next = (currentValue + delta).coerceIn(range)
        if (next == currentValue) {
            triggerBoundary()
        } else {
            currentValue = next
            onValueChange(next)
        }
    }

    @Composable
    fun StepperButton(enabled: Boolean, delta: Int, content: String) {
        var pressed by remember { mutableStateOf(false) }
        val pressScale by animateFloatAsState(
            targetValue = if (pressed) 0.94f else 1f,
            animationSpec = if (pressed) tween(MotionTokens.DurationPress) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
            label = "stepperPress",
        )
        val bg by animateColorAsState(
            targetValue = if (boundaryFlash && !enabled) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
            animationSpec = tween(MotionTokens.DurationShort),
            label = "stepperBoundary",
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(MotionTokens.RadiusSm))
                .background(bg)
                .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
                .pointerInput(enabled) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        if (!enabled) {
                            triggerBoundary()
                            waitForUpOrCancellation()
                            pressed = false
                            return@awaitEachGesture
                        }
                        step(delta)
                        val job = scope.launch {
                            delay(MotionTokens.DurationHoldRepeatStart.toLong())
                            var ms = 140L
                            while (coroutineContext.isActive) {
                                step(delta)
                                delay(ms)
                                ms = (ms * 0.75f).toLong().coerceAtLeast(60L)
                            }
                        }
                        waitForUpOrCancellation()
                        job.cancel()
                        pressed = false
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(text = content, style = MaterialTheme.typography.titleMedium)
        }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (label != null) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StepperButton(enabled = canDec, delta = -1, content = "-")
            Box(
                modifier = Modifier.graphicsLayer {
                    translationX = sin(shake.value * kotlin.math.PI.toFloat() * 3f) * MotionTokens.StepperShakeX.toPx()
                },
            ) {
                AnimatedContent(
                    targetState = currentValue,
                    transitionSpec = {
                        if (reduced) {
                            fadeIn(tween(MotionTokens.DurationReduced)) togetherWith fadeOut(tween(MotionTokens.DurationReduced))
                        } else {
                            slideInVertically(tween(MotionTokens.DurationStepper)) { it } togetherWith slideOutVertically(tween(MotionTokens.DurationStepper)) { -it }
                        }
                    },
                    label = "stepperValue",
                ) { v ->
                    Text(text = v.toString(), style = MaterialTheme.typography.titleLarge)
                }
            }
            StepperButton(enabled = canInc, delta = 1, content = "+")
        }
    }
}

/** Segmented control with a sliding, stretching indicator. */
@Composable
fun MotionSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalMotionReduced.current
    val pos = remember { Animatable(selectedIndex.toFloat()) }
    val velocity = rememberMotionVelocity { pos.value }
    LaunchedEffect(selectedIndex, reduced) {
        if (reduced) pos.snapTo(selectedIndex.toFloat()) else pos.animateTo(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(MotionTokens.DampingTab, MotionTokens.StiffnessMedium),
            initialVelocity = pos.velocity,
        )
    }
    var widthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(MotionTokens.RadiusLg))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .onSizeChanged { widthPx = it.width },
    ) {
        val count = options.size.coerceAtLeast(1)
        val cell = if (widthPx > 0) widthPx.toFloat() / count else 0f
        val pad = with(density) { 4.dp.toPx() }
        val stretch = if (reduced) 0f else velocityStretch(velocity.value, 0.05f, MotionTokens.IndicatorStretch)
        val baseWidth = (cell - pad * 2f).coerceAtLeast(0f)
        val indicatorWidth = (baseWidth * (1f + stretch)).roundToInt().coerceAtLeast(1)
        val center = (pos.value + 0.5f) * cell
        val left = (center - indicatorWidth / 2f).roundToInt().coerceIn(0, (widthPx - indicatorWidth).coerceAtLeast(0))
        val indicatorHeight = with(density) { 32.dp.toPx() }.roundToInt()

        Box(
            modifier = Modifier
                .offset { IntOffset(left, pad.roundToInt()) }
                .size(with(density) { indicatorWidth.toDp() }, with(density) { indicatorHeight.toDp() })
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusMd)),
        )
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val color by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMedium),
                    label = "segmentLabel",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(selected = selected, onClick = { onSelect(index) }, role = Role.Tab),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = option, color = color, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Determinate progress bar with a completion pulse. */
@Composable
fun MotionLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalMotionReduced.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMedium),
        label = "linearProgress",
    )
    val pulse = remember { Animatable(1f) }
    var lastProgress by remember { mutableFloatStateOf(progress) }
    LaunchedEffect(progress) {
        if (!reduced && progress >= 1f && lastProgress < 1f) {
            pulse.snapTo(MotionTokens.CompletionPulse)
            pulse.animateTo(1f, tween(MotionTokens.DurationMedium))
        }
        lastProgress = progress
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(MotionTokens.RadiusXs))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .graphicsLayer { scaleY = pulse.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.5f) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusXs)),
        )
    }
}

/** Indeterminate progress with a 1.2 s rounded sweep. */
@Composable
fun MotionIndeterminateProgress(
    modifier: Modifier = Modifier,
) {
    val reduced = LocalMotionReduced.current
    val infinite = rememberInfiniteTransition(label = "indeterminateProgress")
    val fraction by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(MotionTokens.DurationSweep, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "indeterminateSweep",
    )
    var widthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(MotionTokens.RadiusXs))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .onSizeChanged { widthPx = it.width },
    ) {
        if (reduced) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.35f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusXs)),
            )
        } else {
            val segmentWidth = (widthPx * 0.35f).coerceAtLeast(1f)
            Box(
                modifier = Modifier
                    .offset { IntOffset((fraction * (widthPx - segmentWidth)).roundToInt(), 0) }
                    .size(with(density) { segmentWidth.toDp() }, 8.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusXs)),
            )
        }
    }
}

/** Tab row with a sliding, width-morphing rounded indicator. */
@Composable
fun MotionTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalMotionReduced.current
    val indicatorLeft = remember { Animatable(0f) }
    val indicatorWidth = remember { Animatable(0f) }
    val tabWidths = remember { mutableStateOf(List(tabs.size) { 0 }) }
    val density = LocalDensity.current

    LaunchedEffect(tabs, selectedIndex, tabWidths.value) {
        val widths = tabWidths.value
        val leftTarget = widths.take(selectedIndex).sum().toFloat()
        val widthTarget = widths.getOrElse(selectedIndex) { 0 }.toFloat().coerceAtLeast(1f)
        if (reduced) {
            indicatorLeft.snapTo(leftTarget)
            indicatorWidth.snapTo(widthTarget)
        } else {
            indicatorLeft.animateTo(leftTarget, spring(MotionTokens.DampingTab, MotionTokens.StiffnessMedium), initialVelocity = indicatorLeft.velocity)
            indicatorWidth.animateTo(widthTarget, spring(MotionTokens.DampingTab, MotionTokens.StiffnessMedium), initialVelocity = indicatorWidth.velocity)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(MotionTokens.RadiusLg))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorLeft.value.roundToInt(), 0) }
                .size(with(density) { indicatorWidth.value.toDp() }, 36.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusMd)),
        )
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val color by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMedium),
                    label = "tabLabel",
                )
                val shift = if (selected) 0.dp else if (index < selectedIndex) MotionTokens.InactiveLabelShift else -MotionTokens.InactiveLabelShift
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onSizeChanged { size ->
                            val current = tabWidths.value.toMutableList()
                            if (current.size != tabs.size) current.addAll(List(tabs.size - current.size) { 0 })
                            current[index] = size.width
                            tabWidths.value = current
                        }
                        .selectable(selected = selected, onClick = { onSelect(index) }, role = Role.Tab),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tab,
                        color = color,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer { translationX = shift.toPx() },
                    )
                }
            }
        }
    }
}

/** Button with press scale. */
@Composable
fun MotionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val reduced = LocalMotionReduced.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) MotionTokens.ButtonPressScale else 1f,
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else if (pressed) tween(MotionTokens.DurationPress) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
        label = "buttonPress",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(MotionTokens.RadiusLg))
            .background(if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Card with press scale and elevation change on hover or focus. */
@Composable
fun MotionCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = LocalMotionReduced.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val elevation by animateDpAsState(
        targetValue = if (hovered || focused) 8.dp else 2.dp,
        animationSpec = tween(if (reduced) MotionTokens.DurationReduced else MotionTokens.DurationMedium),
        label = "cardElevation",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) MotionTokens.ButtonPressScale else 1f,
        animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else if (pressed) tween(MotionTokens.DurationPress) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh),
        label = "cardPress",
    )
    Box(
        modifier = modifier
            .shadow(elevation, RoundedCornerShape(MotionTokens.RadiusLg), clip = false)
            .clip(RoundedCornerShape(MotionTokens.RadiusLg))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(
                if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick) else Modifier,
            )
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        content()
    }
}

/** Dialog: scale from 0.96 and fade in, exit fades out. */
@Composable
fun MotionDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = LocalMotionReduced.current
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort)),
            exit = fadeOut(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRequest,
                    ),
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationMedium)) +
                scaleIn(
                    animationSpec = if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow),
                    initialScale = MotionTokens.DialogEnterScale,
                ),
            exit = fadeOut(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort)),
        ) {
            Box(
                modifier = Modifier
                    .padding(24.dp)
                    .clip(RoundedCornerShape(MotionTokens.RadiusXl))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(20.dp),
            ) {
                content()
            }
        }
    }
}

/** Bottom sheet: follows drag and snaps to the nearest detent with velocity handoff. */
@Composable
fun MotionBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    detents: List<Float> = listOf(0f, 0.45f),
    content: @Composable () -> Unit,
) {
    val reduced = LocalMotionReduced.current
    val scope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    var dragging by remember { mutableStateOf(false) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val settle = remember { Animatable(0f) }
    var sheetHeightPx by remember { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(MotionTokens.DurationShort)),
            exit = fadeOut(tween(MotionTokens.DurationShort)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = currentOnDismiss,
                    ),
            )
        }
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = if (reduced) {
                fadeIn(tween(MotionTokens.DurationReduced)) + slideInVertically(tween(MotionTokens.DurationReduced)) { it }
            } else {
                fadeIn(tween(MotionTokens.DurationShort)) + slideInVertically(spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow)) { it }
            },
            exit = fadeOut(tween(MotionTokens.DurationShort)) + slideOutVertically(tween(MotionTokens.DurationShort)) { it },
        ) {
            val dragState = rememberDraggableState { delta -> dragOffset += delta }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { sheetHeightPx = it.height }
                    .graphicsLayer { translationY = if (dragging) dragOffset else settle.value }
                    .clip(RoundedCornerShape(topStart = MotionTokens.RadiusXl, topEnd = MotionTokens.RadiusXl))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Vertical,
                        onDragStarted = {
                            dragging = true
                            dragOffset = 0f
                            scope.launch { settle.snapTo(0f) }
                        },
                        onDragStopped = { velocity ->
                            dragging = false
                            val projected = dragOffset + velocity * 0.08f
                            val threshold = sheetHeightPx * 0.55f
                            if (dragOffset > threshold || velocity > 1200f) {
                                currentOnDismiss()
                            } else {
                                val nearest = detents.minByOrNull { kotlin.math.abs(it * sheetHeightPx - projected) } ?: 0f
                                val target = nearest * sheetHeightPx
                                scope.launch {
                                    settle.snapTo(dragOffset)
                                    settle.animateTo(target, spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow), initialVelocity = velocity)
                                }
                            }
                        },
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 10.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(MotionTokens.RadiusXs)),
                )
                content()
            }
        }
    }
}

/** Reader pager: horizontal spring slide with velocity handoff. */
@Composable
fun MotionReaderPager(
    pageCount: Int,
    initialPage: Int = 0,
    modifier: Modifier = Modifier,
    pageContent: @Composable (Int) -> Unit,
) {
    val reduced = LocalMotionReduced.current
    val state = rememberPagerState(initialPage = initialPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))) { pageCount.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()
    HorizontalPager(
        state = state,
        modifier = modifier,
        userScrollEnabled = !reduced,
        flingBehavior = PagerDefaults.flingBehavior(
            state = state,
            snapAnimationSpec = spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow),
        ),
        key = { it },
    ) { page ->
        pageContent(page)
    }
    if (reduced && pageCount > 1) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            MotionButton(onClick = { scope.launch { state.scrollToPage((state.currentPage - 1).coerceAtLeast(0)) } }) {
                Text("Previous", color = MaterialTheme.colorScheme.onPrimary)
            }
            MotionButton(onClick = { scope.launch { state.scrollToPage((state.currentPage + 1).coerceAtMost(pageCount - 1)) } }) {
                Text("Next", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

/** Onboarding pager with rounded-rectangle step indicator. */
@Composable
fun MotionOnboardingPager(
    stepCount: Int,
    currentStep: Int,
    onStepChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit,
) {
    val reduced = LocalMotionReduced.current
    val state = rememberPagerState(initialPage = currentStep.coerceIn(0, (stepCount - 1).coerceAtLeast(0))) { stepCount.coerceAtLeast(1) }
    LaunchedEffect(currentStep) {
        if (state.currentPage != currentStep) {
            if (reduced) state.scrollToPage(currentStep) else state.animateScrollToPage(currentStep)
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.settledPage }.collect { page ->
            if (page != currentStep) onStepChange(page)
        }
    }
    Column(modifier = modifier) {
        val fraction = if (stepCount <= 1) 1f else (state.currentPage + state.currentPageOffsetFraction) / (stepCount - 1).toFloat()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(MotionTokens.RadiusXs))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusXs)),
            )
        }
        Spacer(Modifier.height(12.dp))
        HorizontalPager(
            state = state,
            userScrollEnabled = !reduced,
            flingBehavior = PagerDefaults.flingBehavior(
                state = state,
                snapAnimationSpec = spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow),
            ),
            key = { it },
        ) { page ->
            Box(modifier = Modifier.staggeredItemEnter(0, MotionTokens.StaggerOnboardingMaxItems, MotionTokens.StaggerOnboarding)) {
                content(page)
            }
        }
    }
}

/** Staggered enter container. */
@Composable
fun MotionStaggeredEnter(
    itemCount: Int,
    modifier: Modifier = Modifier,
    intervalMs: Int = MotionTokens.StaggerOnboarding,
    maxItems: Int = MotionTokens.StaggerOnboardingMaxItems,
    content: @Composable (Int) -> Unit,
) {
    Column(modifier = modifier) {
        repeat(itemCount) { index ->
            Box(modifier = Modifier.staggeredItemEnter(index, maxItems, intervalMs)) {
                content(index)
            }
        }
    }
}

/** Enter animation for list items: fade and rise 8 dp, staggered. */
@Composable
fun Modifier.staggeredItemEnter(
    index: Int,
    maxItems: Int = MotionTokens.StaggerMaxItems,
    intervalMs: Int = MotionTokens.StaggerFast,
): Modifier {
    val reduced = LocalMotionReduced.current
    val progress = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reduced) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        delay((index.coerceAtMost(maxItems - 1) * intervalMs).toLong())
        progress.animateTo(1f, spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh))
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * MotionTokens.ListItemRise.toPx()
    }
}

/** Collapsible list item wrapper. */
@Composable
fun MotionAnimatedListItem(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = LocalMotionReduced.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationShort)) +
            expandVertically(if (reduced) tween(MotionTokens.DurationReduced) else spring(MotionTokens.DampingStandard, MotionTokens.StiffnessMediumHigh)),
        exit = fadeOut(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationMedium)) +
            shrinkVertically(if (reduced) tween(MotionTokens.DurationReduced) else tween(MotionTokens.DurationMedium)),
        modifier = modifier,
    ) {
        content()
    }
}
