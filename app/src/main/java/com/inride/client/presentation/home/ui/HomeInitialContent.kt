package com.inride.client.presentation.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Divider
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import com.inride.client.presentation.theme.noRippleClickable
import com.inride.client.core.util.singleClick
import com.inride.client.core.util.singleNoRippleClick
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.domain.models.hometab.Datum
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.components.PoppinsText
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// ─── Data classes ────────────────────────────────────────────

/**
 * UI state for the Where-To bottom sheet.
 * slideOffset: 0.0 = collapsed, 1.0 = fully expanded
 */
data class WhereToUiState(
    val slideOffset: Float = 0f,
    val sourceText: String = "",
    val destinationText: String = "",
    val sourceHint: String = "",
    val destinationHint: String = "",
    val currentLocationLabel: String = "",
    val isScheduleVisible: Boolean = true,
    val scheduleText: String = "",
    val isSearching: Boolean = false,
    val tabs: List<Datum> = emptyList(),
    val selectedTabIndex: Int = 0,
    val isLoading: Boolean = true,
    
    // Independent search results for source and destination
    val sourceSearchResults: List<SearchResultItem> = emptyList(),
    val destinationSearchResults: List<SearchResultItem> = emptyList(),
    /** Set to true to request keyboard focus on the destination field (auto-reset after focus). */
    val requestDestinationFocus: Boolean = false,
    /** Set to true to request keyboard focus on the source field (auto-reset after focus). */
    val requestSourceFocus: Boolean = false,
    /** Show "Current Location" item in list — only when source field is cleared. */
    val showCurrentLocation: Boolean = false,
    /** Set to true to select all text in destination field (e.g. when returning from edit). */
    val selectAllDestination: Boolean = false,
    /** Set to true to select all text in source field (e.g. when returning from edit). */
    val selectAllSource: Boolean = false,
    val isSourceFocused: Boolean = false,
    val isDestinationFocused: Boolean = false,
    /** True if the user has explicitly typed in the source field since it gained focus. */
    val sourceHasTyped: Boolean = false,
    /** True if the user has explicitly typed in the destination field since it gained focus. */
    val destinationHasTyped: Boolean = false,
    /** True when the start search field is active context. */
    val isStartSearchActive: Boolean = false,
    /** True when the destination search field is active context. */
    val isDestinationSearchActive: Boolean = false,
    /** True when search results for start field are being actively generated/typed. */
    val isStartSearchInProgress: Boolean = false,
    /** True when search results for destination field are being actively generated/typed. */
    val isDestinationSearchInProgress: Boolean = false,
    /**
     * True during a programmatic swap operation to prevent triggering search or clearing models.
     * Reset to false after the UI has consumed the update.
     */
    val isProgrammaticSwapUpdate: Boolean = false,
    /**
     * True when the pickup field is displaying the default "Current Location" label
     * (either the string resource or the reverse-geocoded address for the current GPS fix).
     * Set to false as soon as the user selects a real pickup from search results / tabs / map.
     * Reset to true when the user taps "Current Location" in the list or clears the field.
     * Used to auto-clear the pickup field on focus so the user can type immediately.
     */
    val isPickupUsingCurrentLocation: Boolean = true
)

/**
 * A search result item for inline display in Compose list.
 */
