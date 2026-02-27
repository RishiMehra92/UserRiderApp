package com.inride.client.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.delay

/**
 * Creates a [FocusRequester] that automatically requests focus and shows
 * the soft keyboard when the composable enters the composition.
 *
 * Usage:
 * ```
 * val focusRequester = rememberAutoFocusRequester()
 * BasicTextField(modifier = Modifier.focusRequester(focusRequester), ...)
 * ```
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun rememberAutoFocusRequester(delayMs: Long = 300L): FocusRequester {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(delayMs)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    return focusRequester
}
