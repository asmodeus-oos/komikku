package eu.kanade.presentation.history.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.manga.components.MangaCoverHide
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.tachiyomi.util.lang.toTimestampString
import exh.debug.DebugToggles
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular

// KMK -->
@Composable
fun HistoryItem(
    history: HistoryWithRelations,
    onClickCover: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickDelete: () -> Unit,
    onClickFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean,
    readProgress: String?,
    hasUnread: Boolean,
    @Suppress("UNUSED_PARAMETER") usePanoramaCover: Boolean,
    coverRatio: MutableFloatState = remember { mutableFloatStateOf(1f) },
) {
    val haptic = LocalHapticFeedback.current
    val kmk = KmkTheme.colors
    val cardShape = KmkShapeTokens.Card
    val footerShape = remember {
        RoundedCornerShape(bottomStart = KmkRadii.Card, bottomEnd = KmkRadii.Card)
    }
    var footerHeightPx by remember { mutableIntStateOf(0) }
    val hasHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val glassBrush = remember(hasHardwareBlur) {
        if (hasHardwareBlur) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0E0E12).copy(alpha = 0.44f),
                    Color(0xFF08080C).copy(alpha = 0.72f),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0E0E12).copy(alpha = 0.72f),
                    Color(0xFF08080C).copy(alpha = 0.88f),
                ),
            )
        }
    }
    val mangaCover = history.coverData
    val bgColor = mangaCover.dominantCoverColors?.first?.let { Color(it) }
    val onBgColor = mangaCover.dominantCoverColors?.second
    val coverAlpha = if (history.read) 0.62f else 1f
    val frostedPillBg = Color(0xFF101014).copy(alpha = 0.68f)
    val frostedPillBorder = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.24f))
    val readAt = remember(history.readAt) { history.readAt?.toTimestampString() ?: "" }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.70f)
            .clip(cardShape)
            .background(if (selected) kmk.accentSoft else kmk.card)
            .border(
                if (selected) KmkTheme.accentBorderStroke(2.dp) else KmkTheme.borderStroke,
                cardShape,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            ),
    ) {
        // Full-bleed cover artwork
        if (DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled) {
            MangaCoverHide.Book(
                modifier = Modifier.fillMaxSize(),
                shape = cardShape,
                bgColor = bgColor ?: kmk.accentSoft.takeIf { selected } ?: kmk.well,
                tint = onBgColor,
                size = MangaCover.Size.Big,
            )
        } else {
            MangaCover.Book(
                modifier = Modifier.fillMaxSize(),
                data = mangaCover,
                shape = cardShape,
                alpha = coverAlpha,
                bgColor = bgColor ?: kmk.well,
                tint = onBgColor,
                size = MangaCover.Size.Big,
                onCoverLoaded = { _, result ->
                    val image = result.result.image
                    coverRatio.floatValue = image.height.toFloat() / image.width
                },
            )
        }

        // Static RenderNode-cached blur clipped strictly to footer strip (zero per-card HazeState)
        if (!DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled && hasHardwareBlur && footerHeightPx > 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(cardShape)
                    .drawWithContent {
                        clipRect(top = (size.height - footerHeightPx).coerceAtLeast(0f)) {
                            this@drawWithContent.drawContent()
                        }
                    },
            ) {
                AsyncImage(
                    model = mangaCover,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = coverAlpha,
                    modifier = Modifier
                        .matchParentSize()
                        .blur(16.dp, BlurredEdgeTreatment.Unbounded),
                )
            }
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(kmk.accent.copy(alpha = 0.16f)),
            )
        }

        // Top-start floating frosted pill: selection checkmark or timestamp + unread dot
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(kmk.accent)
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = kmk.onAccent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else if (readAt.isNotEmpty() || hasUnread) {
                Row(
                    modifier = Modifier
                        .height(24.dp)
                        .clip(KmkShapeTokens.Pill)
                        .background(frostedPillBg)
                        .border(frostedPillBorder, KmkShapeTokens.Pill)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(kmk.accent),
                        )
                    }
                    if (readAt.isNotEmpty()) {
                        Text(
                            text = readAt,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Top-end floating frosted circular delete + optional favorite buttons
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!history.coverData.isMangaFavorite) {
                KmkCircleIconButton(
                    onClick = onClickFavorite,
                    size = 34.dp,
                    containerColor = frostedPillBg,
                    contentColor = Color.White,
                    border = frostedPillBorder,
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
                containerColor = frostedPillBg,
                contentColor = Color.White,
                border = frostedPillBorder,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(MR.strings.action_delete),
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Bottom blurred glass footer with info + prominent Resume Play button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { footerHeightPx = it.height }
                .clip(footerShape)
                .background(glassBrush),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(Color.White.copy(alpha = 0.22f)),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = history.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = if (history.read) 0.72f else 1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(onClick = onClickCover),
                    )
                    val chapterLabel = buildString {
                        if (history.chapterNumber > -1) {
                            append("Ch. ${formatChapterNumber(history.chapterNumber)}")
                        }
                        if (readProgress != null) {
                            if (isNotEmpty()) append(" · ")
                            append(readProgress)
                        }
                    }
                    if (chapterLabel.isNotEmpty()) {
                        Text(
                            text = chapterLabel,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = if (readProgress != null) {
                                Color.White.copy(alpha = 0.92f)
                            } else {
                                Color.White.copy(alpha = 0.74f)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                KmkCircleIconButton(
                    onClick = onClick,
                    size = 36.dp,
                    containerColor = kmk.accent,
                    contentColor = kmk.onAccent,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = stringResource(MR.strings.action_resume),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
// KMK <--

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
                onClick = {},
                onLongClick = {},
                onClickDelete = {},
                onClickFavorite = {},
                readProgress = "Page 5",
                hasUnread = true,
                selected = true,
                usePanoramaCover = false,
            )
        }
    }
}
