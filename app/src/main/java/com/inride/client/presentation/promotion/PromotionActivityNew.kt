package com.inride.client.presentation.promotion

import android.content.BroadcastReceiver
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
import com.google.gson.Gson
import com.inride.client.core.util.HomeUtil
import com.inride.client.presentation.promotion.Pmodel.Promotion
import com.inride.client.presentation.promotion.Pmodel.PromotionModel
import com.inride.client.core.base.BaseComposeActivity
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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.inride.client.presentation.promotion.ui.PromotionScreen
import com.inride.client.presentation.promotion.ui.PromotionUiState
import com.inride.client.presentation.promotion.ui.PromotionItemUi

/**
 * Compose version of PromotionActivity (Hilt + Compose).
 * Old PromotionActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class PromotionActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(PromotionUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface

    companion object {
        private const val TAG = "PromotionActivityNew"
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        setContent {
            InRideTheme {
                PromotionScreen(
                    uiState = uiState,
                    onBackClick = {
                        performBackPressed()
                    },
                    onReferralRewardsClick = {
                        val intent = Intent(this, PromotionDetailActivityNew::class.java).apply {
                            putExtra("title", getString(R.string.referral_rewards))
                        }
                        startActivity(intent)
                    },
                    onPromotionClick = { item ->
                        navigateToDescription(item)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getCouponsAndPromotions()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL (mirrors old getCouponsAndPromotions)
    // ─────────────────────────────────────────────────────────────

    private fun getCouponsAndPromotions() {
        if (!MyApplication.getInstance().isOnline()) {
            return
        }

        try {
            uiState = uiState.copy(isLoading = true, showEmpty = false)

            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE)
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE)

            val params = HashMap<String, String>().apply {
                put(Constants.KEY_ACCESS_TOKEN, accessToken)
                put("latitude", lat)
                put("longitude", lng)
                HomeUtil().putDefaultParams(this)
            }
            Log.d(TAG, "getCouponsAndPromotions: params=$params")

            apiInterface.getCouponsAndPromotions(params).enqueue(object : Callback<PromotionModel> {
                override fun onResponse(call: Call<PromotionModel>, response: Response<PromotionModel>) {
                    uiState = uiState.copy(isLoading = false)

                    try {
                        val body = response.body() ?: run {
                            uiState = uiState.copy(showEmpty = true)
                            return
                        }

                        val flag = body.flag
                        if (flag == null) {
                            uiState = uiState.copy(showEmpty = true)
                            Toast.makeText(
                                this@PromotionActivityNew,
                                getString(R.string.no_data_available),
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }

                        when (flag) {
                            140 -> {
                                val promotions = body.promotions
                                if (!promotions.isNullOrEmpty()) {
                                    val currency = Preferences.get(
                                        this@PromotionActivityNew,
                                        Preferences.CURRENCY
                                    )
                                    val items = promotions.mapIndexed { index, promo ->
                                        mapToUiItem(promo, index, currency)
                                    }
                                    uiState = uiState.copy(
                                        promotions = items,
                                        showEmpty = false
                                    )
                                } else {
                                    uiState = uiState.copy(showEmpty = true)
                                }
                            }
                            ApiResponseFlags.SESSIONEXPIRED401.getOrdinal(),
                            ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                Utils.logoutUser(
                                    this@PromotionActivityNew,
                                    this@PromotionActivityNew
                                )
                            }
                            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                showSomethingWentWrongToast()
                            }
                            else -> {
                                uiState = uiState.copy(showEmpty = true)
                                Toast.makeText(
                                    this@PromotionActivityNew,
                                    getString(R.string.no_data_available),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uiState = uiState.copy(showEmpty = true)
                    }
                }

                override fun onFailure(call: Call<PromotionModel>, t: Throwable) {
                    t.printStackTrace()
                    uiState = uiState.copy(isLoading = false, showEmpty = true)
                    showSomethingWentWrongToast()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            uiState = uiState.copy(isLoading = false, showEmpty = true)
            showSomethingWentWrongToast()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAPPING (mirrors old PromotionListAdapter logic)
    // ─────────────────────────────────────────────────────────────

    private fun mapToUiItem(promo: Promotion, index: Int, currency: String): PromotionItemUi {
        // Max cashback label
        val cashbackeyList = promo.cashbackeyList
        val maxLabel = if (cashbackeyList != null && cashbackeyList.isNotEmpty()) {
            cashbackeyList[0].key ?: ""
        } else {
            getString(R.string.maximum_cashback)
        }
        val maxCashbackText = "$maxLabel ${promo.discountMaximum ?: 0} $currency"

        // Time left calculation (mirrors old adapter logic)
        val timeLeftText = calculateTimeLeft(promo.endOn ?: "")

        // Applied badge
        val isApplied = try {
            promo.isSelected == 1
        } catch (_: Exception) {
            false
        }

        // Cashback list JSON for detail screen
        val cashBackJson = if (cashbackeyList != null && cashbackeyList.isNotEmpty()) {
            Gson().toJson(cashbackeyList)
        } else {
            ""
        }

        return PromotionItemUi(
            title = promo.title ?: "",
            maxCashbackLabel = maxCashbackText,
            timeLeftText = timeLeftText,
            isApplied = isApplied,
            isFirst = index == 0,
            description = promo.subDesc ?: "",
            promoImage = promo.promoImage ?: "",
            discountMax = promo.discountMaximum ?: 0,
            expiryDate = promo.endOn ?: "",
            usedPromo = promo.userUsedPromo ?: "",
            perUserLimit = promo.perUserLimit ?: 0,
            rideArea = promo.rideArea ?: "",
            bgColor = promo.bgColor ?: "",
            fontColor = promo.fontColor ?: "#2F313E",
            termsNConds = promo.termsNConds ?: "",
            cashBackListJson = cashBackJson
        )
    }

    /**
     * Mirrors old PromotionListAdapter.getCurretDateAndTimeForRide()
     */
    private fun calculateTimeLeft(endDate: String): String {
        if (endDate.isEmpty()) return ""

        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.000'Z'", Locale.getDefault())
            val now = Date()
            val end = sdf.parse(endDate) ?: return ""

            val diffMs = end.time - now.time
            if (diffMs <= 0) return ""

            val diffDays = (diffMs / (1000 * 60 * 60 * 24)) % 365
            val diffHours = (diffMs / (1000 * 60 * 60)) % 24

            if (diffDays == 0L) {
                "$diffHours ${getString(R.string.hours_left)}"
            } else {
                "$diffDays ${getString(R.string.day_left)}"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun navigateToDescription(item: PromotionItemUi) {
        val intent = Intent(this, PromotionDescriptionActivityNew::class.java).apply {
            putExtra("title", item.title)
            putExtra("description", item.description)
            putExtra("promoImage", item.promoImage)
            putExtra("discountMax", item.discountMax)
            putExtra("expiryDate", item.expiryDate)
            putExtra("usedPromo", item.usedPromo)
            putExtra("perUserLimit", item.perUserLimit)
            putExtra("rideArea", item.rideArea)
            putExtra("bg_color", item.bgColor)
            putExtra("font_color", item.fontColor)
            putExtra("terms_n_conds", item.termsNConds)
            putExtra("cashBackList", item.cashBackListJson)
        }
        startActivity(intent)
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
