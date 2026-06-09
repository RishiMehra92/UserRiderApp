package com.inride.client.presentation.lookingfordriver.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.theme.InRideColors

/**
 * Compose bottom sheet content for "Looking for Driver" state.
 *
 * Shows:
 * - Drag handle
 * - "Looking for a driver" title + subtitle
 * - Indeterminate linear progress
 * - Driver placeholder icon + Cancel button row
 * - Drop location address
 */
@Composable
fun LookingForDriverBottomSheet(
    uiState: LookingForDriverUiState,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .padding(bottom = 16.dp)
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .background(Color(0xFFDDDDDD), RoundedCornerShape(2.dp))
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Title row
        Text(
            text = stringResource(R.string.looking_for_driver),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Subtitle
        Text(
            text = stringResource(R.string.your_driver_information_will_appear_soon),
            fontSize = 11.sp,
            color = Color(0xFF888888),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Indeterminate progress bar
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(4.dp),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Driver placeholder + Cancel button row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Driver placeholder column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFEEEEEE), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.no_driver_placeholder),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = Color.Unspecified
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.driver_name),
                    fontSize = 9.sp,
                    color = Color(0xFF888888),
                    fontWeight = FontWeight.Bold
                )
            }

            // Cancel button column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCancelClick() }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.cancel_ride_new),
                    contentDescription = stringResource(R.string.cancel_request),
                    modifier = Modifier.size(40.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cancel_request),
                    fontSize = 10.sp,
                    color = Color(0xFFE53935),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Divider
        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            thickness = 1.dp,
            color = Color(0xFFDDDDDD)
        )

        // Drop location row
        if (uiState.dropAddress.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_destination),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = uiState.dropAddress,
                    fontSize = 10.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Cancel ride confirmation bottom sheet — matches the design in screenshot 2.
 *
 * Shows:
 * - cancel_ride_new illustration
 * - "Cancel your ride?" title
 * - Subtitle warning
 * - "Cancel Ride" (red) + "No, keep my ride" (gray) buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancelRideDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isLoading: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null,
        scrimColor = Color(0x99000000)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Illustration
            Image(
                painter = painterResource(R.drawable.cancel_ride_new),
                contentDescription = null,
                modifier = Modifier.size(160.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            PoppinsText(
                text = stringResource(R.string.cancel_your_ride),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            PoppinsText(
                text = stringResource(R.string.cancelling_next_ride),
                fontSize = 13.sp,
                color = Color(0xFF757575),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // "Cancel Ride" — red
                PoppinsButton(
                    text = stringResource(R.string.cancel_ride),
                    onClick = onConfirm,
                    isEnabled = !isLoading,
                    isLoading = isLoading,
                    backgroundColor = Color(0xFFC62828),
                    textColor = Color.White,
                    cornerRadius = 28.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                // "No, keep my ride" — light gray
                PoppinsButton(
                    text = stringResource(R.string.no_keep_my_ride),
                    onClick = onDismiss,
                    isEnabled = !isLoading,
                    backgroundColor = Color(0xFFF2F2F5),
                    textColor = InRideColors.Black,
                    cornerRadius = 28.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
