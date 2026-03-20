package com.inride.client.presentation.composables

import android.app.Activity
import android.content.Context
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

/**
 * Bridge object providing @JvmStatic methods so Java Activity callers can
 * set up Compose-based screens without touching Compose APIs directly.
 */
object ScreenBridge {

    // ─── Enter Promocode Screen ─────────────────────────────────────

    class PromocodeScreenState {
        var promocode by mutableStateOf("")
        var resultMessage by mutableStateOf("")
        var resultIsError by mutableStateOf(false)
        var isLoading by mutableStateOf(false)
    }

    interface PromocodeCallback {
        fun onApply(promocode: String)
        fun onBack()
    }

    @JvmStatic
    fun createPromocodeScreen(
        context: Context,
        callback: PromocodeCallback
    ): Pair<View, PromocodeScreenState> {
        val state = PromocodeScreenState()
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                EnterPromocodeScreen(
                    promocode = state.promocode,
                    onPromocodeChange = { state.promocode = it },
                    resultMessage = state.resultMessage,
                    isLoading = state.isLoading,
                    onBackClick = { callback.onBack() },
                    onApplyClick = { callback.onApply(state.promocode) },
                    onClearClick = {
                        state.promocode = ""
                        state.resultMessage = ""
                    }
                )
            }
        }
        return Pair(composeView, state)
    }

    // ─── Payment Card / Custom UI Screen ────────────────────────────

    class PaymentCardScreenState {
        var cardHolder by mutableStateOf("")
        var cardNumber by mutableStateOf("")
        var expMonth by mutableStateOf("")
        var expYear by mutableStateOf("")
        var cvv by mutableStateOf("")
        var payButtonText by mutableStateOf("Pay Now")
        var isSecureInfoVisible by mutableStateOf(false)
        var verifyOrderText by mutableStateOf("")
    }

    interface PaymentCardCallback {
        fun onPay(cardHolder: String, cardNumber: String, expMonth: String, expYear: String, cvv: String)
        fun onBack()
        fun onExpInfoClick()
        fun onCvvInfoClick()
    }

    @JvmStatic
    fun createPaymentCardScreen(
        context: Context,
        callback: PaymentCardCallback
    ): Pair<View, PaymentCardScreenState> {
        val state = PaymentCardScreenState()
        val composeView = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                PaymentCardScreen(
                    cardHolder = state.cardHolder,
                    onCardHolderChange = { state.cardHolder = it },
                    cardNumber = state.cardNumber,
                    onCardNumberChange = { state.cardNumber = it },
                    expMonth = state.expMonth,
                    onExpMonthChange = { state.expMonth = it },
                    expYear = state.expYear,
                    onExpYearChange = { state.expYear = it },
                    cvv = state.cvv,
                    onCvvChange = { state.cvv = it },
                    payButtonText = state.payButtonText,
                    isSecureInfoVisible = state.isSecureInfoVisible,
                    verifyOrderText = state.verifyOrderText,
                    onBackClick = { callback.onBack() },
                    onPayClick = {
                        callback.onPay(state.cardHolder, state.cardNumber, state.expMonth, state.expYear, state.cvv)
                    },
                    onExpInfoClick = { callback.onExpInfoClick() },
                    onCvvInfoClick = { callback.onCvvInfoClick() }
                )
            }
        }
        return Pair(composeView, state)
    }
}
