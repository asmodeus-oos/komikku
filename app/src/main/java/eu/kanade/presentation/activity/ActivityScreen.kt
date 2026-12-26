package eu.kanade.presentation.activity

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.hazeEffect
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.presentation.history.HistoryContent
import eu.kanade.presentation.history.HistorySelectionToolbar
import eu.kanade.presentation.manga.components.ChapterDownloadAction
import eu.kanade.presentation.updates.UpdatesAppBar
import eu.kanade.presentation.updates.UpdatesBottomBar
import eu.kanade.presentation.updates.UpdatesContent
import eu.kanade.tachiyomi.ui.history.HistoryScreenModel
import eu.kanade.tachiyomi.ui.updates.UpdatesItem
import eu.kanade.tachiyomi.ui.updates.UpdatesScreenModel
import kotlinx.collections.immutable.persistentListOf
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.components.KmkSegmentedControl
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.LocalTopBarHazeState
import tachiyomi.presentation.core.theme.active
import tachiyomi.presentation.core.theme.kmkTopBarHazeStyle

enum class ActivitySegment {
    Updates,
    History,
}

@Composable
fun ActivityScreen(
    selectedSegment: ActivitySegment,
    onSelectSegment: (ActivitySegment) -> Unit,
    snackbarHostState: SnackbarHostState,
    // Updates
    updatesState: UpdatesScreenModel.State,
    lastUpdated: Long,
    preserveReadingPosition: Boolean,
    updatesUsePanoramaCover: Boolean,
    updatesHasActiveFilters: Boolean,
    onUpdatesClickCover: (UpdatesItem) -> Unit,
    onUpdatesSelectAll: (Boolean) -> Unit,
    onUpdatesInvertSelection: () -> Unit,
    onUpdatesCalendarClicked: () -> Unit,
    onUpdatesRefreshLibrary: () -> Boolean,
    onUpdatesDownloadChapter: (List<UpdatesItem>, ChapterDownloadAction) -> Unit,
    onUpdatesMultiBookmarkClicked: (List<UpdatesItem>, bookmark: Boolean) -> Unit,
    onUpdatesMultiMarkAsReadClicked: (List<UpdatesItem>, read: Boolean) -> Unit,
    onUpdatesMultiDeleteClicked: (List<UpdatesItem>) -> Unit,
    updatesSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    updatesSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    onUpdatesSwipe: (UpdatesItem, LibraryPreferences.ChapterSwipeAction) -> Unit,
    onUpdatesSelected: (UpdatesItem, UpdatesScreenModel.UpdateSelectionOptions) -> Unit,
    onUpdatesOpenChapter: (UpdatesItem) -> Unit,
    onUpdatesFilterClicked: () -> Unit,
    onUpdatesCollapseToggle: (key: String) -> Unit,
    // History
    historyState: HistoryScreenModel.State,
    historyUsePanoramaCover: Boolean,
    historyHasActiveFilters: Boolean,
    onHistorySearchQueryChange: (String?) -> Unit,
    onHistoryClickCover: (mangaId: Long) -> Unit,
    onHistoryClickResume: (mangaId: Long, chapterId: Long) -> Unit,
    onHistoryClickFavorite: (mangaId: Long) -> Unit,
    onHistoryDialogChange: (HistoryScreenModel.Dialog?) -> Unit,
    onHistoryToggleSelectionMode: () -> Unit,
    onHistorySelectAll: (Boolean) -> Unit,
    onHistoryInvertSelection: () -> Unit,
    onHistorySelected: (HistoryWithRelations, HistoryScreenModel.HistorySelectionOptions) -> Unit,
    onHistoryFilterClicked: () -> Unit,
) {
    val kmk = KmkTheme.colors
    val isInSelectionMode = (selectedSegment == ActivitySegment.Updates && updatesState.selectionMode) ||
        (selectedSegment == ActivitySegment.History && historyState.selectionMode)

    BackHandler(enabled = isInSelectionMode) {
        if (selectedSegment == ActivitySegment.Updates) {
            onUpdatesSelectAll(false)
        } else {
            onHistoryToggleSelectionMode()
        }
    }

    Scaffold(
        containerColor = kmk.canvas,
        topBar = { scrollBehavior ->
            val topBarHazeState = LocalTopBarHazeState.current
            val hazeStyle = remember(kmk) { kmkTopBarHazeStyle(kmk) }
            Column {
                when (selectedSegment) {
                    ActivitySegment.Updates -> {
                        UpdatesAppBar(
                            title = stringResource(KMR.strings.label_activity),
                            onCalendarClicked = onUpdatesCalendarClicked,
                            onUpdateLibrary = { onUpdatesRefreshLibrary() },
                            onFilterClicked = onUpdatesFilterClicked,
                            hasFilters = updatesHasActiveFilters,
                            actionModeCounter = updatesState.selected.size,
                            onSelectAll = { onUpdatesSelectAll(true) },
                            onInvertSelection = onUpdatesInvertSelection,
                            onCancelActionMode = { onUpdatesSelectAll(false) },
                            scrollBehavior = scrollBehavior,
                        )
                    }
                    ActivitySegment.History -> {
                        if (historyState.selectionMode) {
                            HistorySelectionToolbar(
                                selectedCount = historyState.selection.size,
                                onCancelActionMode = onHistoryToggleSelectionMode,
                                onClickSelectAll = { onHistorySelectAll(true) },
                                onClickInvertSelection = onHistoryInvertSelection,
                                onClickClearHistory = {
                                    onHistoryDialogChange(HistoryScreenModel.Dialog.Delete(historyState.selected))
                                },
                            )
                        } else {
                            SearchToolbar(
                                titleContent = { AppBarTitle(stringResource(KMR.strings.label_activity)) },
                                searchQuery = historyState.searchQuery,
                                onChangeSearchQuery = onHistorySearchQueryChange,
                                actions = {
                                    AppBarActions(
                                        persistentListOf(
                                            AppBar.Action(
                                                title = stringResource(MR.strings.action_filter),
                                                icon = Icons.Outlined.FilterList,
                                                iconTint = if (historyHasActiveFilters) {
                                                    MaterialTheme.colorScheme.active
                                                } else {
                                                    LocalContentColor.current
                                                },
                                                onClick = onHistoryFilterClicked,
                                            ),
                                            AppBar.Action(
                                                title = stringResource(MR.strings.pref_clear_history),
                                                icon = Icons.Outlined.Checklist,
                                                onClick = onHistoryToggleSelectionMode,
                                            ),
                                        ),
                                    )
                                },
                                scrollBehavior = scrollBehavior,
                            )
                        }
                    }
                }

                if (!isInSelectionMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (topBarHazeState != null) {
                                    Modifier.hazeEffect(state = topBarHazeState, style = hazeStyle) {
                                        inputScale = HazeInputScale.Fixed(0.5f)
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        KmkSegmentedControl(
                            options = listOf(
                                stringResource(MR.strings.label_recent_updates),
                                stringResource(MR.strings.history),
                            ),
                            selectedIndex = selectedSegment.ordinal,
                            onOptionSelected = { index ->
                                onSelectSegment(ActivitySegment.entries[index])
                            },
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (selectedSegment == ActivitySegment.Updates) {
                UpdatesBottomBar(
                    selected = updatesState.selected,
                    onDownloadChapter = onUpdatesDownloadChapter,
                    onMultiBookmarkClicked = onUpdatesMultiBookmarkClicked,
                    onMultiMarkAsReadClicked = onUpdatesMultiMarkAsReadClicked,
                    onMultiDeleteClicked = onUpdatesMultiDeleteClicked,
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        Crossfade(
            targetState = selectedSegment,
            animationSpec = tween(durationMillis = 160),
            label = "activitySegment",
        ) { segment ->
            when (segment) {
                ActivitySegment.Updates -> {
                    UpdatesContent(
                        state = updatesState,
                        lastUpdated = lastUpdated,
                        contentPadding = contentPadding,
                        preserveReadingPosition = preserveReadingPosition,
                        onClickCover = onUpdatesClickCover,
                        onUpdateLibrary = onUpdatesRefreshLibrary,
                        onDownloadChapter = onUpdatesDownloadChapter,
                        updateSwipeStartAction = updatesSwipeStartAction,
                        updateSwipeEndAction = updatesSwipeEndAction,
                        onUpdateSwipe = onUpdatesSwipe,
                        onUpdateSelected = onUpdatesSelected,
                        onOpenChapter = onUpdatesOpenChapter,
                        usePanoramaCover = updatesUsePanoramaCover,
                        collapseToggle = onUpdatesCollapseToggle,
                    )
                }
                ActivitySegment.History -> {
                    HistoryContent(
                        state = historyState,
                        contentPadding = contentPadding,
                        onClickCover = onHistoryClickCover,
                        onClickResume = onHistoryClickResume,
                        onClickFavorite = onHistoryClickFavorite,
                        onDialogChange = onHistoryDialogChange,
                        onHistorySelected = onHistorySelected,
                        usePanoramaCover = historyUsePanoramaCover,
                    )
                }
            }
        }
    }
}
