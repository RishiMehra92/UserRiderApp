package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.verifyOTP.PromoSetting
import com.inride.client.R
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.promotion.PromotionActivityNew
import com.squareup.picasso.Picasso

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
        activity.binding!!.includeFindDriver.btnApplyPromoCodeTop!!.setOnClickListener {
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
                activity.showFireAnimation()
                activity.callApiGetRegionFare()
                Log.e("dsffs", activity.appliedPromo.toString() + "")
                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
                        activity.binding!!.includeFindDriver.tvEnterCode!!.text = activity.mContext.getString(R.string.coupon_applied_new)
                        activity.setupGoogleMap(200)
                        activity.setupCurrentLocationButton()
                    }
                }, 500)
            }
        }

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
                activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.VISIBLE
                activity.binding!!.includeFindDriver.tvEnterCode!!.text = activity.mContext.getString(R.string.enter_code)
                activity.binding!!.includeFindDriver.tvCouponCodeTitle!!.text = promoSetting.promo_title
                activity.binding!!.includeFindDriver.tvCouponCodeDesc!!.text = promoSetting.promo_desc
                if (promoSetting.promo_icon != null && promoSetting.promo_icon != "") {
                    Picasso.get().load(promoSetting.promo_icon)
                        .placeholder(R.drawable.discount)
                        .into(activity.binding!!.includeFindDriver.imgPromoIcon)
                } else {
                    Picasso.get().load(R.drawable.discount)
                        .placeholder(R.drawable.discount)
                        .into(activity.binding!!.includeFindDriver.imgPromoIcon)
                }
                activity.binding!!.includeFindDriver.tvCouponCodeDesc!!.text = promoSetting.promo_desc
                activity.setupGoogleMap(800)
            } else {
                activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
            }
        }
    }

    fun showPromoCode() {
        val bottomSheetDialogPromocode = BottomSheetDialog(activity, R.style.DialogStyle)
        bottomSheetDialogPromocode.setContentView(R.layout.dialog_promo_code)
        val btnApplyCode = bottomSheetDialogPromocode.findViewById<TextView?>(R.id.btnApplyCode)
        val btnApplyCodeDisable =
            bottomSheetDialogPromocode.findViewById<TextView?>(R.id.btnApplyCodeDisable)
        val tvError = bottomSheetDialogPromocode.findViewById<TextView?>(R.id.tvError)
        val imgClose = bottomSheetDialogPromocode.findViewById<ImageView?>(R.id.imgClose)
        val etPromocode = bottomSheetDialogPromocode.findViewById<EditText?>(R.id.etPromocode)
        val pdLoading = bottomSheetDialogPromocode.findViewById<ProgressBar?>(R.id.pdLoading)

        etPromocode!!.requestFocus()
        bottomSheetDialogPromocode.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED)
        bottomSheetDialogPromocode.setCanceledOnTouchOutside(false)
        bottomSheetDialogPromocode.setCancelable(false)
        btnApplyCode!!.setOnClickListener {
            if (etPromocode.text.toString() == "") {
                etPromocode.error = activity.mContext.getString(R.string.enter_code)
            } else {
                callApiEnterPromoCode(
                    bottomSheetDialogPromocode,
                    tvError!!,
                    pdLoading!!,
                    btnApplyCode!!,
                    etPromocode!!.text.toString()
                )
            }
        }
        etPromocode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence?, i: Int, i1: Int, i2: Int) {
            }

            override fun afterTextChanged(editable: Editable) {
                if (editable.toString().length > 0) {
                    btnApplyCodeDisable!!.visibility = View.GONE
                    btnApplyCode.visibility = View.VISIBLE
                } else {
                    btnApplyCodeDisable!!.visibility = View.VISIBLE
                    btnApplyCode.visibility = View.GONE
                }
            }
        })
        imgClose!!.setOnClickListener { bottomSheetDialogPromocode.dismiss() }
        bottomSheetDialogPromocode.show()
    }

    fun callApiEnterPromoCode(
        bottomSheetDialog: BottomSheetDialog,
        tvError: TextView,
        progressBar: ProgressBar,
        btnApplyCode: TextView,
        mCode: String?
    ) {
        activity.apiHelper.callApiEnterPromoCode(
            bottomSheetDialog,
            tvError,
            progressBar,
            btnApplyCode,
            mCode
        )
    }
}
