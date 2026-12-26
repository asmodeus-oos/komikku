package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.icerock.moko.resources.StringResource
import eu.kanade.tachiyomi.ui.browse.BulkFavoriteScreenModel
import eu.kanade.tachiyomi.ui.browse.feed.FeedScreenModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.kmkHazeStyle
import tachiyomi.presentation.core.theme.tabular

@Composable
fun TabbedScreen(
    titleRes: StringResource,
    tabs: ImmutableList<TabContent>,
    state: PagerState = rememberPagerState { tabs.size },
    searchQuery: String? = null,
    onChangeSearchQuery: (String?) -> Unit = {},
    // KMK -->
    feedScreenModel: FeedScreenModel,
    bulkFavoriteScreenModel: BulkFavoriteScreenModel,
    // KMK <--
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // KMK -->
    val kmk = KmkTheme.colors
    val feedState by feedScreenModel.state.collectAsState()
    val bulkFavoriteState by bulkFavoriteScreenModel.state.collectAsState()
    val dockHazeStyle = remember(kmk) {
        kmkHazeStyle(
            kmk = kmk,
            blurRadius = 22.dp,
            alpha = if (kmk.isDark) 0.78f else 0.86f,
        )
    }
    val browseTabsHazeState = remember { HazeState() }
    val layoutDirection = LocalLayoutDirection.current
    // KMK <--

    Scaffold(
        // KMK -->
        containerColor = kmk.canvas,
        // KMK <--
        topBar = {
            val tab = tabs[state.currentPage]
            val searchEnabled = tab.searchEnabled
            // KMK -->
            if (bulkFavoriteState.selectionMode) {
                BulkSelectionToolbar(
                    selectedCount = bulkFavoriteState.selection.size,
                    isRunning = bulkFavoriteState.isRunning,
                    onClickClearSelection = bulkFavoriteScreenModel::toggleSelectionMode,
                    onChangeCategoryClick = bulkFavoriteScreenModel::addFavorite,
                    onSelectAll = {
                        feedState.items?.let { result ->
                            result.mapNotNull { it.results }
                                .flatten()
                                .forEach { bulkFavoriteScreenModel.select(it) }
                        }
                    },
                    onReverseSelection = {
                        feedState.items?.let { result ->
                            result.mapNotNull { it.results }
                                .flatten()
                                .let { bulkFavoriteScreenModel.reverseSelection(it) }
                        }
                    },
                )
            } else {
                SearchToolbar(
                    titleContent = { AppBarTitle(stringResource(titleRes)) },
                    searchEnabled = searchEnabled,
                    searchQuery = if (searchEnabled) searchQuery else null,
                    onChangeSearchQuery = onChangeSearchQuery,
                    actions = { AppBarActions(tab.actions) },
                )
            }
            // KMK <--
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (tabs.size > 1) 64.dp else 0.dp),
            )
        },
    ) { contentPadding ->
        // KMK -->
        val bottomInset = contentPadding.calculateBottomPadding()
        val tabDockClearance = if (tabs.size > 1) 68.dp else 0.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = contentPadding.calculateStartPadding(layoutDirection),
                    end = contentPadding.calculateEndPadding(layoutDirection),
                ),
        ) {
            HorizontalPager(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = browseTabsHazeState),
                state = state,
                userScrollEnabled = tabs.size > 1,
                verticalAlignment = Alignment.Top,
            ) { page ->
                tabs[page].content(
                    PaddingValues(
                        top = contentPadding.calculateTopPadding(),
                        bottom = bottomInset + tabDockClearance,
                    ),
                    snackbarHostState,
                )
            }

            if (tabs.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 12.dp, end = 12.dp, bottom = bottomInset + 10.dp)
                        .clip(KmkShapeTokens.Pill)
                        .hazeEffect(state = browseTabsHazeState, style = dockHazeStyle) {
                            inputScale = HazeInputScale.Fixed(0.5f)
                        }
                        .border(KmkTheme.strongBorderStroke, KmkShapeTokens.Pill)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { index, item ->
                        val selected = state.currentPage == index
                        val pillBg = if (selected) kmk.accent else Color.Transparent
                        val pillFg = if (selected) kmk.onAccent else kmk.textPrimary

                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(KmkShapeTokens.Pill)
                                .background(pillBg)
                                .clickable { scope.launch { state.animateScrollToPage(index) } }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(item.titleRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = pillFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val badge = item.badgeNumber
                            if (badge != null && badge > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(KmkShapeTokens.Pill)
                                        .background(if (selected) kmk.onAccent.copy(alpha = 0.22f) else kmk.accentSoft)
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = badge.toString(),
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) kmk.onAccent else kmk.accent,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        // KMK <--
    }
}

data class TabContent(
    val titleRes: StringResource,
    val badgeNumber: Int? = null,
    val searchEnabled: Boolean = false,
    val actions: ImmutableList<AppBar.AppBarAction> = persistentListOf(),
    val content: @Composable (contentPadding: PaddingValues, snackbarHostState: SnackbarHostState) -> Unit,
)
