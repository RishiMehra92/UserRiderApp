package com.inride.client.presentation.changelocation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable
import com.inride.client.presentation.changelocation.ChangeLocationSearchAdapter
import kotlinx.coroutines.delay

// ─── UI State ────────────────────────────────────────────────────
data class EditLocationSearchUiState(
    val toolbarTitle: String = "Edit Destination",
    val sourceQuery: String = "",
    val destinationQuery: String = "",
    val isSourceFocused: Boolean = false,
    val isDestinationFocused: Boolean = true,
    val isSearching: Boolean = false,
    val searchResults: List<ChangeLocationSearchAdapter.SearchResultItem> = emptyList(),
    val showSearchResults: Boolean = false,
    val selectedTab: SelectedTab = SelectedTab.RECENT,
    val recentPlaces: List<RecentPlaceItem> = emptyList(),
    val savedPlaces: List<SavedPlaceItem> = emptyList(),
    // Fare dialog state
    val showFareDialog: Boolean = false,
    val fareDialogData: FareDialogData? = null,
    val isSubmitting: Boolean = false
)

enum class SelectedTab { RECENT, SAVED }

data class RecentPlaceItem(
    val name: String,
    val address: String,
    val latitude: String,
    val longitude: String
)

data class SavedPlaceItem(
    val name: String,
    val address: String,
    val addressType: String,
    val latitude: String,
    val longitude: String
)

data class FareDialogData(
    val pickupAddress: String,
    val dropAddress: String,
    val oldFare: String,
    val newFare: String,
    val dropLat: String,
    val dropLng: String
)

