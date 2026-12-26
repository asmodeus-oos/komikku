package tachiyomi.presentation.core.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import tachiyomi.presentation.core.R

/**
 * KomiKuru Tactile Studio Design System
 *
 * Non-negotiable directives:
 * - Never generic, never Material / Material 3 / Material 3 Expressive look.
 * - Never sharp corners (minimum 8.dp on badges/checkboxes, concentric rounded shells).
 * - Pure Dark AMOLED (#000000) default in dark mode with crisp contrast in Light & Dark.
 * - Deliberate frosted depth (haze) on floating chrome (dock, rail, lightbox, reader bars).
 */
object KmkFontFamily {
    val Display = FontFamily(
        Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
        Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
        Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
    )

    val Body = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
    )
}

val KmkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.8).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.25).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = KmkFontFamily.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.1).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = KmkFontFamily.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = KmkFontFamily.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = KmkFontFamily.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = KmkFontFamily.Display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = KmkFontFamily.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = KmkFontFamily.Body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
    ),
)

object KmkRadii {
    val Sheet = 28.dp
    val Dialog = 28.dp
    val Dock = 28.dp
    val CardLarge = 22.dp
    val Card = 18.dp
    val Tile = 16.dp
    val Input = 16.dp
    val TileInner = 12.dp
    val Cover = 12.dp
    val CoverSmall = 10.dp
    val Badge = 8.dp
    val Checkbox = 8.dp
    val Pill = 999.dp

    fun concentric(outer: Dp, inset: Dp): Dp = (outer - inset).coerceAtLeast(8.dp)
}

/**
 * Pre-allocated shape instances to eliminate per-recomposition RoundedCornerShape allocations.
 */
object KmkShapeTokens {
    val Sheet = RoundedCornerShape(KmkRadii.Sheet)
    val Dialog = RoundedCornerShape(KmkRadii.Dialog)
    val Dock = RoundedCornerShape(KmkRadii.Dock)
    val CardLarge = RoundedCornerShape(KmkRadii.CardLarge)
    val Card = RoundedCornerShape(KmkRadii.Card)
    val Tile = RoundedCornerShape(KmkRadii.Tile)
    val Input = RoundedCornerShape(KmkRadii.Input)
    val TileInner = RoundedCornerShape(KmkRadii.TileInner)
    val Cover = RoundedCornerShape(KmkRadii.Cover)
    val CoverSmall = RoundedCornerShape(KmkRadii.CoverSmall)
    val Badge = RoundedCornerShape(KmkRadii.Badge)
    val Checkbox = RoundedCornerShape(KmkRadii.Checkbox)
    val Pill = RoundedCornerShape(KmkRadii.Pill)
}

val KmkShapes = Shapes(
    extraSmall = KmkShapeTokens.Badge,
    small = KmkShapeTokens.Cover,
    medium = KmkShapeTokens.Card,
    large = RoundedCornerShape(24.dp),
    extraLarge = KmkShapeTokens.Sheet,
)

/**
 * High-contrast surface, border, ink, and text tokens for the Komikku Tactile Studio design system.
 */
@Immutable
data class KmkColors(
    val canvas: Color,
    val card: Color,
    val cardElevated: Color,
    val well: Color,
    val wellActive: Color,
    val border: Color,
    val borderStrong: Color,
    val inkPill: Color,
    val onInkPill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val plaque: Color,
    val onPlaque: Color,
    val isDark: Boolean,
)

private val DefaultLightKmkColors = KmkColors(
    canvas = Color(0xFFF3F3F6),
    card = Color(0xFFFFFFFF),
    cardElevated = Color(0xFFFFFFFF),
    well = Color(0xFFEBEBF0),
    wellActive = Color(0xFFE0E0E7),
    border = Color(0xFFDFDFE6),
    borderStrong = Color(0xFFC5C5D0),
    inkPill = Color(0xFF121214),
    onInkPill = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF101014),
    textSecondary = Color(0xFF52535C),
    textTertiary = Color(0xFF767782),
    accent = Color(0xFFF2551C),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFFDE7DF),
    plaque = Color(0xFF141417),
    onPlaque = Color(0xFFFFFFFF),
    isDark = false,
)

private val DefaultDarkKmkColors = KmkColors(
    canvas = Color(0xFF0E0E10),
    card = Color(0xFF17171A),
    cardElevated = Color(0xFF1F1F24),
    well = Color(0xFF232328),
    wellActive = Color(0xFF2D2D34),
    border = Color(0xFF2A2A31),
    borderStrong = Color(0xFF3C3C46),
    inkPill = Color(0xFFFAFAFA),
    onInkPill = Color(0xFF0E0E10),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFFAEAFB8),
    textTertiary = Color(0xFF7B7C86),
    accent = Color(0xFFFF6A33),
    onAccent = Color(0xFF1A0700),
    accentSoft = Color(0xFF37221B),
    plaque = Color(0xFF141417),
    onPlaque = Color(0xFFFFFFFF),
    isDark = true,
)

