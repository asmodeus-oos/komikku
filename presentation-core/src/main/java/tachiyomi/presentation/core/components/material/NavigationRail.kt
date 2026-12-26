package tachiyomi.presentation.core.components.material

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.hazeEffect
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.LocalHazeState
import tachiyomi.presentation.core.theme.kmkHazeStyle

/**
 * Floating vertical frosted capsule navigation rail.
 * No full-width background strip behind the rail margins.
 */
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    containerColor: Color = KmkTheme.colors.card,
    contentColor: Color = KmkTheme.colors.textPrimary,
    header: @Composable (ColumnScope.() -> Unit)? = null,
    windowInsets: WindowInsets = NavigationRailDefaults.windowInsets,
    content: @Composable ColumnScope.() -> Unit,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    val hazeState = LocalHazeState.current
    val hazeStyle = remember(kmk) { kmkHazeStyle(kmk, blurRadius = 20.dp) }
    val railModifier = Modifier
        .fillMaxHeight()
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
            .fillMaxHeight()
            .windowInsetsPadding(windowInsets)
            .padding(12.dp),
    ) {
        androidx.compose.material3.Surface(
            shape = KmkShapeTokens.Dock,
            color = if (hazeState != null) Color.Transparent else containerColor.copy(alpha = 0.94f),
            contentColor = contentColor,
            border = KmkTheme.strongBorderStroke,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = railModifier,
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .widthIn(min = 72.dp)
                    .padding(vertical = 12.dp, horizontal = 6.dp)
                    .selectableGroup(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    MaterialTheme.padding.extraSmall,
                    alignment = Alignment.CenterVertically,
                ),
            ) {
                if (header != null) {
                    header()
                    Spacer(Modifier.height(MaterialTheme.padding.small))
                }
                content()
            }
        }
    }
    // KMK <--
}
