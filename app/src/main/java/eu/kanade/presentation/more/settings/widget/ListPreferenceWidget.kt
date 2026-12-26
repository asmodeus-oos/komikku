package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkDialog
import tachiyomi.presentation.core.components.KmkHairlineDivider
import tachiyomi.presentation.core.components.KmkRadioButton
import tachiyomi.presentation.core.components.KmkTonalButton
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun <T> ListPreferenceWidget(
    value: T,
    title: String,
    subtitle: String?,
    icon: ImageVector?,
    entries: Map<out T, String>,
    onValueChange: (T) -> Unit,
) {
    var isDialogShown by remember { mutableStateOf(false) }

    TextPreferenceWidget(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onPreferenceClick = { isDialogShown = true },
    )

    if (isDialogShown) {
        // KMK -->
        val entryList = remember(entries) { entries.entries.toList() }
        KmkDialog(
            onDismissRequest = { isDialogShown = false },
            title = { Text(text = title) },
            buttons = {
                KmkTonalButton(onClick = { isDialogShown = false }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        ) {
            Box {
                val state = rememberLazyListState()
                ScrollbarLazyColumn(
                    state = state,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(items = entryList) { current ->
                        val isSelected = value == current.key
                        DialogRow(
                            label = current.value,
                            isSelected = isSelected,
                            onSelected = {
                                onValueChange(current.key!!)
                                isDialogShown = false
                            },
                        )
                    }
                }
                if (state.canScrollBackward) {
                    KmkHairlineDivider(
                        horizontalInset = 0.dp,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                }
                if (state.canScrollForward) {
                    KmkHairlineDivider(
                        horizontalInset = 0.dp,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
        // KMK <--
    }
}

@Composable
private fun DialogRow(
    label: String,
    isSelected: Boolean,
    onSelected: () -> Unit,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(KmkShapeTokens.TileInner)
            .background(if (isSelected) kmk.well else Color.Transparent)
            .then(
                if (isSelected) {
                    Modifier.border(KmkTheme.borderStroke, KmkShapeTokens.TileInner)
                } else {
                    Modifier
                },
            )
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = { if (!isSelected) onSelected() },
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        KmkRadioButton(
            selected = isSelected,
            onClick = null,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) kmk.textPrimary else kmk.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
    // KMK <--
}
