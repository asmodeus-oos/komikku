package eu.kanade.presentation.library.components

// KMK -->
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.manga.components.MangaCoverHide
import eu.kanade.presentation.manga.components.RatioSwitchToPanorama
import exh.debug.DebugToggles
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.BadgeGroup
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.domain.manga.model.MangaCover as MangaCoverModel

object CommonMangaItemDefaults {
    val GridHorizontalSpacer = 6.dp
    val GridVerticalSpacer = 6.dp

    @Suppress("ConstPropertyName")
    const val BrowseFavoriteCoverAlpha = 0.34f
}

private val ContinueReadingButtonSizeSmall = 28.dp
private val ContinueReadingButtonSizeLarge = 32.dp

private val ContinueReadingButtonIconSizeSmall = 16.dp
private val ContinueReadingButtonIconSizeLarge = 20.dp

private val ContinueReadingButtonGridPadding = 6.dp
private val ContinueReadingButtonListSpacing = 8.dp

internal const val GRID_SELECTED_COVER_ALPHA = 0.76f

/**
 * Layout of grid list item with frosted haze blurred title overlay & frosted chapter badges.
 * Accepts null [title] for a cover-only view.
 */
@Composable
fun MangaCompactGridItem(
    coverData: MangaCoverModel,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isSelected: Boolean = false,
    title: String? = null,
    onClickContinueReading: (() -> Unit)? = null,
    coverAlpha: Float = 1f,
    coverBadgeStart: @Composable (RowScope.() -> Unit)? = null,
    coverBadgeEnd: @Composable (RowScope.() -> Unit)? = null,
    // KMK -->
    libraryColored: Boolean = true,
    // KMK <--
) {
    // KMK -->
    val bgColor = coverData.dominantCoverColors?.first?.let { Color(it) }.takeIf { libraryColored }
    val onBgColor = coverData.dominantCoverColors?.second.takeIf { libraryColored }
    val innerRadius = KmkRadii.concentric(16.dp, 4.dp)
    val innerShape = remember { RoundedCornerShape(innerRadius) }
    var footerHeightPx by remember { mutableIntStateOf(0) }
    // KMK <--
    GridItemSelectable(
        isSelected = isSelected,
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        MangaGridCover(
            coverData = coverData.takeIf { title != null && !DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled },
            coverShape = innerShape,
            coverAlpha = coverAlpha,
            footerHeightPx = footerHeightPx,
            cover = {
                if (DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled) {
                    MangaCoverHide.Book(
                        modifier = Modifier.fillMaxWidth(),
                        bgColor = bgColor ?: MaterialTheme.colorScheme.surface.takeIf { isSelected },
                        tint = onBgColor,
                    )
                } else {
                    MangaCover.Book(
                        modifier = Modifier.fillMaxWidth(),
                        data = coverData,
                        shape = innerShape,
                        alpha = coverAlpha,
                        bgColor = bgColor ?: KmkTheme.colors.well,
                        tint = onBgColor,
                    )
                }
            },
            badgesStart = coverBadgeStart,
            badgesEnd = coverBadgeEnd,
            content = {
                if (title != null) {
                    CoverTextOverlay(
                        title = title,
                        bottomRadius = innerRadius,
                        minLines = 1,
                        maxLines = 2,
                        onClickContinueReading = onClickContinueReading,
                        onHeightChanged = { footerHeightPx = it },
                    )
                } else if (onClickContinueReading != null) {
                    ContinueReadingButton(
                        size = ContinueReadingButtonSizeLarge,
                        iconSize = ContinueReadingButtonIconSizeLarge,
                        onClick = onClickContinueReading,
                        modifier = Modifier
                            .padding(ContinueReadingButtonGridPadding)
                            .align(Alignment.BottomEnd),
                    )
                }
            },
        )
    }
}

/**
 * Frosted blurred glass title footer over manga cover artwork.
 * Backed by a RenderNode-cached hardware blur layer clipped to the footer height —
 * zero per-frame HazeState window invalidation during scrolling or tab swiping.
 */
@Composable
private fun BoxScope.CoverTextOverlay(
    title: String,
    bottomRadius: Dp,
    minLines: Int = 1,
    maxLines: Int = 2,
    onClickContinueReading: (() -> Unit)? = null,
    onHeightChanged: (Int) -> Unit = {},
) {
    // KMK -->
    val footerShape = remember(bottomRadius) {
        RoundedCornerShape(bottomStart = bottomRadius, bottomEnd = bottomRadius)
    }
    val hasHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val glassBrush = remember(hasHardwareBlur) {
        if (hasHardwareBlur) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0E0E12).copy(alpha = 0.42f),
                    Color(0xFF0A0A0E).copy(alpha = 0.68f),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0E0E12).copy(alpha = 0.68f),
                    Color(0xFF0A0A0E).copy(alpha = 0.84f),
                ),
            )
        }
    }
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .onSizeChanged { onHeightChanged(it.height) }
            .clip(footerShape)
            .background(glassBrush),
    ) {
        // Subtle top frosted glass rim highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .align(Alignment.TopCenter)
                .background(Color.White.copy(alpha = 0.24f)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GridItemTitle(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = if (onClickContinueReading != null) 6.dp else 0.dp),
                title = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color.White,
                ),
                minLines = minLines,
                maxLines = maxLines,
            )
            if (onClickContinueReading != null) {
                ContinueReadingButton(
                    size = ContinueReadingButtonSizeSmall,
                    iconSize = ContinueReadingButtonIconSizeSmall,
                    onClick = onClickContinueReading,
                )
            }
        }
    }
    // KMK <--
}

