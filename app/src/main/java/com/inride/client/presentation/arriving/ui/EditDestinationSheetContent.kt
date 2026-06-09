package com.inride.client.presentation.arriving.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.R
import com.inride.client.presentation.arriving.helper.EditDestinationSheetState
import com.inride.client.presentation.changelocation.ChangeLocationSearchAdapter
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.components.PoppinsTextField
import com.inride.client.presentation.theme.noRippleClickable
import com.inride.client.presentation.home.ui.SmartStoryIconComponent

private val SheetScrimColor = Color(0x99000000)

/**
 * ModalBottomSheet wrapper for Edit Destination.
 * Uses consistent scrimColor = 0x99000000 matching Cancel/Safety/Emergency sheets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDestinationSheetContent(
    state: EditDestinationSheetState,
    searchAdapter: ChangeLocationSearchAdapter,
    onDestinationChange: (String) -> Unit,
    onSetOnMapClick: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // ── Main Edit Destination Sheet ──
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null,
        scrimColor = SheetScrimColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.80f)
        ) {
            // ── Drag handle ──
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFD0D0D0))
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(10.dp))

            // ── Title row ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back_black_new),
                    contentDescription = "Back",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(24.dp)
                        .noRippleClickable { onDismiss() }
                )
                PoppinsText(
                    text = stringResource(R.string.edit_destination),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                SmartStoryIconComponent(modifier = Modifier.padding(top = 10.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp)
            ) {
                // ── Pickup (read-only) ──
                val displayPickup = if (state.pickupAddress.length > 45)
                    state.pickupAddress.take(45) + "…" else state.pickupAddress
                PoppinsTextField(
                    value = displayPickup,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    placeholder = "Pickup location",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textColor = InRideColors.GreyLight2,
                    backgroundColor = Color(0xFFF6F6F6),
                    borderColor = Color(0xFFF6F6F6),
                    focusedBorderColor = Color(0xFFF6F6F6),
                    contentPadding = 12.dp,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.gray_search),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // ── Destination (editable) ──
                val focusRequester = remember { FocusRequester() }
                // Show cross only after user starts typing (not on pre-filled text)
                var hasUserTyped by remember { mutableStateOf(false) }

                // Auto-focus when sheet opens
                LaunchedEffect(Unit) { focusRequester.requestFocus() }

                PoppinsTextField(
                    value = state.destinationQuery,
                    onValueChange = { newText ->
                        hasUserTyped = true
                        onDestinationChange(newText)
                    },
                    focusRequester = focusRequester,
                    // Select-all text on first render so user can immediately replace
                    initialSelection = TextRange(0, state.destinationQuery.length),
                    placeholder = stringResource(R.string.search_destination),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textColor = InRideColors.Black,
                    borderColor = InRideColors.DarkBlue,
                    focusedBorderColor = InRideColors.DarkBlue,
                    backgroundColor = InRideColors.White,
                    contentPadding = 12.dp,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    trailingIcon = {
                        // Cross: only after user types
                        if (hasUserTyped && state.destinationQuery.isNotEmpty()) {
                            Icon(
                                painter = painterResource(R.drawable.ic_cross_internal),
                                contentDescription = "Clear",
                                tint = Color.Unspecified,
                                modifier = Modifier
                                    .size(14.dp)
                                    .noRippleClickable {
                                        hasUserTyped = false
                                        onDestinationChange("")
                                    }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Icon(
                            painter = painterResource(R.drawable.ic_set_on_map),
                            contentDescription = "Set on Map",
                            tint = Color.Unspecified,
                            modifier = Modifier
                                .size(24.dp)
                                .noRippleClickable { onSetOnMapClick() }
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Error message ──
            if (state.errorMessage.isNotEmpty()) {
                PoppinsText(
                    text = state.errorMessage,
                    fontSize = 12.sp,
                    color = Color.Red,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // ── Search results / loading ──
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        androidx.recyclerview.widget.RecyclerView(context).apply {
                            layoutManager = LinearLayoutManager(context)
                            adapter = searchAdapter
                        }
                    }
                )
                if (state.isSearching) {
                    CircularProgressIndicator(
                        color = InRideColors.DarkBlue,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp)
                    )
                }
                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x55FFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = InRideColors.DarkBlue)
                    }
                }
            }
        }
    }
}
