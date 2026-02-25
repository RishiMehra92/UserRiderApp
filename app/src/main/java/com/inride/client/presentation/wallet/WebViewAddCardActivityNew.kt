package com.inride.client.presentation.wallet

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.databinding.ActivityWalletRechargeWebviewBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WebViewAddCardActivityNew : BaseActivity() {

    private lateinit var binding: ActivityWalletRechargeWebviewBinding
    private var urlToLoad = ""
    private var title = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletRechargeWebviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        urlToLoad = intent.getStringExtra("URL") ?: ""
        title = intent.getStringExtra("title") ?: getString(R.string.add_card)

        binding.textViewTitle.text = title
        binding.imageViewBack.setOnClickListener {
            if (binding.webview.canGoBack()) {
                binding.webview.goBack()
            } else {
                finish()
            }
        }

        initializeWebView()
    }

    private fun initializeWebView() {
        binding.webview.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        binding.webview.webChromeClient = WebChromeClient()
        binding.webview.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                binding.progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.progressBar.visibility = View.GONE

                if (url?.contains("/hyperpay/paymentUpdate") == true) {
                    onPaymentSuccess()
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.contains("/hyperpay/paymentUpdate")) {
                    onPaymentSuccess()
                    return true
                }
                return false
            }
        }

        if (urlToLoad.isNotEmpty()) {
            binding.webview.loadUrl(urlToLoad)
        }
    }

    private fun onPaymentSuccess() {
        val intent = Intent(this, WalletBalanceActivityNew::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {
        if (binding.webview.canGoBack()) {
            binding.webview.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
