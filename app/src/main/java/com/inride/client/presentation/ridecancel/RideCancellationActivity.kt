package com.inride.client.presentation.ridecancel

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding

import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
 import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.components.InRideToolbar
import com.inride.client.presentation.components.PoppinsText
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RideCancellationActivity : BaseActivity() {

    override val logger = AppLogger.create<RideCancellationActivity>()

    private var isROR = false
    private lateinit var apiInterface: ApiInterface
    private val mContext: Context = this
    private val options = ArrayList<CancelOption>()
    private var mReciever: BroadcastReceiver? = null

    // Compose state variables
    private var cancelOptionsState by mutableStateOf<List<CancelOption>>(emptyList())
    private var isLoadingState by mutableStateOf(false)
    private var showCancelButton by mutableStateOf(false)

    fun broadcastIntent() {
        @Suppress("DEPRECATION")
        registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReciever = MyReceiver(this)
        broadcastIntent()

        isROR = intent.getBooleanExtra("isROR", false)
        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        try {
            val cancelationReasonJson = Preferences.get(mContext, Preferences.CANCELATION_REASON)
            if (!cancelationReasonJson.isNullOrEmpty()) {
                val jObj = JSONObject(cancelationReasonJson)
                val jsonArray = jObj.optJSONArray("reasons")
                if (jsonArray != null && jsonArray.length() > 0) {
                    for (i in 0 until jsonArray.length()) {
                        options.add(CancelOption(jsonArray.get(i).toString()))
                    }
                }
            }
        } catch (e: Exception) {
            options.add(CancelOption(getString(R.string.driver_is_late)))
            options.add(CancelOption(getString(R.string.driver_denied_duty)))
            options.add(CancelOption(getString(R.string.changed_my_mind)))
            options.add(CancelOption(getString(R.string.booked_another_auto)))
            e.printStackTrace()
        }

        if (options.isEmpty()) {
            options.add(CancelOption(getString(R.string.driver_is_late)))
            options.add(CancelOption(getString(R.string.driver_denied_duty)))
            options.add(CancelOption(getString(R.string.changed_my_mind)))
            options.add(CancelOption(getString(R.string.booked_another_auto)))
        }

        setCancellationOptions()

        val composeView = androidx.compose.ui.platform.ComposeView(this).apply {
            setViewCompositionStrategy(androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                CancelRideScreen(
                    options = cancelOptionsState,
                    isLoading = isLoadingState,
                    showCancelButton = showCancelButton,
                    onBackClick = { performBackPressed() },
                    onOptionClick = { index -> onOptionSelected(index) },
                    onCancelRideClick = { onCancelRideButtonClick() }
                )
            }
        }
        setContentView(composeView)
    }

    private fun setCancellationOptions() {
        try {
            if (options.isNotEmpty()) {
                for (option in options) {
                    option.checked = false
                }
                cancelOptionsState = options.toList()
                showCancelButton = false
            } else {
                performBackPressed()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            performBackPressed()
        }
    }

    private fun onOptionSelected(index: Int) {
        for (i in options.indices) {
            options[i].checked = (i == index)
        }
        cancelOptionsState = options.toList()
        showCancelButton = true
    }

    private fun onCancelRideButtonClick() {
        val selectedOption = options.find { it.checked }
        if (selectedOption == null) {
            Toast.makeText(this, getString(R.string.please_select_one_reason), Toast.LENGTH_SHORT).show()
        } else {
            cancelRideAPI(this, selectedOption.name ?: "", "")
        }
    }

    fun performBackPressed() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    override fun onBackPressed() {
        performBackPressed()
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        // ASSL.closeActivity removed — no XML root view in Compose-based layout
        try {
            if (mReciever != null) unregisterReceiver(mReciever)
        } catch (_: Exception) {
        }
        System.gc()
    }


    private fun cancelRideAPI(activity: Activity, reasons: String, addtionalReason: String) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
                isLoadingState = true
                
                val params = HashMap<String, String>()
                params["access_token"] = accessToken ?: ""
                params["reasons"] = reasons
                params["addn_reason"] = addtionalReason

                val lastEngagementData = Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA)
                if (!lastEngagementData.isNullOrEmpty()) {
                    val gson = GsonBuilder().create()
                    val lastEngagementInfo: LastEngagementInfo = gson.fromJson(
                        lastEngagementData,
                        object : TypeToken<LastEngagementInfo>() {}.type
                    )

                    params["op_drop_latitude"] = lastEngagementInfo.opDropLatitude.toString()
                    params["op_drop_longitude"] = lastEngagementInfo.opDropLongitude.toString()
                }

                val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
                val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
                params["latitude"] = lat
                params["longitude"] = lng
                if (isROR) {
                    params["is_ror"] = "1"
                }
                HomeUtil().putDefaultParams(params)
                logger.i("CancelRide request params: ${JSONObject(params as Map<*, *>)}")
                
                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_started")
                apiInterface.cancelRideByCustomer(params).enqueue(object : Callback<SettleUserDebt> {
                    override fun onResponse(call: Call<SettleUserDebt>, response: Response<SettleUserDebt>) {
                        val body = response.body() ?: return
                        val successResponse = Gson().toJson(body)
                        logger.i("CancelRide success response: $successResponse")
                        
                        try {
                            val flag = body.flag
                            if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                isLoadingState = false
                                Toast.makeText(activity, body.error ?: getString(R.string.action_failed), Toast.LENGTH_SHORT).show()
                            } else if (ApiResponseFlags.RIDE_CANCELLED_BY_CUSTOMER.getOrdinal() == flag) {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_success")
                                android.util.Log.d("CANCEL_RIDE_FLOW", "returning_to_find_driver")
                                android.util.Log.d("REALLOC_TIMER", "customer_cancel_cleared_realloc_timer")
                                Preferences.save(mContext, Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                                Preferences.save(mContext, Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
                                val intent = Intent(mContext, HomeActivity::class.java).apply {
                                    putExtra("RideCancel", "Yes")
                                    addFlags(
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                    )
                                }
                                startActivity(intent)
                                finish()
                                isLoadingState = false
                            } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                            ) {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                isLoadingState = false
                                com.inride.client.core.util.Utils.logoutUser(mContext, this@RideCancellationActivity)
                            } else if (flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                somethingWentWrongDialog()
                                isLoadingState = false
                            } else {
                                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                                android.util.Log.d("CANCEL_RIDE_FLOW", "returning_to_find_driver")
                                android.util.Log.d("REALLOC_TIMER", "customer_cancel_cleared_realloc_timer")
                                Preferences.save(mContext, Preferences.KEY_REALLOCATION_EXPIRY_MS, "0")
                                Preferences.save(mContext, Preferences.KEY_REALLOCATION_DURATION_SEC, "0")
                                val intent = Intent(mContext, HomeActivity::class.java).apply {
                                    putExtra("RideCancel", "Yes")
                                    addFlags(
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                    )
                                }
                                startActivity(intent)
                                finish()
                                isLoadingState = false
                            }
                        } catch (e: Exception) {
                            android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                            logger.e("CancelRide response parse error", e)
                            isLoadingState = false
                        }
                    }

                    override fun onFailure(call: Call<SettleUserDebt>, t: Throwable) {
                        android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                        isLoadingState = false
                        somethingWentWrongDialog()
                    }
                })
            } catch (e: Exception) {
                android.util.Log.d("CANCEL_RIDE_FLOW", "cancel_api_failed")
                logger.e("CancelRide error", e)
                isLoadingState = false
                Toast.makeText(mContext, getString(R.string.exception_occurred), Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
private fun CancelRideScreen(
    options: List<CancelOption>,
    isLoading: Boolean,
    showCancelButton: Boolean,
    onBackClick: () -> Unit,
    onOptionClick: (Int) -> Unit,
    onCancelRideClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {

            // Toolbar
             Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
                PoppinsText(
                    text = stringResource(R.string.oh_no_what_went_wrong_title),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Medium,


                )
            }

            // Scrollable content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Cancel options list
                options.forEachIndexed { index, option ->
                    com.inride.client.presentation.composables.CancelOptionItem(
                        optionText = option.name ?: "",
                        isSelected = option.checked,
                        onClick = { onOptionClick(index) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }

            // Cancel button at bottom
            Spacer(modifier = Modifier.weight(1f))
            if (showCancelButton) {
                Button(
                    onClick = onCancelRideClick,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        PoppinsText(
                            text = stringResource(R.string.cancel_ride))
                    }
                }
            }
        }
    }
}
