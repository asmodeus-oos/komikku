package eu.kanade.tachiyomi.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.spring
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.motion.LocalMotionReduced
import cafe.adriel.voyager.navigator.LocalNavigator
import eu.kanade.presentation.components.AppBar
import tachiyomi.presentation.core.components.material.Scaffold

object MotionPreviewScreen : Screen() {
    @Suppress("unused")
    private fun readResolve(): Any = MotionPreviewScreen

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current ?: return
        Scaffold(
            topBar = {
                AppBar(
                    title = "Motion preview",
                    navigateUp = { navigator.pop() },
                )
            },
        ) { contentPadding ->
            MotionPreviewContent(Modifier.padding(contentPadding).fillMaxSize())
        }
    }
}

@Composable
fun MotionPreviewContent(modifier: Modifier = Modifier) {
    var toggle by remember { mutableStateOf(false) }
    var slider by remember { mutableFloatStateOf(0.35f) }
    var dropdownIndex by remember { mutableIntStateOf(0) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var radio by remember { mutableIntStateOf(0) }
    var stepper by remember { mutableIntStateOf(5) }
    var segment by remember { mutableIntStateOf(1) }
    var progress by remember { mutableFloatStateOf(0.4f) }
    var tab by remember { mutableIntStateOf(1) }
    var dialogVisible by remember { mutableStateOf(false) }
    var sheetVisible by remember { mutableStateOf(false) }
    var onboardingStep by remember { mutableIntStateOf(0) }
    var listVisible by remember { mutableStateOf(true) }
    var sharedExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "Reduced motion: ${LocalMotionReduced.current}", style = MaterialTheme.typography.labelMedium)

        PreviewBlock(title = "Toggle") {
            MotionToggle(checked = toggle, onCheckedChange = { toggle = it })
        }
        PreviewBlock(title = "Slider") {
            MotionSlider(value = slider, onValueChange = { slider = it })
        }
        PreviewBlock(title = "Dropdown") {
            MotionDropdown(
                label = "Option ${dropdownIndex + 1}",
                options = List(12) { "Item ${it + 1}" },
                selectedIndex = dropdownIndex,
                onSelect = { dropdownIndex = it },
            )
        }
        PreviewBlock(title = "Checkbox") {
            MotionCheckbox(checked = checked, onCheckedChange = { checked = it })
        }
        PreviewBlock(title = "Radio") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MotionRadioButton(selected = radio == 0, onClick = { radio = 0 })
                MotionRadioButton(selected = radio == 1, onClick = { radio = 1 })
            }
        }
        PreviewBlock(title = "Stepper") {
            MotionStepper(value = stepper, onValueChange = { stepper = it }, range = 0..10)
        }
        PreviewBlock(title = "Segmented control") {
            MotionSegmentedControl(
                options = listOf("One", "Two", "Three"),
                selectedIndex = segment,
                onSelect = { segment = it },
            )
        }
        PreviewBlock(title = "Linear progress") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MotionLinearProgress(progress = progress)
                MotionButton(onClick = { progress = if (progress >= 1f) 0f else 1f }) {
                    Text("Toggle complete", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
        PreviewBlock(title = "Indeterminate progress") {
            MotionIndeterminateProgress()
        }
        PreviewBlock(title = "Tabs") {
            MotionTabRow(tabs = listOf("Library", "Updates", "Browse", "More"), selectedIndex = tab, onSelect = { tab = it })
        }
        PreviewBlock(title = "Button") {
            MotionButton(onClick = {}) { Text("Press me", color = MaterialTheme.colorScheme.onPrimary) }
        }
        PreviewBlock(title = "Card") {
            MotionCard(onClick = {}) {
                Text("Card content", modifier = Modifier.padding(16.dp))
            }
        }
        PreviewBlock(title = "Dialog") {
            MotionButton(onClick = { dialogVisible = true }) { Text("Show dialog", color = MaterialTheme.colorScheme.onPrimary) }
            MotionDialog(visible = dialogVisible, onDismissRequest = { dialogVisible = false }) {
                Text("Dialog content")
            }
        }
        PreviewBlock(title = "Bottom sheet") {
            MotionButton(onClick = { sheetVisible = true }) { Text("Show sheet", color = MaterialTheme.colorScheme.onPrimary) }
            MotionBottomSheet(visible = sheetVisible, onDismissRequest = { sheetVisible = false }) {
                Text("Sheet content", modifier = Modifier.padding(16.dp))
            }
        }
        PreviewBlock(title = "Reader pager") {
            MotionReaderPager(pageCount = 3, initialPage = 0) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(MotionTokens.RadiusMd)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Page ${page + 1}")
                }
            }
        }
        PreviewBlock(title = "Onboarding") {
            MotionOnboardingPager(stepCount = 3, currentStep = onboardingStep, onStepChange = { onboardingStep = it }) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(MotionTokens.RadiusMd)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Step ${page + 1}")
                }
            }
        }
        PreviewBlock(title = "Staggered enter") {
            MotionStaggeredEnter(itemCount = 5) { index ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(MotionTokens.RadiusSm))
                        .padding(12.dp),
                ) {
                    Text("Item ${index + 1}")
                }
            }
        }
        PreviewBlock(title = "List item removal") {
            MotionButton(onClick = { listVisible = !listVisible }) { Text("Toggle item", color = MaterialTheme.colorScheme.onPrimary) }
            MotionAnimatedListItem(visible = listVisible) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(MotionTokens.RadiusSm))
                        .padding(12.dp),
                ) {
                    Text("Removable item")
                }
            }
        }
        PreviewBlock(title = "Shared element") {
            MotionSharedCoverDemo(expanded = sharedExpanded, onToggle = { sharedExpanded = !sharedExpanded })
        }
    }
}

@Composable
private fun PreviewBlock(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        content()
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MotionSharedCoverDemo(expanded: Boolean, onToggle: () -> Unit) {
    SharedTransitionLayout(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        Box(modifier = Modifier.fillMaxSize().clickable(onClick = onToggle)) {
            androidx.compose.animation.AnimatedContent(targetState = expanded, label = "sharedCover") { isExpanded ->
                if (isExpanded) {
                    Box(
                        modifier = this@SharedTransitionLayout.run {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(key = "cover"),
                                animatedVisibilityScope = this@AnimatedContent,
                                boundsTransform = { _, _ -> spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow) },
                            )
                                .size(96.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusMd))
                        },
                    )
                } else {
                    Box(
                        modifier = this@SharedTransitionLayout.run {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(key = "cover"),
                                animatedVisibilityScope = this@AnimatedContent,
                                boundsTransform = { _, _ -> spring(MotionTokens.DampingPanel, MotionTokens.StiffnessMediumLow) },
                            )
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(MotionTokens.RadiusSm))
                        },
                    )
                }
            }
        }
    }
}
