package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular
// KMK <--

@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    // KMK -->
    color: Color = KmkTheme.colors.well,
    contentColor: Color = KmkTheme.colors.textPrimary,
    // KMK <--
    style: TextStyle = LocalTextStyle.current,
) {
    Surface(
        modifier = modifier
            .padding(start = 4.dp),
        // KMK -->
        shape = RoundedCornerShape(KmkRadii.Pill),
        border = KmkTheme.borderStroke,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        // KMK <--
        color = color,
        contentColor = contentColor,
    ) {
        Box(
            modifier = Modifier
                // KMK -->
                .padding(horizontal = 8.dp, vertical = 2.dp),
            // KMK <--
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                maxLines = 1,
                // KMK -->
                style = style.tabular(),
                // KMK <--
            )
        }
    }
}

@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    // KMK -->
    color: Color = KmkTheme.colors.well,
    contentColor: Color = KmkTheme.colors.textPrimary,
    // KMK <--
    fontSize: TextUnit = LocalTextStyle.current.fontSize,
) {
    Pill(
        text = text,
        modifier = modifier,
        color = color,
        contentColor = contentColor,
        style = LocalTextStyle.current.merge(fontSize = fontSize),
    )
}
