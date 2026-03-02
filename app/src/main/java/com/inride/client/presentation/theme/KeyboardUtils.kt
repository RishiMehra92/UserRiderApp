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

/**
 * Simple wrapper around [SoftwareKeyboardController] that hides
 * the experimental API from call sites.
 */
class KeyboardController internal constructor(
    private val showAction: () -> Unit,
    private val hideAction: () -> Unit
) {
    fun show() = showAction()
    fun hide() = hideAction()
}

/**
 * Returns a [KeyboardController] for showing/hiding the keyboard.
 *
 * Usage:
 * ```
 * val keyboard = rememberKeyboardController()
 * Button(onClick = { keyboard?.show() })
 * ```
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun rememberKeyboardController(): KeyboardController? {
    val controller = LocalSoftwareKeyboardController.current
    return remember(controller) {
        controller?.let {
            KeyboardController(
                showAction = { it.show() },
                hideAction = { it.hide() }
            )
        }
    }
}
