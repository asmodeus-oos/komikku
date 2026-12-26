package eu.kanade.presentation.components

// KMK -->
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.hazeEffect
import kotlinx.collections.immutable.ImmutableList
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.KmkCircleIconButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.KmkRadii
import tachiyomi.presentation.core.theme.KmkTheme
import tachiyomi.presentation.core.theme.LocalTopBarHazeState
import tachiyomi.presentation.core.theme.kmkActionModeHazeStyle
import tachiyomi.presentation.core.theme.kmkTopBarHazeStyle
import tachiyomi.presentation.core.util.clearFocusOnSoftKeyboardHide
import tachiyomi.presentation.core.util.runOnEnterKeyPressed
import tachiyomi.presentation.core.util.secondaryItemAlpha
import tachiyomi.presentation.core.util.showSoftKeyboard

const val SEARCH_DEBOUNCE_MILLIS = 250L

@Composable
fun AppBar(
    title: String?,

    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    // Text
    subtitle: String? = null,
    // Up button
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    // Menu
    actions: @Composable RowScope.() -> Unit = {},
    // Action mode
    actionModeCounter: Int = 0,
    onCancelActionMode: () -> Unit = {},
    actionModeActions: @Composable RowScope.() -> Unit = {},

    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val isActionMode by remember(actionModeCounter) {
        derivedStateOf { actionModeCounter > 0 }
    }

    AppBar(
        modifier = modifier,
        backgroundColor = backgroundColor,
        titleContent = {
            if (isActionMode) {
                // KMK -->
                val kmk = KmkTheme.colors
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(KmkRadii.Pill))
                            .background(kmk.accentSoft)
                            .border(KmkTheme.accentBorderStroke(1.dp), RoundedCornerShape(KmkRadii.Pill))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = actionModeCounter.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = kmk.accent,
                            maxLines = 1,
                        )
                    }
                }
                // KMK <--
            } else {
                AppBarTitle(title, subtitle = subtitle)
            }
        },
        navigateUp = navigateUp,
        navigationIcon = navigationIcon,
        actions = {
            if (isActionMode) {
                actionModeActions()
            } else {
                actions()
            }
        },
        isActionMode = isActionMode,
        onCancelActionMode = onCancelActionMode,
        scrollBehavior = scrollBehavior,
    )
}

