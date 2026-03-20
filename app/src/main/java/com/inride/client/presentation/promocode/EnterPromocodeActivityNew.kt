package com.inride.client.presentation.promocode

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.composables.EnterPromocodeScreen
import com.inride.client.presentation.composables.ScreenBridge
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint

/**
 * MVVM + Hilt replacement for EnterPromocodeActivity.
 * Uses Compose UI via ScreenBridge instead of ViewBinding.
 */
@AndroidEntryPoint
class EnterPromocodeActivityNew : BaseActivity() {

    private val viewModel: EnterPromocodeViewModel by viewModels()
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var screenState: ScreenBridge.PromocodeScreenState

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        val screenResult = ScreenBridge.createPromocodeScreen(
            context = this,
            callback = object : ScreenBridge.PromocodeCallback {
                override fun onApply(promocode: String) {
                    if (promocode.isEmpty()) {
                        screenState.resultMessage = getString(R.string.please_enter_code)
                        screenState.resultIsError = true
                    } else {
                        callEnterPromoCode(promocode)
                    }
                }

                override fun onBack() {
                    Utils.hideKeyboard(this@EnterPromocodeActivityNew)
                    onBackPressed()
                }
            }
        )
        setContentView(screenResult.first)
        screenState = screenResult.second

        observeViewModel()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.promoCodeState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    screenState.isLoading = true
                }
                is BaseResult.Success -> {
                    screenState.isLoading = false
                    handlePromoCodeResponse(result.data)
                }
                is BaseResult.Error -> {
                    screenState.isLoading = false
                    Toast.makeText(this, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ENTER PROMO CODE (mirrors old callEnterPromoCode)
    // ─────────────────────────────────────────────────────────────

    private fun callEnterPromoCode(promoCode: String) {
        val params = HashMap<String, String>().apply {
            put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@EnterPromocodeActivityNew, Preferences.ACCESS_TOKEN))
            put("code", promoCode)
            HomeUtil().putDefaultParams(this)
        }
        viewModel.enterCode(params)
    }

    private fun handlePromoCodeResponse(data: com.inride.client.domain.models.PromocodeResponse?) {
        if (data == null) return

        val flag = data.flag
        when {
            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                com.inride.client.core.util.Utils.logoutUser(this, this)
            }
            else -> {
                if (data.message == "referrals.code_unvalid") {
                    screenState.resultMessage = "Invalid Promo code"
                    screenState.resultIsError = true
                } else {
                    screenState.resultMessage = data.message ?: ""
                    screenState.resultIsError = false
                }
                Utils.hideKeyboard(this)
            }
        }
    }
}
