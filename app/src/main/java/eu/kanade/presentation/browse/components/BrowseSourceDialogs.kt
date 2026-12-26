package eu.kanade.presentation.browse.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.ImmutableList
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.components.KmkDialog
import tachiyomi.presentation.core.components.KmkInkButton
import tachiyomi.presentation.core.components.KmkTextField
import tachiyomi.presentation.core.components.KmkTonalButton
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun RemoveMangaDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    mangaToRemove: Manga,
) {
    // KMK -->
    KmkDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = stringResource(MR.strings.are_you_sure))
        },
        buttons = {
            KmkTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
            KmkInkButton(
                onClick = {
                    onDismissRequest()
                    onConfirm()
                },
            ) {
                Text(text = stringResource(MR.strings.action_remove))
            }
        },
    ) {
        Text(text = stringResource(MR.strings.remove_manga, mangaToRemove.title))
    }
    // KMK <--
}

@Composable
fun SavedSearchDeleteDialog(
    onDismissRequest: () -> Unit,
    name: String,
    deleteSavedSearch: () -> Unit,
) {
    // KMK -->
    KmkDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = stringResource(SYMR.strings.save_search_delete))
        },
        buttons = {
            KmkTonalButton(
                onClick = {
                    deleteSavedSearch()
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
            KmkInkButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    ) {
        Text(text = stringResource(SYMR.strings.save_search_delete_message, name))
    }
    // KMK <--
}

@Composable
fun SavedSearchCreateDialog(
    onDismissRequest: () -> Unit,
    currentSavedSearches: ImmutableList<String>,
    saveSearch: (String) -> Unit,
) {
    // KMK -->
    var text by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    KmkDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(SYMR.strings.save_search)) },
        buttons = {
            KmkTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
            KmkInkButton(
                onClick = {
                    val searchName = text.trim()
                    if (searchName.isNotBlank() && searchName !in currentSavedSearches) {
                        saveSearch(searchName)
                        onDismissRequest()
                    } else {
                        context.toast(SYMR.strings.save_search_invalid_name)
                    }
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
    ) {
        KmkTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            showClearButton = true,
            placeholder = stringResource(SYMR.strings.save_search_hint),
            modifier = Modifier.fillMaxWidth(),
        )
    }
    // KMK <--
}