/**
 * Layout of grid list item with uniform card height and frosted blurred title overlay.
 * Used across Home/Library, Browse, Global Search, Feed, and Related Manga tabs.
 */
@Composable
fun MangaComfortableGridItem(
    coverData: MangaCoverModel,
    title: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    isSelected: Boolean = false,
    titleMaxLines: Int = 2,
    coverAlpha: Float = 1f,
    coverBadgeStart: @Composable (RowScope.() -> Unit)? = null,
    coverBadgeEnd: @Composable (RowScope.() -> Unit)? = null,
    onClickContinueReading: (() -> Unit)? = null,
    // KMK -->
    libraryColored: Boolean = true,
    coverRatio: MutableFloatState = remember { mutableFloatStateOf(1f) },
    usePanoramaCover: Boolean,
    fitToPanoramaCover: Boolean = false,
    // KMK <--
) {
    // KMK -->
    val coverIsWide = coverRatio.floatValue <= RatioSwitchToPanorama
    val bgColor = coverData.dominantCoverColors?.first?.let { Color(it) }.takeIf { libraryColored }
    val onBgColor = coverData.dominantCoverColors?.second.takeIf { libraryColored }
    val innerRadius = KmkRadii.concentric(16.dp, 4.dp)
    val innerShape = remember { RoundedCornerShape(innerRadius) }
    var footerHeightPx by remember { mutableIntStateOf(0) }
    val coverScale = if (usePanoramaCover && coverIsWide && !fitToPanoramaCover) {
        ContentScale.Fit
    } else {
        ContentScale.Crop
    }
    // KMK <--
    GridItemSelectable(
        isSelected = isSelected,
        onClick = onClick,
        onLongClick = onLongClick,
    ) {
        MangaGridCover(
            coverData = coverData.takeIf { !DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled },
            coverShape = innerShape,
            coverAlpha = coverAlpha,
            coverScale = coverScale,
            footerHeightPx = footerHeightPx,
            cover = {
                if (DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled) {
                    MangaCoverHide.Book(
                        modifier = Modifier.fillMaxWidth(),
                        bgColor = bgColor ?: MaterialTheme.colorScheme.surface.takeIf { isSelected },
                        tint = onBgColor,
                    )
                } else if (fitToPanoramaCover && usePanoramaCover && coverIsWide) {
                    MangaCover.Panorama(
                        modifier = Modifier.fillMaxWidth(),
                        data = coverData,
                        shape = innerShape,
                        alpha = coverAlpha,
                        bgColor = bgColor ?: KmkTheme.colors.well,
                        tint = onBgColor,
                        onCoverLoaded = { _, result ->
                            val image = result.result.image
                            coverRatio.floatValue = image.height.toFloat() / image.width
                        },
                    )
                } else {
                    MangaCover.Book(
                        modifier = Modifier.fillMaxWidth(),
                        data = coverData,
                        shape = innerShape,
                        alpha = coverAlpha,
                        bgColor = bgColor ?: KmkTheme.colors.well,
                        tint = onBgColor,
                        onCoverLoaded = { _, result ->
                            val image = result.result.image
                            coverRatio.floatValue = image.height.toFloat() / image.width
                        },
                        scale = coverScale,
                    )
                }
            },
            ratio = if (fitToPanoramaCover && usePanoramaCover && coverIsWide) {
                MangaCover.Panorama.ratio
            } else {
                MangaCover.Book.ratio
            },
            badgesStart = coverBadgeStart,
            badgesEnd = coverBadgeEnd,
            content = {
                CoverTextOverlay(
                    title = title,
                    bottomRadius = innerRadius,
                    minLines = 2,
                    maxLines = titleMaxLines,
                    onClickContinueReading = onClickContinueReading,
                    onHeightChanged = { footerHeightPx = it },
                )
            },
        )
    }
}

/**
 * Common cover layout to add frosted translucent badges and RenderNode-cached blurred title overlays.
 */
