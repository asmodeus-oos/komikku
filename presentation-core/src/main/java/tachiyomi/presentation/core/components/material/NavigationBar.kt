package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.hazeEffect
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.LocalHazeState
import tachiyomi.presentation.core.theme.kmkHazeStyle

/**
 * True floating frosted capsule navigation dock.
 * No full-width background band behind the dock — scrolling content flows visibly
 * behind the outer margins, rounded corners, and frosted haze surface.
 */
@Composable
fun NavigationBar(
    modifier: Modifier = Modifier,
    containerColor: Color = KmkTheme.colors.card,
    contentColor: Color = KmkTheme.colors.textPrimary,
    tonalElevation: Dp = 0.dp,
    windowInsets: WindowInsets = NavigationBarDefaults.windowInsets,
    content: @Composable RowScope.() -> Unit,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    val hazeState = LocalHazeState.current
    val hazeStyle = remember(kmk) { kmkHazeStyle(kmk, blurRadius = 20.dp) }
    val dockModifier = Modifier
        .fillMaxWidth()
        .clip(KmkShapeTokens.Dock)
        .then(
            if (hazeState != null) {
                Modifier.hazeEffect(state = hazeState, style = hazeStyle) {
                    inputScale = HazeInputScale.Fixed(0.35f)
                }
            } else {
                Modifier
            },
        )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        androidx.compose.material3.Surface(
            shape = KmkShapeTokens.Dock,
            color = if (hazeState != null) Color.Transparent else containerColor.copy(alpha = 0.94f),
            contentColor = contentColor,
            border = KmkTheme.strongBorderStroke,
            tonalElevation = tonalElevation,
            shadowElevation = 0.dp,
            modifier = dockModifier,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 6.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
    // KMK <--
}
