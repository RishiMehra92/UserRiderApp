package com.inride.client.presentation.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.components.PoppinsButton
import com.inride.client.presentation.components.PoppinsTextField
import com.inride.client.presentation.theme.rememberAutoFocusRequester

data class AddNotesUiState(
    val noteText: String = ""
)

@Composable
fun AddNotesScreen(
    uiState: AddNotesUiState,
    onBackClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    onDoneClick: () -> Unit
) {
    val focusRequester = rememberAutoFocusRequester()
    val isDoneEnabled = uiState.noteText.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        // Toolbar
        InRideToolbar(
            title = stringResource(R.string.add_notes),
            onBackClick = onBackClick
        )


        // Note text field with border
        PoppinsTextField(
            value = uiState.noteText,
            onValueChange = onNoteChange,
            placeholder = stringResource(R.string.add_notes),
            fontSize = 16.sp,
            singleLine = false,
            minHeight = 150.dp,
            cornerRadius = 12.dp,
            borderColor = Color(0xFFD0D0D0),
            focusRequester = focusRequester,
            modifier = Modifier.padding(horizontal = 25.dp, vertical = 10.dp)
        )

        Spacer(modifier = Modifier.height(15.dp))

        // Done Button
        PoppinsButton(
            text = stringResource(R.string.done),
            onClick = onDoneClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp),
            fontWeight = FontWeight.SemiBold,
            isEnabled = isDoneEnabled,
            disabledBackgroundColor = Color(0xFFE0E0E0),
            disabledTextColor = Color(0xFF888888)
        )
    }
}