@Composable
private fun MangaGridCover(
    modifier: Modifier = Modifier,
    coverData: MangaCoverModel? = null,
    coverShape: Shape = KmkShapeTokens.Cover,
    coverAlpha: Float = 1f,
    coverScale: ContentScale = ContentScale.Crop,
    footerHeightPx: Int = 0,
    cover: @Composable BoxScope.() -> Unit = {},
    // KMK -->
    ratio: Float = MangaCover.Book.ratio,
    // KMK <--
    badgesStart: (@Composable RowScope.() -> Unit)? = null,
    badgesEnd: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable (BoxScope.() -> Unit)? = null,
) {
    // KMK -->
    val badgeGlassModifier = remember {
        Modifier
            .clip(KmkShapeTokens.Badge)
            .background(Color(0xFF101014).copy(alpha = 0.60f))
            .border(0.5.dp, Color.White.copy(alpha = 0.26f), KmkShapeTokens.Badge)
    }
    // KMK <--
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio),
    ) {
        cover()
        // KMK -->
        // Static RenderNode-cached blur clipped strictly to the title footer strip (API 31+)
        if (coverData != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && footerHeightPx > 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(coverShape)
                    .drawWithContent {
                        clipRect(top = (size.height - footerHeightPx).coerceAtLeast(0f)) {
                            this@drawWithContent.drawContent()
                        }
                    },
            ) {
                AsyncImage(
                    model = coverData,
                    contentDescription = null,
                    contentScale = coverScale,
                    alpha = coverAlpha,
                    modifier = Modifier
                        .matchParentSize()
                        .blur(16.dp, BlurredEdgeTreatment.Unbounded),
                )
            }
        }
        // KMK <--
        content?.invoke(this)
        if (badgesStart != null) {
            BadgeGroup(
                modifier = Modifier
                    .padding(6.dp)
                    .align(Alignment.TopStart)
                    .then(badgeGlassModifier),
                content = badgesStart,
            )
        }

        if (badgesEnd != null) {
            BadgeGroup(
                modifier = Modifier
                    .padding(6.dp)
                    .align(Alignment.TopEnd)
                    .then(badgeGlassModifier),
                content = badgesEnd,
            )
        }
    }
}

@Composable
private fun GridItemTitle(
    title: String,
    style: TextStyle,
    minLines: Int,
    modifier: Modifier = Modifier,
    maxLines: Int = 2,
) {
    Text(
        modifier = modifier,
        text = title,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        minLines = minLines,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = style,
    )
}

/**
 * Wrapper for grid items to handle selection state, click and long click.
 */
@Composable
private fun GridItemSelectable(
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val cardColor = if (isSelected) kmk.accentSoft else kmk.card
    val cardBorder = if (isSelected) KmkTheme.accentBorderStroke(2.dp) else KmkTheme.borderStroke
    Box(
        modifier = modifier
            .clip(cardShape)
            .background(cardColor)
            .border(cardBorder, cardShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(4.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides kmk.textPrimary) {
            content()
        }
    }
    // KMK <--
}

/**
 * @see GridItemSelectable
 */
private fun Modifier.selectedOutline(
    isSelected: Boolean,
    color: Color,
) = drawBehind { if (isSelected) drawRect(color = color) }

/**
 * Layout of list item.
 */
@Composable
fun MangaListItem(
    coverData: MangaCoverModel,
    title: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    badge: @Composable (RowScope.() -> Unit),
    isSelected: Boolean = false,
    coverAlpha: Float = 1f,
    onClickContinueReading: (() -> Unit)? = null,
    // KMK -->
    libraryColored: Boolean = true,
    // KMK <--
) {
    // KMK -->
    val kmk = KmkTheme.colors
    val bgColor = coverData.dominantCoverColors?.first?.let { Color(it) }.takeIf { libraryColored }
    val onBgColor = coverData.dominantCoverColors?.second.takeIf { libraryColored }
    // KMK <--
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(KmkShapeTokens.Card)
            .background(if (isSelected) kmk.accentSoft else kmk.card)
            .border(
                if (isSelected) KmkTheme.accentBorderStroke(1.5.dp) else KmkTheme.borderStroke,
                KmkShapeTokens.Card,
            )
            .height(64.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (DebugToggles.HIDE_COVER_IMAGE_ONLY_SHOW_COLOR.enabled) {
            MangaCoverHide.Square(
                modifier = Modifier.fillMaxHeight(),
                shape = KmkShapeTokens.CoverSmall,
                bgColor = bgColor ?: kmk.well,
                tint = onBgColor,
            )
        } else {
            MangaCover.Square(
                modifier = Modifier.fillMaxHeight(),
                data = coverData,
                shape = KmkShapeTokens.CoverSmall,
                alpha = coverAlpha,
                bgColor = bgColor ?: kmk.well,
                tint = onBgColor,
                size = MangaCover.Size.Big,
            )
        }
        Text(
            text = title,
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = kmk.textPrimary,
            style = MaterialTheme.typography.titleSmall,
        )
        BadgeGroup(content = badge)
        if (onClickContinueReading != null) {
            ContinueReadingButton(
                size = ContinueReadingButtonSizeSmall,
                iconSize = ContinueReadingButtonIconSizeSmall,
                onClick = onClickContinueReading,
                modifier = Modifier.padding(start = ContinueReadingButtonListSpacing),
            )
        }
    }
}

@Composable
private fun ContinueReadingButton(
    size: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    Box(modifier = modifier) {
        FilledIconButton(
            onClick = onClick,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = kmk.inkPill.copy(alpha = 0.90f),
                contentColor = kmk.onInkPill,
            ),
            modifier = Modifier
                .size(size)
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)), CircleShape),
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(MR.strings.action_resume),
                modifier = Modifier.size(iconSize),
            )
        }
    }
    // KMK <--
}
