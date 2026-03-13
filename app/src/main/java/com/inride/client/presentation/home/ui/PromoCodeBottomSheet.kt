package com.inride.client.presentation.home.ui

import android.content.Context
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText

/**
 * State holder for the Promo Code bottom sheet.
 */
data class PromoCodeSheetState(
    val isVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val isError: Boolean = false,
    val successMessage: String = "",
    val isSuccess: Boolean = false
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoCodeBottomSheet(
    state: PromoCodeSheetState,
    onApplyCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var promoCode by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null
    ) {
        // BackHandler INSIDE ModalBottomSheet content — the sheet runs in its own
        // popup window, so only a BackHandler here can intercept back press before
        // the keyboard consumes it. This ensures a single back press closes the
        // entire sheet (keyboard + bottom sheet) instead of just hiding the keyboard.
        BackHandler(enabled = true) {
            onDismiss()
        }

        // Configure the popup window to use ADJUST_RESIZE so the sheet
        // sticks directly above the keyboard without a gap.
        val view = LocalView.current
        LaunchedEffect(Unit) {
            try {
                val rootView = view.rootView
                (rootView.layoutParams as? WindowManager.LayoutParams)?.let { lp ->
                    lp.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                            WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED
                    val wm = rootView.context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                    wm?.updateViewLayout(rootView, lp)
                }
            } catch (_: Exception) {
                // Fallback: if we can't modify the popup window, the sheet
                // still works — keyboard just may not stick perfectly.
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 16.dp)
        ) {
            // Header row: title + close icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PoppinsText(
                    text = stringResource(R.string.enter_promo_code),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(R.drawable.down_arrow_ic),
                    contentDescription = "Close",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onDismiss() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Promo code input field
            OutlinedTextField(
                value = promoCode,
                onValueChange = { promoCode = it.uppercase() },
                placeholder = {
                    PoppinsText(
                        text = stringResource(R.string.enter_promo_code),
                        fontSize = 14.sp,
                        color = Color(0xFF9E9E9E)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (promoCode.isNotBlank() && !state.isLoading) {
                            onApplyCode(promoCode.trim())
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = InRideColors.DarkBlue,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    cursorColor = InRideColors.Black,
                    focusedTextColor = InRideColors.Black,
                    unfocusedTextColor = InRideColors.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .focusRequester(focusRequester)
            )

            // Error message
            if (state.isError && state.errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                PoppinsText(
                    text = state.errorMessage,
                    fontSize = 12.sp,
                    color = Color(0xFFE53935),
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
            }

            // Success message
            if (state.isSuccess && state.successMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                PoppinsText(
                    text = state.successMessage,
                    fontSize = 12.sp,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Apply Code button
            PoppinsButton(
                text = stringResource(R.string.apply_code),
                onClick = {
                    if (promoCode.isNotBlank()) {
                        onApplyCode(promoCode.trim())
                    }
                },
                isEnabled = promoCode.isNotBlank() && !state.isLoading,
                isLoading = state.isLoading,

                cornerRadius = 28.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