data class SearchResultItem(
    val placeId: String = "",
    val primaryText: String = "",
     val secondaryText: String = "",
    val sourceType: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

/**
 * Callbacks from the Where-To bottom sheet.
 */
data class HomeInitialCallbacks(
    val onWhereToClick: () -> Unit = {},
    val onScheduleClick: () -> Unit = {},
    val onBackClick: () -> Unit = {},
    val onSourceTextChanged: (String) -> Unit = {},
    val onDestinationTextChanged: (String) -> Unit = {},
    val onSourceFocused: () -> Unit = {},
    /** Called when the source/pickup field loses focus. Used to restore "Current Location" label if field is blank. */
    val onSourceFocusLost: () -> Unit = {},
    val onDestinationFocused: () -> Unit = {},
    val onSourceClearClick: () -> Unit = {},
    val onDestinationClearClick: () -> Unit = {},
    val onSwapClick: () -> Unit = {},
    val onKeyboardDone: () -> Unit = {},
    val onTabSelected: (Int) -> Unit = {},
    val onItemClick: (com.inride.client.domain.models.hometab.List, String, Int) -> Unit = { _, _, _ -> },
    val onItemFavoriteClick: (com.inride.client.domain.models.hometab.List) -> Unit = {},
    val onSetOnMapClick: () -> Unit = {},
    val onCurrentLocationClick: () -> Unit = {},
    val onSearchResultClick: (SearchResultItem) -> Unit = {},
    /** Called when user taps the save icon on a search result to add it to saved places. */
    val onSearchResultSaveClick: (SearchResultItem) -> Unit = {},
    /** Called after destination focus request has been consumed to reset the flag. */
    val onDestinationFocusConsumed: () -> Unit = {},
    /** Called after source focus request has been consumed to reset the flag. */
    val onSourceFocusConsumed: () -> Unit = {},
    /** Called after selectAll on destination has been consumed to reset the flag. */
    val onSelectAllDestinationConsumed: () -> Unit = {},
    /** Called after selectAll on source has been consumed to reset the flag. */
    val onSelectAllSourceConsumed: () -> Unit = {}
)


@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun WhereToCard(
    state: WhereToUiState,
    callbacks: HomeInitialCallbacks,
    tabContent: @Composable (tabIndex: Int, datum: Datum) -> Unit,
    modifier: Modifier = Modifier
) {
    val offset = state.slideOffset
    val density = LocalDensity.current

    // FocusRequesters for auto-focusing fields when sheet expands
    val destinationFocusRequester = remember { FocusRequester() }
    val sourceFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-focus logic when requestDestinationFocus or requestSourceFocus is set.
    LaunchedEffect(state.requestDestinationFocus, state.requestSourceFocus) {
        val focusRequester = when {
            state.requestDestinationFocus -> destinationFocusRequester
            state.requestSourceFocus -> sourceFocusRequester
            else -> null
        }

        if (focusRequester != null) {
            val label = if (state.requestDestinationFocus) "destination" else "source"
            android.util.Log.i("WhereToCard", "LaunchedEffect: Focus request triggered for $label")
            var focused = false
            
            for (attempt in 0..3) {
                if (attempt > 0) kotlinx.coroutines.delay(100L * attempt)
                try {
                    focusRequester.requestFocus()
                    focused = true
                    android.util.Log.d("WhereToCard", "Focus granted to $label on attempt $attempt")
                    break
                } catch (e: Exception) {
                    android.util.Log.w("WhereToCard", "Focus request failed for $label on attempt $attempt: ${e.message}")
                }
            }
            if (!focused) {
                kotlinx.coroutines.delay(500L)
                try { 
                    focusRequester.requestFocus() 
                    android.util.Log.d("WhereToCard", "Focus granted to $label on final fallback")
                } catch (_: Exception) {
                    android.util.Log.e("WhereToCard", "Focus request failed for $label finally")
                }
            }
            
            kotlinx.coroutines.delay(100L)
            keyboardController?.show()
            android.util.Log.d("WhereToCard", "Keyboard show() called for $label")
            
            if (state.requestDestinationFocus) callbacks.onDestinationFocusConsumed()
            else callbacks.onSourceFocusConsumed()
        }
    }



    // Collapsed "Where To?" bar: fades out faster (done by 0.6)
    val collapsedAlpha = (1f - (offset / 0.4f)).coerceIn(0f, 1f)

    // Expanded "Set Destination": starts at 0.4, fully visible by 0.8 — faster fade in
    val expandedProgress = ((offset - 0.4f) / 0.4f).coerceIn(0f, 1f)

    // Slide down from above the card — faster approach
    val expandedSlideDown = (1f - offset) * -500f

    // Rounded corners only when collapsed
    val cornerRadius = ((1f - offset) * 16f).coerceIn(0f, 16f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(topStart = cornerRadius.dp, topEnd = cornerRadius.dp)
            )
            .background(
                Color.White,
                RoundedCornerShape(topStart = cornerRadius.dp, topEnd = cornerRadius.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Layout(
                content = {
                    // Index 0: Collapsed Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(collapsedAlpha)
                    ) {
                        // Drag handle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(5.dp)
                                    .background(Color(0xFFDDDDDD), RoundedCornerShape(3.dp))
                            )
                        }

                        // "Where To?" bar
                        CollapsedWhereToBar(
                            scheduleText = state.scheduleText,
                            isScheduleVisible = state.isScheduleVisible,
                            onWhereToClick = callbacks.onWhereToClick,
                            onScheduleClick = callbacks.onScheduleClick
                        )
                    }

                    // Index 1: Expanded Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(expandedProgress)
                            .background(Color.White)
                            .noRippleClickable { }
                    ) {
                        ExpandedSearchPanel(
                            state = state,
                            callbacks = callbacks,
                            destinationFocusRequester = destinationFocusRequester,
                            sourceFocusRequester = sourceFocusRequester
                        )
                    }
                }
            ) { measurables, constraints ->
                val collapsedPlaceable = measurables[0].measure(constraints)
                val expandedPlaceable = measurables[1].measure(constraints)

                // Height transitions from collapsed to expanded — starts at 0.4, done by 0.8
                val heightProgress = ((offset - 0.4f) / 0.4f).coerceIn(0f, 1f)
                val currentHeight = (collapsedPlaceable.height +
                        (expandedPlaceable.height - collapsedPlaceable.height) * heightProgress).toInt()

                layout(constraints.maxWidth, currentHeight) {
                    collapsedPlaceable.placeRelative(0, 0)

                    val expandedY = (expandedSlideDown * density.density).toInt()
                    expandedPlaceable.placeRelative(0, expandedY)
                }
            }
            
            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color.White)) {
                
                val activeResults = if (state.isSourceFocused) state.sourceSearchResults else state.destinationSearchResults
                val showSearchResults = remember(activeResults, state.isSourceFocused, state) {
                    if (state.isSourceFocused) {
                        // Start field search logic: Active AND InProgress AND has results
                        state.isStartSearchActive && state.isStartSearchInProgress && state.sourceSearchResults.isNotEmpty()
                    } else {
                        // Destination field search logic: Active AND InProgress AND has results
                        state.isDestinationSearchActive && state.isDestinationSearchInProgress && state.destinationSearchResults.isNotEmpty()
                    }
                }
                val hasTyped = if (state.isSourceFocused) state.sourceHasTyped else state.destinationHasTyped
                val focusedText = if (state.isSourceFocused) state.sourceText else if (state.isDestinationFocused) state.destinationText else ""
                val hasMinChars = focusedText.trim().length >= 3
                val isFullyExpanded = state.slideOffset > 0.05f

                if (isFullyExpanded && hasMinChars && showSearchResults && (activeResults.isNotEmpty() || state.isLoading)) {
                    if (activeResults.isNotEmpty()) {
                        SearchResultSection(
                            searchResults = activeResults,
                            showCurrentLocation = state.showCurrentLocation,
                            slideOffset = state.slideOffset,
                            isSourceFocused = state.isSourceFocused,
                            isDestinationFocused = state.isDestinationFocused,
                            onSetOnMapClick = callbacks.onSetOnMapClick,
                            onCurrentLocationClick = callbacks.onCurrentLocationClick,
                            onSearchResultClick = callbacks.onSearchResultClick,
                            onSearchResultSaveClick = callbacks.onSearchResultSaveClick
                        )
                    } else {
                        ShimmerPlaceholder(modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    if (state.tabs.isNotEmpty()) {
                        HomeTabSection(
                            tabs = state.tabs,
                            selectedTabIndex = state.selectedTabIndex,
                            onTabSelected = callbacks.onTabSelected,
                            tabContent = tabContent,
                            isLoading = state.isLoading,
                            showCurrentLocation = state.showCurrentLocation
                        )
                    } else if (state.isLoading) {
                        ShimmerPlaceholder(modifier = Modifier.fillMaxWidth())
                    } else {
                        // Showing nothing if not loading and no tabs
                        Spacer(modifier = Modifier.fillMaxWidth().height(100.dp))
                    }
                }
            }
        }
    }
}

