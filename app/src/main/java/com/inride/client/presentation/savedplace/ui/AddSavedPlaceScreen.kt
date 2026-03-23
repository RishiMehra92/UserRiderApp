package com.inride.client.presentation.savedplace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.inride.client.data.repository.SavedPlaceSearchRepository.SearchResult
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable
import kotlinx.coroutines.delay

// ─── UI State ────────────────────────────────────────────────────
data class AddSavedPlaceUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<SearchResult> = emptyList()
)

// ─── Main Screen ─────────────────────────────────────────────────
@Composable
fun AddSavedPlaceScreen(
    uiState: AddSavedPlaceUiState,
    onBackClick: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onClearSearch: () -> Unit,
    onGoogleResultClick: (com.inride.client.data.remote.response.autocompleteResponse.Prediction) -> Unit,
    onSelfServerResultClick: (com.inride.client.domain.models.searchSelf.SelfServerSearchModel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
    ) {
        // ── Toolbar ──────────────────────────────────────────
        SavedPlaceToolbar(
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ── Search Input ─────────────────────────────────────
        SearchInputField(
            query = uiState.searchQuery,
            onQueryChanged = onSearchQueryChanged,
            onClear = onClearSearch,
            onDone = { /* keyboard dismiss handled by focusManager */ }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ── Loading indicator ────────────────────────────────
        if (uiState.isSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // ── Search Results ───────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            itemsIndexed(uiState.searchResults) { index, result ->
                when (result) {
                    is SearchResult.GoogleResult -> {
                        GoogleResultItem(
                            prediction = result.prediction,
                            onClick = { onGoogleResultClick(result.prediction) }
                        )
                    }

                    is SearchResult.SelfServerResult -> {
                        SelfServerResultItem(
                            model = result.model,
                            onClick = { onSelfServerResultClick(result.model) }
                        )
                    }
                }

                if (index < uiState.searchResults.lastIndex) {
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

// ─── Toolbar ─────────────────────────────────────────────────────
@Composable
private fun SavedPlaceToolbar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(InRideColors.White)
            .noRippleClickable { onBackClick() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back_black_new),
                contentDescription = "Back",
                tint = Color.Unspecified,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        PoppinsText(
            text = stringResource(R.string.add_location),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── Search Input Field ──────────────────────────────────────────
@Composable
private fun SearchInputField(
    query: String,
    onQueryChanged: (String) -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Auto-focus on launch
    LaunchedEffect(Unit) {
        delay(300)
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .height(55.dp)
            .border(
                width = 1.5.dp,
                color = Color(0xFFD0D0D0),
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .background(InRideColors.White),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search icon
            Icon(
                painter = painterResource(R.drawable.ic_destination_front),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(26.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Text field
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    PoppinsText(
                        text = stringResource(com.google.android.libraries.places.R.string.places_autocomplete_search_hint),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9E9E9E)
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InRideColors.Black
                    ),
                    cursorBrush = SolidColor(InRideColors.Black),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onDone()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }

            // Clear button
            if (query.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_cross_internal),
                    contentDescription = "Clear",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onClear() }
                )
            }
        }
    }
}

// ─── Google Result Item ──────────────────────────────────────────
@Composable
private fun GoogleResultItem(
    prediction: com.inride.client.data.remote.response.autocompleteResponse.Prediction,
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

        PoppinsText(
            text = prediction.description ?: "",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

// ─── Self Server Result Item ─────────────────────────────────────
@Composable
private fun SelfServerResultItem(
    model: com.inride.client.domain.models.searchSelf.SelfServerSearchModel,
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

        PoppinsText(
            text = model.address_name ?: "",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = InRideColors.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
