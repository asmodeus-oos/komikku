package eu.kanade.presentation.updates

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.manga.components.ChapterDownloadAction
import eu.kanade.presentation.manga.components.ChapterDownloadIndicator
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.manga.components.MangaCoverHide
import eu.kanade.presentation.manga.components.RatioSwitchToPanorama
import eu.kanade.presentation.manga.components.getSwipeAction
import eu.kanade.presentation.manga.components.swipeActionThreshold
import eu.kanade.presentation.util.animateItemFastScroll
import eu.kanade.presentation.util.relativeTimeSpanString
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.download.model.Download
import eu.kanade.tachiyomi.ui.updates.UpdatesItem
import eu.kanade.tachiyomi.ui.updates.UpdatesScreenModel.UpdateSelectionOptions
import eu.kanade.tachiyomi.ui.updates.groupByDateAndManga
import exh.debug.DebugToggles
import me.saket.swipe.SwipeableActionsBox
import mihon.feature.upcoming.DateHeading
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.updates.model.UpdatesWithRelations
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular

internal fun LazyListScope.updatesLastUpdatedItem(
    lastUpdated: Long,
) {
    item(key = "updates-lastUpdated") {
        // KMK -->
        val kmk = KmkTheme.colors
        Row(
            modifier = Modifier
                .animateItemFastScroll()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(KmkShapeTokens.Pill)
                .background(kmk.well)
                .border(KmkTheme.borderStroke, KmkShapeTokens.Pill)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = kmk.accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(MR.strings.updates_last_update_info, relativeTimeSpanString(lastUpdated)),
                style = MaterialTheme.typography.labelSmall,
                color = kmk.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // KMK <--
    }
}

internal fun LazyListScope.updatesUiItems(
    uiModels: List<UpdatesUiModel>,
    // KMK -->
    expandedState: Set<String>,
    collapseToggle: (key: String) -> Unit,
    usePanoramaCover: Boolean,
    // KMK <--
    selectionMode: Boolean,
    // SY -->
    preserveReadingPosition: Boolean,
    // SY <--
    onUpdateSelected: (UpdatesItem, /* KMK --> */ UpdateSelectionOptions /* KMK <-- */) -> Unit,
    onClickCover: (UpdatesItem) -> Unit,
    onClickUpdate: (UpdatesItem) -> Unit,
    onDownloadChapter: (List<UpdatesItem>, ChapterDownloadAction) -> Unit,
    // KMK -->
    updateSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    updateSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    onUpdateSwipe: (UpdatesItem, LibraryPreferences.ChapterSwipeAction) -> Unit,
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
                // KMK -->
                is UpdatesUiModel.Header -> "updatesHeader-${it.date.toEpochDay()}"
                // KMK <--
                is UpdatesUiModel.Item -> "updates-${it.item.update.mangaId}-${it.item.update.chapterId}"
            }
        },
    ) { item ->
        when (item) {
            is UpdatesUiModel.Header -> {
                // KMK -->
                DateHeading(
                    modifier = Modifier.animateItemFastScroll()
                        .padding(top = MaterialTheme.padding.extraSmall),
                    date = item.date,
                    mangaCount = item.mangaCount,
                )
                // KMK <--
            }
            is UpdatesUiModel.Item -> {
                val updatesItem = item.item
                // KMK -->
                val isLeader = item is UpdatesUiModel.Leader
                val groupKey = item.groupKey
                val isExpanded = groupKey in expandedState

                UpdatesUiItem(
                    modifier = Modifier.animateItemFastScroll(),
                    update = updatesItem.update,
                    selected = updatesItem.selected,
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
                    updateSwipeStartAction = updateSwipeStartAction,
                    updateSwipeEndAction = updateSwipeEndAction,
                    onUpdateSwipe = {
                        onUpdateSwipe(updatesItem, it)
                    },
                    isLeader = isLeader,
                    isExpandable = item.isExpandable,
                    expanded = isExpanded,
                    groupKey = groupKey,
                    collapseToggle = collapseToggle,
                    usePanoramaCover = usePanoramaCover,
                )
                // KMK <--
            }
        }
    }
}

