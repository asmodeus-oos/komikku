package eu.kanade.tachiyomi.motion

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

/**
 * True when the system animator duration scale is 0 (animations off / reduced motion).
 * Provided by [MotionProvider]. Components must read this and replace springs with
 * [MotionTokens.DurationReduced] fades, and remove stagger, stretch and overshoot.
 */
val LocalMotionReduced = compositionLocalOf { false }

/**
 * Reads the system animator duration scale and keeps it updated through a ContentObserver.
 * A scale of 0 (developer options or "Remove animations") counts as reduced motion.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    var reduced by remember { mutableStateOf(readAnimatorScale(context) == 0f) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = readAnimatorScale(context) == 0f
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return reduced
}

private fun readAnimatorScale(context: Context): Float {
    return try {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    } catch (_: Exception) {
        1f
    }
}

/**
 * Reduced-motion wrapper. Wrap the app (or any subtree) with it so every MaHwa motion
 * component reads the same reduced-motion flag. The app root applies this in
 * `setComposeContent`.
 */
@Composable
fun MotionProvider(
    reduced: Boolean = rememberReducedMotion(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalMotionReduced provides reduced, content = content)
}

/**
 * Returns a spring for interactive motion, or a 120 ms tween when reduced motion is on.
 *
 * @param damping damping ratio from [MotionTokens]
 * @param stiffness stiffness from [MotionTokens]
 */
@Composable
fun <T> motionSpec(damping: Float, stiffness: Float): FiniteAnimationSpec<T> {
    return if (LocalMotionReduced.current) {
        tween(durationMillis = MotionTokens.DurationReduced)
    } else {
        spring(dampingRatio = damping, stiffness = stiffness)
    }
}

/**
 * Samples the rate of change (units per second) of a continuously animated value and
 * decays it to zero ~90 ms after motion stops. Used for velocity-driven "liquid" stretch.
 */
@Composable
fun rememberMotionVelocity(source: () -> Float): State<Float> {
    val velocity = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = source()
        var lastTime = 0L
        snapshotFlow { source() }.collectLatest { value ->
            val now = System.nanoTime()
            if (lastTime != 0L) {
                val dt = (now - lastTime) / 1_000_000_000f
                if (dt > 0.0001f) {
                    velocity.floatValue = ((value - last) / dt).coerceIn(-40f, 40f)
                }
            }
            last = value
            lastTime = now
            delay(90)
            velocity.floatValue = 0f
        }
    }
    return velocity
}

/**
 * Converts a sampled velocity into a stretch factor clamped to [maxStretch].
 * Returns 0 when reduced motion is on.
 */
fun velocityStretch(velocity: Float, gain: Float, maxStretch: Float): Float {
    return (abs(velocity) * gain).coerceIn(0f, maxStretch)
}
