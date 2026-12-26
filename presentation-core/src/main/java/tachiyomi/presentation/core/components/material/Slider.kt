package tachiyomi.presentation.core.components.material

import androidx.annotation.IntRange
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkTheme
import kotlin.math.roundToInt

@Composable
fun Slider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: IntProgression = 0..1,
    @IntRange(from = 0) steps: Int = with(valueRange) { (last - first) - 1 },
    onValueChangeFinished: (() -> Unit)? = null,
    // KMK -->
    colors: SliderColors = SliderDefaults.colors(
        thumbColor = KmkTheme.colors.inkPill,
        activeTrackColor = KmkTheme.colors.inkPill,
        inactiveTrackColor = KmkTheme.colors.wellActive,
        activeTickColor = KmkTheme.colors.onInkPill,
        inactiveTickColor = KmkTheme.colors.borderStrong,
        disabledThumbColor = KmkTheme.colors.textTertiary,
        disabledActiveTrackColor = KmkTheme.colors.borderStrong,
        disabledInactiveTrackColor = KmkTheme.colors.well,
    ),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    thumb: @Composable (SliderState) -> Unit = {
        val kmk = KmkTheme.colors
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (enabled) kmk.inkPill else kmk.textTertiary)
                .border(2.dp, kmk.card, CircleShape),
        )
    },
    track: @Composable (SliderState) -> Unit = { sliderState ->
        val kmk = KmkTheme.colors
        val rangeStart = valueRange.first.toFloat()
        val rangeEnd = valueRange.last.toFloat()
        val fraction = ((sliderState.value - rangeStart) / (rangeEnd - rangeStart).coerceAtLeast(1f))
            .coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(KmkRadii.Pill))
                .background(if (enabled) kmk.wellActive else kmk.well),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(KmkRadii.Pill))
                    .background(if (enabled) kmk.inkPill else kmk.borderStrong),
            )
        }
    },
    // KMK <--
) {
    // KMK -->
    // A range with a single value gives steps = -1, which SliderState rejects
    val validSteps = steps.coerceAtLeast(0)
    // KMK <--
    val state = key(/* KMK --> */validSteps/* KMK <-- */, valueRange) {
        rememberSliderState(
            value = value.toFloat(),
            steps = /* KMK --> */validSteps/* KMK <-- */,
            trackRange = with(valueRange) { first.toFloat()..last.toFloat() },
        )
    }
    state.value = value.toFloat()
    Slider(
        state = state,
        modifier = modifier,
        enabled = enabled,
        onValueChange = { onValueChange(it.roundToInt()) },
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
        thumb = thumb,
        track = track,
    )
}
