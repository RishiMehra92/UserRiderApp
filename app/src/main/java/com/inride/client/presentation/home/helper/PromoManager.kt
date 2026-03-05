package com.inride.client.presentation.home.helper

import android.content.Context
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.*
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.Models.verifyOTP.PromoSetting
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.repository.HomeRepository
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PromoManager(
    private val context: Context,
    private val homeRepository: HomeRepository
) {

    interface PromoCallback {
        fun onPromoApplied(promoId: Int, message: String)
        fun onPromoError(message: String)
        fun onSessionExpired()
    }

    var callback: PromoCallback? = null
    var appliedPromo: Int = 0

    fun checkPromoAppliedStrip(
        relPromoCodeView: RelativeLayout?,
        tvEnterCode: TextView?,
        tvCouponCodeTitle: TextView?,
        tvCouponCodeDesc: TextView?,
        imgPromoIcon: ImageView?
    ) {
        val promoSettingJson = Preferences.get(context, Preferences.KEY_PROMO_SETTING)
        if (promoSettingJson.isNotEmpty()) {
            val promoSetting = GsonBuilder().create().fromJson<PromoSetting>(
                promoSettingJson, object : TypeToken<PromoSetting?>() {}.type
            )
            if (promoSetting.promo_id != 0) {
                appliedPromo = 0
                relPromoCodeView?.visibility = View.VISIBLE
                tvEnterCode?.text = context.getString(R.string.enter_code)
                tvCouponCodeTitle?.text = promoSetting.promo_title
                tvCouponCodeDesc?.text = promoSetting.promo_desc
                if (!promoSetting.promo_icon.isNullOrEmpty()) {
                    Picasso.get().load(promoSetting.promo_icon).placeholder(R.drawable.discount).into(imgPromoIcon)
                } else {
                    Picasso.get().load(R.drawable.discount).placeholder(R.drawable.discount).into(imgPromoIcon)
                }
            } else {
                relPromoCodeView?.visibility = View.GONE
            }
        }
    }

    fun showPromoCode(onRegionFareRefresh: () -> Unit) {
        val dialog = BottomSheetDialog(context, R.style.DialogStyle)
        dialog.setContentView(R.layout.dialog_promo_code)
        val btnApplyCode = dialog.findViewById<TextView>(R.id.btnApplyCode)
        val btnApplyCodeDisable = dialog.findViewById<TextView>(R.id.btnApplyCodeDisable)
        val tvError = dialog.findViewById<TextView>(R.id.tvError)
        val imgClose = dialog.findViewById<ImageView>(R.id.imgClose)
        val etPromocode = dialog.findViewById<EditText>(R.id.etPromocode)
        val pdLoading = dialog.findViewById<ProgressBar>(R.id.pdLoading)
        etPromocode?.requestFocus()
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)

        btnApplyCode?.setOnClickListener {
            if (etPromocode?.text.toString().isEmpty()) {
                etPromocode?.error = context.getString(R.string.enter_code)
            } else {
                callApiEnterPromoCode(dialog, tvError!!, pdLoading!!, btnApplyCode, etPromocode!!.text.toString(), onRegionFareRefresh)
            }
        }

        etPromocode?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(editable: Editable) {
                if (editable.isNotEmpty()) {
                    btnApplyCodeDisable?.visibility = View.GONE
                    btnApplyCode?.visibility = View.VISIBLE
                } else {
                    btnApplyCodeDisable?.visibility = View.VISIBLE
                    btnApplyCode?.visibility = View.GONE
                }
            }
        })

        imgClose?.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun callApiEnterPromoCode(
        dialog: BottomSheetDialog,
        tvError: TextView,
        progressBar: ProgressBar,
        btnApplyCode: TextView,
        code: String,
        onRegionFareRefresh: () -> Unit
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            progressBar.visibility = View.VISIBLE
            btnApplyCode.visibility = View.GONE
            tvError.visibility = View.GONE

            homeRepository.enterPromoCode(context, code).enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    progressBar.visibility = View.GONE
                    btnApplyCode.visibility = View.VISIBLE
                    try {
                        val jObj = JSONObject(response.body().toString())
                        when (jObj.getInt("flag")) {
                            200 -> {
                                val data = jObj.getJSONObject("data")
                                appliedPromo = data.getInt("applied_promo_id")
                                callback?.onPromoApplied(appliedPromo, jObj.getString("message"))
                                dialog.dismiss()
                                onRegionFareRefresh()
                            }
                            103 -> {
                                tvError.setTextColor(context.getColor(R.color.red))
                                tvError.visibility = View.VISIBLE
                                tvError.text = jObj.getString("message")
                            }
                            101, 401 -> {
                                callback?.onSessionExpired()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, context.getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show()
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    btnApplyCode.visibility = View.VISIBLE
                    t.printStackTrace()
                }
            })
        } catch (e: Exception) {
            progressBar.visibility = View.GONE
            btnApplyCode.visibility = View.VISIBLE
            e.printStackTrace()
        }
    }
}