package eu.kanade.presentation.manga.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMerge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun MangaInfoButtons(
    showRecommendsButton: Boolean,
    showMergeWithAnotherButton: Boolean,
    onRecommendClicked: () -> Unit,
    onMergeWithAnotherClicked: () -> Unit,
) {
    if (showRecommendsButton || showMergeWithAnotherButton) {
        Column(Modifier.fillMaxWidth()) {
            // KMK -->
            if (showMergeWithAnotherButton) {
                OutlinedButtonWithArrow(
                    text = stringResource(SYMR.strings.merge_with_another_source),
                    onClick = onMergeWithAnotherClicked,
                    icon = Icons.AutoMirrored.Outlined.CallMerge,
                )
            }
            if (showRecommendsButton) {
                OutlinedButtonWithArrow(
                    text = stringResource(SYMR.strings.az_recommends),
                    onClick = onRecommendClicked,
                )
            }
            // KMK <--
        }
    }
}
