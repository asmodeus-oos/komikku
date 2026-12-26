package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.sectionOverline
// KMK <--

@Composable
fun PreferenceGroupHeader(title: String) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            // KMK -->
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 6.dp),
        // KMK <--
    ) {
        Text(
            // KMK -->
            text = title.uppercase(),
            color = KmkTheme.colors.textSecondary,
            style = MaterialTheme.typography.sectionOverline,
            // KMK <--
        )
    }
}
