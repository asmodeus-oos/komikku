package eu.kanade.presentation.library.components

// KMK -->
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import eu.kanade.presentation.category.visualName
import tachiyomi.domain.category.model.Category
import tachiyomi.presentation.core.components.KmkPillTabItem
import tachiyomi.presentation.core.components.KmkPillTabRow
import tachiyomi.presentation.core.theme.KmkTheme
// KMK <--

@Composable
internal fun LibraryTabs(
    categories: List<Category>,
    pagerState: PagerState,
    getItemCountForCategory: (Category) -> Int?,
    onTabItemClick: (Int) -> Unit,
) {
    val currentPageIndex = pagerState.currentPage.coerceAtMost(categories.lastIndex)
    // KMK -->
    Column(
        modifier = Modifier
            .background(KmkTheme.colors.canvas)
            .zIndex(2f),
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
