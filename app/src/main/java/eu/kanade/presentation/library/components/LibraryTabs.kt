package eu.kanade.presentation.library.components

// KMK -->
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import eu.kanade.presentation.category.visualName
import tachiyomi.domain.category.model.Category
import tachiyomi.presentation.core.components.KmkPillTabItem
import tachiyomi.presentation.core.components.KmkPillTabRow
// KMK <--

@Composable
internal fun LibraryTabs(
    categories: List<Category>,
    pagerState: PagerState,
    getItemCountForCategory: (Category) -> Int?,
    onTabItemClick: (Int) -> Unit,
    // KMK -->
    modifier: Modifier = Modifier,
    // KMK <--
) {
    val currentPageIndex = pagerState.currentPage.coerceAtMost(categories.lastIndex)
    // KMK -->
    Column(
        modifier = modifier.zIndex(2f),
    ) {
        KmkPillTabRow(
            tabs = categories.map { category ->
                KmkPillTabItem(
                    label = category.visualName,
                    badgeCount = getItemCountForCategory(category),
                )
            },
            selectedIndex = currentPageIndex,
            onTabSelected = onTabItemClick,
        )
    }
    // KMK <--
}