/**
 * Derives a high-contrast studio token set from any [ColorScheme] preserving Komikku's themes,
 * with crisp Pure Dark AMOLED (#000000) defaults when [isAmoled] is enabled.
 */
fun kmkColorsFrom(
    colorScheme: ColorScheme,
    isDark: Boolean,
    isAmoled: Boolean,
): KmkColors {
    val accent = colorScheme.primary.copy(alpha = 1f)
    val onAccent = colorScheme.onPrimary.copy(alpha = 1f)

    if (isDark && isAmoled) {
        val canvas = Color(0xFF000000)
        val card = Color(0xFF111114)
        val cardElevated = Color(0xFF1A1A1F)
        val well = Color(0xFF1D1D23)
        val wellActive = Color(0xFF282830)
        val border = Color(0xFF2A2A33)
        val borderStrong = Color(0xFF3F3F4B)
        val textPrimary = Color(0xFFFFFFFF)
        val textSecondary = Color(0xFFAEAFB8)
        val textTertiary = Color(0xFF7B7C86)
        return KmkColors(
            canvas = canvas,
            card = card,
            cardElevated = cardElevated,
            well = well,
            wellActive = wellActive,
            border = border,
            borderStrong = borderStrong,
            inkPill = Color(0xFFFAFAFA),
            onInkPill = Color(0xFF000000),
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            textTertiary = textTertiary,
            accent = accent,
            onAccent = onAccent,
            accentSoft = lerp(card, accent, 0.16f),
            plaque = Color(0xFF141417),
            onPlaque = Color(0xFFFFFFFF),
            isDark = true,
        )
    }

    if (isDark) {
        val base = DefaultDarkKmkColors
        val themeBg = colorScheme.background.copy(alpha = 1f)
        val canvas = lerp(base.canvas, themeBg, 0.55f)
        val card = lerp(canvas, Color.White, 0.055f)
        val cardElevated = lerp(canvas, Color.White, 0.095f)
        val well = lerp(canvas, Color.White, 0.115f)
        val wellActive = lerp(canvas, Color.White, 0.165f)
        val border = lerp(canvas, Color.White, 0.155f)
        val borderStrong = lerp(canvas, Color.White, 0.25f)
        val textPrimary = colorScheme.onBackground.copy(alpha = 1f)
        val textSecondary = lerp(card, textPrimary, 0.68f)
        val textTertiary = lerp(card, textPrimary, 0.48f)
        return KmkColors(
            canvas = canvas,
            card = card,
            cardElevated = cardElevated,
            well = well,
            wellActive = wellActive,
            border = border,
            borderStrong = borderStrong,
            inkPill = Color(0xFFFAFAFA),
            onInkPill = Color(0xFF0E0E10),
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            textTertiary = textTertiary,
            accent = accent,
            onAccent = onAccent,
            accentSoft = lerp(card, accent, 0.18f),
            plaque = Color(0xFF141417),
            onPlaque = Color(0xFFFFFFFF),
            isDark = true,
        )
    }

    val base = DefaultLightKmkColors
    val themeBg = colorScheme.background.copy(alpha = 1f)
    val canvas = lerp(base.canvas, themeBg, 0.30f)
    val card = lerp(Color.White, canvas, 0.04f)
    val cardElevated = Color.White
    val well = lerp(canvas, Color.Black, 0.04f)
    val wellActive = lerp(canvas, Color.Black, 0.085f)
    val border = lerp(canvas, Color.Black, 0.095f)
    val borderStrong = lerp(canvas, Color.Black, 0.19f)
    val textPrimary = colorScheme.onBackground.copy(alpha = 1f)
    val textSecondary = lerp(card, textPrimary, 0.66f)
    val textTertiary = lerp(card, textPrimary, 0.48f)
    return KmkColors(
        canvas = canvas,
        card = card,
        cardElevated = cardElevated,
        well = well,
        wellActive = wellActive,
        border = border,
        borderStrong = borderStrong,
        inkPill = Color(0xFF121214),
        onInkPill = Color(0xFFFFFFFF),
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textTertiary = textTertiary,
        accent = accent,
        onAccent = onAccent,
        accentSoft = lerp(card, accent, 0.14f),
        plaque = Color(0xFF141417),
        onPlaque = Color(0xFFFFFFFF),
        isDark = false,
    )
}

val LocalKmkColors = staticCompositionLocalOf { DefaultLightKmkColors }

/**
 * Provides the active [HazeState] from a parent scrolling host (e.g. [HomeScreen])
 * so floating chrome (bottom capsule dock, tablet rail) renders frosted blur over content.
 */
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

/**
 * Provides the active [HazeState] from a [Scaffold] scrolling body so [AppBar] / top toolbars
 * render frosted blur over content scrolling underneath them.
 */
val LocalTopBarHazeState = staticCompositionLocalOf<HazeState?> { null }

