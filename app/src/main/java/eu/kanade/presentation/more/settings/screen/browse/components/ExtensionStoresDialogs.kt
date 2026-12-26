package eu.kanade.presentation.more.settings.screen.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkDialog
import tachiyomi.presentation.core.components.KmkDialogIconBadge
import tachiyomi.presentation.core.components.KmkInkButton
import tachiyomi.presentation.core.components.KmkTextField
import tachiyomi.presentation.core.components.KmkTonalButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme
import kotlin.time.Duration.Companion.seconds

// KMK -->
/**
 * Bespoke Tactile Studio Extension Store popups — ZERO Material 3 AlertDialog / OutlinedTextField.
 */
@Composable
fun ExtensionStoreCreateDialog(
    onDismissRequest: () -> Unit,
    onCreate: (String) -> Unit,
    storeIndexUrls: Set<String>,
    processing: Boolean,
    errorMessage: String?,
) {
    val kmk = KmkTheme.colors
    val state = rememberTextFieldState()
    val storeAlreadyExists by remember(storeIndexUrls) {
        derivedStateOf {
            val indexUrl = state.text.toString()
            storeIndexUrls.contains(indexUrl)
        }
    }
    val focusRequester = remember { FocusRequester() }
    val supportMessage = errorMessage ?: stringResource(
        if (storeAlreadyExists) {
            MR.strings.extensionStoresScreen_addStore_alreadyExists
        } else {
            MR.strings.information_required_plain
        },
    )

    KmkDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            KmkDialogIconBadge(
                icon = Icons.Outlined.Storefront,
                tint = kmk.inkPill,
                containerColor = kmk.well,
            )
        },
        title = {
            Text(text = stringResource(MR.strings.extensionStoresScreen_addStore_title))
        },
        buttons = {
            KmkTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
            KmkInkButton(
                onClick = { onCreate(state.text.toString()) },
                enabled = !processing && state.text.isNotEmpty() && !storeAlreadyExists,
            ) {
                Text(
                    text = stringResource(
                        resource = if (processing) {
                            MR.strings.extensionStoresScreen_addStore_processing
                        } else {
                            MR.strings.action_add
                        },
                    ),
                )
            }
        },
    ) {
        KmkTextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            state = state,
            label = stringResource(MR.strings.extensionStoresScreen_addStoreInput_inputLabel),
            placeholder = "https://.../index.min.json",
            supportingText = supportMessage,
            isError = errorMessage != null || storeAlreadyExists,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }

    LaunchedEffect(focusRequester) {
        // TODO: https://issuetracker.google.com/issues/204502668
        delay(0.1.seconds)
        focusRequester.requestFocus()
    }
}

@Composable
fun ExtensionStoreDeleteDialog(
    onDismissRequest: () -> Unit,
    onDelete: () -> Unit,
    storeName: String,
    storeIndexUrl: String,
) {
    val kmk = KmkTheme.colors
    KmkDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            KmkDialogIconBadge(
                icon = Icons.Outlined.DeleteOutline,
                tint = kmk.accent,
                containerColor = kmk.accentSoft,
            )
        },
        title = {
            Text(text = stringResource(MR.strings.extensionStoresScreen_deleteStore_title))
        },
        buttons = {
            KmkTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
            KmkInkButton(
                onClick = {
                    onDelete()
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
    ) {
        Text(
            text = stringResource(MR.strings.extensionStoresScreen_deleteStore_body, storeName, storeIndexUrl),
            style = MaterialTheme.typography.bodyMedium,
            color = kmk.textSecondary,
        )
    }
}

@Composable
fun ExtensionStoreConfirmDialog(
    onDismissRequest: () -> Unit,
    onCreate: () -> Unit,
    storeIndexUrl: String,
    storeAlreadyExists: Boolean,
    processing: Boolean,
    errorMessage: String?,
) {
    val kmk = KmkTheme.colors
    val state = rememberTextFieldState(initialText = storeIndexUrl)
    val supportMessage = when {
        storeAlreadyExists -> stringResource(MR.strings.extensionStoresScreen_addStore_alreadyExists)
        errorMessage != null -> errorMessage
        else -> null
    }
    KmkDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            KmkDialogIconBadge(
                icon = Icons.Outlined.AddLink,
                tint = kmk.inkPill,
                containerColor = kmk.well,
            )
        },
        title = {
            Text(text = stringResource(MR.strings.extensionStoresScreen_addStore_title))
        },
        buttons = {
            KmkTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
            KmkInkButton(
                onClick = onCreate,
                enabled = !storeAlreadyExists && !processing,
            ) {
                Text(
                    text = stringResource(
                        resource = if (processing) {
                            MR.strings.extensionStoresScreen_addStore_processing
                        } else {
                            MR.strings.action_add
                        },
                    ),
                )
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(MR.strings.extensionStoresScreen_addStoreDeeplink_bodyText),
                style = MaterialTheme.typography.bodyMedium,
                color = kmk.textSecondary,
            )
            KmkTextField(
                modifier = Modifier.fillMaxWidth(),
                state = state,
                readOnly = true,
                showClearButton = false,
                supportingText = supportMessage,
                isError = errorMessage != null || storeAlreadyExists,
            )
        }
    }
}
// KMK <--
