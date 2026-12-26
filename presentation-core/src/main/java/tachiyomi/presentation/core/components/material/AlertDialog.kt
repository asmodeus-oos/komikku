package tachiyomi.presentation.core.components.material

// KMK -->
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun AlertDialogContent(
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
) {
    AlertDialogContent(
        modifier = modifier,
        icon = icon,
        title = title,
        content = {
            Column {
                CompositionLocalProvider(
                    // KMK -->
                    LocalContentColor provides KmkTheme.colors.textSecondary,
                    // KMK <--
                ) {
                    val textStyle = MaterialTheme.typography.bodyMedium
                    ProvideTextStyle(textStyle) {
                        Box(
                            Modifier
                                .weight(weight = 1f, fill = false)
                                .padding(horizontal = DialogPadding)
                                .padding(TextPadding)
                                .align(Alignment.Start),
                        ) {
                            text()
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(
                            start = DialogPadding,
                            end = DialogPadding,
                            bottom = DialogPadding,
                        )
                        .align(Alignment.End),
                ) {
                    CompositionLocalProvider(
                        // KMK -->
                        LocalContentColor provides KmkTheme.colors.textPrimary,
                        // KMK <--
                    ) {
                        val textStyle = MaterialTheme.typography.labelLarge
                        ProvideTextStyle(value = textStyle, content = buttons)
                    }
                }
            }
        },
    )
}

@Composable
fun AlertDialogContent(
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    // KMK -->
    Surface(
        modifier = modifier
            .sizeIn(minWidth = MinWidth, maxWidth = MaxWidth),
        shape = RoundedCornerShape(KmkRadii.Dialog),
        color = KmkTheme.colors.cardElevated,
        contentColor = KmkTheme.colors.textPrimary,
        border = KmkTheme.strongBorderStroke,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column {
            if (icon != null || title != null) {
                Column(
                    modifier = Modifier
                        .padding(
                            start = DialogPadding,
                            top = DialogPadding,
                            end = DialogPadding,
                        )
                        .fillMaxWidth(),
                ) {
                    icon?.let {
                        CompositionLocalProvider(
                            LocalContentColor provides KmkTheme.colors.accent,
                        ) {
                            Box(
                                Modifier
                                    .padding(IconPadding)
                                    .align(Alignment.CenterHorizontally),
                            ) {
                                icon()
                            }
                        }
                    }
                    title?.let {
                        CompositionLocalProvider(
                            LocalContentColor provides KmkTheme.colors.textPrimary,
                        ) {
                            val textStyle = MaterialTheme.typography.headlineSmall
                            ProvideTextStyle(textStyle) {
                                Box(
                                    // Align the title to the center when an icon is present.
                                    Modifier
                                        .padding(TitlePadding)
                                        .align(
                                            if (icon == null) {
                                                Alignment.Start
                                            } else {
                                                Alignment.CenterHorizontally
                                            },
                                        ),
                                ) {
                                    title()
                                }
                            }
                        }
                    }
                }
            }
            content?.invoke(this)
        }
    }
    // KMK <--
}

// Paddings for each of the dialog's parts.
private val DialogPadding = 24.dp
private val IconPadding = PaddingValues(bottom = 16.dp)
private val TitlePadding = PaddingValues(bottom = 16.dp)
private val TextPadding = PaddingValues(bottom = 24.dp)

private val MinWidth = 280.dp
private val MaxWidth = 560.dp
