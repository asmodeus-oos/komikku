package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import tachiyomi.presentation.core.components.Pill
import tachiyomi.presentation.core.theme.KmkTheme
// KMK <--

@Composable
fun TabText(text: String, badgeCount: Int? = null) {
    // KMK -->
    val kmk = KmkTheme.colors
    // KMK <--

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (badgeCount != null) {
            Pill(
                text = "$badgeCount",
                // KMK -->
                color = kmk.well,
                contentColor = kmk.textSecondary,
                // KMK <--
                fontSize = 10.sp,
            )
        }
    }
}
