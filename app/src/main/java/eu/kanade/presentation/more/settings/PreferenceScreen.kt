package eu.kanade.presentation.more.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.more.settings.screen.SearchableSettings
import eu.kanade.presentation.more.settings.widget.PreferenceGroupHeader
import kotlinx.coroutines.delay
import tachiyomi.presentation.core.components.KmkCard
import tachiyomi.presentation.core.components.KmkHairlineDivider
import tachiyomi.presentation.core.components.KmkSurfaceContainer
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import kotlin.time.Duration.Companion.seconds

/**
 * Preference Screen composable which contains a list of [Preference] items
 * @param items [Preference] items which should be displayed on the preference screen. An item can be a single [PreferenceItem] or a group ([Preference.PreferenceGroup])
 * @param modifier [Modifier] to be applied to the preferenceScreen layout
 */
@Composable
fun PreferenceScreen(
    items: List<Preference>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val state = rememberLazyListState()
    val highlightKey = SearchableSettings.highlightKey
    if (highlightKey != null) {
        LaunchedEffect(Unit) {
            val i = items.findHighlightedIndex(highlightKey)
            if (i >= 0) {
                delay(0.5.seconds)
                state.animateScrollToItem(i)
            }
            SearchableSettings.highlightKey = null
        }
    }

    ScrollbarLazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
    ) {
        items.fastForEachIndexed { i, preference ->
            when (preference) {
                // KMK -->
                // Grouped bento studio card wrapping all items of a PreferenceGroup (pins #14 & #15)
                is Preference.PreferenceGroup -> {
                    if (!preference.enabled) return@fastForEachIndexed

                    item {
                        Column {
                            PreferenceGroupHeader(title = preference.title)
                        }
                    }
                    item {
                        KmkSurfaceContainer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                        ) {
                            preference.preferenceItems.fastForEachIndexed { idx, groupItem ->
                                if (idx > 0) {
                                    KmkHairlineDivider(horizontalInset = 16.dp)
                                }
                                PreferenceItem(
                                    item = groupItem,
                                    highlightKey = highlightKey,
                                )
                            }
                        }
                    }
                    item {
                        if (i < items.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                // Standalone Preference Item framed in a solid KmkCard
                is Preference.PreferenceItem<*, *> -> item {
                    KmkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        PreferenceItem(
                            item = preference,
                            highlightKey = highlightKey,
                        )
                    }
                }
                // KMK <--
            }
        }
    }
}

private fun List<Preference>.findHighlightedIndex(highlightKey: String): Int {
    // KMK -->
    // Each PreferenceGroup emits 3 LazyColumn items: header, bento card container, trailing spacer
    var lazyIndex = 0
    items@ for (pref in this) {
        if (pref is Preference.PreferenceGroup) {
            if (!pref.enabled) continue@items
            if (pref.preferenceItems.any { it.title == highlightKey }) {
                return lazyIndex + 1
            }
            lazyIndex += 3
        } else {
            if (pref.title == highlightKey) return lazyIndex
            lazyIndex += 1
        }
    }
    return -1
    // KMK <--
}
