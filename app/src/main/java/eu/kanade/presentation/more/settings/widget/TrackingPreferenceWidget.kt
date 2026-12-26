package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import eu.kanade.presentation.more.settings.LocalPreferenceHighlighted
import eu.kanade.presentation.track.components.TrackLogoIcon
import eu.kanade.tachiyomi.data.track.Tracker
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkStatusPill
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun TrackingPreferenceWidget(
    modifier: Modifier = Modifier,
    tracker: Tracker,
    checked: Boolean,
    onClick: (() -> Unit)? = null,
) {
    // KMK -->
    val highlighted = LocalPreferenceHighlighted.current
    val kmk = KmkTheme.colors
    Box(modifier = Modifier.highlightBackground(highlighted)) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .sizeIn(minHeight = 60.dp)
                .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = PrefsHorizontalPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TrackLogoIcon(tracker)
            Text(
                text = tracker.name,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
                color = kmk.textPrimary,
                fontSize = TitleFontSize,
            )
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
