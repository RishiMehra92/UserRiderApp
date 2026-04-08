package com.inride.client.presentation.auth.account.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.noRippleClickable

// ─── Screen State ─────────────────────────────────────────────
data class AccountUiState(
    val userName: String = "",
    val userPhone: String = "",
    val userEmail: String = "",
    val userImageUrl: String = "",
    val isEmailVerified: Boolean = false,
    val savedLocations: List<SavedLocationItem> = emptyList(),
    val isLoading: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
    val showDeleteSavedDialog: Boolean = false,
    val deleteSavedTargetIndex: Int = -1
)

data class SavedLocationItem(
    val addressId: Int = 0,
    val addressName: String = "",
    val addressDescription: String = ""
)

private val GreyDivider = Color(0xFFF2F2F2)
private val IconTint = Color(0xFF595968)
private val EditProfileColor = Color(0xFF7D7D8C)

@Composable
fun AccountScreen(
    uiState: AccountUiState,
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onEmailClick: () -> Unit,
    onVerifyEmailClick: () -> Unit,
    onAddFavLocationClick: () -> Unit,
    onManageSavedLocationClick: () -> Unit,
    onChangeLanguageClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onLogoutConfirm: () -> Unit = {},
    onLogoutDismiss: () -> Unit = {},
    onDeleteAccountConfirm: () -> Unit = {},
    onDeleteAccountDismiss: () -> Unit = {},
    onDeleteSavedLocation: (Int) -> Unit = {},
    onDeleteSavedConfirm: () -> Unit = {},
    onDeleteSavedDismiss: () -> Unit = {}
) {
    // ── Delete Saved Address Dialog ──────────────────────────
    if (uiState.showDeleteSavedDialog) {
        DeleteSavedAddressDialog(
            onConfirm = onDeleteSavedConfirm,
            onDismiss = onDeleteSavedDismiss
        )
    }

    // ── Logout Dialog ────────────────────────────────────────
    if (uiState.showLogoutDialog) {
        ConfirmationDialog(
            title = stringResource(R.string.logout),
            message = stringResource(R.string.are_you_sure_you_want_to_logout),
            confirmText = stringResource(R.string.logout),
            backText = stringResource(R.string.back),
            onConfirm = onLogoutConfirm,
            onDismiss = onLogoutDismiss
        )
    }

    // ── Delete Account Dialog ────────────────────────────────
    if (uiState.showDeleteAccountDialog) {
        DeleteAccountDialog(
            onConfirm = onDeleteAccountConfirm,
            onDismiss = onDeleteAccountDismiss
        )
    }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(InRideColors.White)) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Toolbar ──────────────────────────────────────────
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
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back_black_new),
                        contentDescription = stringResource(R.string.back),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                PoppinsText(
                    text = stringResource(R.string.title_my_profile),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InRideColors.DarkBlue,
                    modifier = Modifier.weight(1f)
                )

                // Edit button
                PoppinsText(
                    text = stringResource(R.string.edit),
                    fontSize = 16.sp,
                    color = InRideColors.DarkBlue,
                    modifier = Modifier
                        .noRippleClickable { onEditProfileClick() }
                        .padding(8.dp)
                )
            }

            // ── Scrollable Content ───────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 20.dp)
            ) {
                // ── Profile Section ──────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                       // .clickable { onEditProfileClick() },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile image
                    if (uiState.userImageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = uiState.userImageUrl,
                            contentDescription = stringResource(R.string.profile),
                            placeholder = painterResource(R.drawable.ic_driver),
                            error = painterResource(R.drawable.ic_driver),
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_profile),
                            contentDescription = stringResource(R.string.profile),
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // User name
                    if (uiState.userName.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        PoppinsText(
                            text = uiState.userName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }

                    // Phone
                    if (uiState.userPhone.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        PoppinsText(
                            text = uiState.userPhone,
                            fontSize = 16.sp,
                            color = IconTint
                        )
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                // ── Email Row ────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEmailClick() }
                        .padding(horizontal = 17.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.email),
                        contentDescription = stringResource(R.string.email),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(9.dp))

                    PoppinsText(
                        text = uiState.userEmail,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (uiState.isEmailVerified) {
                        Icon(
                            painter = painterResource(R.drawable.ic_verified_blue),
                            contentDescription = stringResource(R.string.verified),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        PoppinsText(
                            text = stringResource(R.string.verify),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = InRideColors.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(InRideColors.DarkBlue)
                                .clickable { onVerifyEmailClick() }
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                        )
                    }
                }

                // ── Grey Divider ─────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(GreyDivider)
                )

                // ── Favourite Locations Section ──────────────────
                PoppinsText(
                    text = stringResource(R.string.favourite_locations),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 17.dp, top = 22.dp, end = 15.dp)
                )
                if (uiState.savedLocations.isNotEmpty()) {
                    uiState.savedLocations.take(3).forEachIndexed { index, location ->
                        SavedLocationRow(
                            location = location,
                            onDeleteClick = { onDeleteSavedLocation(index) }
                        )
                    }
                }


//                if (uiState.savedLocations.isEmpty()//||uiState.savedLocations.size<=2
//                    ) {
                // Add favourite location row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAddFavLocationClick() }
                        .padding(start = 17.dp, top = 10.dp, bottom = 10.dp, end = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.saved_address),
                        contentDescription = stringResource(R.string.add),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    PoppinsText(
                        text = stringResource(if (uiState.savedLocations.isEmpty()) R.string.add_favourite_location else R.string.add_place),
                        fontSize = 14.sp
                    )
                }
