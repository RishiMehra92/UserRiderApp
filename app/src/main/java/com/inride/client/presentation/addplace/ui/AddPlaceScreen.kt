package com.inride.client.presentation.addplace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

/**
 * UI state for the Add Place screen.
 */
data class AddPlaceUiState(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val fullAddress: String = "",
    val addressName: String = "",
    val labelText: String = "",
    val isSaving: Boolean = false,
    val addressId: Int = 0,
    val isSavedLocation: Boolean = false
)

@Composable
fun AddPlaceScreen(
    uiState: AddPlaceUiState,
    onBackClick: () -> Unit,
    onLabelChanged: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──────────────────────────────────────────
        AddPlaceToolbar(onBackClick = onBackClick)

        // ── Scrollable Content ───────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 20.dp)
        ) {
            // Map + Address Card
            AddressCard(
                latitude = uiState.latitude,
                longitude = uiState.longitude,
                addressName = uiState.addressName,
                fullAddress = uiState.fullAddress
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Label Input
            LabelInput(
                value = uiState.labelText,
                onValueChange = onLabelChanged,
                onDone = {
                    focusManager.clearFocus()
                    onSaveClick()
                }
            )
        }

        // ── Save Button ──────────────────────────────────────
        PoppinsButton(
            text = stringResource(R.string.saved_location),
            onClick = onSaveClick,
            isEnabled = !uiState.isSaving,
            isLoading = uiState.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        )
    }
}

// ─── Toolbar ─────────────────────────────────────────────────────
@Composable
private fun AddPlaceToolbar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .noRippleClickable(){
                onBackClick()
            }
            .background(Color.White)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp),
                //.noRippleClickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back_black_new),
                contentDescription = "Back",
                tint = InRideColors.Black,
                modifier = Modifier.size(24.dp)
            )
        }
        PoppinsText(
            text = stringResource(R.string.saved_location),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── Address Card with Lite Map ──────────────────────────────────
@Composable
private fun AddressCard(
    latitude: Double,
    longitude: Double,
    addressName: String,
    fullAddress: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Google Map (Lite Mode via AndroidView)
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                factory = { context ->
                    MapView(context).apply {
                        onCreate(null)
                        onResume()
                        getMapAsync { googleMap ->
                            try {
                                googleMap.uiSettings.setAllGesturesEnabled(false)
                                googleMap.uiSettings.isZoomControlsEnabled = false
                                googleMap.uiSettings.isTiltGesturesEnabled = false
                                googleMap.uiSettings.isMyLocationButtonEnabled = false
                                googleMap.mapType = com.google.android.gms.maps.GoogleMap.MAP_TYPE_NORMAL

                                try {
                                    googleMap.setMapStyle(
                                        com.google.android.gms.maps.model.MapStyleOptions.loadRawResourceStyle(
                                            context, R.raw.map_style
                                        )
                                    )
                                } catch (_: Exception) {}

                                if (latitude != 0.0 && longitude != 0.0) {
                                    val location = LatLng(latitude, longitude)
                                    googleMap.addMarker(
                                        MarkerOptions().position(location).title(fullAddress)
                                    )
                                    googleMap.moveCamera(
                                        CameraUpdateFactory.newLatLngZoom(location, 16.0f)
                                    )
                                }
                            } catch (_: Exception) {}
                        }
                    }
                }
            )

            // Location details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.new_saved_selected_location),
                    contentDescription = "Location",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(15.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    PoppinsText(
                        text = addressName,
                        fontSize = 13.sp,
                        color = InRideColors.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PoppinsText(
                        text = fullAddress,
                        fontSize = 10.sp,
                        color = Color(0xFF6B6B6B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ─── Label Input ─────────────────────────────────────────────────
@Composable
private fun LabelInput(
    value: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .height(42.dp)
            .border(
                width = 1.dp,
                color = Color(0xFFD0D0D0),
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(horizontal = 15.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            PoppinsText(
                text = stringResource(R.string.enter_title),
                fontSize = 14.sp,
                color = Color(0xFF9E9E9E)
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = PoppinsFamily,
                fontSize = 14.sp,
                color = InRideColors.Black
            ),
            cursorBrush = SolidColor(InRideColors.Black),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
