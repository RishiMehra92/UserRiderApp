package com.inride.client.presentation.wallet.RequestPayout

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.HomeUtil
import com.inride.client.presentation.adapters.ui.BottomSheetSTCPayCompose
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.wallet.PayoutHistoryActivity
import com.google.gson.JsonObject
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Compose-based BottomSheetDialogFragment for STC Pay withdrawal.
 */
class BottomSheetSTCPayDialog(
    private val amount: String
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                InRideTheme {
                    val compose = BottomSheetSTCPayCompose(requireContext())
                    compose.setCallbacks(
                        onBack = { dismiss() },
                        onSubmit = { stcNumber -> submitPayoutRequest(stcNumber) }
                    )
                    compose.BottomSheetSTCPayContent()
                }
            }
        }
    }

    private fun submitPayoutRequest(stcNumber: String) {
        val ctx = requireContext()
        val params = HashMap<String, String>()
        params[Constants.KEY_ACCESS_TOKEN] = Preferences.get(ctx, Preferences.ACCESS_TOKEN) ?: ""
        params[Constants.KEY_LATITUDE] = Preferences.get(ctx, Preferences.KEY_LATITUDE) ?: "0"
        params[Constants.KEY_LONGITUDE] = Preferences.get(ctx, Preferences.KEY_LONGITUDE) ?: "0"
        params["amount"] = amount
        params["payoutFor"] = "1"          // 1 = STC Pay, 2 = Bank
        params["stcpaynumber"] = stcNumber
        HomeUtil.addDefaultParams(params)

        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        apiInterface.requestPayoutCallback(params).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                try {
                    val jObj = JSONObject(response.body().toString())
                    Toast.makeText(ctx, jObj.getString("message"), Toast.LENGTH_SHORT).show()
                    dismiss()
                    startActivity(Intent(ctx, PayoutHistoryActivity::class.java))
                    activity?.finish()
                } catch (e: Exception) {
                    Toast.makeText(ctx, ctx.getString(com.inride.client.R.string.something_went_wrong), Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                Toast.makeText(ctx, ctx.getString(com.inride.client.R.string.request_failed_try_again), Toast.LENGTH_SHORT).show()
            }
        })
    }
}
