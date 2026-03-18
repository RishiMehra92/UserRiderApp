package com.inride.client.presentation.webview

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebViewClient
import com.inride.client.core.base.BaseActivity
import com.inride.client.databinding.ActivityWebViewBinding
import com.inride.client.core.receiver.MyReceiver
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

    private lateinit var binding: ActivityWebViewBinding

    private var mReceiver: BroadcastReceiver? = null
    private var url: String = "http://www.bee-ride.com/"

    companion object {
        private const val TAG = "WebViewActivityNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Topbar views — include has android:id="@+id/toolBar" so ViewBinding generates binding.toolBar
        binding.toolBar.tvToolbarTitle.text = ""
        binding.toolBar.rrBackView.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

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
        binding.webview.settings.apply {
            javaScriptEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            domStorageEnabled = true
        }

        binding.webview.loadUrl(url)

        binding.webview.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: android.webkit.WebView?, loadedUrl: String?) {
                super.onPageFinished(view, loadedUrl)
                binding.webview.loadUrl("javascript:myFunction()")
                binding.relSearching.visibility = View.GONE
                binding.rrFullview.visibility = View.GONE
                binding.webview.visibility = View.VISIBLE
            }

            override fun onReceivedError(
                view: android.webkit.WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                binding.relSearching.visibility = View.VISIBLE
                binding.rrFullview.visibility = View.VISIBLE
                binding.webview.visibility = View.GONE
            }
        }
    }
}