@Composable
fun AppBar(
    // Title
    titleContent: @Composable () -> Unit,

    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    // Up button
    navigateUp: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    // Menu
    actions: @Composable RowScope.() -> Unit = {},
    // Action mode
    isActionMode: Boolean = false,
    onCancelActionMode: () -> Unit = {},

    // KMK -->
    goHome: (() -> Boolean?)? = null,
    overlayOverHero: Boolean = false,
    // KMK <--

    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    // KMK -->
    val kmk = KmkTheme.colors
    val topBarHazeState = LocalTopBarHazeState.current
    val useHaze = backgroundColor == null && topBarHazeState != null
    val hazeStyle = remember(kmk, isActionMode) {
        if (isActionMode) kmkActionModeHazeStyle(kmk) else kmkTopBarHazeStyle(kmk)
    }
    val containerColor = when {
        useHaze -> Color.Transparent
        backgroundColor != null -> backgroundColor
        isActionMode -> kmk.cardElevated
        else -> kmk.canvas
    }
    val contentColor = when {
        overlayOverHero -> Color.White
        else -> kmk.textPrimary
    }
    val buttonContainer = when {
        isActionMode -> kmk.accentSoft
        overlayOverHero -> Color(0xFF101014).copy(alpha = 0.44f)
        useHaze -> kmk.card.copy(alpha = if (kmk.isDark) 0.72f else 0.84f)
        else -> kmk.card
    }
    val buttonContentColor = if (isActionMode) kmk.accent else contentColor
    val buttonBorder = when {
        isActionMode -> KmkTheme.accentBorderStroke(1.dp)
        overlayOverHero -> BorderStroke(0.5.dp, Color.White.copy(alpha = 0.28f))
        else -> KmkTheme.borderStroke
    }
    Column(
        modifier = modifier
            .then(
                if (useHaze) {
                    Modifier.hazeEffect(state = topBarHazeState, style = hazeStyle) {
                        inputScale = HazeInputScale.Fixed(0.5f)
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        // KMK <--
        TopAppBar(
            navigationIcon = {
                if (isActionMode) {
                    // KMK -->
                    KmkCircleIconButton(
                        onClick = onCancelActionMode,
                        containerColor = buttonContainer,
                        contentColor = buttonContentColor,
                        border = buttonBorder,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(MR.strings.action_cancel),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    // KMK <--
                } else {
                    // KMK -->
                    Row {
                        navigateUp?.let {
                            KmkCircleIconButton(
                                onClick = it,
                                containerColor = buttonContainer,
                                contentColor = contentColor,
                                border = buttonBorder,
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                            ) {
                                UpIcon(
                                    navigationIcon = navigationIcon,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        goHome?.let {
                            KmkCircleIconButton(
                                onClick = { it.invoke() },
                                containerColor = buttonContainer,
                                contentColor = contentColor,
                                border = buttonBorder,
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp),
                            ) {
                                UpIcon(
                                    navigationIcon = Icons.Filled.Home,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    // KMK <--
                }
            },
            title = titleContent,
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                // KMK -->
                containerColor = containerColor,
                scrolledContainerColor = containerColor,
                navigationIconContentColor = contentColor,
                titleContentColor = contentColor,
                actionIconContentColor = contentColor,
                // KMK <--
            ),
            scrollBehavior = scrollBehavior,
        )
        // KMK -->
        if (useHaze || isActionMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        if (isActionMode) {
                            kmk.accent.copy(alpha = 0.45f)
                        } else {
                            kmk.border.copy(alpha = 0.45f)
                        },
                    ),
            )
        }
        // KMK <--
    }
}

@Composable
fun AppBarTitle(
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(modifier = modifier) {
        title?.let {
            Text(
                text = it,
                // KMK -->
                style = MaterialTheme.typography.titleLarge,
                // KMK <--
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        subtitle?.let {
            Text(
                text = it,
                // KMK -->
                style = MaterialTheme.typography.bodySmall,
                color = KmkTheme.colors.textSecondary,
                // KMK <--
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.basicMarquee(
                    repeatDelayMillis = 2_000,
                ),
            )
        }
    }
}

@Composable
fun AppBarActions(
    actions: ImmutableList<AppBar.AppBarAction>,
) {
    var showMenu by remember { mutableStateOf(false) }
    // KMK -->
    val kmk = KmkTheme.colors
    // KMK <--

    actions.filterIsInstance<AppBar.Action>().map {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                PlainTooltip(
                    // KMK -->
                    containerColor = kmk.inkPill,
                    contentColor = kmk.onInkPill,
                    shape = RoundedCornerShape(KmkRadii.TileInner),
                    // KMK <--
                ) {
                    Text(it.title)
                }
            },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            // KMK -->
            KmkCircleIconButton(
                onClick = it.onClick,
                enabled = it.enabled,
                containerColor = kmk.card,
                contentColor = kmk.textPrimary,
                border = KmkTheme.borderStroke,
                modifier = Modifier.padding(end = 6.dp),
            ) {
                Icon(
                    imageVector = it.icon,
                    tint = it.iconTint ?: LocalContentColor.current,
                    contentDescription = it.title,
                    modifier = Modifier.size(20.dp),
                )
            }
            // KMK <--
        }
    }

    // KMK -->
    actions.filterIsInstance<AppBar.ActionCompose>().map {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                PlainTooltip(
                    containerColor = kmk.inkPill,
                    contentColor = kmk.onInkPill,
                    shape = RoundedCornerShape(KmkRadii.TileInner),
                ) {
                    Text(it.title)
                }
            },
            state = rememberTooltipState(),
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                it.content()
            }
        }
    }
    // KMK <--

    val overflowActions = actions.filterIsInstance<AppBar.OverflowAction>()
    if (overflowActions.isNotEmpty()) {
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = {
                PlainTooltip(
                    // KMK -->
                    containerColor = kmk.inkPill,
                    contentColor = kmk.onInkPill,
                    shape = RoundedCornerShape(KmkRadii.TileInner),
                    // KMK <--
                ) {
                    Text(stringResource(MR.strings.action_menu_overflow_description))
                }
            },
            state = rememberTooltipState(),
            focusable = false,
        ) {
            // KMK -->
            KmkCircleIconButton(
                onClick = { showMenu = !showMenu },
                containerColor = kmk.card,
                contentColor = kmk.textPrimary,
                border = KmkTheme.borderStroke,
                modifier = Modifier.padding(end = 10.dp),
            ) {
                Icon(
                    Icons.Outlined.MoreVert,
                    contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                    modifier = Modifier.size(20.dp),
                )
            }
            // KMK <--
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
        ) {
            overflowActions.map {
                DropdownMenuItem(
                    onClick = {
                        it.onClick()
                        showMenu = false
                    },
                    text = { Text(it.title, fontWeight = FontWeight.Medium) },
                )
            }
        }
    }
}

/**
 * @param searchEnabled Set to false if you don't want to show search action.
 * @param searchQuery If null, use normal toolbar.
 * @param placeholderText If null, [MR.strings.action_search_hint] is used.
 */
@Composable
fun SearchToolbar(
    searchQuery: String?,
    onChangeSearchQuery: (String?) -> Unit,
    modifier: Modifier = Modifier,
    titleContent: @Composable () -> Unit = {},
    navigateUp: (() -> Unit)? = null,
    searchEnabled: Boolean = true,
    placeholderText: String? = null,
    onSearch: (String) -> Unit = {},
    onClickCloseSearch: () -> Unit = { onChangeSearchQuery(null) },
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val focusRequester = remember { FocusRequester() }
    // KMK -->
    // Komikku's helper also ignores late echoes of what this field sent, so a screen model catching up
    // late can't overwrite what the user typed in the meantime (see SearchTextFieldState.kt)
    val searchFieldState = rememberSearchTextFieldState(
        query = searchQuery,
        onQueryChange = onChangeSearchQuery,
    )
    // KMK <--

    AppBar(
        modifier = modifier,
        titleContent = {
            if (searchQuery == null) return@AppBar titleContent()

            val keyboardController = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            // KMK -->
            val inputModeManager = LocalInputModeManager.current
            // KMK <--

            val searchAndClearFocus: () -> Unit = f@{
                val query = searchFieldState.text.toString()
                if (query.isBlank()) return@f
                // KMK -->
                // Make sure the latest text reached the caller before searching (the text collector
                // may send the same value again, which is harmless)
                if (query != searchQuery) onChangeSearchQuery(query)
                // KMK <--
                onSearch(query)
                focusManager.clearFocus()
                keyboardController?.hide()
                // KMK -->
                // Only a hardware Enter (keyboard input mode) leaves focus on the back button after clearFocus,
                // which moveFocus avoids. In touch mode nothing is focused, so Next lands on this field and
                // re-opens the soft keyboard.
                if (inputModeManager.inputMode == InputMode.Keyboard) {
                    // KMK <--
                    focusManager.moveFocus(FocusDirection.Next)
                    // KMK -->
                }
                // KMK <--
            }

            // KMK -->
            val kmk = KmkTheme.colors
            val pillShape = RoundedCornerShape(KmkRadii.Pill)
            BasicTextField(
                state = searchFieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .height(44.dp)
                    .clip(pillShape)
                    .background(kmk.card)
                    .border(KmkTheme.borderStroke, pillShape)
                    .padding(horizontal = 16.dp)
                    .focusRequester(focusRequester)
                    .runOnEnterKeyPressed(action = searchAndClearFocus)
                    .showSoftKeyboard(remember { searchQuery.isEmpty() })
                    .clearFocusOnSoftKeyboardHide(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = kmk.textPrimary,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { searchAndClearFocus() },
                lineLimits = TextFieldLineLimits.SingleLine,
                cursorBrush = SolidColor(kmk.accent),
                interactionSource = interactionSource,
                decorator = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (searchFieldState.text.isEmpty()) {
                            Text(
                                text = placeholderText ?: stringResource(MR.strings.action_search_hint),
                                color = kmk.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            // KMK <--
        },
        navigateUp = if (searchQuery == null) navigateUp else onClickCloseSearch,
        actions = {
            key("search") {
                // KMK -->
                // val onClick = { onChangeSearchQuery("") }
                val onClick = {
                    // Clear the field right away instead of waiting for the query to come back
                    searchFieldState.clearText()
                    onChangeSearchQuery("")
                }
                // KMK <--

                if (!searchEnabled) {
                    // Don't show search action
                } else if (searchQuery == null) {
                    TooltipBox(
                        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = {
                            PlainTooltip(
                                // KMK -->
                                containerColor = KmkTheme.colors.inkPill,
                                contentColor = KmkTheme.colors.onInkPill,
                                shape = RoundedCornerShape(KmkRadii.TileInner),
                                // KMK <--
                            ) {
                                Text(stringResource(MR.strings.action_search))
                            }
                        },
                        state = rememberTooltipState(),
                        focusable = false,
                    ) {
                        // KMK -->
                        KmkCircleIconButton(
                            onClick = onClick,
                            modifier = Modifier.padding(end = 6.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = stringResource(MR.strings.action_search),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        // KMK <--
                    }
                    // KMK -->
                    // } else if (searchQuery.isNotEmpty()) {
                } else if (searchFieldState.text.isNotEmpty()) {
                    // KMK <--
                    TooltipBox(
                        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                        tooltip = {
                            PlainTooltip(
                                // KMK -->
                                containerColor = KmkTheme.colors.inkPill,
                                contentColor = KmkTheme.colors.onInkPill,
                                shape = RoundedCornerShape(KmkRadii.TileInner),
                                // KMK <--
                            ) {
                                Text(stringResource(MR.strings.action_reset))
                            }
                        },
                        state = rememberTooltipState(),
                        focusable = false,
                    ) {
                        // KMK -->
                        KmkCircleIconButton(
                            onClick = {
                                searchFieldState.clearText()
                                onClick()
                                focusRequester.requestFocus()
                            },
                            modifier = Modifier.padding(end = 6.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = stringResource(MR.strings.action_reset),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        // KMK <--
                    }
                }
            }

            key("actions") { actions() }
        },
        isActionMode = false,
        scrollBehavior = scrollBehavior,
    )
}

@Composable
fun UpIcon(
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
) {
    val icon = navigationIcon
        ?: Icons.AutoMirrored.Outlined.ArrowBack
    Icon(
        imageVector = icon,
        contentDescription = stringResource(MR.strings.action_bar_up_description),
        modifier = modifier,
    )
}

sealed interface AppBar {
    sealed interface AppBarAction

    data class Action(
        val title: String,
        val icon: ImageVector,
        val iconTint: Color? = null,
        val onClick: () -> Unit,
        val enabled: Boolean = true,
    ) : AppBarAction

    // KMK -->
    data class ActionCompose(
        val title: String,
        val content: @Composable () -> Unit,
    ) : AppBarAction
    // KMK <--

    data class OverflowAction(
        val title: String,
        val onClick: () -> Unit,
    ) : AppBarAction
}
