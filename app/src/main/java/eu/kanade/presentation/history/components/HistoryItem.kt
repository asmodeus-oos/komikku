package eu.kanade.presentation.history.components

// KMK -->
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.manga.components.DotSeparatorText
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.manga.components.MangaCoverHide
import eu.kanade.presentation.manga.components.RatioSwitchToPanorama
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.tachiyomi.util.lang.toTimestampString
import exh.debug.DebugToggles
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular
import tachiyomi.presentation.core.util.selectedBackground

private val HistoryItemHeight = 92.dp

@Composable
fun HistoryItem(
    history: HistoryWithRelations,
    onClickCover: () -> Unit,
    // KMK -->
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    // KMK <--
    onClickDelete: () -> Unit,
    onClickFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    // KMK -->
    selected: Boolean,
    readProgress: String?,
    hasUnread: Boolean,
    usePanoramaCover: Boolean,
    coverRatio: MutableFloatState = remember { mutableFloatStateOf(1f) },
    // KMK <--
) {
    // KMK -->
    val haptic = LocalHapticFeedback.current
    val kmk = KmkTheme.colors
    val titleColor = if (history.read) kmk.textTertiary else kmk.textPrimary
    val subtitleColor = if (history.read) kmk.textTertiary else kmk.textSecondary
    val cardShape = KmkShapeTokens.Card
    // KMK <--
    Row(
        modifier = modifier
            // KMK -->
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(cardShape)
            .background(if (selected) kmk.accentSoft else kmk.card)
            .border(
                if (selected) KmkTheme.accentBorderStroke(1.5.dp) else KmkTheme.borderStroke,
                cardShape,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .height(HistoryItemHeight)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // KMK -->
        Box(
            modifier = Modifier
                .padding(end = 10.dp)
                .width(3.dp)
                .height(38.dp)
                .clip(KmkShapeTokens.Pill)
                .background(if (hasUnread) kmk.accent else Color.Transparent),
        )
        val mangaCover = history.coverData
        val coverIsWide = coverRatio.floatValue <= RatioSwitchToPanorama
        val bgColor = mangaCover.dominantCoverColors?.first?.let { Color(it) }
        val onBgColor = mangaCover.dominantCoverColors?.second
        if (DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled) {
            MangaCoverHide.Book(
                modifier = Modifier.fillMaxHeight(),
                bgColor = bgColor ?: MaterialTheme.colorScheme.surface.takeIf { selected },
                tint = onBgColor,
                size = MangaCover.Size.Medium,
            )
        } else {
            if (usePanoramaCover && coverIsWide) {
                MangaCover.Panorama(
                    modifier = Modifier.fillMaxHeight()
                        // KMK -->
                        .combinedClickable(
                            onClick = onClickCover,
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongClick()
                            },
                        ),
                    // KMK <--
                    data = mangaCover,
                    // KMK -->
                    bgColor = bgColor,
                    tint = onBgColor,
                    size = MangaCover.Size.Medium,
                    onCoverLoaded = { _, result ->
                        val image = result.result.image
                        coverRatio.floatValue = image.height.toFloat() / image.width
                    },
                    // KMK <--
                )
            } else {
                // KMK <--
                MangaCover.Book(
                    modifier = Modifier.fillMaxHeight()
                        // KMK -->
                        .combinedClickable(
                            onClick = onClickCover,
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongClick()
                            },
                        ),
                    // KMK <--
                    data = mangaCover,
                    // KMK -->
                    bgColor = bgColor,
                    tint = onBgColor,
                    size = MangaCover.Size.Medium,
                    onCoverLoaded = { _, result ->
                        val image = result.result.image
                        coverRatio.floatValue = image.height.toFloat() / image.width
                    },
                    // KMK <--
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = MaterialTheme.padding.medium, end = MaterialTheme.padding.small),
        ) {
            Text(
                text = history.title,
                // KMK -->
                color = titleColor,
                // KMK <--
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                // KMK -->
                style = MaterialTheme.typography.titleSmall,
                // KMK <--
            )
            val readAt = remember { history.readAt?.toTimestampString() ?: "" }
            // KMK -->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 5.dp),
            ) {
                Text(
                    text = if (history.chapterNumber > -1) {
                        stringResource(
                            MR.strings.recent_manga_time,
                            formatChapterNumber(history.chapterNumber),
                            readAt,
                        )
                    } else {
                        readAt
                    },
                    color = subtitleColor,
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (readProgress != null) {
                    Text(
                        text = readProgress,
                        maxLines = 1,
                        color = kmk.accent,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(KmkShapeTokens.Pill)
                            .background(kmk.accentSoft)
                            .padding(horizontal = 7.dp, vertical = 1.dp),
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!history.coverData.isMangaFavorite) {
                KmkCircleIconButton(
                    onClick = onClickFavorite,
                    size = 34.dp,
                    containerColor = kmk.well,
                    contentColor = kmk.textPrimary,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(MR.strings.add_to_library),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            KmkCircleIconButton(
                onClick = onClickDelete,
                size = 34.dp,
                containerColor = kmk.well,
                contentColor = kmk.textSecondary,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(MR.strings.action_delete),
                    modifier = Modifier.size(16.dp),
                )
            }

            KmkCircleIconButton(
                onClick = onClick,
                size = 34.dp,
                containerColor = kmk.inkPill,
                contentColor = kmk.onInkPill,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(MR.strings.action_resume),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        // KMK <--
    }
}

@PreviewLightDark
@Composable
private fun HistoryItemPreviews(
    @PreviewParameter(HistoryWithRelationsProvider::class)
    historyWithRelations: HistoryWithRelations,
) {
    TachiyomiPreviewTheme {
        Surface {
            HistoryItem(
                history = historyWithRelations,
                onClickCover = {},
                // KMK -->
                onClick = {},
                onLongClick = {},
                // KMK <--
                onClickDelete = {},
                onClickFavorite = {},
                readProgress = "Page 5",
                // KMK -->
                hasUnread = true,
                selected = true,
                usePanoramaCover = false,
                // KMK <--
            )
        }
    }
}
