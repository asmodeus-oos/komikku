package eu.kanade.tachiyomi.ui.activity

import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import eu.kanade.presentation.activity.ActivityScreen
import eu.kanade.presentation.activity.ActivitySegment
import eu.kanade.presentation.category.components.ChangeCategoryDialog
import eu.kanade.presentation.history.components.HistoryDeleteAllDialog
import eu.kanade.presentation.history.components.HistoryDeleteDialog
import eu.kanade.presentation.history.components.HistoryFilterDialog
import eu.kanade.presentation.manga.DuplicateMangaDialog
import eu.kanade.presentation.updates.UpdatesDeleteConfirmationDialog
import eu.kanade.presentation.updates.UpdatesFilterDialog
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.connections.discord.DiscordRPCService
import eu.kanade.tachiyomi.data.connections.discord.DiscordScreen
import eu.kanade.tachiyomi.ui.category.CategoryScreen
import eu.kanade.tachiyomi.ui.download.DownloadQueueScreen
import eu.kanade.tachiyomi.ui.history.HistoryScreenModel
import eu.kanade.tachiyomi.ui.history.HistorySettingsScreenModel
import eu.kanade.tachiyomi.ui.home.HomeScreen
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import eu.kanade.tachiyomi.ui.updates.UpdatesScreenModel
import eu.kanade.tachiyomi.ui.updates.UpdatesSettingsScreenModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import mihon.feature.migration.dialog.MigrateMangaDialog
import mihon.feature.upcoming.UpcomingScreen
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.lang.launchIO
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

data object ActivityTab : Tab {
    @Suppress("unused")
    private fun readResolve(): Any = ActivityTab

    private val openSegmentChannel = Channel<ActivitySegment>(1, BufferOverflow.DROP_OLDEST)

    fun selectSegment(segment: ActivitySegment) {
        openSegmentChannel.trySend(segment)
    }

    override val options: TabOptions
        @Composable
        get() {
            val isSelected = LocalTabNavigator.current.current.key == key
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.anim_updates_enter)
            return TabOptions(
                index = 1u,
                title = stringResource(KMR.strings.label_activity),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }

    override suspend fun onReselect(navigator: Navigator) {
        navigator.push(DownloadQueueScreen)
    }

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow

        var selectedSegment by rememberSaveable { mutableStateOf(ActivitySegment.Updates) }

        val updatesModel = rememberScreenModel(tag = "activity-updates") { UpdatesScreenModel() }
        val updatesSettingsModel = rememberScreenModel(tag = "activity-updates-settings") { UpdatesSettingsScreenModel() }
        val updatesState by updatesModel.state.collectAsState()
        val updatesUsePanoramaCover by updatesSettingsModel.updatesPreferences.usePanoramaCover.collectAsState()

        val historyModel = rememberScreenModel(tag = "activity-history") { HistoryScreenModel() }
        val historySettingsModel = rememberScreenModel(tag = "activity-history-settings") { HistorySettingsScreenModel() }
        val historyState by historyModel.state.collectAsState()
        val historyUsePanoramaCover by historySettingsModel.historyPreferences.usePanoramaCover.collectAsState()

        LaunchedEffect(Unit) {
            openSegmentChannel.receiveAsFlow().collectLatest { selectedSegment = it }
        }

        ActivityScreen(
            selectedSegment = selectedSegment,
            onSelectSegment = { selectedSegment = it },
            snackbarHostState = updatesModel.snackbarHostState,
            // Updates
            updatesState = updatesState,
            lastUpdated = updatesModel.lastUpdated,
            preserveReadingPosition = updatesModel.preserveReadingPosition,
            updatesUsePanoramaCover = updatesUsePanoramaCover,
            updatesHasActiveFilters = updatesState.hasActiveFilters,
            onUpdatesClickCover = { item -> navigator.push(MangaScreen(item.update.mangaId)) },
            onUpdatesSelectAll = updatesModel::toggleAllSelection,
            onUpdatesInvertSelection = updatesModel::invertSelection,
            onUpdatesCalendarClicked = { navigator.push(UpcomingScreen()) },
            onUpdatesRefreshLibrary = updatesModel::updateLibrary,
            onUpdatesDownloadChapter = updatesModel::downloadChapters,
            onUpdatesMultiBookmarkClicked = updatesModel::bookmarkUpdates,
            onUpdatesMultiMarkAsReadClicked = updatesModel::markUpdatesRead,
            onUpdatesMultiDeleteClicked = updatesModel::showConfirmDeleteChapters,
            updatesSwipeStartAction = updatesModel.chapterSwipeStartAction,
            updatesSwipeEndAction = updatesModel.chapterSwipeEndAction,
            onUpdatesSwipe = updatesModel::updateSwipe,
            onUpdatesSelected = updatesModel::toggleSelection,
            onUpdatesOpenChapter = {
                val intent = ReaderActivity.newIntent(context, it.update.mangaId, it.update.chapterId)
                context.startActivity(intent)
            },
            onUpdatesFilterClicked = updatesModel::showFilterDialog,
            onUpdatesCollapseToggle = updatesModel::toggleExpandedState,
            // History
            historyState = historyState,
            historyUsePanoramaCover = historyUsePanoramaCover,
            historyHasActiveFilters = historyState.hasActiveFilters,
            onHistorySearchQueryChange = historyModel::updateSearchQuery,
            onHistoryClickCover = { navigator.push(MangaScreen(it)) },
            onHistoryClickResume = historyModel::getNextChapterForManga,
            onHistoryClickFavorite = historyModel::addFavorite,
            onHistoryDialogChange = historyModel::setDialog,
            onHistoryToggleSelectionMode = historyModel::toggleSelectionMode,
            onHistorySelectAll = historyModel::toggleAllSelection,
            onHistoryInvertSelection = historyModel::invertSelection,
            onHistorySelected = historyModel::toggleSelection,
            onHistoryFilterClicked = historyModel::showFilterDialog,
        )