// ─── Collapsed Where To Bar ──────────────────────────────────

@Composable
private fun CollapsedWhereToBar(
    scheduleText: String,
    isScheduleVisible: Boolean,
    onWhereToClick: () -> Unit,
    onScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .padding(top = 6.dp, bottom = 4.dp)
            .height(50.dp)
            .border(1.5.dp, InRideColors.BlueLight, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onWhereToClick() }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Search icon
        Image(
                    painter = painterResource(R.drawable.search),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
         )

        Spacer(modifier = Modifier.width(8.dp))

        // "Where To?" text
        PoppinsText(
            text = stringResource(R.string.text_where_to_go),
            fontWeight = FontWeight.SemiBold,
            color = InRideColors.Black,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )

        // Schedule / Calendar button
        if (isScheduleVisible) {
            Box(
                modifier = Modifier
                    .clickable { onScheduleClick() }
                    .padding(4.dp)
            ) {
                if (scheduleText.isNotEmpty()) {
                    PoppinsText(
                        text = scheduleText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = InRideColors.DarkBlue
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.ic_calendar),
                        contentDescription = "Schedule",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ─── Expanded Search Panel ───────────────────────────────────

@Composable
private fun ExpandedSearchPanel(
    state: WhereToUiState,
    callbacks: HomeInitialCallbacks,
    destinationFocusRequester: FocusRequester,
    sourceFocusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Top bar: X button + title (schedule date/time or "Set Destination")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Close (X) button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { callbacks.onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.cross),
                    contentDescription = "Close",
                    modifier = Modifier.size(16.dp)
                )
            }

            // Title: show schedule date/time if active, otherwise "Set Destination"
            PoppinsText(
                text = state.scheduleText.ifEmpty {
                    stringResource(R.string.assigning_state_edit_text_hint)
                },
                fontSize = 18   .sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.Black,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 36.dp),
                textAlign = TextAlign.Center
            )
        }

        // Source + Destination input card
        SearchInputCard(
            sourceText = state.sourceText,
            destinationText = state.destinationText,
            currentLocationLabel = state.currentLocationLabel,
            onSourceTextChanged = callbacks.onSourceTextChanged,
            onDestinationTextChanged = callbacks.onDestinationTextChanged,
            onSourceFocused = callbacks.onSourceFocused,
            onSourceFocusLost = callbacks.onSourceFocusLost,
            onDestinationFocused = callbacks.onDestinationFocused,
            onSourceClearClick = callbacks.onSourceClearClick,
            onDestinationClearClick = callbacks.onDestinationClearClick,
            onSwapClick = callbacks.onSwapClick,
            onKeyboardDone = callbacks.onKeyboardDone,
            destinationFocusRequester = destinationFocusRequester,
            sourceFocusRequester = sourceFocusRequester,
            selectAllDestination = state.selectAllDestination,
            onSelectAllConsumed = callbacks.onSelectAllDestinationConsumed,
            selectAllSource = state.selectAllSource,
            onSelectAllSourceConsumed = callbacks.onSelectAllSourceConsumed,
            isProgrammaticSwapUpdate = state.isProgrammaticSwapUpdate
        )
    }
}

// ─── Search Input Card ───────────────────────────────────────

