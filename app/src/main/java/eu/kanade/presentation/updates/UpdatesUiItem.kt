package eu.kanade.presentation.updates

import android.os.Build
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import eu.kanade.presentation.manga.components.ChapterDownloadAction
import eu.kanade.presentation.manga.components.ChapterDownloadIndicator
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.manga.components.MangaCoverHide
import eu.kanade.presentation.util.relativeTimeSpanString
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.download.model.Download
import eu.kanade.tachiyomi.ui.updates.UpdatesItem
import eu.kanade.tachiyomi.ui.updates.UpdatesScreenModel.UpdateSelectionOptions
import exh.debug.DebugToggles
import mihon.feature.upcoming.DateHeading
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.updates.model.UpdatesWithRelations
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular

internal fun LazyGridScope.updatesLastUpdatedItem(
    lastUpdated: Long,
) {
    item(
        key = "updates-lastUpdated",
        span = { GridItemSpan(maxLineSpan) },
    ) {
        // KMK -->
        val kmk = KmkTheme.colors
        Row(
            modifier = Modifier
                .animateItem()
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .clip(KmkShapeTokens.Pill)
                .background(kmk.card)
                .border(KmkTheme.borderStroke, KmkShapeTokens.Pill)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = kmk.accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(MR.strings.updates_last_update_info, relativeTimeSpanString(lastUpdated)),
                style = MaterialTheme.typography.labelMedium,
                color = kmk.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // KMK <--
    }
}

internal fun LazyGridScope.updatesUiItems(
    uiModels: List<UpdatesUiModel>,
    // KMK -->
    expandedState: Set<String>,
    groupExtraCounts: Map<String, Int>,
    collapseToggle: (key: String) -> Unit,
    @Suppress("UNUSED_PARAMETER") usePanoramaCover: Boolean,
    // KMK <--
    selectionMode: Boolean,
    // SY -->
    preserveReadingPosition: Boolean,
    // SY <--
    onUpdateSelected: (UpdatesItem, UpdateSelectionOptions) -> Unit,
    onClickCover: (UpdatesItem) -> Unit,
    onClickUpdate: (UpdatesItem) -> Unit,
    onDownloadChapter: (List<UpdatesItem>, ChapterDownloadAction) -> Unit,
    // KMK -->
    @Suppress("UNUSED_PARAMETER") updateSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    @Suppress("UNUSED_PARAMETER") updateSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    @Suppress("UNUSED_PARAMETER") onUpdateSwipe: (UpdatesItem, LibraryPreferences.ChapterSwipeAction) -> Unit,
    // KMK <--
) {
    items(
        items = uiModels,
        contentType = {
            when (it) {
                is UpdatesUiModel.Header -> "header"
                is UpdatesUiModel.Item -> "item"
            }
        },
        key = {
            when (it) {
                is UpdatesUiModel.Header -> "updatesHeader-${it.date.toEpochDay()}"
                is UpdatesUiModel.Item -> "updates-${it.item.update.mangaId}-${it.item.update.chapterId}"
            }
        },
        span = {
            when (it) {
                is UpdatesUiModel.Header -> GridItemSpan(maxLineSpan)
                is UpdatesUiModel.Item -> GridItemSpan(1)
            }
        },
    ) { item ->
        when (item) {
            is UpdatesUiModel.Header -> {
                // KMK -->
                DateHeading(
                    modifier = Modifier
                        .animateItem()
                        .padding(top = 6.dp, bottom = 2.dp),
                    date = item.date,
                    mangaCount = item.mangaCount,
                )
                // KMK <--
            }
            is UpdatesUiModel.Item -> {
                val updatesItem = item.item
                val isLeader = item is UpdatesUiModel.Leader
                val groupKey = item.groupKey
                val isExpanded = groupKey in expandedState
                val extraCount = if (isLeader && item.isExpandable) {
                    groupExtraCounts[groupKey] ?: 0
                } else {
                    0
                }

                UpdatesGridCard(
                    modifier = Modifier.animateItem(),
                    update = updatesItem.update,
                    selected = updatesItem.selected,
                    selectionMode = selectionMode,
                    readProgress = updatesItem.update.lastPageRead
                        .takeIf {
                            (
                                !updatesItem.update.read ||
                                    (preserveReadingPosition && updatesItem.isEhBasedUpdate())
                                ) &&
                                it > 0L
                        }
                        ?.let {
                            stringResource(
                                MR.strings.chapter_progress,
                                it + 1,
                            )
                        },
                    onLongClick = {
                        onUpdateSelected(
                            updatesItem,
                            UpdateSelectionOptions(
                                selected = !updatesItem.selected,
                                fromLongPress = true,
                                isGroup = isLeader && item.isExpandable,
                                isExpanded = isExpanded,
                            ),
                        )
                    },
                    onClick = {
                        when {
                            selectionMode -> onUpdateSelected(
                                updatesItem,
                                UpdateSelectionOptions(
                                    selected = !updatesItem.selected,
                                    fromLongPress = false,
                                    isGroup = isLeader && item.isExpandable,
                                    isExpanded = isExpanded,
                                ),
                            )
                            else -> onClickUpdate(updatesItem)
                        }
                    },
                    onClickCover = { onClickCover(updatesItem) }.takeIf { !selectionMode },
                    onDownloadChapter = { action: ChapterDownloadAction ->
                        onDownloadChapter(listOf(updatesItem), action)
                    }.takeIf { !selectionMode },
                    downloadStateProvider = updatesItem.downloadStateProvider,
                    downloadProgressProvider = updatesItem.downloadProgressProvider,
                    isLeader = isLeader,
                    isExpandable = item.isExpandable,
                    extraCount = extraCount,
                    expanded = isExpanded,
                    groupKey = groupKey,
                    collapseToggle = collapseToggle,
                )
            }
        }
    }
}

@Composable
private fun UpdatesGridCard(
    update: UpdatesWithRelations,
    selected: Boolean,
    selectionMode: Boolean,
    readProgress: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickCover: (() -> Unit)?,
    onDownloadChapter: ((ChapterDownloadAction) -> Unit)?,
    downloadStateProvider: () -> Download.State,
    downloadProgressProvider: () -> Int,
    isLeader: Boolean,
    isExpandable: Boolean,
    extraCount: Int,
    expanded: Boolean,
    groupKey: String,
    collapseToggle: (key: String) -> Unit,
    modifier: Modifier = Modifier,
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
    val mangaCover = update.coverData
    val bgColor = mangaCover.dominantCoverColors?.first?.let { Color(it) }
    val onBgColor = mangaCover.dominantCoverColors?.second
    val coverAlpha = if (update.read) 0.58f else 1f
    val frostedPillBg = Color(0xFF101014).copy(alpha = 0.68f)
    val frostedPillBorder = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.24f))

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

        // Subtle selection tint wash
        if (selected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(kmk.accent.copy(alpha = 0.16f)),
            )
        }

        // Top-start floating frosted badges: selection check / unread / bookmark / group toggle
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
            } else if (!update.read) {
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .clip(KmkShapeTokens.Pill)
                        .background(kmk.accent)
                        .border(BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f)), KmkShapeTokens.Pill)
                        .padding(horizontal = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(kmk.onAccent),
                    )
                }
            }

            if (update.bookmark) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(frostedPillBg)
                        .border(frostedPillBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = stringResource(MR.strings.action_bookmark),
                        tint = kmk.accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            if (isLeader && isExpandable && extraCount > 0) {
                Row(
                    modifier = Modifier
                        .height(24.dp)
                        .clip(KmkShapeTokens.Pill)
                        .background(frostedPillBg)
                        .border(frostedPillBorder, KmkShapeTokens.Pill)
                        .clickable { collapseToggle(groupKey) }
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "+$extraCount",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        // Top-end floating frosted download button
        if (!selectionMode && onDownloadChapter != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(frostedPillBg)
                    .border(frostedPillBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                ChapterDownloadIndicator(
                    enabled = true,
                    downloadStateProvider = downloadStateProvider,
                    downloadProgressProvider = downloadProgressProvider,
                    onClick = onDownloadChapter,
                )
            }
        }

        // Bottom blurred glass footer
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!isLeader) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(12.dp)
                                .clip(KmkShapeTokens.Pill)
                                .background(kmk.accent),
                        )
                    }
                    Text(
                        text = update.mangaTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = if (update.read) 0.72f else 1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (onClickCover != null) {
                                    Modifier.clickable(onClick = onClickCover)
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
                Text(
                    text = update.chapterName,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = if (update.read) 0.56f else 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (readProgress != null || !update.scanlator.isNullOrBlank()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (readProgress != null) {
                            Text(
                                text = readProgress,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                fontWeight = FontWeight.SemiBold,
                                color = kmk.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val scanlator = update.scanlator
                        if (!scanlator.isNullOrBlank()) {
                            Text(
                                text = scanlator,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                    }
                }
            }
        }
    }
}

// KMK -->
@Composable
fun CollapseButton(
    expanded: Boolean,
    collapseToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val painter = rememberAnimatedVectorPainter(
        AnimatedImageVector.animatedVectorResource(R.drawable.anim_caret_down),
        !expanded,
    )

    Box(
        modifier = modifier
            .size(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        KmkCircleIconButton(
            onClick = { collapseToggle() },
            size = 28.dp,
            containerColor = KmkTheme.colors.well,
            contentColor = KmkTheme.colors.textPrimary,
        ) {
            Icon(
                painter = painter,
                contentDescription = null,
                tint = KmkTheme.colors.textPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
// KMK <--