// ─── Main Screen ─────────────────────────────────────────────────
@Composable
fun EditLocationSearchPickupScreen(
    uiState: EditLocationSearchUiState,
    onBackClick: () -> Unit,
    onSourceQueryChanged: (String) -> Unit,
    onDestinationQueryChanged: (String) -> Unit,
    onSourceFocused: () -> Unit,
    onDestinationFocused: () -> Unit,
    onSearchResultClick: (ChangeLocationSearchAdapter.SearchResultItem) -> Unit,
    onSetOnMapDestination: () -> Unit,
    onTabSelected: (SelectedTab) -> Unit,
    onRecentPlaceClick: (RecentPlaceItem) -> Unit,
    onSavedPlaceClick: (SavedPlaceItem) -> Unit,
    onFareDialogConfirm: () -> Unit,
    onFareDialogDismiss: () -> Unit
) {
    val destFocusRequester = remember { FocusRequester() }

    // Auto-focus destination field on launch
    LaunchedEffect(Unit) {
        delay(300)
        destFocusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
    ) {
        // ── Toolbar ──────────────────────────────────────────
        EditLocationToolbar(
            title = uiState.toolbarTitle,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── Source & Destination Fields ──────────────────────
        SearchFieldsSection(
            sourceQuery = uiState.sourceQuery,
            destinationQuery = uiState.destinationQuery,
            isSourceFocused = uiState.isSourceFocused,
            isDestinationFocused = uiState.isDestinationFocused,
            destFocusRequester = destFocusRequester,
            onSourceQueryChanged = onSourceQueryChanged,
            onDestinationQueryChanged = onDestinationQueryChanged,
            onSourceFocused = onSourceFocused,
            onDestinationFocused = onDestinationFocused,
            onSetOnMapDestination = onSetOnMapDestination
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ── Loading indicator ────────────────────────────────
        if (uiState.isSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // ── Content Area ─────────────────────────────────────
        if (uiState.showSearchResults) {
            // Search Results
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(uiState.searchResults) { index, result ->
                    SearchResultItemRow(
                        item = result,
                        onClick = { onSearchResultClick(result) }
                    )
                    if (index < uiState.searchResults.lastIndex) {
                        @Suppress("DEPRECATION") Divider(
                            color = Color(0xFFF2F2F2),
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 15.dp)
                        )
                    }
                }
            }
        } else {
            // Recent / Saved Tabs
            TabSelector(
                selectedTab = uiState.selectedTab,
                onTabSelected = onTabSelected
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (uiState.selectedTab) {
                SelectedTab.RECENT -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        itemsIndexed(uiState.recentPlaces) { index, place ->
                            RecentPlaceRow(
                                item = place,
                                onClick = { onRecentPlaceClick(place) }
                            )
                            if (index < uiState.recentPlaces.lastIndex) {
                                @Suppress("DEPRECATION") Divider(
                                    color = Color(0xFFF2F2F2),
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 15.dp)
                                )
                            }
                        }
                    }
                }

                SelectedTab.SAVED -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        itemsIndexed(uiState.savedPlaces) { index, place ->
                            SavedPlaceRow(
                                item = place,
                                onClick = { onSavedPlaceClick(place) }
                            )
                            if (index < uiState.savedPlaces.lastIndex) {
                                @Suppress("DEPRECATION") Divider(
                                    color = Color(0xFFF2F2F2),
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Fare Estimation Dialog ────────────────────────────
    if (uiState.showFareDialog && uiState.fareDialogData != null) {
        FareEstimateDialog(
            data = uiState.fareDialogData,
            isSubmitting = uiState.isSubmitting,
            onConfirm = onFareDialogConfirm,
            onDismiss = onFareDialogDismiss
        )
    }
}

// ─── Toolbar ─────────────────────────────────────────────────────
@Composable
private fun EditLocationToolbar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(InRideColors.White)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .noRippleClickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = "Back",
                tint = Color.Unspecified,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        PoppinsText(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── Search Fields Section ───────────────────────────────────────
@Composable
private fun SearchFieldsSection(
    sourceQuery: String,
    destinationQuery: String,
    isSourceFocused: Boolean,
    isDestinationFocused: Boolean,
    destFocusRequester: FocusRequester,
    onSourceQueryChanged: (String) -> Unit,
    onDestinationQueryChanged: (String) -> Unit,
    onSourceFocused: () -> Unit,
    onDestinationFocused: () -> Unit,
    onSetOnMapDestination: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
    ) {
        // Source field
        LocationTextField(
            value = sourceQuery,
            onValueChange = onSourceQueryChanged,
            placeholder = stringResource(R.string.set_pickup_location),
            isFocused = isSourceFocused,
            iconRes = R.drawable.gray_search,
            onFocused = onSourceFocused,
            onDone = { focusManager.clearFocus() },
            isDestinationMode = false
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Destination field with map button inside
        LocationTextField(
            value = destinationQuery,
            onValueChange = onDestinationQueryChanged,
            placeholder = stringResource(R.string.assigning_state_edit_text_hint),
            isFocused = isDestinationFocused,
            iconRes = if (isDestinationFocused) R.drawable.search else R.drawable.gray_search,
            focusRequester = destFocusRequester,
            onFocused = onDestinationFocused,
            onDone = { focusManager.clearFocus() },
            isDestinationMode = true,
            onClearClick = { onDestinationQueryChanged("") },
            onMapClick = onSetOnMapDestination
        )
    }
}

// ─── Location Text Field ─────────────────────────────────────────
@Composable
private fun LocationTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isFocused: Boolean,
    iconRes: Int,
    focusRequester: FocusRequester? = null,
    onFocused: () -> Unit,
    onDone: () -> Unit,
    isDestinationMode: Boolean = false,
    onClearClick: (() -> Unit)? = null,
    onMapClick: (() -> Unit)? = null
) {
    val borderColor = if (isFocused) InRideColors.DarkBlue else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .border(
                width = if (isFocused) 1.5.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) InRideColors.White else Color(0xFFF6F6F6)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .noRippleClickable { onFocused() },
                contentAlignment = Alignment.CenterStart
            ) {
                if (isFocused) {
                    // Editable field when focused
                    if (value.isEmpty()) {
                        PoppinsText(
                            text = placeholder,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF9E9E9E)
                        )
                    }

                    val modifier = if (focusRequester != null) {
                        Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .onFocusChanged { if (it.isFocused) onFocused() }
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) onFocused() }
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InRideColors.Black
                        ),
                        cursorBrush = SolidColor(InRideColors.Black),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onDone() }),
                        modifier = modifier
                    )
                } else {
                    // Read-only truncated text when not focused (28 char limit)
                    val displayText = if (value.isEmpty()) {
                        placeholder
                    } else if (value.length > 28) {
                        value.take(28) + "..."
                    } else {
                        value
                    }
                    PoppinsText(
                        text = displayText,
                        fontSize = 14.sp,
                        fontWeight = if (value.isEmpty()) FontWeight.Normal else FontWeight.Medium,
                        color = if (value.isEmpty()) Color(0xFF9E9E9E) else InRideColors.Black,
                        maxLines = 1
                    )
                }
            }
            
            // Trailing icons for destination mode
            if (isDestinationMode) {
                if (value.isNotEmpty() && isFocused) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .noRippleClickable { onClearClick?.invoke() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.small_cross),
                            contentDescription = "Clear",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .noRippleClickable { onMapClick?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_destination_front),
                        contentDescription = "Set on Map",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

// ─── Tab Selector ────────────────────────────────────────────────
@Composable
private fun TabSelector(
    selectedTab: SelectedTab,
    onTabSelected: (SelectedTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        TabButton(
            text = stringResource(R.string.recent),
            isSelected = selectedTab == SelectedTab.RECENT,
            onClick = { onTabSelected(SelectedTab.RECENT) }
        )

        Spacer(modifier = Modifier.width(16.dp))

        TabButton(
            text = stringResource(R.string.saved_places),
            isSelected = selectedTab == SelectedTab.SAVED,
            onClick = { onTabSelected(SelectedTab.SAVED) }
        )
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgModifier = if (isSelected) {
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFE8F5E9))
    } else {
        Modifier
    }

    Box(
        modifier = bgModifier
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        PoppinsText(
            text = text,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) InRideColors.Green else Color(0xFF999999)
        )
    }
}

