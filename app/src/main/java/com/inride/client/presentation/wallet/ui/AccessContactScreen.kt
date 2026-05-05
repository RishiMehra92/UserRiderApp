package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.components.PoppinsTextField
import com.inride.client.presentation.components.InRideToolbar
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
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ── Toolbar ──

        InRideToolbar(
            title = stringResource(R.string.send_credits),
            onBackClick = onBackClick
        )

        // ── Search Bar ──
        PoppinsTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            placeholder = stringResource(R.string.search),
            backgroundColor = Color(0xFFF5F5F5),
            borderColor = Color.Transparent,
            cornerRadius = 8.dp,
            minHeight = 45.dp,
            focusRequester = focusRequester,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    Image(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = "Clear",
                        modifier = Modifier
                            .size(20.dp)
                            .noRippleClickable { onSearchChange("") }
                    )
                }
            }
        )


        // ── "Transfer to unsaved number" button ──
        PoppinsText(
            text = stringResource(R.string.transfer_to_unsaved_number),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = InRideColors.DarkBlue,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNewPhoneNumberClick() }
                .padding(horizontal = 20.dp, vertical = 12.dp)
        )

        // ── "Contact List" label ──
        PoppinsText(
            text = stringResource(R.string.contact_list),
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 10.dp)
        )

        // ── Permission denied message ──
        if (uiState.permissionDenied) {
            PoppinsText(
                text = stringResource(R.string.permission_denied_read_contacts),
                fontSize = 14.sp,
                color = Color(0xFF888888),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
            )
        }

        // ── Contact List or Empty View ──
        if (!uiState.isLoading && uiState.filteredContacts.isEmpty() && !uiState.permissionDenied) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 80.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.ic_contacts_empty), // Ensure this exists or use a generic one
                        contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        alpha = 0.5f
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PoppinsText(
                        text = stringResource(R.string.no_contacts_found),
                        fontSize = 16.sp,
                        color = Color(0xFF888888),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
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

        PoppinsText(
            text = contact.name,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(3.dp))

        PoppinsText(
            text = contact.phoneNumber,
            fontSize = 14.sp,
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
