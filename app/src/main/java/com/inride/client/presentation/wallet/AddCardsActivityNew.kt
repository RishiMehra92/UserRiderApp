package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class AddCardsActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(AddCardsUiState())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        setContent {
            InRideTheme {
                AddCardsScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onCardHolderChange = { onCardHolderChanged(it) },
                    onCardNumberChange = { onCardNumberChanged(it) },
                    onExpMonthChange = { onExpMonthChanged(it) },
                    onExpYearChange = { onExpYearChanged(it) },
                    onCvvChange = { onCvvChanged(it) },
                    onExpInfoClick = {
                        uiState = uiState.copy(showExpInfoDialog = true)
                    },
                    onCvvInfoClick = {
                        uiState = uiState.copy(showCvvInfoDialog = true)
                    },
                    onAddCardClick = { validateAndAddCard() },
                    onExpInfoDismiss = {
                        uiState = uiState.copy(showExpInfoDialog = false)
                    },
                    onCvvInfoDismiss = {
                        uiState = uiState.copy(showCvvInfoDialog = false)
                    }
                )
            }
        }
    }

    private fun onCardHolderChanged(text: String) {
        uiState = uiState.copy(cardHolder = text)
    }

    private fun onCardNumberChanged(text: String) {
        val iconRes = when {
            text.isNotEmpty() && text[0] == '4' -> R.drawable.ic_visa
            text.isNotEmpty() && text[0] == '5' -> R.drawable.ic_master
            else -> R.drawable.ic_debitcard
        }
        uiState = uiState.copy(
            cardNumber = text,
            cardIconRes = iconRes
        )
    }

    private fun onExpMonthChanged(text: String) {
        val shouldFocusYear = text.length == 2
        uiState = uiState.copy(
            expMonth = text,
            focusYearField = shouldFocusYear,
            focusCvvField = false,
            focusMonthField = false
        )
    }

    private fun onExpYearChanged(text: String) {
        if (text.isEmpty()) {
            // When year is cleared, focus back to month
            uiState = uiState.copy(
                expYear = text,
                focusMonthField = true,
                focusYearField = false,
                focusCvvField = false
            )
        } else {
            val shouldFocusCvv = text.length == 2
            uiState = uiState.copy(
                expYear = text,
                focusCvvField = shouldFocusCvv,
                focusYearField = false,
                focusMonthField = false
            )
        }
    }

    private fun onCvvChanged(text: String) {
        if (text.isEmpty()) {
            // When CVV is cleared, focus back to year
            uiState = uiState.copy(
                cvv = text,
                focusYearField = false,
                focusCvvField = false,
                focusMonthField = false
            )
        } else {
            uiState = uiState.copy(
                cvv = text,
                focusYearField = false,
                focusCvvField = false,
                focusMonthField = false
            )
        }
    }

    private fun validateAndAddCard() {
        val cardNumber = uiState.cardNumber
        val month = uiState.expMonth.toIntOrNull() ?: 0
        val year = uiState.expYear.toIntOrNull() ?: 0
        val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString().substring(2).toInt()
        val cvv = uiState.cvv

        when {
            cardNumber == "0" || cardNumber.length != 16 ->
                Toast.makeText(this, "Please enter valid card", Toast.LENGTH_SHORT).show()
            month > 12 || month == 0 ->
                Toast.makeText(this, "Please enter valid month", Toast.LENGTH_SHORT).show()
            year < currentYear ->
                Toast.makeText(this, "Please enter valid year", Toast.LENGTH_SHORT).show()
            cvv == "0" || cvv.length != 3 ->
                Toast.makeText(this, "Please enter valid CVV", Toast.LENGTH_SHORT).show()
            else ->
                Toast.makeText(this, "Done", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performBackPressed() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        performBackPressed()
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
