package com.inride.client.presentation.auth.account

import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.view.View
import android.widget.Toast
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Preferences.get
import com.inride.client.core.network.retrofit.ApiClient.Companion.client
 import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.Utils.hideKeyboard
import com.inride.client.core.util.Utils.logoutUser
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.domain.models.PromocodeResponse
import com.inride.client.presentation.composables.ScreenBridge.PromocodeCallback
import com.inride.client.presentation.composables.ScreenBridge.PromocodeScreenState
import com.inride.client.presentation.composables.ScreenBridge.createPromocodeScreen
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EnterPromocodeActivity : BaseActivity() {
    override val logger = AppLogger.create<EnterPromocodeActivity>()
    var CurrentMail: String = ""
    private var apiInterface: ApiInterface? = null
    var mContext: Context = this
    private var mReciever: BroadcastReceiver? = null
    private var screenState: PromocodeScreenState? = null
    fun broadcastIntent() {
        registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mReciever = MyReceiver(this)
        broadcastIntent()

        apiInterface = client.create<ApiInterface>(ApiInterface::class.java)
        val userEmail = get(this, Preferences.USER_EMAIL)

        val screenResult: Pair<View?, PromocodeScreenState> =
            createPromocodeScreen(
                this,
                object : PromocodeCallback {
                    override fun onApply(promocode: String) {
                        if (promocode.isEmpty()) {
                            screenState!!.resultMessage = getString(R.string.please_enter_code)
                            screenState!!.resultIsError = true
                        } else {
                            callEnterPromoCode(promocode)
                        }
                    }

                    override fun onBack() {
                        hideKeyboard(this@EnterPromocodeActivity)
                        onBackPressed()
                    }
                })
        setContentView(screenResult.first)
        screenState = screenResult.second
    }

    fun callEnterPromoCode(promocode: String?) {
        val hashMap = HashMap<String, String>()
        hashMap[Constants.KEY_ACCESS_TOKEN] = get(mContext, Preferences.ACCESS_TOKEN)
        hashMap["code"] = promocode ?: ""
        HomeUtil().putDefaultParams(hashMap)

        val call = apiInterface!!.enterCodeCallback(hashMap)
        call.enqueue(object : Callback<PromocodeResponse?> {
            override fun onResponse(
                call: Call<PromocodeResponse?>,
                response: Response<PromocodeResponse?>
            ) {
                val flag: Int = response.body()!!.flag!!
                if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                ) {
                    logoutUser(mContext, this@EnterPromocodeActivity)
                } else {
                    logger.d("promoresponse: ${response.message()}")

                    if (response.body()!!.message == "referrals.code_unvalid") {
                        screenState!!.resultMessage = "Invalid Promo code"
                        screenState!!.resultIsError = true
                    } else {
                        screenState!!.resultMessage = response.body()!!.message!!
                        screenState!!.resultIsError = false
                    }
                    hideKeyboard(this@EnterPromocodeActivity)
                }
            }

            override fun onFailure(call: Call<PromocodeResponse?>, t: Throwable) {
                logger.d("promoresponse error: ${t.message}")
                Toast.makeText(
                    this@EnterPromocodeActivity,
                    getString(R.string.some_error_occured),
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}