@Composable
private fun SearchInputCard(
    sourceText: String,
    destinationText: String,
    currentLocationLabel: String,
    onSourceTextChanged: (String) -> Unit,
    onDestinationTextChanged: (String) -> Unit,
    onSourceFocused: () -> Unit,
    onSourceFocusLost: () -> Unit = {},
    onDestinationFocused: () -> Unit,
    onSourceClearClick: () -> Unit,
    onDestinationClearClick: () -> Unit,
    onSwapClick: () -> Unit,
    onKeyboardDone: () -> Unit = {},
    destinationFocusRequester: FocusRequester = remember { FocusRequester() },
    sourceFocusRequester: FocusRequester = remember { FocusRequester() },
    selectAllDestination: Boolean = false,
    onSelectAllConsumed: () -> Unit = {},
    selectAllSource: Boolean = false,
    onSelectAllSourceConsumed: () -> Unit = {},
    isProgrammaticSwapUpdate: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .padding(bottom = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(12.dp), clip = false)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(1.5.dp, InRideColors.BlueLight, RoundedCornerShape(12.dp))
                .padding(vertical = 4.dp)
        ) {
            // Source row
            SearchInputRow(
                icon = R.drawable.search,
                text = if(sourceText.equals("Current Loctaion"))stringResource(R.string.current_location)else sourceText,
                hint = stringResource(R.string.enter_pickup),
                label = stringResource(R.string.start),
                isHintMode = sourceText.isEmpty(),
                onTextChanged = onSourceTextChanged,
                onFocused = onSourceFocused,
                onFocusLost = onSourceFocusLost,
                onClearClick = onSourceClearClick,
                onKeyboardDone = onKeyboardDone,
                focusRequester = sourceFocusRequester,
                selectAll = selectAllSource,
                onSelectAllConsumed = onSelectAllSourceConsumed,
                isProgrammaticUpdate = isProgrammaticSwapUpdate
            )

            // Divider between source and destination
            Divider(
                color = Color(0xFFE8E8E8),
                thickness = 0.7.dp
            )

            // Destination row
            SearchInputRow(
                icon = R.drawable.gray_search,
                text = destinationText,
                hint = stringResource(R.string.desitnation_hint),
                label = stringResource(R.string.destination),
                isHintMode = destinationText.isEmpty(),
                onTextChanged = onDestinationTextChanged,
                onFocused = onDestinationFocused,
                onClearClick = onDestinationClearClick,
                onKeyboardDone = onKeyboardDone,
                focusRequester = destinationFocusRequester,
                selectAll = selectAllDestination,
                onSelectAllConsumed = onSelectAllConsumed,
                isProgrammaticUpdate = isProgrammaticSwapUpdate
            )
        }

        // Swap button (positioned on the right, overlapping the divider)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White)
              //  .border(1.dp, InRideColors.BlueLight, CircleShape)
                .singleNoRippleClick { onSwapClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.switch_address),
                contentDescription = "Close",
                modifier = Modifier.size(28.dp)
            )

        }
    }
}

// ─── Visual Transformation for Truncation ────────────────────

private class TruncateTransformation(private val maxLength: Int) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (text.length <= maxLength) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val truncatedText = text.text.take(maxLength) + "..."
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= maxLength) return offset
                return maxLength + 3
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= maxLength) return offset
                return text.length
            }
        }
        return TransformedText(AnnotatedString(truncatedText), offsetMapping)
    }
}

// ─── Search Input Row ────────────────────────────────────────

