// AM (CONNECTIONS) -->
package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.connection.components.ConnectionLogoIcon
import eu.kanade.presentation.more.settings.LocalPreferenceHighlighted
import eu.kanade.presentation.more.settings.LocalPreferenceMinHeight
import eu.kanade.tachiyomi.data.connections.ConnectionsService
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkStatusPill
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
@Suppress("ModifierNotUsedAtRoot", "MagicNumber")
fun ConnectionPreferenceWidget(
    service: ConnectionsService,
    checked: Boolean,
    subtitle: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    // KMK -->
    val highlighted = LocalPreferenceHighlighted.current
    val minHeight = LocalPreferenceMinHeight.current
    val kmk = KmkTheme.colors
    Box(modifier = Modifier.highlightBackground(highlighted)) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .sizeIn(minHeight = maxOf(minHeight, 60.dp))
                .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = PrefsHorizontalPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ConnectionLogoIcon(service)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(service.nameStrRes()),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    color = kmk.textPrimary,
                    fontSize = TitleFontSize,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = kmk.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (checked) {
                KmkStatusPill(
                    text = stringResource(MR.strings.login_success),
                    containerColor = if (kmk.isDark) Color(0xFF142A1C) else Color(0xFFE6F4EA),
                    contentColor = if (kmk.isDark) Color(0xFF66E394) else Color(0xFF1B7A3B),
                    icon = Icons.Rounded.Check,
                )
            }
        }
    }
    // KMK <--
}
// <-- AM (CONNECTIONS)
