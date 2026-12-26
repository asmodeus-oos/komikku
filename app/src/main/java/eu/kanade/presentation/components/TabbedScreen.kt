package eu.kanade.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.hazeEffect
import dev.icerock.moko.resources.StringResource
import eu.kanade.tachiyomi.ui.browse.BulkFavoriteScreenModel
import eu.kanade.tachiyomi.ui.browse.feed.FeedScreenModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.components.KmkPillTabItem
import tachiyomi.presentation.core.components.KmkPillTabRow
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.LocalTopBarHazeState
import tachiyomi.presentation.core.theme.kmkTopBarHazeStyle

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
    val tabsHazeStyle = remember(kmk) { kmkTopBarHazeStyle(kmk) }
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
            val topBarHazeState = LocalTopBarHazeState.current
            Column {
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
                val pillTabs = tabs.map { item ->
                    KmkPillTabItem(
                        label = stringResource(item.titleRes),
                        badgeCount = item.badgeNumber,
                    )
                }
                KmkPillTabRow(
                    tabs = pillTabs,
                    selectedIndex = state.currentPage,
                    onTabSelected = { index -> scope.launch { state.animateScrollToPage(index) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (topBarHazeState != null) {
                                Modifier.hazeEffect(state = topBarHazeState, style = tabsHazeStyle) {
                                    inputScale = HazeInputScale.Fixed(0.35f)
                                }
                            } else {
                                Modifier
                            },
                        ),
                )
            }
            // KMK <--
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        // KMK -->
        HorizontalPager(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = contentPadding.calculateStartPadding(layoutDirection),
                    end = contentPadding.calculateEndPadding(layoutDirection),
                ),
            state = state,
            userScrollEnabled = tabs.size > 1,
            verticalAlignment = Alignment.Top,
        ) { page ->
            tabs[page].content(
                PaddingValues(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding(),
                ),
                snackbarHostState,
            )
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
