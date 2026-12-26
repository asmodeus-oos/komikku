package eu.kanade.presentation.browse.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.runtime.Composable
import tachiyomi.presentation.core.components.Badge
import tachiyomi.presentation.core.theme.KmkTheme
// KMK <--

@Composable
internal fun InLibraryBadge(enabled: Boolean) {
    if (enabled) {
        // KMK -->
        Badge(
            imageVector = Icons.Outlined.CollectionsBookmark,
            color = KmkTheme.colors.inkPill,
            iconColor = KmkTheme.colors.onInkPill,
        )
        // KMK <--
    }
}
