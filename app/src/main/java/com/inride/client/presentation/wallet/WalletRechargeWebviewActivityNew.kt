package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.inride.client.R
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import android.graphics.Bitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of WebViewAddCArdActivity (WalletRechargeWebviewActivity)
 */
class WalletRechargeWebviewActivityNew : BaseComposeActivity() {

    private var webView: WebView? = null
    private val HYPERPAY_SUCCESS_URL = "/hyperpay/paymentUpdate"

    companion object {
        private const val TAG = "WalletRechargeWebviewNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent.getStringExtra("URL") ?: ""
        val title = intent.getStringExtra("title") ?: "Payment"

        setContent {
            InRideTheme {
                WalletRechargeWebviewScreen(
                    url = url,
                    title = title,
                    onBackClick = { performBackPressed() },
                    onWebViewCreated = { webView -> this.webView = webView }
                )
            }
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

    override fun onDestroy() {
        super.onDestroy()
        webView?.apply {
            clearCache(true)
            clearHistory()
            destroy()
        }
    }

    private fun urlRedirectionCallback(url: String) {
        try {
            Log.e(TAG, "urlRedirectionCallback: $url")

            if (url.contains(HYPERPAY_SUCCESS_URL)) {
                val intent = Intent(this, WalletBalanceActivityNew::class.java)
                startActivity(intent)
                finish()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun onUrlChange(newUrl: String) {
        urlRedirectionCallback(newUrl)
    }
}

@Composable
fun WalletRechargeWebviewScreen(
    url: String,
    title: String,
    onBackClick: () -> Unit,
    onWebViewCreated: (WebView) -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
    ) {
        // Custom TopBar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(InRideColors.White)
                .padding(start = 15.dp, end = 15.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            // Back Button
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 0.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_baseline_arrow_back_24),
                    contentDescription = "Back",
                    tint = InRideColors.Black
                )
            }

            // Title
            PoppinsText(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = InRideColors.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Shadow divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Color(0xFFF0F0F0))
        )

        // WebView
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            javaScriptCanOpenWindowsAutomatically = true
                            supportMultipleWindows()
                            useWideViewPort = true
                            builtInZoomControls = true
                        }

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isLoading = true
                                Log.e("WalletRechargeWebviewNew", "onPageStarted: $url")
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if ((view?.progress ?: 0) > 50) {
                                    isLoading = false
                                }
                            }
                        }

                        loadDataWithBaseURL("", url, "text/html", "UTF-8", "")
                        onWebViewCreated(this)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Loading Indicator
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(80.dp),
                    color = InRideColors.BlueLight
                )
            }
        }
    }
}
