package mihon.feature.upcoming.components.calendar

// KMK -->
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular
import java.time.LocalDate

private const val MAX_EVENTS = 3

@Composable
fun CalendarDay(
    date: LocalDate,
    events: Int,
    onDayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    // KMK -->
    // Solid filled ink circle for today modeled on reference pin #19
    val kmk = KmkTheme.colors
    val isToday = today == date
    val textColor = when {
        isToday -> kmk.onInkPill
        date.isBefore(today) -> kmk.textTertiary
        else -> kmk.textPrimary
    }

    Box(
        modifier = modifier
            .clip(shape = CircleShape)
            .then(
                if (isToday) {
                    Modifier.background(kmk.inkPill)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onDayClick)
            .circleLayout(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge.tabular(),
            color = textColor,
            fontWeight = FontWeight.SemiBold,
        )
        if (events > 0) {
            Text(
                text = events.toString(),
                textAlign = TextAlign.Right,
                fontSize = 9.sp,
                color = kmk.accent,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall.tabular(),
                modifier = Modifier
                    .offset(x = 12.dp, y = (-10).dp),
            )
        }
        Row(Modifier.offset(y = 12.dp)) {
            val size = events.coerceAtMost(MAX_EVENTS)
            for (index in 0 until size) {
                CalendarIndicator(
                    index = index,
                    size = 56.dp,
                    color = if (isToday) kmk.onInkPill else kmk.accent,
                )
            }
        }
    }
    // KMK <--
}

private fun Modifier.circleLayout() = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)

    val currentHeight = placeable.height
    val currentWidth = placeable.width
    val newDiameter = maxOf(currentHeight, currentWidth)

    layout(newDiameter, newDiameter) {
        placeable.placeRelative(
            x = (newDiameter - currentWidth) / 2,
            y = (newDiameter - currentHeight) / 2,
        )
    }
}
