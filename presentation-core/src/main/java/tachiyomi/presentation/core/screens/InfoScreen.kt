package tachiyomi.presentation.core.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import tachiyomi.presentation.core.components.KmkIconWell
import tachiyomi.presentation.core.components.KmkInkButton
import tachiyomi.presentation.core.components.KmkTonalButton
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.util.plus
import tachiyomi.presentation.core.util.secondaryItemAlpha

@Composable
fun InfoScreen(
    icon: ImageVector,
    headingText: String,
    subtitleText: String,
    acceptText: String,
    onAcceptClick: () -> Unit,
    canAccept: Boolean = true,
    rejectText: String? = null,
    onRejectClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // KMK -->
    LazyInfoScreen(
        icon = icon,
        headingText = headingText,
        subtitleText = subtitleText,
        acceptText = acceptText,
        onAcceptClick = onAcceptClick,
        canAccept = canAccept,
        rejectText = rejectText,
        onRejectClick = onRejectClick,
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

/**
 * [InfoScreen] whose content is lazy list items, so long content (like release notes) only
 * composes and lays out what's on screen.
 *
 * @param listState the list's state. Content that loads after the first frame should pass a
 * throwaway state until it's loaded, or a restored scroll position gets clamped to the few items
 * shown while loading.
 */
@Composable
fun LazyInfoScreen(
    icon: ImageVector,
    headingText: String,
    subtitleText: String,
    acceptText: String,
    onAcceptClick: () -> Unit,
    canAccept: Boolean = true,
    rejectText: String? = null,
    onRejectClick: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    // KMK <--
    // KMK -->
    val kmk = KmkTheme.colors
    // KMK <--
    Scaffold(
        containerColor = kmk.canvas,
        bottomBar = {
            val strokeWidth = 1.dp
            val borderColor = kmk.border
            Column(
                modifier = Modifier
                    .background(kmk.card)
                    .drawBehind {
                        drawLine(
                            borderColor,
                            Offset(0f, 0f),
                            Offset(size.width, 0f),
                            strokeWidth.toPx(),
                        )
                    }
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                    .padding(
                        horizontal = MaterialTheme.padding.medium,
                        vertical = 12.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KmkInkButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canAccept,
                    onClick = onAcceptClick,
                ) {
                    Text(text = acceptText)
                }
                if (rejectText != null && onRejectClick != null) {
                    KmkTonalButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onRejectClick,
                    ) {
                        Text(text = rejectText)
                    }
                }
            }
        },
    ) { paddingValues ->
        // Solid opaque status bar cap (never translucent)
        Box(
            modifier = Modifier
                .zIndex(2f)
                .background(kmk.canvas)
                .fillMaxWidth()
                .height(paddingValues.calculateTopPadding()),
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            contentPadding = paddingValues + PaddingValues(
                top = 32.dp,
                start = MaterialTheme.padding.medium,
                end = MaterialTheme.padding.medium,
            ),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KmkIconWell(
                        size = 64.dp,
                        cornerRadius = KmkRadii.Card,
                        containerColor = kmk.card,
                        contentColor = kmk.accent,
                        border = KmkTheme.borderStroke,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = kmk.accent,
                        )
                    }
                    Text(
                        text = headingText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = kmk.textPrimary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        text = subtitleText,
                        color = kmk.textSecondary,
                        modifier = Modifier.padding(bottom = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun InfoScaffoldPreview() {
    InfoScreen(
        icon = Icons.Outlined.Newspaper,
        headingText = "Heading",
        subtitleText = "Subtitle",
        acceptText = "Accept",
        onAcceptClick = {},
        rejectText = "Reject",
        onRejectClick = {},
    ) {
        Text("Hello world")
    }
}
