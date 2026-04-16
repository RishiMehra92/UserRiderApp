package com.inride.client.presentation.auth.signup.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsFamily
import com.inride.client.presentation.theme.noRippleClickable

// ─── Screen State ─────────────────────────────────────────────
data class SignupNameUiState(
    val name: String = "",
    val isNameError: Boolean = false,
    val selectedGenderIndex: Int = 0, // 0 = unselected
    val isGenderError: Boolean = false,
    val genderOptions: List<String> = emptyList()
)

@Composable
fun SignupNameScreen(
    uiState: SignupNameUiState,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onClearName: () -> Unit,
    onGenderSelected: (Int) -> Unit,
    onContinueClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
            .imePadding()
    ) {
        // ── Toolbar ──────────────────────────────────────────
        SignupToolbar(
            title = stringResource(R.string.enter_your_info),
            onBackClick = onBackClick
        )

        // ── Form Content ─────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Name input with floating label
            NameInputField(
                name = uiState.name,
                isError = uiState.isNameError,
                onNameChange = onNameChange,
                onClearName = onClearName,
                modifier = Modifier.focusRequester(focusRequester)
            )

            Spacer(modifier = Modifier.height(25.dp))

            // Gender dropdown
            GenderDropdown(
                genderOptions = uiState.genderOptions,
                selectedIndex = uiState.selectedGenderIndex,
                isError = uiState.isGenderError,
                onGenderSelected = { index ->
                    focusManager.clearFocus()
                    onGenderSelected(index)
                }
            )
        }

        // ── Continue Button ──────────────────────────────────
        PoppinsButton(
            text = stringResource(R.string.continue_text),
            onClick = { onContinueClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 20.dp)
        )
    }
}

// ─── Toolbar ─────────────────────────────────────────────────
@Composable
private fun SignupToolbar(
    title: String,
    onBackClick: () -> Unit
) {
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
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        PoppinsText(
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = InRideColors.DarkBlue
        )
    }
}

// ─── Name Input ──────────────────────────────────────────────
@Composable
private fun NameInputField(
    name: String,
    isError: Boolean,
    onNameChange: (String) -> Unit,
    onClearName: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isError) InRideColors.Red else InRideColors.DarkBlue

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(InRideColors.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (name.isEmpty()) {
                PoppinsText(
                    text = stringResource(R.string.fullname),
                    color = InRideColors.GreyIcon
                )
            }
            BasicTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PoppinsFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = InRideColors.Black
                ),
                cursorBrush = SolidColor(InRideColors.Black),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (name.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_cross_internal),
                contentDescription = stringResource(R.string.clear),
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClearName() }
            )
        }
    }
}

// ─── Gender Dropdown ─────────────────────────────────────────
@Composable
private fun GenderDropdown(
    genderOptions: List<String>,
    selectedIndex: Int,
    isError: Boolean,
    onGenderSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val borderColor = if (isError) InRideColors.Red else Color(0xFFF7F7F7)
    val displayText = if (selectedIndex > 0 && selectedIndex < genderOptions.size) {
        genderOptions[selectedIndex]
    } else {
        genderOptions.getOrElse(0) { stringResource(R.string.select_gender) }
    }
    val textColor = if (selectedIndex > 0) InRideColors.Black else InRideColors.GreyIcon
    val focusManager = LocalFocusManager.current

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isError) 1.dp else 0.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(8.dp)
                )
                .clip(RoundedCornerShape(8.dp))
                .background(if (isError) InRideColors.White else Color(0xFFF7F7F7))
                .clickable {
                    focusManager.clearFocus()
                    expanded = true
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PoppinsText(
                text = displayText,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_down_countrycode),
                contentDescription = stringResource(R.string.expand),
                tint = Color.Unspecified,
                modifier = Modifier.size(12.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(InRideColors.White)
        ) {
            genderOptions.forEachIndexed { index, gender ->
                if (index > 0) { // Skip "Select Gender" placeholder
                    DropdownMenuItem(
                        text = {
                            PoppinsText(
                                text = gender,
                                color = InRideColors.Black
                            )
                        },
                        onClick = {
                            onGenderSelected(index)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