/**
 * Provides bottom overlay padding from a floating dock so nested tab [Scaffold]s
 * pad their scrollable content & FABs cleanly above the dock while still letting
 * content scroll visibly behind the frosted capsule dock.
 */
val LocalBottomBarPadding = staticCompositionLocalOf { 0.dp }

/**
 * Balanced frosted haze style for floating chrome with crisp fallback on API < 31.
 * noiseFactor = 0f removes coarse grain artifacts completely.
 */
fun kmkHazeStyle(
    kmk: KmkColors,
    blurRadius: Dp = 18.dp,
    alpha: Float = if (kmk.isDark) 0.78f else 0.82f,
): HazeStyle = HazeStyle(
    backgroundColor = kmk.card,
    tint = HazeDefaults.tint(kmk.card.copy(alpha = alpha)),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Frosted haze style for top app bars and floating category/browse pill tab rows.
 */
fun kmkTopBarHazeStyle(
    kmk: KmkColors,
    blurRadius: Dp = 18.dp,
): HazeStyle = HazeStyle(
    backgroundColor = kmk.canvas,
    tint = HazeDefaults.tint(kmk.canvas.copy(alpha = if (kmk.isDark) 0.74f else 0.80f)),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Frosted haze style for multi-select / action-mode top app bars.
 * Keeps theme polarity coherent (dark frosted in dark mode, light frosted in light mode)
 * with a subtle accent wash so selection mode is unmistakable without harsh inversion.
 */
fun kmkActionModeHazeStyle(
    kmk: KmkColors,
    blurRadius: Dp = 24.dp,
): HazeStyle = HazeStyle(
    backgroundColor = kmk.cardElevated,
    tints = listOf(
        HazeTint(kmk.cardElevated.copy(alpha = if (kmk.isDark) 0.80f else 0.88f)),
        HazeTint(kmk.accent.copy(alpha = if (kmk.isDark) 0.14f else 0.08f)),
    ),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Frosted glass style for blurred manga title overlays anchored on cover artwork.
 * Maintains strong contrast for crisp white title text across bright and dark covers.
 */
fun kmkCoverTitleHazeStyle(
    isDark: Boolean,
    blurRadius: Dp = 16.dp,
): HazeStyle = HazeStyle(
    backgroundColor = if (isDark) Color(0xFF121216) else Color(0xFF1A1A20),
    tint = HazeDefaults.tint(Color(0xFF101014).copy(alpha = 0.56f)),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Frosted glass style for chapter-count, unread, and download badges floating on manga covers.
 */
fun kmkBadgeHazeStyle(
    accentTint: Color,
    blurRadius: Dp = 12.dp,
): HazeStyle = HazeStyle(
    backgroundColor = accentTint.copy(alpha = 1f),
    tint = HazeDefaults.tint(accentTint),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Frosted haze style for floating contextual selection bottom bars.
 */
fun kmkFloatingActionBarHazeStyle(
    kmk: KmkColors,
    blurRadius: Dp = 18.dp,
): HazeStyle = HazeStyle(
    backgroundColor = kmk.card,
    tint = HazeDefaults.tint(kmk.card.copy(alpha = if (kmk.isDark) 0.82f else 0.86f)),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Smooth grain-free frosted glass style for tags, chips, and action banners over ambient backdrops.
 */
fun kmkGlassChipHazeStyle(
    kmk: KmkColors,
    blurRadius: Dp = 14.dp,
): HazeStyle = HazeStyle(
    backgroundColor = kmk.card,
    tint = HazeDefaults.tint(kmk.card.copy(alpha = if (kmk.isDark) 0.56f else 0.72f)),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

/**
 * Smooth grain-free accent-tinted frosted glass style for floating primary CTAs (Start/Resume).
 */
fun kmkAccentGlassHazeStyle(
    kmk: KmkColors,
    blurRadius: Dp = 18.dp,
): HazeStyle = HazeStyle(
    backgroundColor = kmk.accentSoft,
    tint = HazeDefaults.tint(kmk.accent.copy(alpha = if (kmk.isDark) 0.30f else 0.22f)),
    blurRadius = blurRadius,
    noiseFactor = 0f,
)

object KmkTheme {
    val colors: KmkColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKmkColors.current

    val borderStroke: BorderStroke
        @Composable
        @ReadOnlyComposable
        get() = BorderStroke(1.dp, colors.border)

    val strongBorderStroke: BorderStroke
        @Composable
        @ReadOnlyComposable
        get() = BorderStroke(1.dp, colors.borderStrong)

    @Composable
    @ReadOnlyComposable
    fun accentBorderStroke(width: Dp = 1.5.dp): BorderStroke = BorderStroke(width, colors.accent)
}

/**
 * Helper to derive a tinted surface by solid RGB interpolation.
 */
fun solidTint(base: Color, tint: Color, fraction: Float): Color = lerp(
    base.copy(alpha = 1f),
    tint.copy(alpha = 1f),
    fraction.coerceIn(0f, 1f),
)
