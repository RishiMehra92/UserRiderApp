package com.inride.client.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

import androidx.annotation.Nullable

import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.PromocodeResponse
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class BottomSheetPromoCodeDialog(
    private val mContext: Context,
    private val activity: Activity
) : BottomSheetDialogFragment() {

    private lateinit var apiInterface: ApiInterface

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.bottomsheet_promocode, container, false)
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        val etPromocode = v.findViewById<EditText>(R.id.etPromocode)
        val imgBack = v.findViewById<ImageView>(R.id.imgBack)
        val imgCross = v.findViewById<ImageView>(R.id.imgCross)
        val btnSubmit = v.findViewById<TextView>(R.id.btnSubmit)

        imgCross.setOnClickListener { etPromocode.setText("") }
        imgBack.setOnClickListener { dismiss() }
        btnSubmit.setOnClickListener {
            if (etPromocode.text.toString().isEmpty()) {
                etPromocode.error = "Please enter promo code"
            } else {
                callEnterPromoCode(etPromocode)
            }
        }

        return v
    }

    private fun callEnterPromoCode(promoCodeEdtText: EditText) {
        val hashMap = HashMap<String, String>()
        hashMap[Constants.KEY_ACCESS_TOKEN] = Preferences.get(mContext, Preferences.ACCESS_TOKEN)
        hashMap["code"] = promoCodeEdtText.text.toString()
        HomeUtil().putDefaultParams(hashMap)

        val call = apiInterface.enterCode(hashMap)
        call.enqueue(object : Callback<PromocodeResponse> {
            override fun onResponse(call: Call<PromocodeResponse>, response: Response<PromocodeResponse>) {
                Log.d("promoresponse", response.message())
                Toast.makeText(mContext, "${response.body()?.message}", Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(call: Call<PromocodeResponse>, t: Throwable) {
                Log.d("promoresponse", t.message ?: "")
                dismiss()
            }
        })
    }

    private fun setupFullHeight(bottomSheetDialog: BottomSheetDialog) {
        val bottomSheet = bottomSheetDialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
        val behavior = BottomSheetBehavior.from(bottomSheet!!)
        val layoutParams = bottomSheet.layoutParams

        val windowHeight = getWindowHeight()
        if (layoutParams != null) {
            layoutParams.height = windowHeight
        }
        bottomSheet.layoutParams = layoutParams
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun getWindowHeight(): Int {
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (requireContext() as Activity).windowManager.defaultDisplay.getMetrics(displayMetrics)
        return displayMetrics.heightPixels
    }

    override fun onCreateDialog(@Nullable savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as BottomSheetDialog
            setupFullHeight(bottomSheetDialog)
        }
        return dialog
    }
}
