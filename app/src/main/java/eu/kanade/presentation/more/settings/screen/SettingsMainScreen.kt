package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GetApp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.more.settings.screen.about.AboutScreen
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import exh.assets.EhAssets
import exh.assets.ehassets.EhLogo
import exh.assets.ehassets.MangadexLogo
import kotlinx.collections.immutable.persistentListOf
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.components.KmkHairlineDivider
import tachiyomi.presentation.core.components.KmkSurfaceContainer
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

object SettingsMainScreen : Screen() {
    @Suppress("unused")
    private fun readResolve(): Any = SettingsMainScreen

    @Composable
    override fun Content() {
        Content(twoPane = false)
    }

    @Composable
    fun Content(twoPane: Boolean) {
        // KMK -->
        val kmk = KmkTheme.colors
        val navigator = LocalNavigator.currentOrThrow
        val backPress = LocalBackPress.currentOrThrow
        val topBarState = rememberTopAppBarState()

        Scaffold(
            topBarScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState),
            topBar = { scrollBehavior ->
                AppBar(
                    title = stringResource(MR.strings.label_settings),
                    navigateUp = backPress::invoke,
                    actions = {
                        AppBarActions(
                            persistentListOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.action_search),
                                    icon = Icons.Outlined.Search,
                                    onClick = { navigator.navigate(SettingsSearchScreen(), twoPane) },
                                ),
                            ),
                        )
                    },
                    scrollBehavior = scrollBehavior,
                )
            },
            containerColor = kmk.canvas,
            content = { contentPadding ->
                val state = rememberLazyListState()
                val visibleGroups = remember(itemGroups) {
                    itemGroups.map { group ->
                        group.filter { it.screen !is SearchableSettings || it.screen.isEnabled() }
                    }.filter { it.isNotEmpty() }
                }
                val currentScreenClass = if (twoPane) navigator.items.firstOrNull()?.let { it::class } else null

                if (twoPane && currentScreenClass != null) {
                    val flatGroupIndex = visibleGroups.indexOfFirst { group ->
                        group.any { it.screen::class == currentScreenClass }
                    }
                    LaunchedEffect(flatGroupIndex) {
                        if (flatGroupIndex >= 0) {
                            state.animateScrollToItem(flatGroupIndex)
                            if (flatGroupIndex > 0) {
                                topBarState.contentOffset = topBarState.heightOffsetLimit
                            }
                        }
                    }
                }

                LazyColumn(
                    state = state,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = contentPadding.calculateTopPadding() + 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    visibleGroups.forEachIndexed { groupIdx, group ->
                        item(key = "settings-group-$groupIdx", contentType = "settings_group") {
                            KmkSurfaceContainer(modifier = Modifier.fillMaxWidth()) {
                                group.forEachIndexed { itemIdx, item ->
                                    if (itemIdx > 0) {
                                        KmkHairlineDivider(horizontalInset = 16.dp)
                                    }
                                    val selected = twoPane && item.screen::class == currentScreenClass
                                    val rowModifier = if (twoPane && selected) {
                                        Modifier
                                            .padding(4.dp)
                                            .clip(KmkShapeTokens.Tile)
                                            .background(kmk.inkPill)
                                    } else {
                                        Modifier
                                    }
                                    if (twoPane && selected) {
                                        Row(
                                            modifier = rowModifier
                                                .fillMaxWidth()
                                                .clickable { navigator.navigate(item.screen, twoPane) }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = kmk.onInkPill,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            TextPreferenceTitleColumn(
                                                title = stringResource(item.titleRes),
                                                subtitle = item.formatSubtitle(),
                                                titleColor = kmk.onInkPill,
                                                subtitleColor = kmk.onInkPill.copy(alpha = 0.78f),
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    } else {
                                        TextPreferenceWidget(
                                            title = stringResource(item.titleRes),
                                            subtitle = item.formatSubtitle(),
                                            icon = item.icon,
                                            widget = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = kmk.textTertiary,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                            onPreferenceClick = { navigator.navigate(item.screen, twoPane) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item(key = "settings-bottom-spacer") {
                        Spacer(Modifier.height(4.dp))
                    }
                }
            },
        )
        // KMK <--
    }

    @Composable
    private fun TextPreferenceTitleColumn(
        title: String,
        subtitle: String,
        titleColor: Color,
        subtitleColor: Color,
        modifier: Modifier = Modifier,
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            androidx.compose.material3.Text(
                text = title,
                color = titleColor,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            androidx.compose.material3.Text(
                text = subtitle,
                color = subtitleColor,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }

    private fun Navigator.navigate(screen: VoyagerScreen, twoPane: Boolean) {
        if (twoPane) replaceAll(screen) else push(screen)
    }

    private data class Item(
        val titleRes: StringResource,
        val subtitleRes: StringResource,
        val formatSubtitle: @Composable () -> String = { stringResource(subtitleRes) },
        val icon: ImageVector,
        val screen: VoyagerScreen,
    )

    private val itemGroups = listOf(
        listOf(
            Item(
                titleRes = MR.strings.pref_category_appearance,
                subtitleRes = MR.strings.pref_appearance_summary,
                icon = Icons.Outlined.Palette,
                screen = SettingsAppearanceScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_library,
                subtitleRes = MR.strings.pref_library_summary,
                icon = Icons.Outlined.CollectionsBookmark,
                screen = SettingsLibraryScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_reader,
                subtitleRes = MR.strings.pref_reader_summary,
                icon = Icons.AutoMirrored.Outlined.ChromeReaderMode,
                screen = SettingsReaderScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_downloads,
                subtitleRes = MR.strings.pref_downloads_summary,
                icon = Icons.Outlined.GetApp,
                screen = SettingsDownloadScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_tracking,
                subtitleRes = MR.strings.pref_tracking_summary,
                icon = Icons.Outlined.Sync,
                screen = SettingsTrackingScreen,
            ),
            // AM (CONNECTIONS) -->
            Item(
                titleRes = KMR.strings.pref_category_connections,
                subtitleRes = KMR.strings.pref_connections_summary,
                icon = Icons.Outlined.Link,
                screen = SettingsConnectionScreen,
            ),
            // <-- AM (CONNECTIONS)
            Item(
                titleRes = MR.strings.browse,
                subtitleRes = MR.strings.pref_browse_summary,
                icon = Icons.Outlined.Explore,
                screen = SettingsBrowseScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.label_data_storage,
                subtitleRes = MR.strings.pref_backup_summary,
                icon = Icons.Outlined.Storage,
                screen = SettingsDataScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_security,
                subtitleRes = MR.strings.pref_security_summary,
                icon = Icons.Outlined.Security,
                screen = SettingsSecurityScreen,
            ),
            // SY -->
            Item(
                titleRes = SYMR.strings.pref_category_eh,
                subtitleRes = SYMR.strings.pref_ehentai_summary,
                icon = EhAssets.EhLogo,
                screen = SettingsEhScreen,
            ),
            Item(
                titleRes = SYMR.strings.pref_category_mangadex,
                subtitleRes = SYMR.strings.pref_mangadex_summary,
                icon = EhAssets.MangadexLogo,
                screen = SettingsMangadexScreen,
            ),
            // SY <--
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_advanced,
                subtitleRes = MR.strings.pref_advanced_summary,
                icon = Icons.Outlined.Code,
                screen = SettingsAdvancedScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_about,
                subtitleRes = StringResource(0),
                formatSubtitle = {
                    "${stringResource(MR.strings.app_name)} ${AboutScreen.getVersionName(withBuildDate = false)}"
                },
                icon = Icons.Outlined.Info,
                screen = AboutScreen(),
            ),
        ),
    )
}
