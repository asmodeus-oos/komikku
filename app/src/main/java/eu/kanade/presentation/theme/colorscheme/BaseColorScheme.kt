package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

internal abstract class BaseColorScheme {

    abstract val darkScheme: ColorScheme
    abstract val lightScheme: ColorScheme

    // KMK -->
    // 100% opaque AMOLED studio ladder (pure black canvas + solid elevated cards + crisp border)
    private val surfaceContainer = Color(0xFF101012)
    private val surfaceContainerHigh = Color(0xFF18181C)
    private val surfaceContainerHighest = Color(0xFF1B1B20)
    private val amoledBorder = Color(0xFF24242A)
    // KMK <--

    fun getColorScheme(
        isDark: Boolean,
        isAmoled: Boolean,
        overrideDarkSurfaceContainers: Boolean,
    ): ColorScheme {
        if (!isDark) return lightScheme

        if (!isAmoled) return darkScheme

        val amoledScheme = darkScheme.copy(
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
        )

        if (!overrideDarkSurfaceContainers) return amoledScheme

        return amoledScheme.copy(
            surfaceVariant = surfaceContainer,
            surfaceContainerLowest = surfaceContainer,
            surfaceContainerLow = surfaceContainer,
            surfaceContainer = surfaceContainer,
            surfaceContainerHigh = surfaceContainerHigh,
            surfaceContainerHighest = surfaceContainerHighest,
            // KMK -->
            outlineVariant = amoledBorder,
            // KMK <--
        )
    }
}
