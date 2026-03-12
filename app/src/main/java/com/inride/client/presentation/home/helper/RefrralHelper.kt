package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.util.Log
import android.view.View
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetBehavior
import android.widget.TextView
import android.widget.Toast
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.HomeUtil
import com.inride.client.Models.verifyOTP.PromoSetting
import com.inride.client.Utils.MyApplication
import com.inride.client.R
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.ui.PromoCodeSheetState
import com.inride.client.presentation.home.ui.PromoBannerUiState
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.promotion.PromotionActivityNew
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.google.gson.JsonObject
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RefrralHelper(private val activity: HomeActivityNew) {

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
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_changelocation)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val txt_referrelTitle = dialog.findViewById<TextView>(R.id.lblCancelRequest)
        val txt_referrelDesc = dialog.findViewById<TextView>(R.id.tvCancelRequestMessage)
        txt_referrelTitle.text = title
        txt_referrelDesc.text = description

        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)
        btnBack.visibility = View.GONE
        btnBack.setOnClickListener { dialog.dismiss() }

        val brnOK = dialog.findViewById<TextView>(R.id.brnOK)

        brnOK.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    fun setupPromoClickListeners() {
        // Cashback listeners (unchanged)
        activity.binding!!.includeHomeInitial.llCashBack.setOnClickListener {
            val i = Intent(activity.mContext, PromotionActivityNew::class.java)
            activity.startActivity(i)
        }

        activity.binding!!.includeFindDriver.llCashBackDriver.setOnClickListener {
            val i = Intent(activity.mContext, PromotionActivityNew::class.java)
            activity.startActivity(i)
        }

        activity.binding!!.includeFindDriver.llPromoCode!!.setOnClickListener { showPromoCode() }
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
            activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_HALF_EXPANDED
            activity.callApiGetRegionFare()
            Log.e("PromoBanner", "Applied promo: ${activity.appliedPromo}")
            Handler().postDelayed({
                activity.hidePromoBanner()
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
                activity.appliedPromo = 0
                activity.binding!!.includeFindDriver.tvEnterCode!!.text =
                    activity.mContext.getString(R.string.enter_code)

                // Show Compose promo banner
                activity.showPromoBanner(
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
            } else {
                activity.hidePromoBanner()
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

            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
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
                                activity.binding!!.includeFindDriver.tvEnterCode!!.text =
                                    activity.mContext.getString(R.string.coupon_applied_new)
                                activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
                                activity.hidePromoBanner()

                                // Show success briefly then dismiss
                                activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                                    isLoading = false,
                                    isSuccess = true,
                                    successMessage = message
                                )

                                // Collapse sheet to 2-item view, then play firework
                                activity.behaviorConfirm?.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                                activity.apiHelper.callApiGetRegionFare()

                                // Auto-dismiss promo sheet, then play firework after settling
                                Handler().postDelayed({
                                    dismissPromoCode()
                                    activity.showFireAnimation()
                                }, 800)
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
                                val intent = Intent(activity.mContext, ChooseLoginActivityNew::class.java)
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
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                        isLoading = false,
                        isError = true,
                        errorMessage = activity.getString(R.string.something_went_wrong)
                    )
                    t.printStackTrace()
                }
            })
        } catch (e: Exception) {
            activity.promoCodeSheetState = activity.promoCodeSheetState.copy(
                isLoading = false,
                isError = true,
                errorMessage = activity.getString(R.string.something_went_wrong)
            )
            e.printStackTrace()
        }
    }
}
