package com.inride.client.presentation.account.editaccount

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

// ─── Screen State ─────────────────────────────────────────────
data class EditAccountUiState(
    val userName: String = "",
    val originalUserName: String = "",
    val isNameError: Boolean = false,
    val selectedGenderIndex: Int = 0,
    val isGenderError: Boolean = false,
    val genderOptions: List<String> = emptyList(),
    val phoneNumber: String = "",
    val profileImageUrl: String = "",
    val profileImageBitmap: Bitmap? = null,
    val isLoading: Boolean = false,
    val isImageUploading: Boolean = false,
    val showDoneButton: Boolean = false
)

private val GreyBackground = Color(0xFFF7F7F7)
private val IconTint = Color(0xFF595968)

@Composable
fun EditAccountScreen(
    uiState: EditAccountUiState,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onClearName: () -> Unit,
    onGenderSelected: (Int) -> Unit,
    onProfileImageClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .imePadding()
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
                text = stringResource(R.string.edit_profile),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = InRideColors.Black
            )
        }

        // ── Scrollable Content ───────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Profile Image ────────────────────────────────
            Box(
                modifier = Modifier.clickable { onProfileImageClick() },
                contentAlignment = Alignment.BottomEnd
            ) {
                if (uiState.profileImageBitmap != null) {
                    Image(
                        bitmap = uiState.profileImageBitmap.asImageBitmap(),
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else if (uiState.profileImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = uiState.profileImageUrl,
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

                // Edit pencil icon
                Image(
                    painter = painterResource(R.drawable.editpencil),
                    contentDescription = "Edit",
                    modifier = Modifier.size(22.dp)
                )
            }

            // Image uploading indicator
            if (uiState.isImageUploading) {
                Spacer(modifier = Modifier.height(8.dp))
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Name Field ───────────────────────────────────
            val nameBorderColor = if (uiState.isNameError) InRideColors.Red else Color.Transparent
            val nameBgColor = if (uiState.isNameError) InRideColors.White else GreyBackground

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(60.dp)
                    .background(nameBgColor, RoundedCornerShape(8.dp))
                    .border(
                        width = if (uiState.isNameError) 1.dp else 0.dp,
                        color = nameBorderColor,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.name),
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        color = IconTint
                    )
                    BasicTextField(
                        value = uiState.userName,
                        onValueChange = onNameChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = InRideColors.Black
                        ),
                        cursorBrush = SolidColor(InRideColors.Black),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (uiState.userName.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_cross_internal),
                        contentDescription = "Clear",
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onClearName() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Gender Dropdown ──────────────────────────────
            GenderDropdownField(
                selectedIndex = uiState.selectedGenderIndex,
                options = uiState.genderOptions,
                isError = uiState.isGenderError,
                onSelected = onGenderSelected
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Phone Field (read-only) ──────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(60.dp)
                    .background(GreyBackground, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.phone_num),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = IconTint
                )
                Text(
                    text = uiState.phoneNumber,
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Info Message ─────────────────────────────────
            Text(
                text = "Your phone number can't be changed. if you want to link your account to another phone number ,please contact customer support.",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = IconTint,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }

        // ── Done Button (bottom) ─────────────────────────────
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = InRideColors.DarkBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(36.dp)
                )
            }
        } else if (uiState.showDoneButton) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 16.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(InRideColors.DarkBlue)
                    .clickable { onDoneClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.done),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InRideColors.White
                )
            }
        }
    }
}

// ─── Gender Dropdown ─────────────────────────────────────────
@Composable
private fun GenderDropdownField(
    selectedIndex: Int,
    options: List<String>,
    isError: Boolean,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val borderColor = if (isError) InRideColors.Red else Color.Transparent
    val bgColor = if (isError) InRideColors.White else GreyBackground
    val displayText = if (selectedIndex in options.indices) options[selectedIndex] else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(bgColor, RoundedCornerShape(8.dp))
                .border(
                    width = if (isError) 1.dp else 0.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = displayText,
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = if (selectedIndex == 0) IconTint else InRideColors.Black,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_down_countrycode),
                contentDescription = "Expand",
                tint = Color.Unspecified,
                modifier = Modifier.size(12.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEachIndexed { index, label ->
                if (index > 0) { // Skip "Select Gender" placeholder
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = label,
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                color = InRideColors.Black
                            )
                        },
                        onClick = {
                            onSelected(index)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
