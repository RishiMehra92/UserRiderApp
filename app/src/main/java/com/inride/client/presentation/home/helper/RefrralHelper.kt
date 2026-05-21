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
            // PROMO_PRICE: apply_code_clicked
            android.util.Log.d("PROMO_PRICE", "apply_code_clicked: promo_id=${promoSetting.promo_id}")
            activity.appliedPromo = promoSetting.promo_id
            activity.appliedPromoId = promoSetting.promo_id
            activity.isPromoApplied = true
            // PROMO_PRICE: promo_apply_success
            android.util.Log.d("PROMO_PRICE", "promo_apply_success: banner applied")
            // Collapse sheet to 2-item view first, then play firework
            activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_COLLAPSED
            // Skip shimmer — just update fares in-place after API response
            activity.callApiGetRegionFare(showShimmer = false)
            logger.e("PromoBanner applied promo: ${activity.appliedPromo}")
            activity.updateFindDriverDynamicSpacing("PROMO_APPLIED")
            Handler(android.os.Looper.getMainLooper()).postDelayed({
                activity.promoHelper.hidePromoBanner()
                activity.updateFindDriverDynamicSpacing("PROMO_APPLIED_BANNER_HIDDEN")
                // Play firework after sheet has settled to half-expanded
                logger.d("apply_code_clicked: banner_setting")
                logger.d("promo_layout_update_started")
                Handler(android.os.Looper.getMainLooper()).postDelayed({
                    logger.d("promo_layout_update_completed")
                    activity.showFireAnimation()
                    logger.d("recenter_after_promo_layout")
                    activity.triggerMapRecenter("recenter_after_promo_layout")
                }, 1000)
            }, 500)
        }
    }

    fun checkPromoAppliedStrip() {
        activity.promoHelper.refreshBanners()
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
            
            // PROMO_PRICE: apply_code_clicked
            android.util.Log.d("PROMO_PRICE", "apply_code_clicked: manual_code=$code")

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
                                val promoId = jsonObject.getInt("applied_promo_id")
                                activity.appliedPromo = promoId
                                activity.appliedPromoId = promoId
                                activity.isPromoApplied = true
                                // PROMO_PRICE: promo_apply_success
                                android.util.Log.d("PROMO_PRICE", "promo_apply_success: manual code applied promo_id=$promoId")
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
                                activity.updateFindDriverDynamicSpacing("PROMO_APPLIED")

                                // Play firework after sheet settles
                                logger.d("apply_code_clicked: success")
                                logger.d("promo_layout_update_started")
                                Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    activity.updateFindDriverDynamicSpacing("PROMO_APPLIED_LAYOUT_SETTLED")
                                    logger.d("promo_layout_update_completed")
                                    activity.showFireAnimation()
                                    logger.d("recenter_after_promo_layout")
                                    activity.triggerMapRecenter("recenter_after_promo_layout")
                                }, 1000) // Safe delay for layout stability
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
                                Toast.makeText(activity.mContext, activity.getString(com.inride.client.R.string.session_expired), Toast.LENGTH_SHORT).show()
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
