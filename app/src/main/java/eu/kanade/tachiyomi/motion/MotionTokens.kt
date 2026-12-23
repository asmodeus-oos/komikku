package eu.kanade.tachiyomi.motion

import androidx.compose.ui.unit.dp

/**
 * MaHwa motion system: single source of truth for springs, durations, stagger, distances
 * and the rounded-rectangle corner radius scale. Tune motion here only.
 *
 * Rules:
 * - Physics first: interactive changes use [androidx.compose.animation.core.spring], never
 *   fixed easing.
 * - Shapes use the radius scale below. Pills and capsules are allowed for bars.
 * - Short by default: feedback 150-300 ms, large layout <= 450 ms, nothing over 500 ms.
 * - Reduced motion: when the system animator scale is 0 (or animations are removed), the
 *   [MotionProvider] sets [LocalMotionReduced] and components use 120 ms fades with no
 *   stagger, stretch or overshoot.
 */
object MotionTokens {
    // Damping ratios ---------------------------------------------------------
    const val DampingStandard = 0.8f
    const val DampingPanel = 0.75f
    const val DampingTab = 0.6f
    const val DampingDrag = 1.0f
    const val DampingDragRelease = 0.7f
    const val DampingOverscroll = 0.6f
    const val DampingNoOvershoot = 1.0f

    // Stiffness --------------------------------------------------------------
    const val StiffnessLow = 200f
    const val StiffnessMediumLow = 400f
    const val StiffnessMedium = 1500f
    const val StiffnessMediumHigh = 2_000f
    const val StiffnessHigh = 10_000f

    // Durations (ms) ---------------------------------------------------------
    const val DurationPress = 80
    const val DurationShort = 150
    const val DurationMedium = 200
    const val DurationLong = 300
    const val DurationLarge = 350
    const val DurationMax = 450
    const val DurationReduced = 120
    const val DurationStepper = 180
    const val DurationCheckFill = 150
    const val DurationCheckStroke = 200
    const val DurationIndeterminate = 1_200
    const val DurationValueLabelHideDelay = 300
    const val DurationHoldRepeatStart = 400
    const val DurationSweep = 1_200

    // Stagger (ms) -----------------------------------------------------------
    const val StaggerFast = 20
    const val StaggerOnboarding = 40
    const val StaggerMaxItems = 8
    const val StaggerOnboardingMaxItems = 4

    // Scale and stretch ------------------------------------------------------
    const val ThumbStretch = 0.12f
    const val ThumbPressExpand = 0.05f
    const val IconSelectBump = 0.06f
    const val CompletionPulse = 1.03f
    const val ButtonPressScale = 0.97f
    const val CheckboxPressScale = 0.94f
    const val DialogEnterScale = 0.96f
    const val IndicatorStretch = 0.22f
    const val OverscrollResistance = 0.35f
    const val SwipeCommitFraction = 0.22f
    const val SwipeCommitVelocity = 400f

    // Distances --------------------------------------------------------------
    val InactiveLabelShift = 4.dp
    val ListItemRise = 8.dp
    val StepperShakeX = 3.dp

    // Corner radius scale ---------------------------------------------------
    val RadiusXs = 4.dp
    val RadiusSm = 8.dp
    val RadiusMd = 12.dp
    val RadiusLg = 16.dp
    val RadiusXl = 24.dp
    val RadiusXxl = 28.dp

    /** Floating bottom navigation bar corner radius. Never a pill. */
    val BarRadius = RadiusXl

    /** Sliding selected tab / nav item corner radius. */
    val IndicatorRadius = RadiusLg
}
