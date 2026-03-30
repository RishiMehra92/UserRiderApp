package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class MoneyTransferSuccessActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(MoneyTransferSuccessUiState())
    private var fromType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        fromType = intent.getStringExtra("From") ?: getString(R.string.send_credits)

        val message = if (fromType == getString(R.string.send_credits)) {
            getString(R.string.credit_sent_successfully)
        } else {
            getString(R.string.credit_request_sent)
        }

        uiState = uiState.copy(message = message)

        setContent {
            InRideTheme {
                MoneyTransferSuccessScreen(
                    uiState = uiState,
                    onBackToHomeClick = { navigateToHome() },
                    onNewRequestClick = { navigateToNewRequest() }
                )
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivityNew::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finishAffinity()
    }

    private fun navigateToNewRequest() {
        val intent = Intent(this, SendCreditActivityNew::class.java)
        intent.putExtra("From", fromType)
        startActivity(intent)
        finish()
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
