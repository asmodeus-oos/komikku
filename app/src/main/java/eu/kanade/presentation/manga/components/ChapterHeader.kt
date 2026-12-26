package eu.kanade.presentation.manga.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular

@Composable
fun ChapterHeader(
    enabled: Boolean,
    chapterCount: Int?,
    missingChapterCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // KMK -->
    hasFilters: Boolean = false,
    // KMK <--
) {
    // KMK -->
    val kmk = KmkTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(MR.strings.chapters),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = kmk.textPrimary,
            )
            MissingChaptersWarning(missingChapterCount)
        }
        if (chapterCount != null) {
            Row(
                modifier = Modifier
                    .clip(KmkShapeTokens.Pill)
                    .background(if (hasFilters) kmk.accentSoft else kmk.well)
                    .border(
                        if (hasFilters) KmkTheme.accentBorderStroke(1.dp) else KmkTheme.borderStroke,
                        KmkShapeTokens.Pill,
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FilterList,
                    contentDescription = null,
                    tint = if (hasFilters) kmk.accent else kmk.textSecondary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = pluralStringResource(MR.plurals.manga_num_chapters, count = chapterCount, chapterCount),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = if (hasFilters) kmk.accent else kmk.textSecondary,
                )
            }
        }
    }
    // KMK <--
}

@Composable
private fun MissingChaptersWarning(count: Int) {
    if (count == 0) {
        return
    }

    // KMK -->
    Text(
        text = pluralStringResource(MR.plurals.missing_chapters, count = count, count),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelSmall.tabular(),
        color = KmkTheme.colors.accent,
        modifier = Modifier
            .clip(KmkShapeTokens.Pill)
            .background(KmkTheme.colors.accentSoft)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
    // KMK <--
}
