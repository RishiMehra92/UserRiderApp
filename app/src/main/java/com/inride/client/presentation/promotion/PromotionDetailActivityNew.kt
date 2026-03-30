package com.inride.client.presentation.promotion

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.inride.client.core.util.HomeUtil
import com.inride.client.presentation.promotion.Pmodel.PromotionModel
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.presentation.promotion.ui.PromotionDetailScreen
import com.inride.client.presentation.promotion.ui.PromotionDetailUiState
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of PromotionDetailActivity (Referral Rewards screen).
 * Old PromotionDetailActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class PromotionDetailActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(PromotionDetailUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface
    private var copiedToastJob: Job? = null

    companion object {
        private const val TAG = "PromotionDetailNew"
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        val toolbarTitle = intent.getStringExtra("title") ?: ""
        uiState = uiState.copy(toolbarTitle = toolbarTitle)

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        setContent {
            InRideTheme {
                PromotionDetailScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onCopyCodeClick = { copyCodeToClipboard() },
                    onInviteFriendsClick = { shareInvite() }
                )
            }
        }

        getCouponsAndPromotions()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL
    // ─────────────────────────────────────────────────────────────

    private fun getCouponsAndPromotions() {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            uiState = uiState.copy(isLoading = true)

            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)

            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, accessToken)
                put("latitude", lat)
                put("longitude", lng)
                HomeUtil().putDefaultParams(this)
            }
            Log.d(TAG, "params=${JSONObject(params as Map<*, *>)}")

            apiInterface.getCouponsAndPromotions(params).enqueue(object : Callback<PromotionModel> {
                override fun onResponse(
                    call: Call<PromotionModel>,
                    response: Response<PromotionModel>
                ) {
                    uiState = uiState.copy(isLoading = false)

                    try {
                        val body = response.body() ?: return
                        val flag = body.flag ?: return

                        when (flag) {
                            140 -> {
                                val freeRides = body.getFreeRides
                                if (freeRides != null) {
                                    // Parse colors
                                    val bgColor = try {
                                        Color(
                                            android.graphics.Color.parseColor(
                                                freeRides.bgColor ?: "#FFFFFF"
                                            )
                                        )
                                    } catch (_: Exception) {
                                        Color.White
                                    }

                                    val fontColor = try {
                                        Color(
                                            android.graphics.Color.parseColor(
                                                freeRides.fontColor ?: "#2F313E"
                                            )
                                        )
                                    } catch (_: Exception) {
                                        Color(0xFF2F313E)
                                    }

                                    // Show image if available
                                     val bgImageUrl = freeRides.bgImage ?: ""

                                    uiState = uiState.copy(
                                        couponCode = freeRides.referralCode ?: "",
                                        title = freeRides.title ?: "",
                                        description = freeRides.description ?: "",
                                        bgColor = bgColor,
                                        fontColor = fontColor,
                                        bgImageUrl = bgImageUrl,
                                        showShimmer = false
                                    )

                                    // Update status bar color
                                    try {
                                        window.statusBarColor =
                                            android.graphics.Color.parseColor(
                                                freeRides.bgColor ?: "#FFFFFF"
                                            )
                                    } catch (_: Exception) {
                                    }
                                }
                            }

                            ApiResponseFlags.SESSIONEXPIRED401.getOrdinal(),
                            ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(
                                    this@PromotionDetailActivityNew,
                                    this@PromotionDetailActivityNew
                                )
                            }

                            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                showSomethingWentWrongToast()
                            }

                            else -> {
                                Toast.makeText(
                                    this@PromotionDetailActivityNew,
                                    getString(R.string.no_data_available),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<PromotionModel>, t: Throwable) {
                    t.printStackTrace()
                    uiState = uiState.copy(isLoading = false)
                    showSomethingWentWrongToast()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(isLoading = false)
            showSomethingWentWrongToast()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ACTIONS
    // ─────────────────────────────────────────────────────────────

    private fun copyCodeToClipboard() {
        val code = uiState.couponCode
        if (code.isNotEmpty() && code != "null") {
            if (!uiState.showCopiedToast) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("label", code)
                clipboard.setPrimaryClip(clip)

                uiState = uiState.copy(showCopiedToast = true)

                // Auto-dismiss after 3 seconds
                copiedToastJob?.cancel()
                copiedToastJob = lifecycleScope.launch {
                    delay(3000)
                    uiState = uiState.copy(showCopiedToast = false)
                }
            }
        }
    }

    private fun shareInvite() {
        val message = Preferences.get(this, Preferences.KEY_INVITE_MESSAGE) ?: ""
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, message)
            type = "text/plain"
        }
        startActivity(sendIntent)
    }

    // ─────────────────────────────────────────────────────────────
    // PUBLIC METHODS (for Java compat)
    // ─────────────────────────────────────────────────────────────

    fun performBackPressed() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    // ─────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────

    private fun showSomethingWentWrongToast() {
        Toast.makeText(
            this,
            getString(R.string.we_are_unable_to_process_your_request),
            Toast.LENGTH_SHORT
        ).show()
    }

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
