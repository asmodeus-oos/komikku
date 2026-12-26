package eu.kanade.presentation.category.components

// KMK -->
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import sh.calvin.reorderable.ReorderableCollectionItemScope
import tachiyomi.domain.category.model.Category
import tachiyomi.i18n.MR
import tachiyomi.i18n.kmk.KMR
import tachiyomi.presentation.core.components.KmkCard
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkTheme

@Composable
fun ReorderableCollectionItemScope.CategoryListItem(
    category: Category,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    // KMK -->
    onHide: () -> Unit,
    // KMK <--
    modifier: Modifier = Modifier,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    KmkCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onRename)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.DragHandle,
                contentDescription = null,
                tint = kmk.textSecondary,
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .draggableHandle(),
            )
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (category.hidden) kmk.textTertiary else kmk.textPrimary,
                textDecoration = TextDecoration.LineThrough.takeIf { category.hidden },
                modifier = Modifier.weight(1f),
            )
            KmkCircleIconButton(
                onClick = onRename,
                size = 36.dp,
                containerColor = kmk.well,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(MR.strings.action_rename_category),
                    modifier = Modifier.size(18.dp),
                )
            }
            KmkCircleIconButton(
                onClick = onHide,
                size = 36.dp,
                containerColor = if (category.hidden) kmk.inkPill else kmk.well,
                contentColor = if (category.hidden) kmk.onInkPill else kmk.textPrimary,
            ) {
                Icon(
                    imageVector = if (category.hidden) {
                        Icons.Outlined.Visibility
                    } else {
                        Icons.Outlined.VisibilityOff
                    },
                    contentDescription = stringResource(KMR.strings.action_hide),
                    modifier = Modifier.size(18.dp),
                )
            }
            KmkCircleIconButton(
                onClick = onDelete,
                size = 36.dp,
                containerColor = kmk.well,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(MR.strings.action_delete),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
    // KMK <--
}
