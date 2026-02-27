package com.inride.client.presentation.wallet.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.wallet.ContactModel
import com.inride.client.presentation.theme.noRippleClickable

// ─────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────

data class AccessContactUiState(
    val searchQuery: String = "",
    val contacts: List<ContactModel> = emptyList(),
    val filteredContacts: List<ContactModel> = emptyList(),
    val isLoading: Boolean = false,
    val permissionDenied: Boolean = false
)

// ─────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun AccessContactScreen(
    uiState: AccessContactUiState,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onNewPhoneNumberClick: () -> Unit,
    onContactClick: (ContactModel) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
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
                Image(
                    painter = painterResource(R.drawable.ic_back_black_new),
                    contentDescription = "Back",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // ── Search Bar ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .height(45.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF5F5F5))
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (uiState.searchQuery.isEmpty()) {
                Text(
                    text = stringResource(R.string.search),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = Color(0xFFAAAAAA)
                )
            }

            BasicTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.DarkBlue),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ── "Transfer to unsaved number" button ──
        Text(
            text = stringResource(R.string.transfer_to_unsaved_number),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNewPhoneNumberClick() }
                .padding(horizontal = 30.dp, vertical = 12.dp)
        )

        // ── "Contact List" label ──
        Text(
            text = stringResource(R.string.contact_list),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = InRideColors.Black,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 10.dp)
        )

        // ── Permission denied message ──
        if (uiState.permissionDenied) {
            Text(
                text = "Permission denied to read contacts",
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = Color(0xFF888888),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
            )
        }

        // ── Contact List ──
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
        ) {
            items(uiState.filteredContacts) { contact ->
                ContactRow(
                    contact = contact,
                    onClick = { onContactClick(contact) }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Contact Row
// ─────────────────────────────────────────────────────────────

@Composable
private fun ContactRow(
    contact: ContactModel,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = contact.name,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = InRideColors.Black
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = contact.phoneNumber,
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = Color(0xFF888888)
        )

        Spacer(modifier = Modifier.height(5.dp))

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFE7E7E7))
        )
    }
}
