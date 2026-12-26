package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.sectionOverline
// KMK <--

@Composable
fun ListGroupHeader(
    text: String,
    modifier: Modifier = Modifier,
    // KMK -->
    tonalElevation: Dp = 0.dp,
    count: Int? = null,
    // KMK <--
) {
    // KMK -->
    val kmk = KmkTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth(),
        color = kmk.canvas,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(
                text = text.uppercase(),
                modifier = Modifier.padding(end = 8.dp),
                color = kmk.textSecondary,
                style = MaterialTheme.typography.sectionOverline,
            )
            if (count != null) {
                KmkCountBadge(
                    count = count,
                    containerColor = kmk.well,
                    contentColor = kmk.textSecondary,
                )
            }
        }
    }
    // KMK <--
}