// ─── Search Result Item ──────────────────────────────────────────
@Composable
private fun SearchResultItemRow(
    item: ChangeLocationSearchAdapter.SearchResultItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_destination_front),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = item.name.ifEmpty {
                    item.fullAddress.split(",").firstOrNull() ?: ""
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.fullAddress.isNotEmpty() && item.fullAddress != item.name) {
                PoppinsText(
                    text = item.fullAddress,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF999999),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Recent Place Row ────────────────────────────────────────────
@Composable
private fun RecentPlaceRow(
    item: RecentPlaceItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_destination_front),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.address.isNotEmpty()) {
                PoppinsText(
                    text = item.address,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF999999),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Saved Place Row ─────────────────────────────────────────────
@Composable
private fun SavedPlaceRow(
    item: SavedPlaceItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                when (item.addressType.lowercase()) {
                    "home" -> R.drawable.ic_home
                    else -> R.drawable.ic_destination_front
                }
            ),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.address.isNotEmpty()) {
                PoppinsText(
                    text = item.address,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF999999),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Fare Estimate Dialog ────────────────────────────────────────
@Composable
private fun FareEstimateDialog(
    data: FareDialogData,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = InRideColors.White,
        shape = RoundedCornerShape(16.dp),
        title = {
            PoppinsText(
                text = stringResource(R.string.fare_estimate),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.DarkBlue
            )
        },
        text = {
            Column {
                // Pickup
                PoppinsText(
                    text = stringResource(R.string.pickup_location),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF999999)
                )
                PoppinsText(
                    text = data.pickupAddress,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Drop
                PoppinsText(
                    text = stringResource(R.string.drop_location),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF999999)
                )
                PoppinsText(
                    text = data.dropAddress,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = InRideColors.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                @Suppress("DEPRECATION") Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)

                Spacer(modifier = Modifier.height(12.dp))

                // Fare comparison
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        PoppinsText(
                            text = stringResource(R.string.previous_fare),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF999999)
                        )
                        PoppinsText(
                            text = data.oldFare,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.Black
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        PoppinsText(
                            text = stringResource(R.string.new_fare),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF999999)
                        )
                        PoppinsText(
                            text = data.newFare,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = InRideColors.Green
                        )
                    }
                }

                if (isSubmitting) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = InRideColors.DarkBlue,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            PoppinsButton(
                text = stringResource(R.string.ok),
                onClick = onConfirm,
                isEnabled = !isSubmitting,
                modifier = Modifier.width(100.dp),
                height = 40.dp
            )
        },
        dismissButton = {
            PoppinsButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
                isEnabled = !isSubmitting,
                backgroundColor = InRideColors.White,
                textColor = InRideColors.DarkBlue,
                borderColor = InRideColors.DarkBlue,
                modifier = Modifier.width(100.dp),
                height = 40.dp
            )
        }
    )
}
