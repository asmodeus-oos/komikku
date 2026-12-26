package tachiyomi.presentation.core.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.components.KmkIconWell
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkTheme
// KMK <--

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // KMK -->
        KmkIconWell(
            size = 72.dp,
            cornerRadius = KmkRadii.Card,
            containerColor = KmkTheme.colors.card,
            contentColor = KmkTheme.colors.inkPill,
            border = KmkTheme.borderStroke,
        ) {
            CircularProgressIndicator(
                color = KmkTheme.colors.inkPill,
                trackColor = KmkTheme.colors.well,
                strokeWidth = 3.dp,
            )
        }
        // KMK <--
    }
}
