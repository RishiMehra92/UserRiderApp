package com.inride.client.presentation.account

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.inride.client.presentation.theme.PoppinsFamily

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
    val showDeleteAccountDialog: Boolean = false
)

data class SavedLocationItem(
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
    onDeleteAccountDismiss: () -> Unit = {}
) {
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
        ConfirmationDialog(
            title = stringResource(R.string.delete_account_ask),
            message = stringResource(R.string.you_ll_lose_your_data_and_ride_n_history_from_inride_app),
            confirmText = stringResource(R.string.delete_account),
            backText = stringResource(R.string.back),
            onConfirm = onDeleteAccountConfirm,
            onDismiss = onDeleteAccountDismiss
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(InRideColors.White)) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Toolbar ──────────────────────────────────────────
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
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back_black_new),
                        contentDescription = "Back",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.title_my_profile),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = InRideColors.Black,
                    modifier = Modifier.weight(1f)
                )

                // Edit button
                Text(
                    text = stringResource(R.string.edit),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = InRideColors.DarkBlue,
                    modifier = Modifier
                        .clickable { onEditProfileClick() }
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
                        .fillMaxWidth()
                        .clickable { onEditProfileClick() },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile image
                    if (uiState.userImageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = uiState.userImageUrl,
                            contentDescription = "Profile",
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
                            contentDescription = "Profile",
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // User name
                    if (uiState.userName.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = uiState.userName,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = InRideColors.Black
                        )
                    }

                    // Phone
                    if (uiState.userPhone.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.userPhone,
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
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
                        painter = painterResource(R.drawable.ic_email),
                        contentDescription = "Email",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(9.dp))

                    Text(
                        text = uiState.userEmail,
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = InRideColors.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (uiState.isEmailVerified) {
                        Icon(
                            painter = painterResource(R.drawable.ic_verified_blue),
                            contentDescription = "Verified",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.verify),
                            fontFamily = PoppinsFamily,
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
                Text(
                    text = stringResource(R.string.favourite_locations),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    modifier = Modifier.padding(start = 17.dp, top = 22.dp, end = 15.dp)
                )

                if (uiState.savedLocations.isEmpty()) {
                    // Add favourite location row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddFavLocationClick() }
                            .padding(start = 17.dp, top = 20.dp, bottom = 20.dp, end = 17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_new_saved_selected_location),
                            contentDescription = "Add",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = stringResource(R.string.add_favourite_location),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = InRideColors.Black
                        )
                    }
                } else {
                    // Show saved locations (max 2)
                    uiState.savedLocations.take(2).forEach { location ->
                        SavedLocationRow(location)
                    }
                }

                // Manage saved locations row
                if (uiState.savedLocations.size > 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onManageSavedLocationClick() }
                            .padding(start = 17.dp, top = 21.dp, bottom = 20.dp, end = 17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.mng_save_loc_ic),
                            contentDescription = "Manage",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = stringResource(R.string.manage_saved_location),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = InRideColors.Black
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
                        painter = painterResource(R.drawable.lang_ic),
                        contentDescription = "Language",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.language),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = InRideColors.Black
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.english_gb),
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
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
                        painter = painterResource(R.drawable.logout_icon),
                        contentDescription = "Logout",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.logout),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = InRideColors.Black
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
                        painter = painterResource(R.drawable.remove_icon),
                        contentDescription = "Delete",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.delete_account),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = InRideColors.Black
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
                .padding(27.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = title,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Message
            Text(
                text = message,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = InRideColors.GreyIcon,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Confirm button (DarkBlue capsule)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(35.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onConfirm() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = confirmText,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            // Back button (grey capsule)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .height(35.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(capsuleGrey)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = backText,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                )
            }
        }
    }
}

// ─── Saved Location Row ──────────────────────────────────────
@Composable
private fun SavedLocationRow(location: SavedLocationItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 17.dp, top = 12.dp, bottom = 12.dp, end = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_new_saved_selected_location),
            contentDescription = "Location",
            tint = Color.Unspecified,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = location.addressName,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = InRideColors.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (location.addressDescription.isNotEmpty()) {
                Text(
                    text = location.addressDescription,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = IconTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