        // Updates dialogs
        val onDismissUpdatesDialog = { updatesModel.setDialog(null) }
        when (val dialog = updatesState.dialog) {
            is UpdatesScreenModel.Dialog.DeleteConfirmation -> {
                UpdatesDeleteConfirmationDialog(
                    onDismissRequest = onDismissUpdatesDialog,
                    onConfirm = { updatesModel.deleteChapters(dialog.toDelete) },
                )
            }
            is UpdatesScreenModel.Dialog.FilterSheet -> {
                UpdatesFilterDialog(
                    onDismissRequest = onDismissUpdatesDialog,
                    screenModel = updatesSettingsModel,
                )
            }
            null -> {}
        }

        // History dialogs
        val onDismissHistoryDialog = { historyModel.setDialog(null) }
        when (val dialog = historyState.dialog) {
            is HistoryScreenModel.Dialog.Delete -> {
                HistoryDeleteDialog(
                    onDismissRequest = onDismissHistoryDialog,
                    onDelete = { all ->
                        if (all) {
                            historyModel.removeAllFromHistory(dialog.histories)
                        } else {
                            historyModel.removeFromHistory(dialog.histories)
                        }
                    },
                )
            }
            is HistoryScreenModel.Dialog.DeleteAll -> {
                HistoryDeleteAllDialog(
                    onDismissRequest = onDismissHistoryDialog,
                    onDelete = historyModel::removeAllHistory,
                )
            }
            is HistoryScreenModel.Dialog.DuplicateManga -> {
                DuplicateMangaDialog(
                    duplicates = dialog.duplicates,
                    onDismissRequest = onDismissHistoryDialog,
                    onConfirm = { historyModel.addFavorite(dialog.manga) },
                    onOpenManga = { navigator.push(MangaScreen(it.id)) },
                    onMigrate = { historyModel.showMigrateDialog(dialog.manga, it) },
                    targetManga = dialog.manga,
                )
            }
            is HistoryScreenModel.Dialog.ChangeCategory -> {
                ChangeCategoryDialog(
                    initialSelection = dialog.initialSelection,
                    onDismissRequest = onDismissHistoryDialog,
                    onEditCategories = { navigator.push(CategoryScreen()) },
                    onConfirm = { include, _ ->
                        historyModel.moveMangaToCategoriesAndAddToLibrary(dialog.manga, include)
                    },
                )
            }
            is HistoryScreenModel.Dialog.Migrate -> {
                MigrateMangaDialog(
                    current = dialog.current,
                    target = dialog.target,
                    onClickTitle = { navigator.push(MangaScreen(dialog.current.id)) },
                    onDismissRequest = onDismissHistoryDialog,
                )
            }
            is HistoryScreenModel.Dialog.FilterSheet -> {
                HistoryFilterDialog(
                    onDismissRequest = onDismissHistoryDialog,
                    screenModel = historySettingsModel,
                )
            }
            null -> {}
        }

        LaunchedEffect(Unit) {
            updatesModel.events.collectLatest { event ->
                when (event) {
                    UpdatesScreenModel.Event.InternalError -> updatesModel.snackbarHostState.showSnackbar(
                        context.stringResource(MR.strings.internal_error),
                    )
                    is UpdatesScreenModel.Event.LibraryUpdateTriggered -> {
                        val msg = if (event.started) {
                            MR.strings.updating_library
                        } else {
                            MR.strings.update_already_running
                        }
                        updatesModel.snackbarHostState.showSnackbar(context.stringResource(msg))
                    }
                }
            }
        }

        LaunchedEffect(Unit) {
            historyModel.events.collectLatest { event ->
                when (event) {
                    HistoryScreenModel.Event.InternalError ->
                        updatesModel.snackbarHostState.showSnackbar(context.stringResource(MR.strings.internal_error))
                    HistoryScreenModel.Event.HistoryCleared ->
                        updatesModel.snackbarHostState.showSnackbar(
                            context.stringResource(MR.strings.clear_history_completed),
                        )
                    is HistoryScreenModel.Event.OpenChapter -> {
                        val chapter = event.chapter
                        if (chapter != null) {
                            context.startActivity(ReaderActivity.newIntent(context, chapter.mangaId, chapter.id))
                        } else {
                            updatesModel.snackbarHostState.showSnackbar(
                                context.stringResource(MR.strings.no_next_chapter),
                            )
                        }
                    }
                }
            }
        }

        LaunchedEffect(selectedSegment, updatesState.selectionMode, historyState.selectionMode) {
            val hideNav = (selectedSegment == ActivitySegment.Updates && updatesState.selectionMode) ||
                (selectedSegment == ActivitySegment.History && historyState.selectionMode)
            HomeScreen.showBottomNav(!hideNav)
        }

        LaunchedEffect(selectedSegment, updatesState.isLoading, historyState.isLoading) {
            val ready = when (selectedSegment) {
                ActivitySegment.Updates -> !updatesState.isLoading
                ActivitySegment.History -> !historyState.isLoading
            }
            if (ready) {
                (context as? MainActivity)?.ready = true
                with(DiscordRPCService) {
                    val screen = if (selectedSegment == ActivitySegment.Updates) {
                        DiscordScreen.UPDATES
                    } else {
                        DiscordScreen.HISTORY
                    }
                    discordScope.launchIO { setScreen(context, screen) }
                }
            }
        }

        DisposableEffect(Unit) {
            updatesModel.resetNewUpdatesCount()
            onDispose {
                updatesModel.resetNewUpdatesCount()
            }
        }
    }
}
