package eu.kanade.presentation.browse.components

// KMK -->
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.source.model.installedExtension
import eu.kanade.tachiyomi.util.system.LocaleHelper
import tachiyomi.domain.source.model.Source
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.icons.FlagEmoji
import tachiyomi.presentation.core.theme.KmkShapeTokens
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun BaseSourceItem(
    source: Source,
    modifier: Modifier = Modifier,
    showLanguageInContent: Boolean = true,
    onClickItem: () -> Unit = {},
    onLongClickItem: () -> Unit = {},
    icon: @Composable RowScope.(Source) -> Unit = defaultIcon,
    action: @Composable RowScope.(Source) -> Unit = {},
    content: @Composable RowScope.(Source, String?, /* KMK --> */ String /* KMK <-- */) -> Unit = defaultContent,
) {
    val sourceLangString = LocaleHelper.getSourceDisplayName(source.lang, LocalContext.current).takeIf {
        showLanguageInContent
    }
    BaseBrowseItem(
        modifier = modifier,
        onClickItem = onClickItem,
        onLongClickItem = onLongClickItem,
        icon = { icon.invoke(this, source) },
        action = { action.invoke(this, source) },
        content = { content.invoke(this, source, sourceLangString, /* KMK --> */ source.lang /* KMK <-- */) },
    )
}

private val defaultIcon: @Composable RowScope.(Source) -> Unit = { source ->
    // KMK -->
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(KmkShapeTokens.CoverSmall)
            .background(KmkTheme.colors.well)
            .border(KmkTheme.borderStroke, KmkShapeTokens.CoverSmall)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        SourceIcon(source = source)
    }
    // KMK <--
}

private val defaultContent: @Composable RowScope.(
    Source,
    String?,
    // KMK -->
    String,
    // KMK <--
) -> Unit = { source, sourceLangString, /* KMK --> */ lang /* KMK <-- */ ->
    // KMK -->
    Column(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = source.name +
                (
                    source.installedExtension?.let { extension ->
                        " (${extension.name})".takeIf { extension.name != source.name }
                    } ?: ""
                    ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = KmkTheme.colors.textPrimary,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleSmall,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (sourceLangString != null) {
                Text(
                    text = FlagEmoji.getEmojiLangFlag(lang) + " " + sourceLangString,
                    color = KmkTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            if (source.installedExtension?.isNsfw == true) {
                Text(
                    text = stringResource(MR.strings.ext_nsfw_short).uppercase(),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .clip(KmkShapeTokens.Pill)
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 7.dp, vertical = 1.dp),
                )
            }
        }
    }
    // KMK <--
}
