package eu.kanade.tachiyomi.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFilter
import androidx.compose.ui.util.fastForEachIndexed
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabNavigator
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import eu.kanade.core.preference.asState
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.activity.ActivitySegment
import eu.kanade.presentation.util.Screen
import eu.kanade.presentation.util.isTabletUi
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.activity.ActivityTab
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.download.DownloadQueueScreen
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.libraryUpdateError.LibraryUpdateErrorScreen
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.setting.SettingsScreen
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.components.KmkCountBadge
import tachiyomi.presentation.core.components.material.NavigationBar
import tachiyomi.presentation.core.components.material.NavigationRail
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.LocalBottomBarPadding
import tachiyomi.presentation.core.theme.LocalHazeState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import kotlin.math.abs

object HomeScreen : Screen() {
    @Suppress("unused")
    private fun readResolve(): Any = HomeScreen

    private val librarySearchEvent = Channel<String>()
    private val openTabEvent = Channel<Tab>()
    private val showBottomNavEvent = Channel<Boolean>()

    @Suppress("ConstPropertyName")
    private const val TabNavigatorKey = "HomeTabs"

    private val TABS = listOf(
        LibraryTab,
        UpdatesTab,
        HistoryTab,
        BrowseTab,
        MoreTab,
    )

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        // KMK -->
        val scope = rememberCoroutineScope()
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val alwaysShowLabel by remember { uiPreferences.bottomBarLabels.asState(scope) }
        val hideBottomBarLabels by remember { uiPreferences.hideBottomBarLabels.asState(scope) }
        val mergeUpdatesAndHistory by remember { uiPreferences.mergeUpdatesAndHistory.asState(scope) }
        val showNavUpdates by remember { uiPreferences.showNavUpdates.asState(scope) }
        val showNavHistory by remember { uiPreferences.showNavHistory.asState(scope) }

        val enabledTabs = if (mergeUpdatesAndHistory) {
            listOf(LibraryTab, ActivityTab, BrowseTab, MoreTab)
        } else {
            TABS.fastFilter { it.isEnabled() }
        }

        // Hoist badge counters once so tapping or swiping tabs never hits Injekt or restarts flows
        val updatesCount by produceState(initialValue = 0) {
            val pref = Injekt.get<LibraryPreferences>()
            combine(
                pref.newShowUpdatesCount.changes(),
                pref.newUpdatesCount.changes(),
            ) { show, count -> if (show) count else 0 }
                .collectLatest { value = it }
        }
        val extensionUpdatesCount by produceState(initialValue = 0) {
            Injekt.get<SourcePreferences>().extensionUpdatesCount.changes()
                .collectLatest { value = it }
        }
        // KMK <--

        TabNavigator(
            tab = LibraryTab,
            key = TabNavigatorKey,
        ) { tabNavigator ->
            // KMK -->
            val hazeState = remember { HazeState() }
            val layoutDirection = LocalLayoutDirection.current
            val initialPage = remember(enabledTabs) {
                enabledTabs.indexOfFirst { it::class == tabNavigator.current::class }.coerceAtLeast(0)
            }
            val pagerState = rememberPagerState(
                initialPage = initialPage,
                pageCount = { enabledTabs.size },
            )
            val pagerFlingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapPositionalThreshold = 0.22f,
                snapAnimationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )

            // Instant Frame-0 highlight on tap/swipe without waiting for pager settle
            val selectedPage by remember(pagerState) {
                derivedStateOf { pagerState.targetPage }
            }

            // Sync Voyager TabNavigator ONLY after swipe/click settles to avoid mid-animation recomposition
            LaunchedEffect(pagerState.settledPage, enabledTabs) {
                val targetTab = enabledTabs.getOrNull(pagerState.settledPage)
                if (targetTab != null && tabNavigator.current::class != targetTab::class) {
                    tabNavigator.current = targetTab
                }
            }

