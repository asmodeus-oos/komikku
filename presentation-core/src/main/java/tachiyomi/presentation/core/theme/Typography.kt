package tachiyomi.presentation.core.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
// KMK <--

val Typography.header: TextStyle
    @Composable
    get() = bodyMedium.copy(
        // KMK -->
        fontFamily = KmkFontFamily.Display,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.35.sp,
        color = KmkTheme.colors.textSecondary,
        // KMK <--
        fontWeight = FontWeight.SemiBold,
    )

// KMK -->
val Typography.sectionOverline: TextStyle
    @Composable
    get() = labelSmall.copy(
        fontFamily = KmkFontFamily.Body,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        color = KmkTheme.colors.textSecondary,
        fontWeight = FontWeight.Bold,
    )

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
// KMK <--
