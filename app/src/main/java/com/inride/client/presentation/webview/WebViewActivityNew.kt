package com.inride.client.presentation.webview

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.presentation.composables.WebViewScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of WebViewActivity (MVVM + Hilt migration).
 * Replaces the old WebViewActivity for migrated flow.
 * Old WebViewActivity.java is NOT modified or deleted.
 *
 * No ViewModel needed — this screen only loads a static URL in a WebView.
 */
@AndroidEntryPoint
class WebViewActivityNew : BaseActivity() {

    private var mReceiver: BroadcastReceiver? = null
    private var url: String = "http://www.bee-ride.com/"
    private var webViewRef: WebView? = null

    companion object {
        private const val TAG = "WebViewActivityNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var showLoading by mutableStateOf(true)
        val loadUrl: String = url

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                WebViewScreen(
                    title = "",
                    onBackClick = { onBackPressedDispatcher.onBackPressed() },
                    showLoading = showLoading,
                    webViewContent = {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.apply {
                                        javaScriptEnabled = true
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        domStorageEnabled = true
                                    }
                                    loadUrl(loadUrl)
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                            super.onPageFinished(view, loadedUrl)
                                            evaluateJavascript("myFunction()", null)
                                            showLoading = false
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            super.onReceivedError(view, request, error)
                                            showLoading = true
                                        }
                                    }
                                    webViewRef = this
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
            }
        }
        setContentView(composeView)

        loadView()
    }

    override fun onResume() {
        super.onResume()
        mReceiver = MyReceiver(this)
        broadcastIntent()
    }

    private fun broadcastIntent() {
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    private fun loadView() {
        // WebView configuration is now done in the AndroidView factory
    }
}
