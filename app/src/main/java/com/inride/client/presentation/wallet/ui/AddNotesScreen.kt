package com.inride.client.presentation.wallet.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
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
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.rememberAutoFocusRequester
import com.inride.client.presentation.theme.noRippleClickable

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

            Text(
                text = stringResource(R.string.add_notes),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InRideColors.Black,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Note text field with border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp, vertical = 10.dp)
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFFD0D0D0), RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            if (uiState.noteText.isEmpty()) {
                Text(
                    text = stringResource(R.string.add_notes),
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = Color(0xFFAAAAAA)
                )
            }

            BasicTextField(
                value = uiState.noteText,
                onValueChange = onNoteChange,
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.DarkBlue),
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester)
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Done Button
        PoppinsButton(
            text = stringResource(R.string.done),
            onClick = onDoneClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp),
            height = 55.dp,
            fontWeight = FontWeight.SemiBold,
            isEnabled = isDoneEnabled,
            disabledBackgroundColor = Color(0xFFE0E0E0),
            disabledTextColor = Color(0xFF888888)
        )
    }
}
