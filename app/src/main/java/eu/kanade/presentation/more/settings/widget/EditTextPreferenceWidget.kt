package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkDialog
import tachiyomi.presentation.core.components.KmkInkButton
import tachiyomi.presentation.core.components.KmkTextField
import tachiyomi.presentation.core.components.KmkTonalButton
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun EditTextPreferenceWidget(
    title: String,
    subtitle: String?,
    icon: ImageVector?,
    value: String,
    widget: @Composable (() -> Unit)? = null,
    onConfirm: suspend (String) -> Boolean,
) {
    var isDialogShown by remember { mutableStateOf(false) }

    TextPreferenceWidget(
        title = title,
        subtitle = subtitle?.format(value),
        icon = icon,
        widget = widget,
        onPreferenceClick = { isDialogShown = true },
    )

    if (isDialogShown) {
        // KMK -->
        val scope = rememberCoroutineScope()
        val onDismissRequest = { isDialogShown = false }
        var text by rememberSaveable { mutableStateOf(value) }
        val isError = text.isBlank()
        KmkDialog(
            onDismissRequest = onDismissRequest,
            title = { Text(text = title) },
            buttons = {
                KmkTonalButton(onClick = onDismissRequest) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
                KmkInkButton(
                    enabled = text != value && !isError,
                    onClick = {
                        scope.launch {
                            if (onConfirm(text)) {
                                onDismissRequest()
                            }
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
                isError = isError,
                supportingText = if (isError) stringResource(MR.strings.information_required_plain) else null,
                showClearButton = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // KMK <--
    }
}
