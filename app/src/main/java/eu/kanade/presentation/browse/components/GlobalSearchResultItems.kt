package eu.kanade.presentation.browse.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.components.KmkCircularProgressIndicator
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun GlobalSearchResultItem(
    title: String,
    // SY -->
    subtitle: String?,
    // SY <--
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // SY -->
    onLongClick: (() -> Unit)? = null,
    // SY <--
    content: @Composable () -> Unit,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    Column(modifier = modifier.padding(bottom = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .let {
                    if (onLongClick == null) {
                        it.clickable(onClick = onClick)
                    } else {
                        it.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    }
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = kmk.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = kmk.textSecondary,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(KmkShapeTokens.Pill)
                            .background(kmk.well)
                            .border(KmkTheme.borderStroke, KmkShapeTokens.Pill)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            KmkCircleIconButton(
                onClick = onClick,
                size = 34.dp,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        content()
    }
    // KMK <--
}

@Composable
fun GlobalSearchLoadingResultItem() {
    // KMK -->
    val kmk = KmkTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(KmkShapeTokens.Card)
            .background(kmk.card)
            .border(KmkTheme.borderStroke, KmkShapeTokens.Card)
            .padding(vertical = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        KmkCircularProgressIndicator(size = 24.dp)
    }
    // KMK <--
}

@Composable
fun GlobalSearchErrorResultItem(message: String?) {
    // KMK -->
    val kmk = KmkTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(KmkShapeTokens.Card)
            .background(kmk.well)
            .border(KmkTheme.borderStroke, KmkShapeTokens.Card)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = kmk.textSecondary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = message ?: stringResource(MR.strings.unknown_error),
            style = MaterialTheme.typography.bodySmall,
            color = kmk.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
    // KMK <--
}
