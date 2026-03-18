package com.inride.client.presentation.webview

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebViewClient
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.databinding.ActivityTermaConditionBinding
import com.inride.client.core.receiver.MyReceiver
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of TermaConditionActivity (MVVM + Hilt migration).
 * Replaces the old TermaConditionActivity for migrated flow.
 * Old TermaConditionActivity.java is NOT modified or deleted.
 *
 * No ViewModel needed — this screen only loads a static Terms/Privacy URL in a WebView.
 */
@AndroidEntryPoint
class TermaConditionActivityNew : BaseActivity() {

    private lateinit var binding: ActivityTermaConditionBinding

    private var mReceiver: BroadcastReceiver? = null
    private var url: String = ""

    companion object {
        private const val TAG = "TermaConditionNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTermaConditionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val heading = intent.getStringExtra("Heading").orEmpty()

        if (heading == "Terms") {
            binding.toolBar.tvToolbarTitle.text = getString(R.string.terms_conditions_new)
            url = "https://www.in-ride.com/site/terms"
        } else {
            binding.toolBar.tvToolbarTitle.text = getString(R.string.privacy_policy_new)
            url = "https://www.in-ride.com/site/terms"
        }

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
