package eu.kanade.presentation.webview.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.components.KmkDialog
import tachiyomi.presentation.core.components.KmkInkButton
import tachiyomi.presentation.core.components.KmkTextField
import tachiyomi.presentation.core.components.KmkTonalButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun IgneousDialog(
    onDismissRequest: () -> Unit,
    onIgneousSet: (String) -> Unit,
) {
    // KMK -->
    var text by rememberSaveable { mutableStateOf("") }
    KmkDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(SYMR.strings.custom_igneous_cookie)) },
        buttons = {
            KmkTonalButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
            KmkInkButton(
                onClick = {
                    onIgneousSet(text.trim())
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(SYMR.strings.custom_igneous_cookie_message),
                style = MaterialTheme.typography.bodyMedium,
                color = KmkTheme.colors.textSecondary,
            )
            KmkTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                showClearButton = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    // KMK <--
}