//                }
//                else {
//                    // Show saved locations (max 2)
//
//                }

                // Manage saved locations row — show when at least 1 address exists
                if (uiState.savedLocations.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onManageSavedLocationClick() }
                            .padding(start = 17.dp, top = 21.dp, bottom = 20.dp, end = 17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.edit_location),
                            contentDescription = stringResource(R.string.manage),
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        PoppinsText(
                            text = stringResource(R.string.manage_saved_location),
                            fontSize = 14.sp
                        )
                    }
                }

                // ── Grey Divider ─────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(GreyDivider)
                )

                // ── Language Row ─────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChangeLanguageClick() }
                        .padding(start = 17.dp, top = 13.dp, bottom = 13.dp, end = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.language),
                        contentDescription = stringResource(R.string.language),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        PoppinsText(
                            text = stringResource(R.string.language),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        PoppinsText(
                            text = stringResource(R.string.english_gb),
                            fontSize = 13.sp,
                            color = EditProfileColor
                        )
                    }
                }

                // ── Grey Divider ─────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(GreyDivider)
                )

                // ── Logout Row ───────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLogoutClick() }
                        .padding(start = 17.dp, top = 15.dp, bottom = 20.dp, end = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.logout),
                        contentDescription = stringResource(R.string.logout),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    PoppinsText(
                        text = stringResource(R.string.logout),
                        fontSize = 14.sp
                    )
                }

                // Thin divider between logout and delete
                Divider(
                    color = Color(0xFFE0E0E0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 25.dp)
                )

                // ── Delete Account Row ───────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDeleteAccountClick() }
                        .padding(start = 17.dp, top = 20.dp, bottom = 20.dp, end = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.delete_account),
                        contentDescription = stringResource(R.string.delete),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    PoppinsText(
                        text = stringResource(R.string.delete_account),
                        fontSize = 14.sp,
                        color = InRideColors.RedNew
                    )
                }
            }
        }

        // ── Loading Overlay ──────────────────────────────────
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(60.dp)
                )
            }
        }
    }
}

// ─── Confirmation Dialog (Logout / Delete Account) ──────────
@Composable
private fun ConfirmationDialog(
    title: String,
    message: String,
    confirmText: String,
    backText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val capsuleGrey = Color(0xFFF4F4F6)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            PoppinsText(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Message
            PoppinsText(
                text = message,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = InRideColors.GreyIcon,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Buttons in a single row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Back button (grey capsule)
                PoppinsButton(
                    text = backText,
                    onClick = { onDismiss() },
                    height = 35.dp,
                    fontSize = 14.sp,
                    backgroundColor = Color(0xFFF4F4F6),
                    textColor = InRideColors.Black,
                    cornerRadius = 50.dp,

                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )

                // Confirm button (DarkBlue capsule)
                PoppinsButton(
                    text = confirmText,
                    onClick = { onConfirm() },
                    height = 35.dp,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )
            }
        }
    }
}

// ─── Delete Account Dialog ──────────────────────────────────
@Composable
private fun DeleteAccountDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            PoppinsText(
                text = stringResource(R.string.delete_account_ask),
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Message
            PoppinsText(
                text = stringResource(R.string.you_ll_lose_your_data_and_ride_n_history_from_inride_app),
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = InRideColors.GreyIcon,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Buttons in a single row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Back button (grey capsule)
                PoppinsButton(
                    text = stringResource(R.string.back),
                    onClick = { onDismiss() },
                    height = 35.dp,
                    fontSize = 13.sp,
                    backgroundColor = InRideColors.GreyButton,
                    textColor = InRideColors.Black,
                    cornerRadius = 50.dp,
                    modifier = Modifier.weight(1f)
                )

                // Delete button (red capsule)
                PoppinsButton(
                    text = stringResource(R.string.delete_account),
                    onClick = { onConfirm() },
                    height = 35.dp,
                    fontSize = 13.sp,
                    backgroundColor = InRideColors.RedNew,
                    textColor = Color.White,
                    cornerRadius = 50.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ─── Saved Location Row ──────────────────────────────────────
@Composable
private fun SavedLocationRow(
    location: SavedLocationItem,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 17.dp, top = 12.dp, bottom = 12.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search_place),
            contentDescription = stringResource(R.string.address),
            tint = Color.Unspecified,
            modifier = Modifier.size(17.dp, 22.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            PoppinsText(
                text = location.addressName,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (location.addressDescription.isNotEmpty()) {
                PoppinsText(
                    text = location.addressDescription,
                    fontSize = 11.sp,
                    color = IconTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Delete icon
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 40.dp)
                .noRippleClickable { onDeleteClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.delet_save_address),
                contentDescription = stringResource(R.string.delete),
                tint = Color.Unspecified,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ─── Delete Saved Address Dialog ────────────────────────────
@Composable
private fun DeleteSavedAddressDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(27.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PoppinsText(
                text = stringResource(R.string.delete_address),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            PoppinsText(
                text = stringResource(R.string.address_delete_confirm_message),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PoppinsButton(
                    text = stringResource(R.string.no),
                    onClick = { onDismiss() },
                    height = 35.dp,
                    fontSize = 14.sp,
                    backgroundColor = Color(0xFFF4F4F6),
                    textColor = InRideColors.Black,
                    cornerRadius = 50.dp,
                    modifier = Modifier.weight(1f)
                )

                PoppinsButton(
                    text = stringResource(R.string.yes),
                    onClick = { onConfirm() },
                    height = 35.dp,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
