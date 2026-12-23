package eu.kanade.tachiyomi.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab as M3Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import eu.kanade.core.preference.asState
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/**
 * MaHwa: Updates and History merged into one tab with a secondary tab row.
 * Enabled with the "Merge Updates and History" toggle in Appearance settings.
 */
data object UpdatesHistoryTab : Tab {
    @Suppress("unused")
    private fun readResolve(): Any = UpdatesHistoryTab

    override val options: TabOptions
        @Composable
        get() {
            val isSelected = LocalTabNavigator.current.current.key == key
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.anim_updates_enter)
            return TabOptions(
                index = 1u,
                title = stringResource(MR.strings.label_recent_updates),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }

    @Composable
    override fun isEnabled(): Boolean {
        val scope = rememberCoroutineScope()
        val showUpdates by remember { Injekt.get<UiPreferences>().showNavUpdates.asState(scope) }
        val showHistory by remember { Injekt.get<UiPreferences>().showNavHistory.asState(scope) }
        return showUpdates || showHistory
    }

    @Composable
    override fun Content() {
        var page by rememberSaveable { mutableIntStateOf(0) }

        BackHandler(enabled = page == 1, onBack = { page = 0 })

        val header: @Composable () -> Unit = {
            PrimaryTabRow(selectedTabIndex = page) {
                M3Tab(
                    selected = page == 0,
                    onClick = { page = 0 },
                    text = { Text(stringResource(MR.strings.label_recent_updates)) },
                )
                M3Tab(
                    selected = page == 1,
                    onClick = { page = 1 },
                    text = { Text(stringResource(MR.strings.history)) },
                )
            }
        }

        when (page) {
            1 -> HistoryTab.Content(header)
            else -> UpdatesTab.Content(header)
        }
    }
}
