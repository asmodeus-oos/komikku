package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import eu.kanade.domain.ui.model.ThemeMode
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkSegmentedControl
import tachiyomi.presentation.core.i18n.stringResource

private val options = mapOf(
    ThemeMode.SYSTEM to MR.strings.theme_system,
    ThemeMode.LIGHT to MR.strings.theme_light,
    ThemeMode.DARK to MR.strings.theme_dark,
)

@Composable
internal fun AppThemeModePreferenceWidget(
    value: ThemeMode,
    onItemClick: (ThemeMode) -> Unit,
) {
    // KMK -->
    val entries = options.entries.toList()
    val selectedIndex = entries.indexOfFirst { it.key == value }.coerceAtLeast(0)
    BasePreferenceWidget(
        subcomponent = {
            KmkSegmentedControl(
                options = entries.map { stringResource(it.value) },
                selectedIndex = selectedIndex,
                onOptionSelected = { index -> onItemClick(entries[index].key) },
                modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
            )
        },
    )
    // KMK <--
}
