package com.inride.client.presentation.promotion

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.widget.Toast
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
class PromotionActivity : BaseComposeActivity() {

    private var uiState by mutableStateOf(PromotionUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface

    override val logger = AppLogger.create<PromotionActivity>()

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

        setThemedContent {
                PromotionScreen(
                    uiState = uiState,
                    onBackClick = {
                        performBackPressed()
                    },
                    onReferralRewardsClick = {
                        val intent = Intent(this, PromotionDetailActivity::class.java).apply {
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
            logger.d("getCouponsAndPromotions: params=$params")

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
                                this@PromotionActivity,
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
                                        this@PromotionActivity,
                                        Preferences.CURRENCY
                                    )
                                    var foundNext = false
                                    val items = promotions.mapIndexed { index, promo ->
                                        val uiItem = mapToUiItem(promo, index, currency)
                                        if (uiItem.isNextPromotion && !foundNext) {
                                            foundNext = true
                                            uiItem
                                        } else {
                                            uiItem.copy(isNextPromotion = false)
                                        }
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
                                    this@PromotionActivity,
                                    this@PromotionActivity
                                )
                            }
                            ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                                showSomethingWentWrongToast()
                            }
                            else -> {
                                uiState = uiState.copy(showEmpty = true)
                                Toast.makeText(
                                    this@PromotionActivity,
                                    getString(R.string.no_data_available),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        logger.e("getCouponsAndPromotions response parse error", e)
                        uiState = uiState.copy(showEmpty = true)
                    }
                }

                override fun onFailure(call: Call<PromotionModel>, t: Throwable) {
                    logger.e("getCouponsAndPromotions failure", t)
                    uiState = uiState.copy(isLoading = false, showEmpty = true)
                    showSomethingWentWrongToast()
                }
            })
        } catch (e: Exception) {
            logger.e("getCouponsAndPromotions exception", e)
            uiState = uiState.copy(isLoading = false, showEmpty = true)
            showSomethingWentWrongToast()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // MAPPING (mirrors old PromotionListAdapter logic)
    // ─────────────────────────────────────────────────────────────

    private fun mapToUiItem(promo: Promotion, index: Int, currency: String): PromotionItemUi {
        val cashbackeyList = promo.cashbackeyList
        val displayCurrency = localizedPromotionCurrency(currency)

        // ── Cashback label + value ─────────────────────────────────────────
        // Use the first cashbackeyList entry: key = label, values = pre-formatted amount.
        // Fall back to discountMaximum + currency symbol if list is absent.
        val maxCashbackLabel = if (!cashbackeyList.isNullOrEmpty()) {
            cashbackeyList[0].key ?: getString(R.string.maximum_cashback)
        } else {
            getString(R.string.maximum_cashback)
        }
        val maxCashbackValue = if (!cashbackeyList.isNullOrEmpty()) {
            localizeSarValue(cashbackeyList[0].values ?: "${promo.discountMaximum ?: 0}$displayCurrency")
        } else {
            "${promo.discountMaximum ?: 0}$displayCurrency"
        }

        // ── Time left ─────────────────────────────────────────────────────
        val timeLeftText = calculateTimeLeft(promo.endOn ?: "")

        // ── Expired / Applied status ───────────────────────────────────────
        // A tier is expired when the user's total ride_count has already reached
        // or exceeded its fromRides upper-bound threshold.
        val rideCount = promo.rideCount ?: 0
        val fromRides = promo.fromRides            // null = no ride-range constraint
        val isExpired = fromRides != null && rideCount >= fromRides

        // Applied = server marked this tier as the active one.
        val isApplied = promo.isSelected == 1

        // Next Promotion = user hasn't reached this range yet and it's not the applied one.
        val toRides = promo.toRides
        val isNextPromotion = toRides != null && rideCount < toRides && !isApplied

        // ── Cashback list JSON for detail screen ───────────────────────────
        val cashBackJson = if (!cashbackeyList.isNullOrEmpty()) {
            Gson().toJson(cashbackeyList)
        } else {
            ""
        }

        return PromotionItemUi(
            title = promo.title ?: "",
            maxCashbackLabel = maxCashbackLabel,
            maxCashbackValue = maxCashbackValue,
            timeLeftText = timeLeftText,
            isExpired = isExpired,
            isApplied = isApplied,
            isNextPromotion = isNextPromotion,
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
            cashBackListJson = cashBackJson,
            subDesc = promo.subDesc ?: ""
        )
    }

    private fun localizedPromotionCurrency(currency: String): String {
        val language = Preferences.get(this, Preferences.KEY_LANGUAGE).ifEmpty { "en" }
        return if (language == "ar" && currency.equals("SAR", ignoreCase = true)) {
            getString(R.string.sar)
        } else {
            currency
        }
    }

    private fun localizeSarValue(value: String): String {
        val language = Preferences.get(this, Preferences.KEY_LANGUAGE).ifEmpty { "en" }
        return if (language == "ar") {
            value.replace("SAR", getString(R.string.sar), ignoreCase = true)
        } else {
            value
        }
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
            logger.e("calculateTimeLeft exception", e)
            ""
        }
    }

    // ─────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────

    private fun navigateToDescription(item: PromotionItemUi) {
        val intent = Intent(this, PromotionDescriptionActivity::class.java).apply {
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
