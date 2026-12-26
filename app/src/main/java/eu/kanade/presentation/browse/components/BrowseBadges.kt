package eu.kanade.presentation.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.Badge
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
internal fun InLibraryBadge(enabled: Boolean) {
    if (enabled) {
        // KMK -->
        Badge(
            imageVector = Icons.Filled.Bookmark,
            color = KmkTheme.colors.accent.copy(alpha = 0.90f),
            iconColor = Color.White,
            shape = KmkShapeTokens.Pill,
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.30f)),
        )
        // KMK <--
    }
}
