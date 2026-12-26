package eu.kanade.presentation.library.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import eu.kanade.domain.extension.interactor.GetExtensionLanguages.Companion.getLanguageIconID
import eu.kanade.domain.source.model.icon
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import eu.kanade.tachiyomi.R
import tachiyomi.domain.source.model.Source
import tachiyomi.presentation.core.components.Badge
import tachiyomi.presentation.core.components.BadgeGroup
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.tabular
import tachiyomi.source.local.isLocal

// KMK -->
private val DarkGlassBadgeBg = Color(0xFF101014).copy(alpha = 0.74f)
private val DarkGlassBadgeBorder = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.26f))
private val AccentGlassBadgeBorder = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.30f))
// KMK <--

@Composable
internal fun DownloadsBadge(count: Long) {
    if (count > 0) {
        // KMK -->
        Row(
            modifier = Modifier
                .height(22.dp)
                .clip(KmkShapeTokens.Pill)
                .background(DarkGlassBadgeBg)
                .border(DarkGlassBadgeBorder, KmkShapeTokens.Pill)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.DownloadDone,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(11.dp),
            )
            Text(
                text = "$count",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                style = MaterialTheme.typography.labelSmall.tabular(),
            )
        }
        // KMK <--
    }
}

@Composable
internal fun UnreadBadge(count: Long) {
    if (count > 0) {
        // KMK -->
        Badge(
            text = "$count",
            color = KmkTheme.colors.accent.copy(alpha = 0.88f),
            textColor = Color.White,
            shape = KmkShapeTokens.Pill,
            border = AccentGlassBadgeBorder,
        )
        // KMK <--
    }
}

@Composable
internal fun LanguageBadge(
    isLocal: Boolean,
    sourceLanguage: String,
    // KMK -->
    useLangIcon: Boolean = true,
    // KMK <--
) {
    // KMK -->
    if (!isLocal && sourceLanguage.isNotEmpty()) {
        if (useLangIcon) {
            val iconResId = getLanguageIconID(sourceLanguage) ?: R.drawable.globe
            Badge(
                painter = painterResource(id = iconResId),
                color = DarkGlassBadgeBg,
                shape = KmkShapeTokens.Pill,
                border = DarkGlassBadgeBorder,
                modifier = Modifier
                    .width(20.dp)
                    .height(14.dp)
                    .clip(KmkShapeTokens.Badge),
            )
        } else {
            Badge(
                text = sourceLanguage.uppercase(),
                color = DarkGlassBadgeBg,
                textColor = Color.White,
                shape = KmkShapeTokens.Pill,
                border = DarkGlassBadgeBorder,
            )
        }
    }
    // KMK <--
}

// KMK -->
@Composable
fun SourceIconBadge(
    source: Source?,
) {
    if (source == null) return
    val icon = source.icon

    when {
        source.isStub && icon == null -> {
            Badge(
                imageVector = Icons.Filled.Warning,
                iconColor = MaterialTheme.colorScheme.error,
                color = MaterialTheme.colorScheme.errorContainer,
                shape = KmkShapeTokens.Pill,
                border = DarkGlassBadgeBorder,
            )
        }
        icon != null -> {
            Badge(
                imageBitmap = icon,
                color = DarkGlassBadgeBg,
                shape = KmkShapeTokens.Pill,
                border = DarkGlassBadgeBorder,
                modifier = Modifier
                    .scale(1.15f)
                    .size(18.dp),
            )
        }
        source.isLocal() -> {
            Badge(
                imageVector = Icons.Outlined.Folder,
                color = DarkGlassBadgeBg,
                iconColor = Color.White,
                shape = KmkShapeTokens.Pill,
                border = DarkGlassBadgeBorder,
            )
        }
        else -> {
            Badge(
                imageVector = Icons.Outlined.LocalLibrary,
                color = DarkGlassBadgeBg,
                iconColor = Color.White,
                shape = KmkShapeTokens.Pill,
                border = DarkGlassBadgeBorder,
            )
        }
    }
}
// KMK <--

@PreviewLightDark
@Composable
private fun BadgePreview() {
    TachiyomiPreviewTheme {
        BadgeGroup {
            DownloadsBadge(count = 10)
            UnreadBadge(count = 10)
            LanguageBadge(isLocal = true, sourceLanguage = "en")
            LanguageBadge(isLocal = false, sourceLanguage = "en", useLangIcon = false)
            LanguageBadge(isLocal = false, sourceLanguage = "vi")
        }
    }
}
