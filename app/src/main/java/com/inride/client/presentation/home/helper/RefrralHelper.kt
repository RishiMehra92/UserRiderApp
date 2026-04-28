package com.inride.client.presentation.home.helper

import android.content.Intent
import android.os.Handler
import com.inride.client.core.util.AppLogger
import android.view.View
import com.google.android.material.bottomsheet.BottomSheetBehavior
import android.widget.Toast
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.verifyOTP.PromoSetting
import com.inride.client.core.util.MyApplication
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.home.ui.PromoCodeSheetState
import com.inride.client.presentation.home.ui.PromoBannerUiState
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.promotion.PromotionActivity
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.google.gson.JsonObject
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.inride.client.presentation.adapters.ui.DialogUserChangeLocationBridge
import com.inride.client.core.util.setSafeOnClickListener

class RefrralHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<RefrralHelper>()

    fun checkReferralFromSignup() {
        if (activity.intent.getBooleanExtra("isFromSignup", false)) {
            if (activity.intent.extras != null && activity.intent.extras!!
                    .containsKey("referralCode")
            ) {
                val referralCode = activity.intent.getStringExtra("referralCode")
                if (!referralCode.equals("", ignoreCase = true)) {
                    val title = activity.intent.getStringExtra("referralTitle")
                    val description = activity.intent.getStringExtra("referralDescription")
                    referralDialog(title, description)
                }
            }
        }
    }

    fun referralDialog(title: String?, description: String?) {
        val dialog = DialogUserChangeLocationBridge.showDialog(
            activity,
            onOkClick = {},
            onBackClick = {}
        )
    }

    fun setupPromoClickListeners() {
        // Cashback listeners (unchanged)
        activity.binding!!.includeHomeInitial.llCashBack.setSafeOnClickListener {
            val i = Intent(activity.mContext, PromotionActivity::class.java)
            activity.startActivity(i)
        }

        activity.binding!!.includeFindDriver.llCashBackDriver.setSafeOnClickListener {
            val i = Intent(activity.mContext, PromotionActivity::class.java)
            activity.startActivity(i)
        }

        activity.binding!!.includeFindDriver.llPromoCode!!.setSafeOnClickListener { showPromoCode() }
    }

    /**
     * Called when "Apply Code" is tapped on the Compose promo banner.
     */
    fun applyPromoBanner() {
        if (Preferences.get(activity.mContext, Preferences.KEY_PROMO_SETTING) != "") {
            val gsonpromo = GsonBuilder().create()
            val promoSetting = gsonpromo.fromJson<PromoSetting>(
                Preferences.get(
                    activity.mContext,
                    Preferences.KEY_PROMO_SETTING
                ), object : TypeToken<PromoSetting?>() {
                }.type
            )
            activity.appliedPromo = promoSetting.promo_id
            // Collapse sheet to 2-item view first, then play firework
            activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_COLLAPSED
            // Skip shimmer — just update fares in-place after API response
            activity.callApiGetRegionFare(showShimmer = false)
            logger.e("PromoBanner applied promo: ${activity.appliedPromo}")
            Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.promoHelper.hidePromoBanner()
                activity.binding!!.includeFindDriver.tvEnterCode!!.text =
                    activity.mContext.getString(R.string.coupon_applied_new)
                activity.setupCurrentLocationButton()
                // Play firework after sheet has settled to half-expanded
                activity.showFireAnimation()
            }, 500)
        }
    }

    fun checkPromoAppliedStrip() {
        if (Preferences.get(activity.mContext, Preferences.KEY_PROMO_SETTING) != "") {
            val gsonpromo = GsonBuilder().create()
            val promoSetting = gsonpromo.fromJson<PromoSetting>(
                Preferences.get(
                    activity.mContext,
                    Preferences.KEY_PROMO_SETTING
                ), object : TypeToken<PromoSetting?>() {
                }.type
            )

            if (promoSetting.promo_id != 0) {
                // IMPORTANT: Only reset and show the banner if NO promo is currently applied
                if (activity.appliedPromo == 0) {
                    activity.binding!!.includeFindDriver.tvEnterCode!!.text =
                        activity.mContext.getString(R.string.enter_code)

                    // Show Compose promo banner
                    activity.promoHelper.showPromoBanner(
                        PromoBannerUiState(
                            isVisible = true,
                            title = promoSetting.promo_title ?: "",
                            description = promoSetting.promo_desc ?: "",
                            imageUrl = promoSetting.promo_icon ?: "",
                            isApplied = false,
                            backgroundColorHex = promoSetting.popup_colur_code ?: ""
                        )
                    )
                    activity.setupGoogleMap(800)
                }
            } else {
                activity.promoHelper.hidePromoBanner()
            }
        }
    }

    /**
     * Opens the Compose promo code bottom sheet.
     */
    fun showPromoCode() {
        activity.promoCodeSheetState = PromoCodeSheetState(isVisible = true)
    }

    /**
     * Dismisses the Compose promo code bottom sheet.
     */
    fun dismissPromoCode() {
        activity.promoCodeSheetState = PromoCodeSheetState(isVisible = false)
    }

    /**
     * Applies a promo code via API and updates Compose state accordingly.
     */
    fun applyPromoCode(code: String) {
        if (!MyApplication.getInstance().isOnline()) return

        // Show loading state
        activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
            isLoading = true,
            isError = false,
            errorMessage = ""
        )

        try {
            val params = HashMap<String, String>()
            params["access_token"] = Preferences.get(activity.mContext, Preferences.ACCESS_TOKEN)
            params["code"] = code
            HomeUtil().putDefaultParams(params)

            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val resultCall = apiInterface.enterPromoCode(params)

            resultCall.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        when (jObj.getInt("flag")) {
                            200 -> {
                                val message = jObj.getString("message")
                                val jsonObject = jObj.getJSONObject("data")
                                activity.appliedPromo = jsonObject.getInt("applied_promo_id")
                                activity.binding!!.includeFindDriver.tvEnterCode.text =
                                    activity.mContext.getString(R.string.coupon_applied_new)
                                activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
                                activity.promoHelper.hidePromoBanner()

                                // Dismiss promo sheet immediately so scrim doesn't block UI
                                dismissPromoCode()

                                // Collapse sheet to 2-item view, then play firework
                                activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_COLLAPSED
                                // Skip shimmer — just update fares in-place after API response
                                activity.apiHelper.callApiGetRegionFare(showShimmer = false)
                                activity.refreshVehicleLists()

                                // Play firework after sheet settles
                                Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    activity.showFireAnimation()
                                }, 500)
                            }
                            103 -> {
                                activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                                    isLoading = false,
                                    isError = true,
                                    errorMessage = jObj.getString("message")
                                )
                            }
                            101, 401 -> {
                                dismissPromoCode()
                                Toast.makeText(activity.mContext, "Session expired", Toast.LENGTH_SHORT).show()
                                val intent = Intent(activity.mContext, ChooseLoginActivity::class.java)
                                intent.putExtra("no_anim", "yes")
                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                activity.mContext.startActivity(intent)
                            }
                        }
                    } catch (e: Exception) {
                        activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                            isLoading = false,
                            isError = true,
                            errorMessage = activity.getString(R.string.something_went_wrong)
                        )
                        logger.e("Promo code response parsing failed", e)
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                        isLoading = false,
                        isError = true,
                        errorMessage = activity.getString(R.string.something_went_wrong)
                    )
                    logger.e("Promo code API failed", t)
                }
            })
        } catch (e: Exception) {
            activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                isLoading = false,
                isError = true,
                errorMessage = activity.getString(R.string.something_went_wrong)
            )
            logger.e("applyPromoCode failed", e)
        }
    }
}