@Composable
private fun UpdatesUiItem(
    update: UpdatesWithRelations,
    selected: Boolean,
    readProgress: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onClickCover: (() -> Unit)?,
    onDownloadChapter: ((ChapterDownloadAction) -> Unit)?,
    // Download Indicator
    downloadStateProvider: () -> Download.State,
    downloadProgressProvider: () -> Int,
    // KMK -->
    updateSwipeStartAction: LibraryPreferences.ChapterSwipeAction,
    updateSwipeEndAction: LibraryPreferences.ChapterSwipeAction,
    onUpdateSwipe: (LibraryPreferences.ChapterSwipeAction) -> Unit,
    isLeader: Boolean,
    isExpandable: Boolean,
    expanded: Boolean,
    groupKey: String,
    collapseToggle: (key: String) -> Unit,
    usePanoramaCover: Boolean,
    // KMK <--
    modifier: Modifier = Modifier,
    // KMK -->
    coverRatio: MutableFloatState = remember { mutableFloatStateOf(1f) },
    // KMK <--
) {
    val haptic = LocalHapticFeedback.current
    // KMK -->
    val kmk = KmkTheme.colors
    val titleColor = if (update.read) kmk.textTertiary else kmk.textPrimary
    val subtitleColor = if (update.read) kmk.textTertiary else kmk.textSecondary
    val cardShape = tachiyomi.presentation.core.theme.KmkShapeTokens.Card
    val hasSwipeActions = updateSwipeStartAction != LibraryPreferences.ChapterSwipeAction.Disabled ||
        updateSwipeEndAction != LibraryPreferences.ChapterSwipeAction.Disabled

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .background(if (selected) kmk.accentSoft else kmk.card)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    },
                )
                .padding(start = 10.dp, end = 8.dp, top = if (isLeader) 10.dp else 8.dp, bottom = if (isLeader) 10.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Unread vertical accent bar for crisp scannability
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .width(3.dp)
                    .height(if (isLeader) 38.dp else 20.dp)
                    .clip(KmkShapeTokens.Pill)
                    .background(if (!update.read) kmk.accent else Color.Transparent),
            )
            val mangaCover = update.coverData
            val coverIsWide = usePanoramaCover && coverRatio.floatValue <= RatioSwitchToPanorama
            val bgColor = mangaCover.dominantCoverColors?.first?.let { Color(it) }
            val onBgColor = mangaCover.dominantCoverColors?.second
            if (isLeader) {
                if (DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled) {
                    MangaCoverHide.Book(
                        modifier = Modifier.width(UpdateItemWidth),
                        shape = KmkShapeTokens.CoverSmall,
                        bgColor = bgColor ?: MaterialTheme.colorScheme.surface.takeIf { selected },
                        tint = onBgColor,
                        size = MangaCover.Size.Medium,
                    )
                } else if (coverIsWide) {
                    MangaCover.Panorama(
                        modifier = Modifier
                            .width(UpdateItemPanoramaWidth)
                            .border(KmkTheme.borderStroke, KmkShapeTokens.CoverSmall),
                        data = mangaCover,
                        shape = KmkShapeTokens.CoverSmall,
                        onClick = onClickCover,
                        bgColor = bgColor,
                        tint = onBgColor,
                        size = MangaCover.Size.Medium,
                        onCoverLoaded = { _, result ->
                            val image = result.result.image
                            coverRatio.floatValue = image.height.toFloat() / image.width
                        },
                    )
                } else {
                    MangaCover.Book(
                        modifier = Modifier
                            .width(UpdateItemWidth)
                            .border(KmkTheme.borderStroke, KmkShapeTokens.CoverSmall),
                        data = mangaCover,
                        shape = KmkShapeTokens.CoverSmall,
                        onClick = onClickCover,
                        bgColor = bgColor,
                        tint = onBgColor,
                        size = MangaCover.Size.Medium,
                        onCoverLoaded = if (usePanoramaCover) {
                            { _, result ->
                                val image = result.result.image
                                coverRatio.floatValue = image.height.toFloat() / image.width
                            }
                        } else {
                            { _, _ -> }
                        },
                    )
                }
            } else {
                Box(
                    modifier = Modifier.width(if (coverIsWide) UpdateItemPanoramaWidth else UpdateItemWidth),
                )
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isLeader) {
                    Text(
                        text = update.mangaTitle,
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                        color = titleColor,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (update.bookmark) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = stringResource(MR.strings.action_filter_bookmarked),
                            modifier = Modifier.size(13.dp),
                            tint = kmk.accent,
                        )
                    }
                    Text(
                        text = update.chapterName,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = subtitleColor,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(weight = 1f, fill = false),
                    )
                    if (readProgress != null) {
                        Text(
                            text = readProgress,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = kmk.accent,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(KmkShapeTokens.Pill)
                                .background(kmk.accentSoft)
                                .padding(horizontal = 7.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            if (isLeader && isExpandable) {
                CollapseButton(
                    expanded = expanded,
                    collapseToggle = { collapseToggle(groupKey) },
                )
            }

            ChapterDownloadIndicator(
                enabled = onDownloadChapter != null,
                modifier = Modifier.padding(start = 4.dp),
                downloadStateProvider = downloadStateProvider,
                downloadProgressProvider = downloadProgressProvider,
                onClick = { onDownloadChapter?.invoke(it) },
            )
        }
    }

    val containerModifier = modifier
        .padding(
            start = 16.dp,
            end = 16.dp,
            top = if (isLeader) 5.dp else 2.dp,
            bottom = 2.dp,
        )
        .clip(cardShape)
        .border(
            if (selected) KmkTheme.accentBorderStroke(1.5.dp) else KmkTheme.borderStroke,
            cardShape,
        )

    if (!hasSwipeActions) {
        Box(modifier = containerModifier) {
            rowContent()
        }
    } else {
        val swipeBackground = kmk.accentSoft
        val dlState = downloadStateProvider()
        val swipeStart = remember(updateSwipeStartAction, update.read, update.bookmark, dlState) {
            getSwipeAction(
                action = updateSwipeStartAction,
                read = update.read,
                bookmark = update.bookmark,
                downloadState = dlState,
                background = swipeBackground,
                onSwipe = { onUpdateSwipe(updateSwipeStartAction) },
            )
        }
        val swipeEnd = remember(updateSwipeEndAction, update.read, update.bookmark, dlState) {
            getSwipeAction(
                action = updateSwipeEndAction,
                read = update.read,
                bookmark = update.bookmark,
                downloadState = dlState,
                background = swipeBackground,
                onSwipe = { onUpdateSwipe(updateSwipeEndAction) },
            )
        }
        SwipeableActionsBox(
            modifier = containerModifier,
            startActions = listOfNotNull(swipeStart),
            endActions = listOfNotNull(swipeEnd),
            swipeThreshold = swipeActionThreshold,
            backgroundUntilSwipeThreshold = kmk.well,
            content = { rowContent() },
        )
    }
    // KMK <--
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

    // KMK -->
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
    // KMK <--
}

private val IndicatorSize = MaterialTheme.padding.large

private val UpdateItemPanoramaWidth = 108.dp // Book cover
private val UpdateItemWidth = 48.dp
// KMK <--