            val switchToTab = remember(pagerState, enabledTabs, scope) {
                { targetTab: eu.kanade.presentation.util.Tab ->
                    val targetIdx = enabledTabs.indexOfFirst { it::class == targetTab::class }
                    if (targetIdx >= 0) {
                        scope.launch {
                            if (abs(targetIdx - pagerState.currentPage) == 1) {
                                pagerState.animateScrollToPage(
                                    page = targetIdx,
                                    animationSpec = tween(
                                        durationMillis = 180,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            } else if (targetIdx != pagerState.currentPage) {
                                // Instant jump when skipping multiple tabs — zero sluggish drag
                                pagerState.scrollToPage(targetIdx)
                            }
                        }
                    }
                }
            }

            CompositionLocalProvider(
                LocalNavigator provides navigator,
                LocalHazeState provides hazeState,
            ) {
                Scaffold(
                    containerColor = KmkTheme.colors.canvas,
                    enableTopBarHaze = false,
                    startBar = {
                        if (isTabletUi()) {
                            NavigationRail {
                                enabledTabs.fastForEachIndexed { index, tab ->
                                    NavigationRailItem(
                                        tab = tab,
                                        selected = selectedPage == index,
                                        alwaysShowLabel = alwaysShowLabel,
                                        hideAllLabels = hideBottomBarLabels,
                                        badgeCount = when {
                                            tab is UpdatesTab || tab is ActivityTab -> updatesCount
                                            BrowseTab::class.isInstance(tab) -> extensionUpdatesCount
                                            else -> 0
                                        },
                                        onSelect = { switchToTab(tab) },
                                    )
                                }
                            }
                        }
                    },
                    bottomBar = {
                        if (!isTabletUi()) {
                            val bottomNavVisible by produceState(initialValue = true) {
                                showBottomNavEvent.receiveAsFlow().collectLatest { value = it }
                            }
                            AnimatedVisibility(
                                visible = bottomNavVisible,
                                enter = expandVertically(),
                                exit = shrinkVertically(),
                            ) {
                                NavigationBar {
                                    enabledTabs.fastForEachIndexed { index, tab ->
                                        NavigationBarItem(
                                            tab = tab,
                                            selected = selectedPage == index,
                                            alwaysShowLabel = alwaysShowLabel,
                                            hideAllLabels = hideBottomBarLabels,
                                            badgeCount = when {
                                                tab is UpdatesTab || tab is ActivityTab -> updatesCount
                                                BrowseTab::class.isInstance(tab) -> extensionUpdatesCount
                                                else -> 0
                                            },
                                            onSelect = { switchToTab(tab) },
                                        )
                                    }
                                }
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets(0),
                ) { contentPadding ->
                    val bottomBarHeight = contentPadding.calculateBottomPadding()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = contentPadding.calculateStartPadding(layoutDirection),
                                top = contentPadding.calculateTopPadding(),
                                end = contentPadding.calculateEndPadding(layoutDirection),
                            )
                            .consumeWindowInsets(contentPadding)
                            .hazeSource(state = hazeState),
                    ) {
                        CompositionLocalProvider(LocalBottomBarPadding provides bottomBarHeight) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize(),
                                beyondViewportPageCount = 1,
                                flingBehavior = pagerFlingBehavior,
                                key = { index -> enabledTabs[index].key },
                            ) { page ->
                                val tab = enabledTabs[page]
                                tabNavigator.saveableState(key = "currentTab", tab) {
                                    tab.Content()
                                }
                            }
                        }
                    }
                }
            }

            val goToLibraryTab = { switchToTab(LibraryTab) }

            BackHandler(enabled = pagerState.currentPage != 0, onBack = goToLibraryTab)

            LaunchedEffect(Unit) {
                launch {
                    librarySearchEvent.receiveAsFlow().collectLatest {
                        goToLibraryTab()
                        LibraryTab.search(it)
                    }
                }
                launch {
                    openTabEvent.receiveAsFlow().collectLatest {
                        val dest = when (it) {
                            is Tab.Library -> LibraryTab
                            Tab.Updates -> {
                                if (mergeUpdatesAndHistory) {
                                    ActivityTab.selectSegment(ActivitySegment.Updates)
                                    ActivityTab
                                } else {
                                    UpdatesTab
                                }
                            }
                            Tab.History -> {
                                if (mergeUpdatesAndHistory) {
                                    ActivityTab.selectSegment(ActivitySegment.History)
                                    ActivityTab
                                } else {
                                    HistoryTab
                                }
                            }
                            is Tab.Browse -> {
                                if (it.toExtensions) {
                                    BrowseTab.showExtension()
                                }
                                BrowseTab
                            }
                            is Tab.More -> MoreTab
                        }
                        switchToTab(dest)

                        if (it is Tab.Library && it.mangaIdToOpen != null) {
                            navigator.push(MangaScreen(it.mangaIdToOpen))
                        }
                        if (it is Tab.More) {
                            if (it.toDownloads) {
                                navigator.push(DownloadQueueScreen)
                            } else if (it.toLibraryUpdateErrors) {
                                navigator.push(LibraryUpdateErrorScreen())
                            } else if (it.toMangadexSettings) {
                                navigator.push(SettingsScreen(SettingsScreen.Destination.Mangadex))
                            }
                        }
                    }
                }
            }
            // KMK <--
        }
    }

    @Composable
    private fun RowScope.NavigationBarItem(
        tab: eu.kanade.presentation.util.Tab,
        selected: Boolean,
        alwaysShowLabel: Boolean,
        hideAllLabels: Boolean,
        badgeCount: Int,
        onSelect: () -> Unit,
    ) {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val kmk = KmkTheme.colors
        val bg = if (selected) kmk.inkPill else Color.Transparent
        val fg = if (selected) kmk.onInkPill else kmk.textSecondary
        val showLabel = !hideAllLabels && (alwaysShowLabel || selected)
        val onClick = remember(tab, selected, navigator, onSelect) {
            {
                if (!selected) {
                    onSelect()
                } else {
                    scope.launch { tab.onReselect(navigator) }
                }
                Unit
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(vertical = 6.dp)
                .clip(KmkShapeTokens.Pill)
                .background(bg)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides fg) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    modifier = Modifier.padding(horizontal = 4.dp),
                ) {
                    NavigationIconItem(
                        tab = tab,
                        selected = selected,
                        badgeCount = badgeCount,
                        iconSize = if (hideAllLabels) 24.dp else 22.dp,
                    )
                    if (showLabel) {
                        Text(
                            text = rememberTabTitle(tab),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun NavigationRailItem(
        tab: eu.kanade.presentation.util.Tab,
        selected: Boolean,
        alwaysShowLabel: Boolean,
        hideAllLabels: Boolean,
        badgeCount: Int,
        onSelect: () -> Unit,
    ) {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val kmk = KmkTheme.colors
        val bg = if (selected) kmk.inkPill else Color.Transparent
        val fg = if (selected) kmk.onInkPill else kmk.textSecondary
        val showLabel = !hideAllLabels && (alwaysShowLabel || selected)
        val onClick = remember(tab, selected, navigator, onSelect) {
            {
                if (!selected) {
                    onSelect()
                } else {
                    scope.launch { tab.onReselect(navigator) }
                }
                Unit
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(KmkShapeTokens.Tile)
                .background(bg)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides fg) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    modifier = Modifier.padding(horizontal = 4.dp),
                ) {
                    NavigationIconItem(
                        tab = tab,
                        selected = selected,
                        badgeCount = badgeCount,
                        iconSize = if (hideAllLabels) 24.dp else 22.dp,
                    )
                    if (showLabel) {
                        Text(
                            text = rememberTabTitle(tab),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun rememberTabTitle(tab: eu.kanade.presentation.util.Tab): String = when (tab) {
        LibraryTab -> stringResource(MR.strings.label_library)
        UpdatesTab -> stringResource(MR.strings.label_recent_updates)
        HistoryTab -> stringResource(MR.strings.label_recent_manga)
        ActivityTab -> stringResource(KMR.strings.label_activity)
        BrowseTab -> stringResource(MR.strings.browse)
        MoreTab -> stringResource(MR.strings.label_more)
        else -> tab.options.title
    }

    @Composable
    private fun NavigationIconItem(
        tab: eu.kanade.presentation.util.Tab,
        selected: Boolean,
        badgeCount: Int,
        iconSize: androidx.compose.ui.unit.Dp,
    ) {
        val kmk = KmkTheme.colors
        val title = rememberTabTitle(tab)
        val iconRes = remember(tab) {
            when (tab) {
                LibraryTab -> R.drawable.anim_library_enter
                UpdatesTab, ActivityTab -> R.drawable.anim_updates_enter
                HistoryTab -> R.drawable.anim_history_enter
                BrowseTab -> R.drawable.anim_browse_enter
                MoreTab -> R.drawable.anim_more_enter
                else -> null
            }
        }
        val painter = if (iconRes != null) {
            val image = AnimatedImageVector.animatedVectorResource(iconRes)
            rememberAnimatedVectorPainter(image, atEnd = selected)
        } else {
            tab.options.icon!!
        }
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    val desc = when {
                        tab is UpdatesTab || tab is ActivityTab -> pluralStringResource(
                            MR.plurals.notification_chapters_generic,
                            count = badgeCount,
                            badgeCount,
                        )
                        else -> pluralStringResource(
                            MR.plurals.update_check_notification_ext_updates,
                            count = badgeCount,
                            badgeCount,
                        )
                    }
                    KmkCountBadge(
                        count = badgeCount,
                        containerColor = kmk.accent,
                        contentColor = kmk.onAccent,
                        modifier = Modifier.semantics { contentDescription = desc },
                    )
                }
            },
        ) {
            Icon(
                painter = painter,
                contentDescription = title,
                modifier = Modifier.size(iconSize),
            )
        }
    }

    suspend fun search(query: String) {
        librarySearchEvent.send(query)
    }

    suspend fun openTab(tab: Tab) {
        openTabEvent.send(tab)
    }

    suspend fun showBottomNav(show: Boolean) {
        showBottomNavEvent.send(show)
    }

    sealed interface Tab {
        data class Library(val mangaIdToOpen: Long? = null) : Tab
        data object Updates : Tab
        data object History : Tab
        data class Browse(val toExtensions: Boolean = false) : Tab
        data class More(
            val toDownloads: Boolean,
            // KMK -->
            val toLibraryUpdateErrors: Boolean = false,
            val toMangadexSettings: Boolean = false,
            // KMK <--
        ) : Tab
    }
}