@Composable
private fun SearchInputRow(
    icon: Int,
    text: String,
    hint: String,
    label: String,
    isHintMode: Boolean,
    onTextChanged: (String) -> Unit,
    onFocused: () -> Unit,
    onFocusLost: () -> Unit = {},
    onClearClick: () -> Unit,
    onKeyboardDone: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    selectAll: Boolean = false,
    onSelectAllConsumed: () -> Unit = {},
    isProgrammaticUpdate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val localFocusRequester = focusRequester ?: remember { FocusRequester() }
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    var isFocused by remember { mutableStateOf(false) }
    // Counter to trigger select-all
    var shouldSelectAllOnNextFocus by remember { mutableStateOf(false) }
    // Cross button only shows after user has actually typed something (not on programmatic text set)
    var userHasTyped by remember { mutableStateOf(false) }

    // Use TextFieldValue to manage cursor position — always place cursor at end
    // when text changes externally (swap, set-on-map, initial load)
    var textFieldValue by remember(text) {
        mutableStateOf(TextFieldValue(text = text, selection = TextRange(text.length)))
    }

    // Keep textFieldValue in sync when text changes from outside (recomposition)
    // IMPORTANT: Only overwrite local state if it's a significant change NOT caused by typing
    // (e.g. address swap, picking from map, or initial load). This prevents character drops
    // on devices with slightly slower state cycles (like some Motorola/OEM models).
    LaunchedEffect(isProgrammaticUpdate) {
        if (isProgrammaticUpdate) {
            userHasTyped = false
        }
    }

    LaunchedEffect(text) {
        if (textFieldValue.text != text) {
            // If the difference is just a trailing character we might have already captured locally,
            // don't overwrite yet to avoid race conditions.
            val isExternalUpdate = !userHasTyped || (text.length > textFieldValue.text.length + 1) || (text.length < textFieldValue.text.length - 1)
            
            if (isExternalUpdate) {
                userHasTyped = false  // Text changed externally — reset typing flag
                // If selectAll is active, maintain the full selection
                // If selectAll is requested via flag, maintain the full selection during recomposition
                if (shouldSelectAllOnNextFocus && text.isNotEmpty()) {
                    textFieldValue = TextFieldValue(text = text, selection = TextRange(0, text.length))
                } else {
                    textFieldValue = TextFieldValue(text = text, selection = TextRange(text.length))
                }
            }
        }
    }

    // Select all text when selectAll flag is set (e.g. returning from edit)
    LaunchedEffect(selectAll) {
        if (selectAll && text.isNotEmpty()) {
            shouldSelectAllOnNextFocus = true
            userHasTyped = false
            textFieldValue = TextFieldValue(
                text = text,
                selection = TextRange(0, text.length)
            )
            try { localFocusRequester.requestFocus() } catch (e: Exception) {}
            onSelectAllConsumed()
        }
    }

    // Select all text when field gains focus (e.g. tap)
    // Small delay ensures selection override survives the native tap handler's cursor positioning
    LaunchedEffect(isFocused) {
        if (isFocused && textFieldValue.text.isNotEmpty()){
             kotlinx.coroutines.delay(50)
             textFieldValue = textFieldValue.copy(
                 selection = TextRange(0, textFieldValue.text.length)
             )
        }
    }


    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(interactionSource = interactionSource, indication = null) {
                try { localFocusRequester.requestFocus() } catch (e: Exception) {}
                onFocused()
            }
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon — blue search when focused, grey search when unfocused
        Image(
            painter = painterResource(
                if (isFocused) R.drawable.search else R.drawable.gray_search
            ),
            contentDescription = null,
            modifier = Modifier
                .size(25.dp)
                .align(Alignment.CenterVertically)
                .padding( top = 10.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Text input area
        Column(modifier = Modifier.weight(1f)) {
            if (label.isNotEmpty()) {
                PoppinsText(
                    text = label,
                    fontSize = 10.sp,
                    color = if (isFocused) InRideColors.BlueLight else InRideColors.GreyText
                )
            }

            // Light blue selection highlight for selected text
            val selectionColors = androidx.compose.foundation.text.selection.TextSelectionColors(
                handleColor = InRideColors.DarkBlue,
                backgroundColor = Color(0xFFD0D4FF) // light blue selection
            )
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.foundation.text.selection.LocalTextSelectionColors provides selectionColors
            ) {
                BasicTextField(
                    value = textFieldValue,
                    onValueChange = { newValue ->
                        val textActuallyChanged = newValue.text != textFieldValue.text
                        shouldSelectAllOnNextFocus = false
                        
                        // PROGRAMMATIC SWAP PROTECTION:
                        // If we are in the middle of a programmatic swap, ignore these updates
                        // to avoid race conditions with model clearing or search triggering.
                        if (isProgrammaticUpdate) {
                            textFieldValue = newValue
                            return@BasicTextField
                        }

                        if (textActuallyChanged) {
                            userHasTyped = true    // Show cross only when keyboard key pressed
                        }
                        textFieldValue = newValue
                        if (textActuallyChanged) {
                            onTextChanged(newValue.text)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            android.util.Log.d("WhereToCard", "Keyboard DONE action triggered for '$label' (text='$text')")
                            onKeyboardDone()
                        }
                    ),
                    visualTransformation = if (!isFocused) TruncateTransformation(28) else VisualTransformation.None,
                    textStyle = TextStyle(
                        fontFamily = PoppinsFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(localFocusRequester)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                            if (focusState.isFocused) {
                                if (textFieldValue.text.isNotEmpty()) {
                                    // When receiving focus (on tap), select all text to allow easy editing
                                    textFieldValue = textFieldValue.copy(
                                        selection = TextRange(0, textFieldValue.text.length)
                                    )
                                }
                                onFocused()
                            } else {
                                userHasTyped = false
                                onFocusLost()
                            }
                        },
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (textFieldValue.text.isEmpty()) {
                                PoppinsText(
                                    text = hint,
                                    fontSize = 14.sp,
                                    color = Color(0xFFAAAAAA)
                                )
                            } else if (isHintMode) {
                                // Hint mode with text (e.g. Current Location)
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        // Right-side area: clear button to the left of the swap button
        Box(
            modifier = Modifier
                .width(74.dp)
                .align(Alignment.CenterVertically),
            contentAlignment = Alignment.CenterStart
        ) {
            // Clear button — visible only when user has actively typed
            if (textFieldValue.text.isNotEmpty() && isFocused && userHasTyped) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable {
                            textFieldValue = TextFieldValue(text = "", selection = TextRange(0))
                            onTextChanged("")
                            onClearClick()
                            userHasTyped = false
                            try { localFocusRequester.requestFocus() } catch (e: Exception) {}
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.small_cross),
                        contentDescription = "Clear",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ─── Search Result Section (inline) ─────────────────────────

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun SearchResultSection(
    searchResults: List<SearchResultItem>,
    showCurrentLocation: Boolean = false,
    slideOffset: Float = 0f,
    isSourceFocused: Boolean = false,
    isDestinationFocused: Boolean = false,
    onSetOnMapClick: () -> Unit,
    onCurrentLocationClick: () -> Unit = {},
    onSearchResultClick: (SearchResultItem) -> Unit,
    onSearchResultSaveClick: (SearchResultItem) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val searchListState = rememberLazyListState()
    val keyboardCtrl = LocalSoftwareKeyboardController.current

    // Reset scroll to top whenever search results change
    LaunchedEffect(searchResults) {
        searchListState.scrollToItem(0)
    }

    // Search mode: NEVER collapse the sheet via scroll.
    // Swipe-down at list top only hides the keyboard.
    val searchForwardConnection = remember(keyboardCtrl) {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                // At top + swiping down → hide keyboard, consume gesture (don't collapse sheet)
                if (available.y > 0 && !searchListState.canScrollBackward) {
                    keyboardCtrl?.hide()
                    return available
                }
                // Otherwise let the LazyColumn handle the scroll
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset,
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                // At top + flinging down → hide keyboard, consume fling
                if (available.y > 0 && !searchListState.canScrollBackward) {
                    keyboardCtrl?.hide()
                    return available
                }
                return androidx.compose.ui.unit.Velocity.Zero
            }

            override suspend fun onPostFling(
                consumed: androidx.compose.ui.unit.Velocity,
                available: androidx.compose.ui.unit.Velocity
            ): androidx.compose.ui.unit.Velocity {
                return androidx.compose.ui.unit.Velocity.Zero
            }
        }
    }
    LazyColumn(
        state = searchListState,
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(searchForwardConnection)
            .imePadding()
    ) {
        // "Search Result" header — centered
        item {
            PoppinsText(
                text = stringResource(R.string.search_results),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Divider(color = Color(0xFFF0F0F0), thickness = 1.dp)
        }

        // "Current Location" row when focus is on Start field
        if (showCurrentLocation) {
            item(key = "current_location_search") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onCurrentLocationClick() }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_current_location),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    PoppinsText(
                        text = stringResource(R.string.current_location),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )
                }
                Divider(
                    color = Color(0xFFF0F0F0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // "Set on Map" row (always visible in search results, only at full height above peek)
        if (slideOffset > 0.05f) {
            item {
                Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSetOnMapClick() }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_set_on_map),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                PoppinsText(
                    text = stringResource(R.string.set_on_map),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black
                )
            }
            Divider(
                color = Color(0xFFF0F0F0),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

        // Search result items
        itemsIndexed(searchResults) { _, result ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSearchResultClick(result) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_search_place),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
                Column(modifier = Modifier.weight(1f).padding(top = if (isRtl) 3.dp else 0.dp)) {
                    PoppinsText(
                        text = result.primaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
//                    if (result.secondaryText.isNotEmpty()) {
//                        PoppinsText(
//                            text = result.secondaryText,
//                            fontSize = 13.sp,
//                            color = Color(0xFF888888),
//                            maxLines = 1,
//                            overflow = TextOverflow.Ellipsis
//                        )
//                    }
                }
                // Save / bookmark icon — tap to open AddPlaceActivity
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .singleNoRippleClick { onSearchResultSaveClick(result) },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.new_saved_location),
                        contentDescription = stringResource(R.string.save),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Divider(
                color = Color(0xFFF0F0F0),
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

// ─── Tab Section ─────────────────────────────────────────────

@Composable
fun HomeTabSection(
    tabs: List<Datum>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabContent: @Composable (tabIndex: Int, datum: Datum) -> Unit,
    isLoading: Boolean,
    showCurrentLocation: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Keep internal state stable across recompositions — don't recreate on
    // selectedTabIndex change so animateDpAsState always has a previous value
    var currentTabIndex by remember { mutableStateOf(selectedTabIndex) }
    // Sync external selectedTabIndex changes without breaking animation
    LaunchedEffect(selectedTabIndex) {
        currentTabIndex = selectedTabIndex
    }

    // Track center + width with Animatable for reliable squeeze & stretch
    val indicatorCenter = remember { androidx.compose.animation.core.Animatable(0f) }
    val indicatorWidth = remember { androidx.compose.animation.core.Animatable(0f) }
    // Track previous tab index to detect actual tab changes
    var prevTabIndex by remember { mutableStateOf(currentTabIndex) }
    // Coroutine scope for concurrent animations
    val animScope = androidx.compose.runtime.rememberCoroutineScope()

    Column(modifier = modifier.fillMaxWidth().fillMaxSize()) {
        if (tabs.size > 1) {
            ScrollableTabRow(
                selectedTabIndex = currentTabIndex.coerceIn(0, tabs.size - 1),
                containerColor = Color.White,
                contentColor = InRideColors.Transparent,
                edgePadding = 0.dp,
                indicator = { tabPositions ->
                    if (currentTabIndex < tabPositions.size) {
                        val currentPos = tabPositions[currentTabIndex]
                        val targetCenterPx = with(LocalDensity.current) {
                            (currentPos.left + currentPos.width / 2).toPx()
                        }
                        val targetWidthPx = with(LocalDensity.current) {
                            currentPos.width.toPx()
                        }
                        val smallWidthPx = with(LocalDensity.current) { 6.dp.toPx() }

                        // Run squeeze & stretch animation whenever tab changes
                        LaunchedEffect(currentTabIndex) {
                            if (indicatorCenter.value == 0f) {
                                // First composition — snap to position
                                indicatorCenter.snapTo(targetCenterPx)
                                indicatorWidth.snapTo(targetWidthPx)
                                prevTabIndex = currentTabIndex
                            } else if (prevTabIndex != currentTabIndex) {
                                prevTabIndex = currentTabIndex
                                // Slide center to new tab
                                animScope.launch {
                                    indicatorCenter.animateTo(
                                        targetCenterPx,
                                        animationSpec = androidx.compose.animation.core.tween(
                                            durationMillis = 400,
                                            easing = androidx.compose.animation.core.FastOutSlowInEasing
                                        )
                                    )
                                }
                                // Squeeze then stretch width
                                animScope.launch {
                                    indicatorWidth.animateTo(
                                        smallWidthPx,
                                        animationSpec = androidx.compose.animation.core.tween(
                                            durationMillis = 180,
                                            easing = androidx.compose.animation.core.FastOutSlowInEasing
                                        )
                                    )
                                    indicatorWidth.animateTo(
                                        targetWidthPx,
                                        animationSpec = androidx.compose.animation.core.tween(
                                            durationMillis = 220,
                                            easing = androidx.compose.animation.core.FastOutSlowInEasing
                                        )
                                    )
                                }
                            }
                        }

                        val density = LocalDensity.current
                        val animLeftDp = with(density) { (indicatorCenter.value - indicatorWidth.value / 2).toDp() }
                        val animWidthDp = with(density) { indicatorWidth.value.toDp() }

                        Box(
                            Modifier
                                .fillMaxWidth()
                                .wrapContentSize(Alignment.BottomStart)
                                .offset(x = animLeftDp)
                                .width(animWidthDp)
                                .padding(horizontal = 20.dp
                                )
                                .height(1.5.dp)
                                .background(InRideColors.BlueLight, RoundedCornerShape(1.dp)
                                )
                        )
                    }
                },
                divider = { Divider(color = Color(0xFFE8E8E8), thickness = 1.dp) }
            ) {
                tabs.forEachIndexed { index, datum ->
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .singleClick(isRound = false) {
                                currentTabIndex = index
                                onTabSelected(index)
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = datum.typeName ?: "",
                            fontSize = 14.sp,
                            fontWeight = if (currentTabIndex == index) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (currentTabIndex == index) InRideColors.BlueLight else Color(0xFF888888)
                        )
                    }
                }
            }
        }

        // Tab content — key on showCurrentLocation to force recomposition when it toggles
        // weight(1f) ensures the LazyColumn inside fills remaining space below tabs
        // and gets proper bounded height for scrolling
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            if (isLoading) {
                ShimmerPlaceholder(modifier = Modifier.fillMaxWidth())
            } else {
                val safeIndex = currentTabIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
                if (tabs.isNotEmpty()) {
                    key(showCurrentLocation) {
                        tabContent(safeIndex, tabs[safeIndex])
                    }
                }
            }
        }
    }
}

// ─── Tab List Content ────────────────────────────────────────

@Composable
fun HomeTabListContent(
    items: List<com.inride.client.domain.models.hometab.List>,
    tabName: String,
    typeId: Int,
    listType: String,
    currentEditFocus: Boolean,
    slideOffset: Float = 0f,
    showCurrentLocation: Boolean = false,
    isSourceFocused: Boolean = false,
    isDestinationFocused: Boolean = false,
    onItemClick: (com.inride.client.domain.models.hometab.List, String, Int) -> Unit,
    onFavoriteClick: (com.inride.client.domain.models.hometab.List) -> Unit,
    onSetOnMapClick: () -> Unit,
    onCurrentLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Filter out special items from regular list (they are rendered separately below)
    val context = androidx.compose.ui.platform.LocalContext.current
    val regularItems = items.filter { item ->
        item != null && 
        item.addressName != null &&
        !com.inride.client.core.util.AddressUtil.isPlaceHolderLabel(item.addressName, context)
    }

    // Bridge Compose nested scroll with the parent XML BottomSheetBehavior.
    // Custom connection that checks canScrollBackward BEFORE letting LazyColumn
    // consume the gesture — so the very first downward swipe at index 0 collapses
    // the sheet instead of being eaten by overscroll.
    val nestedScrollInterop = rememberNestedScrollInteropConnection()
    val listState = rememberLazyListState()

    // Reset scroll to index 0 whenever the sheet expands —
    // prevents stale scroll position from a previous expansion.
    val isExpanded = slideOffset > 0.5f
    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            listState.scrollToItem(0)
        }
    }

    val forwardScrollConnection = remember(nestedScrollInterop) {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                // At top + scrolling down → forward to parent sheet to collapse
                if (available.y > 0 && !listState.canScrollBackward) {
                    return nestedScrollInterop.onPreScroll(available, source)
                }
                // Otherwise let the LazyColumn handle the scroll
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset,
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                return nestedScrollInterop.onPostScroll(consumed, available, source)
            }

            override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                // At top + flinging down → forward to parent sheet
                if (available.y > 0 && !listState.canScrollBackward) {
                    return nestedScrollInterop.onPreFling(available)
                }
                return androidx.compose.ui.unit.Velocity.Zero
            }

            override suspend fun onPostFling(
                consumed: androidx.compose.ui.unit.Velocity,
                available: androidx.compose.ui.unit.Velocity
            ): androidx.compose.ui.unit.Velocity {
                return nestedScrollInterop.onPostFling(consumed, available)
            }
        }
    }
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .nestedScroll(forwardScrollConnection),
        userScrollEnabled = slideOffset > 0.5f
    ) {
        // ── Special items ──
        // "Current Location" — shown when focus is on Start field
        if (showCurrentLocation) {
            item(key = "current_location") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onCurrentLocationClick() }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_current_location),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    PoppinsText(
                        text = stringResource(R.string.current_location),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )
                }
                Divider(
                    color = Color(0xFFF0F0F0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // "Set on Map" — only visible when sheet is fully expanded
        if (slideOffset > 0.05f) {
            item(key = "set_on_map") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 1.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSetOnMapClick() }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_set_on_map),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    PoppinsText(
                        text = stringResource(R.string.set_on_map),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )
                }
                Divider(
                    color = Color(0xFFF0F0F0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // ── Regular items (saved, recent, hospital, etc.) ──
        itemsIndexed(regularItems) { index, item ->
            if (item != null) {
                // Skip items with latitude 0.0 (invalid/placeholder addresses)
                if (item.latitude == 0.0) return@itemsIndexed

                HomeTabListItem(
                    item = item,
                    tabName = tabName,
                    typeId = typeId,
                    isCurrentLocation = false,
                    isSetOnMap = false,
                    onClick = { onItemClick(item, tabName, index) },
                    onFavoriteClick = { onFavoriteClick(item) }
                )

                Divider(
                    color = Color(0xFFF0F0F0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

// ─── Single List Item ────────────────────────────────────────

@Composable
private fun HomeTabListItem(
    item: com.inride.client.domain.models.hometab.List,
    tabName: String,
    typeId: Int,
    isCurrentLocation: Boolean,
    isSetOnMap: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left icon
        val iconRes = when {
            isCurrentLocation -> R.drawable.ic_current_location
            isSetOnMap -> R.drawable.ic_set_on_map
            tabName == "Recent" -> R.drawable.ic_search_place
            tabName == "Saved" -> R.drawable.ic_saved_location
            typeId == 13 || typeId == 20 || typeId == 22 -> getMetroDrawable(item.bg_color)
            else -> R.drawable.ic_search_place
        }

        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
        // Name + subtitle
        Column(modifier = Modifier.weight(1f).padding(top = if (isRtl) 3.dp else 0.dp)) {
            PoppinsText(
                text = item.addressName ?: "",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!item.addressDes.isNullOrEmpty()) {
                val subtitleColor = if (typeId == 13 || typeId == 20 || typeId == 22) {
                    getMetroLineColor(item.bg_color)
                } else {
                    Color(0xFF888888)
                }
                Spacer(modifier= Modifier.height(3.dp))
                PoppinsText(
                    text = item.addressDes ?: "",
                    fontSize = 12.sp,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Distance (for metro stations)
        if ((typeId == 13 || typeId == 20 || typeId == 22) && !item.distanceBetween.isNullOrEmpty()) {
            PoppinsText(
                text = "${item.distanceBetween}${stringResource(R.string.distance_km_suffix)}",
                fontSize = 12.sp,
                color = InRideColors.GreyText,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        // Favorite / Save icon — hide for "Saved" tab (already saved)
        if (!isCurrentLocation && !isSetOnMap && tabName != "Saved") {
            Image(
                painter = painterResource(
                    if (item.isFavorite) R.drawable.saved_address
                    else R.drawable.new_saved_location
                ),
                contentDescription = if (item.isFavorite) stringResource(R.string.saved) else stringResource(R.string.save),
                modifier = Modifier
                    .size(20.dp)
                    .noRippleClickable( { onFavoriteClick() }),
              //  colorFilter = if (!item.isFavorite) ColorFilter.tint(InRideColors.DarkBlue) else null
            )
        }
    }
}

// ─── Metro Station Helpers ───────────────────────────────────

private fun getMetroDrawable(bgColor: Int): Int {
    return when (bgColor) {
        1 -> R.drawable.metro_green
        2 -> R.drawable.metro_yellow
        3 -> R.drawable.metro_orange
        4 -> R.drawable.metro_red
        5 -> R.drawable.metro_blue
        6 -> R.drawable.metro_purple
        else -> R.drawable.ic_search_place
    }
}

private fun getMetroLineColor(bgColor: Int): Color {
    return when (bgColor) {
        1 -> Color(0xFFA6E22E)
        2 -> Color(0xFFFFC107)
        3 -> Color(0xFFFF9800)
        4 -> Color(0xFFF44336)
        5 -> Color(0xFF2196F3)
        6 -> Color(0xFF9C27B0)
        else -> Color(0xFF888888)
    }
}

// ─── Shimmer Placeholder ─────────────────────────────────────

@Composable
fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        repeat(5) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8E8E8))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(14.dp)
                            .background(Color(0xFFE8E8E8), RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(10.dp)
                            .background(Color(0xFFF0F0F0), RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}
