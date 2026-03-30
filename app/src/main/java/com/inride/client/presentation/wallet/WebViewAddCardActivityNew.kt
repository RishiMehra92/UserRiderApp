package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class WebViewAddCardActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(WebViewAddCardUiState())
    private var webViewRef: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        changeLang()

        val urlToLoad = intent.getStringExtra("URL") ?: ""
        val title = intent.getStringExtra("title") ?: getString(R.string.add_card)

        uiState = WebViewAddCardUiState(
            url = urlToLoad,
            title = title
        )

        setContent {
            InRideTheme {
                WebViewAddCardScreen(
                    uiState = uiState,
                    onBackClick = {
                        val wv = webViewRef
                        if (wv != null && wv.canGoBack()) {
                            wv.goBack()
                        } else {
                            finish()
                        }
                    },
                    onPaymentSuccess = { onPaymentSuccess() },
                    onWebViewCreated = { webView ->
                        webViewRef = webView
                    }
                )
            }
        }
    }

    private fun onPaymentSuccess() {
        val intent = Intent(this, WalletBalanceActivityNew::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webViewRef?.apply {
            clearCache(true)
            clearHistory()
            destroy()
        }
        webViewRef = null
        super.onDestroy()
    }

    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
