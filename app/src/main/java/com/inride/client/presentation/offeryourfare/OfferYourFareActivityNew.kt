package com.inride.client.presentation.offeryourfare

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.EngagementStatus
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.settingModel.BiddingText
import com.inride.client.domain.models.verifyOTP.SESSION_TEXT
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.interfaces.Internetchange
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.presentation.rating.RatingScreenActivity
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity
import com.inride.client.core.receiver.MyInternetReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.Utils
import com.inride.client.presentation.arriving.ArrvingDriverActivity
import com.inride.client.presentation.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Timer
import java.util.TimerTask
import com.inride.client.presentation.offeryourfare.ui.FareInputField
import com.inride.client.presentation.offeryourfare.ui.FareMessageSection
import com.inride.client.presentation.offeryourfare.ui.FareSlider
import kotlin.math.ceil

/**
 * Compose-based replacement for OfferYourFareActivity.
 * Full-screen fare offer screen with banner, editable fare, slider, and confirm button.
 * Old OfferYourFareActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class OfferYourFareActivityNew : AppCompatActivity(), Internetchange {

    // ── Location / ride data from intent ──
    private var sourceLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLatitude = 0.0
    private var destinationLongitude = 0.0
    private var currency = ""
    private var regionObj: Region? = null
    private var biddingText: BiddingText? = null

    // ── Compose-observable state ──
    private var currentFare by mutableIntStateOf(0)
    private var minFare by mutableIntStateOf(0)
    private var maxFare by mutableIntStateOf(1)
    private var fareText by mutableStateOf("")

    private var titleText by mutableStateOf("")
    private var bannerImageUrl by mutableStateOf("")
    private var isSarCurrency by mutableStateOf(false)

    private var recommendedTitle by mutableStateOf("")
    private var recommendedDesc by mutableStateOf("")
    private var isError by mutableStateOf(false)

    private var isLoading by mutableStateOf(false)
    private var toastMessage by mutableStateOf<String?>(null)

    // ── Timer / receiver ──
    private var mReceiver: BroadcastReceiver? = null
    private var checkDriveStatusTimer: Timer? = null
    private var checkDriveStatusTimerTask: TimerTask? = null

    // ════════════════════════════════════════════════════════════════
    // onCreate
    // ════════════════════════════════════════════════════════════════
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReceiver = MyInternetReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        parseIntent()

        setContent {
            InRideTheme {
                OfferYourFareScreen()
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Parse intent extras
    // ════════════════════════════════════════════════════════════════
    private fun parseIntent() {
        sourceLatitude = intent.getDoubleExtra("latitude", 0.0)
        sourceLongitude = intent.getDoubleExtra("longitude", 0.0)
        destinationLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
        destinationLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
        currency = intent.getStringExtra("currency") ?: ""

        val selectedRegionData = intent.getStringExtra("selectedRegionData") ?: ""
        val gson = GsonBuilder().create()
        regionObj = gson.fromJson(selectedRegionData, object : TypeToken<Region>() {}.type)

        isSarCurrency = currency.equals("SAR", ignoreCase = true)

        regionObj?.let { region ->
            val fare = region.fare ?: 0
            minFare = region.minFare?.toInt() ?: 0
            maxFare = region.maxFare?.toInt() ?: 1
            currentFare = fare
            fareText = fare.toString()

            bannerImageUrl = region.banner_image ?: ""
        }

        // Load bidding text from preferences
        val bidJson = Preferences.get(this, Preferences.BID_MESAGE) ?: ""
        if (bidJson.isNotEmpty()) {
            biddingText = gson.fromJson(bidJson, object : TypeToken<BiddingText>() {}.type)
            biddingText?.recommendedFare?.let {
                recommendedTitle = it.title ?: ""
                recommendedDesc = it.desc ?: ""
            }
        }

        // Load session text for title
        val sessionJson = Preferences.get(this, Preferences.KEY_SESSION_TEXT) ?: ""
        if (sessionJson.isNotEmpty()) {
            val sessionText: SESSION_TEXT = gson.fromJson(sessionJson, object : TypeToken<SESSION_TEXT>() {}.type)
            titleText = sessionText.OFFER_YOUR_FARE ?: getString(R.string.offer_your_fare)
        } else {
            titleText = getString(R.string.offer_your_fare)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Fare validation
    // ════════════════════════════════════════════════════════════════
    private fun validateAndUpdateFare(newFare: Int) {
        currentFare = newFare
        fareText = newFare.toString()

        val region = regionObj ?: return
        val bidText = biddingText ?: return

        when {
            newFare < (region.minFare?.toInt() ?: 0) -> {
                isError = true
                val minTitle = bidText.minFareError?.title ?: ""
                recommendedTitle = "$minTitle $currency${region.fare}"
                val minDesc = bidText.minFareError?.desc ?: ""
                recommendedDesc = "$minDesc $currency${region.minFare}"
            }
            newFare > (region.maxFare ?: Int.MAX_VALUE) -> {
                isError = true
                recommendedTitle = bidText.maxFareError?.title ?: ""
                recommendedDesc = bidText.maxFareError?.desc ?: ""
            }
            else -> {
                isError = false
                recommendedTitle = bidText.recommendedFare?.title ?: ""
                recommendedDesc = bidText.recommendedFare?.desc ?: ""
            }
        }
    }

    private fun onFareTextChanged(text: String) {
        fareText = text
        val newFare = text.toIntOrNull() ?: 0
        validateAndUpdateFare(newFare)
    }

    // ════════════════════════════════════════════════════════════════
    // Confirm fare (start bid API)
    // ════════════════════════════════════════════════════════════════
    private fun onConfirmFare() {
        if (fareText.isEmpty()) return

        val enteredFare = fareText.toDoubleOrNull() ?: return
        val region = regionObj ?: return
        val bidText = biddingText ?: return

         Utils.hideKeyboard(this)
        isLoading = true

        val regionMinFare = region.minFare ?: 0.0
        val regionMaxFare = region.maxFare ?: Int.MAX_VALUE

        when {
            enteredFare < regionMinFare -> {
                isError = true
                recommendedTitle = "${bidText.minFareError?.title ?: ""} $currency${region.fare}"
                recommendedDesc = "${bidText.minFareError?.desc ?: ""} $currency${region.minFare}"
                isLoading = false
            }
            enteredFare > regionMaxFare -> {
                isError = true
                recommendedTitle = bidText.maxFareError?.title ?: ""
                recommendedDesc = bidText.maxFareError?.desc ?: ""
                isLoading = false
            }
            else -> {
                isError = false
                bidText.recommendedFare?.let {
                    recommendedTitle = it.title ?: ""
                    recommendedDesc = it.desc ?: ""
                }

                // Save cancellation prefs
                saveCancellationPrefs(region)

                // Check wallet for wallet payment
                val paymentPref = Preferences.get(this, Preferences.KEY_PAYMENT_PREFERENCE) ?: ""
                if (paymentPref == "2") {
                    val walletBalance = Preferences.getDouble(this, Preferences.WALLET_BALANCE).toDouble()
                    if (walletBalance >= enteredFare) {
                        callApiStartBid(region, enteredFare)
                    } else {
                        isLoading = false
                        val amountToAdd = ceil(enteredFare - walletBalance).toInt()
                        navigateToAddWallet(region, enteredFare, amountToAdd)
                    }
                } else {
                    callApiStartBid(region, enteredFare)
                }
            }
        }
    }

    private fun saveCancellationPrefs(region: Region) {
        val cancelTime = region.cancel_threshold_time ?: 0
        val cancelAmount = region.cancellation_charges ?: 0
        if (cancelTime == 0) {
            Preferences.save(this, Preferences.CANCELATION_TIME, "0")
            Preferences.save(this, Preferences.CANCELATION_AMOUNT, "0")
        } else {
            Preferences.save(this, Preferences.CANCELATION_TIME, "$cancelTime")
            Preferences.save(this, Preferences.CANCELATION_AMOUNT, "$cancelAmount")
        }
    }

    private fun navigateToAddWallet(region: Region, enteredFare: Double, amountToAdd: Int) {
        Intent(this, AddDifferenceWalletActivity::class.java).apply {
            putExtra("rideDistance", "${region.rideDistance}")
            putExtra("sourceLatitude", "$sourceLatitude")
            putExtra("sourceLongitude", "$sourceLongitude")
            putExtra("destinationLatitude", "$destinationLatitude")
            putExtra("destinationLongitude", "$destinationLongitude")
            putExtra("regionId", "${region.regionId}")
            putExtra("vehicleTax", "${region.vehicleTax}")
            putExtra("customerBaseFare", "${region.fare}")
            putExtra("fare", "$enteredFare")
            putExtra("biddingStructure", "${region.bidding_structure}")
            putExtra("nearestDriverEta", "$amountToAdd")
            putExtra("maxFare", "${region.maxFare}")
            putExtra("minFare", "${region.minFare}")
            putExtra("mCurrency", currency)
            putExtra("fareInterval", "${region.fareInterval}")
            putExtra("appliedPromo", 0)
            putExtra("amountAdd", "$amountToAdd")
            startActivity(this)
        }
    }

    // ════════════════════════════════════════════════════════════════
    // API: Start Bid
    // ════════════════════════════════════════════════════════════════
    private fun callApiStartBid(region: Region, enteredAmount: Double) {
        if (!MyApplication.getInstance().isOnline()) {
            isLoading = false
          //  Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@OfferYourFareActivityNew, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("drop_location_address", AddressUtil.getActualDropAddress(this@OfferYourFareActivityNew))
                put("ride_distance", "${region.rideDistance}")
                put("latitude", "$sourceLatitude")
                put("op_drop_latitude", "$destinationLatitude")
                
                put("pickup_location_address", AddressUtil.getActualPickupAddress(this@OfferYourFareActivityNew))
                put("promo_to_apply", "-1")
                put("ride_time", "20")
                put("op_drop_longitude", "$destinationLongitude")
                put("longitude", "$sourceLongitude")
                put("region_id", "${region.regionId}")
                put("customer_vat", "${region.vehicleTax}")
                put("fare", "$enteredAmount")
                put("customer_base_fare", "${regionObj?.fare}")
                put("current_latitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LATITUDE) ?: "")
                put("current_longitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LONGITUDE) ?: "")
                put("payment_preference", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_PAYMENT_PREFERENCE) ?: "")
            }

            region.bidding_structure?.takeIf { it.isNotEmpty() }?.let {
                params["bidding_structure"] = it
            }

            val shortPickup = Preferences.get(this, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
            params["short_picup_address"] = shortPickup.ifEmpty {
                Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: ""
            }

            val shortDrop = Preferences.get(this, Preferences.KEY_DESTINATION_NAME_SHORT) ?: ""
            params["short_drop_address"] = shortDrop.ifEmpty {
                Preferences.get(this, Preferences.KEY_DESTINATION_NAME) ?: ""
            }

            HomeUtil().putDefaultParams(params)
            @Suppress("UNCHECKED_CAST")
            Log.i("OfferFare-Params", "${JSONObject(params as Map<Any?, Any?>)}")

            apiInterface.startBidCallback(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        when (jObj.getInt("flag")) {
                            200 -> {
                                val data = jObj.getJSONObject("data")
                                val sessionId = data.getInt("session_id")
                                navigateToStartBid(region, enteredAmount, sessionId)
                            }
                            426 -> {
                                isLoading = false
                                val msg = jObj.getString("message")
                                val resultIntent = Intent().apply { putExtra("msg", msg) }
                                setResult(1001, resultIntent)
                                finish()
                            }
                            ApiResponseFlags.SESSIONEXPIRED401.getOrdinal(),
                            ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                com.inride.client.core.util.Utils.logoutUser(
                                    this@OfferYourFareActivityNew,
                                    this@OfferYourFareActivityNew
                                )
                            }
                            else -> {
                                isLoading = false
                                Toast.makeText(
                                    this@OfferYourFareActivityNew,
                                    "Something went wrong",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        isLoading = false
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    isLoading = false
                    t.printStackTrace()
                    Toast.makeText(
                        this@OfferYourFareActivityNew,
                        "Something went wrong",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            isLoading = false
            e.printStackTrace()
        }
    }

    private fun navigateToStartBid(region: Region, enteredAmount: Double, sessionId: Int) {
        Intent(this, StartBidActivity::class.java).apply {
            putExtra("isFromFindDriver", true)
            putExtra("sessionId", sessionId)
            
            val dropAdd = Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_DESTINATION_NAME) ?: ""
            putExtra("drop_location_address", AddressUtil.safeAddress(dropAdd, ""))
            
            putExtra("ride_distance", "${region.rideDistance}")
            putExtra("latitude", sourceLatitude)
            putExtra("op_drop_latitude", destinationLatitude)
            
            putExtra("pickup_location_address", AddressUtil.getActualPickupAddress(this@OfferYourFareActivityNew))
            
            putExtra("promo_to_apply", "-1")
            putExtra("ride_time", "${region.rideTime}")
            putExtra("driver_eta_time", "${region.nearestDriverEta}")
            putExtra("op_drop_longitude", destinationLongitude)
            putExtra("longitude", sourceLongitude)
            putExtra("maxFare", region.maxFare?.toDouble() ?: 0.0)
            putExtra("minFare", region.minFare?.toDouble() ?: 0.0)
            putExtra("enteredAmount", enteredAmount)
            putExtra("fare_interval", region.fareInterval ?: 0.0)
            putExtra("mainFare", "${regionObj?.fare}")
            putExtra("currency", currency)
            putExtra("region_id", region.regionId)
            region.bidding_structure?.takeIf { it.isNotEmpty() }?.let {
                putExtra("bidding_structure", it)
            }
            startActivity(this)
            finish()
        }
    }

    // ════════════════════════════════════════════════════════════════
    // Lifecycle
    // ════════════════════════════════════════════════════════════════
    override fun onStart() {
        super.onStart()
        val blackListApi = Preferences.get(this, Preferences.KEY_BLACKLIST_API) ?: ""
        if (blackListApi.contains("isIn_ride")) {
            checkDriveStatusTimerStart()
        }
    }

    override fun onResume() {
        super.onResume()
        getWalletBalance()
        callApiLoginAccessToken()
    }

    override fun onStop() {
        super.onStop()
        cancelDriveStatusTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(mReceiver) } catch (_: Exception) {}
    }

    override fun onInternetStateChange(status: Boolean?) {}

    // ════════════════════════════════════════════════════════════════
    // Background timers (check ride status)
    // ════════════════════════════════════════════════════════════════
    private fun checkDriveStatusTimerStart() {
        val timerStr = Preferences.get(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER) ?: "10000"
        val interval = timerStr.toLongOrNull() ?: 10000L
        try {
            checkDriveStatusTimer = Timer()
            checkDriveStatusTimerTask = createCheckDriveStatusTask()
            checkDriveStatusTimer?.scheduleAtFixedRate(checkDriveStatusTimerTask, interval, interval)
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun createCheckDriveStatusTask() = object : TimerTask() {
        override fun run() {
            try { callCheckStatus() } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun cancelDriveStatusTimer() {
        try {
            checkDriveStatusTimerTask?.cancel()
            checkDriveStatusTimerTask = null
            checkDriveStatusTimer?.cancel()
            checkDriveStatusTimer?.purge()
            checkDriveStatusTimer = null
        } catch (_: Exception) {}
    }

    private fun callCheckStatus() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@OfferYourFareActivityNew, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("latitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LATITUDE) ?: "")
                put("longitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LONGITUDE) ?: "")
            }
            HomeUtil().putDefaultParams(params)

            apiInterface.isInRideCallback(params).enqueue(object : Callback<IsInRideModel> {
                override fun onResponse(call: Call<IsInRideModel>, response: Response<IsInRideModel>) {
                    try {
                        val body = response.body() ?: return
                        when {
                            body.flag == 200 && body.data?.isInRide == true -> callApiLoginAccessToken()
                            body.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            body.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                com.inride.client.core.util.Utils.logoutUser(
                                    this@OfferYourFareActivityNew,
                                    this@OfferYourFareActivityNew
                                )
                            }
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                }
                override fun onFailure(call: Call<IsInRideModel>, t: Throwable) { t.printStackTrace() }
            })
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun callApiLoginAccessToken() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val params = HashMap<String, String>().apply {
                put("access_token", Preferences.get(this@OfferYourFareActivityNew, Preferences.ACCESS_TOKEN))
                put("device_name", MyApplication.getInstance().deviceName())
                put("os_version", MyApplication.getInstance().osVersion())
                put("country", MyApplication.getInstance().country())
                put("latitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LATITUDE) ?: "")
                put("longitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LONGITUDE) ?: "")
                put("login_type", "0")

                val pickupAdd = Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_SOURCE_NAME) ?: ""
                val geocodedAdd = Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_CURRENT_LOCATION) ?: ""
                val resolvedPickup = if (AddressUtil.isPlaceHolderLabel(pickupAdd, this@OfferYourFareActivityNew)) {
                    if (AddressUtil.isPlaceHolderLabel(geocodedAdd, this@OfferYourFareActivityNew)) "" else geocodedAdd
                } else {
                    pickupAdd
                }
                put("pickup_location_address", resolvedPickup.ifEmpty { pickupAdd })
            }
            HomeUtil().putDefaultParams(params)

            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            apiInterface.getUserCurrentStatusCallback(params).enqueue(object : Callback<RideStatusResponse> {
                override fun onResponse(call: Call<RideStatusResponse>, response: Response<RideStatusResponse>) {
                    val body = response.body() ?: return
                    handleRideStatusResponse(body)
                }
                override fun onFailure(call: Call<RideStatusResponse>, t: Throwable) { t.printStackTrace() }
            })
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun handleRideStatusResponse(body: RideStatusResponse) {
        val gson = Gson()

        when {
            body.flag == ApiResponseFlags.ACTION_RIDE.getOrdinal() -> {
                if (Preferences.get(this, Preferences.ENCRYPTION_URLS)?.contains("get_current_user_status") == true) {
                    val decrypted = EncryptionUtils.decrypt(body.encryptData ?: "")
                    val decryptedResponse = gson.fromJson(decrypted, RideStatusResponse::class.java)
                    handleRideStatusResponse(decryptedResponse)
                }
            }
            body.flag == ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() -> {
                Preferences.save(this, Preferences.LAST_RIDE_DATA, "")

                val engagements = body.lastEngagementInfo ?: emptyList()
                if (engagements.isNotEmpty() && (body.flag == 132 || body.flag == 105)) {
                    val info = engagements[0]
                    val infoJson = gson.toJson(info)

                    if (info.status in listOf(
                            EngagementStatus.ACCEPTED.ordinal,
                            EngagementStatus.STARTED.ordinal,
                            EngagementStatus.RIDE_ON_RIDE.ordinal,
                            EngagementStatus.ARRIVED.ordinal
                        )
                    ) {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, infoJson)
                        startActivity(Intent(this, ArrvingDriverActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                        })
                    } else {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                        navigateToHome()
                    }
                } else if (body.flag == 134) {
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                    val lastRideJson = gson.toJson(body.lastRide)
                    Preferences.save(this, Preferences.LAST_RIDE_DATA, lastRideJson)
                    ArrvingDriverActivity.cancelETATime()
                    startActivity(Intent(this, RatingScreenActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                } else {
                    Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                    navigateToHome()
                }
            }
            body.flag == 134 -> {
                Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, "")
                val lastRideJson = gson.toJson(body.lastRide)
                Preferences.save(this, Preferences.LAST_RIDE_DATA, lastRideJson)
                ArrvingDriverActivity.cancelETATime()
                startActivity(Intent(this, RatingScreenActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
            body.flag == 101 || body.flag == 401 -> {
                Toast.makeText(this, body.error ?: "", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, ChooseLoginActivity::class.java).apply {
                    putExtra("no_anim", "yes")
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }
    }

    private fun navigateToHome() {
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this,  HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }, 1000)
    }

    private fun getWalletBalance() {
        if (!MyApplication.getInstance().isOnline()) return
        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(this@OfferYourFareActivityNew, Preferences.ACCESS_TOKEN))
            put("latitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LATITUDE) ?: "")
            put("longitude", Preferences.get(this@OfferYourFareActivityNew, Preferences.KEY_LONGITUDE) ?: "")
        }
        HomeUtil().putDefaultParams(params)

        apiInterface.fetchWalletBalanceCallback(params).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                try {
                    val jObj = JSONObject(response.body().toString())
                    if (jObj.optInt("flag") == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        val data = jObj.getJSONObject("data")
                        val balance = data.getDouble("wallet_balace").toFloat()
                        Preferences.saveFloat(this@OfferYourFareActivityNew, Preferences.WALLET_BALANCE, balance)
                    }
                } catch (e: Exception) { e.printStackTrace() }
            }
            override fun onFailure(call: Call<JsonObject>, t: Throwable) {}
        })
    }

    // ════════════════════════════════════════════════════════════════
    // Compose UI
    // ════════════════════════════════════════════════════════════════
    @Composable
    private fun OfferYourFareScreen() {
        val scrollState = rememberScrollState()

        Box(modifier = Modifier.fillMaxSize().background(InRideColors.White)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Banner image with back button ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                ) {
                    AsyncImage(
                        model = bannerImageUrl.ifEmpty { R.drawable.offer_your_fare },
                        contentDescription = "Banner",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Back button overlay
                    IconButton(
                        onClick = { finish() },
                        modifier = Modifier
                            .padding(start = 12.dp, top = 12.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cross_internal_blue),
                            contentDescription = "Back",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── Title ──
                PoppinsText(
                    text = titleText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ── Fare input field ──
                FareInputField(
                    currency = if (isSarCurrency) "SAR" else currency,
                    fareText = fareText,
                    onFareTextChanged = { onFareTextChanged(it) }
                )

                Spacer(modifier = Modifier.height(42.dp))

                // ── Validation messages ──
                FareMessageSection(
                    title = recommendedTitle,
                    description = recommendedDesc,
                    isError = isError
                )

                Spacer(modifier = Modifier.height(42.dp))

                // ── Slider ──
                FareSlider(
                    currentFare = currentFare,
                    minFare = minFare,
                    maxFare = maxFare,
                    onFareChanged = { validateAndUpdateFare(it) }
                )

                // Spacer to push button area down
                Spacer(modifier = Modifier.height(48.dp))
            }

            // ── Bottom button area (fixed) ──
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(InRideColors.White)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                PoppinsButton(
                    text = stringResource(R.string.order_now),
                    onClick = { onConfirmFare() },
                    isLoading = isLoading,
                    isEnabled = !isLoading,
                    backgroundColor = InRideColors.DarkBlue,
                    cornerRadius = 28.dp
                )
            }

            // ── Toast overlay ──
            toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(InRideColors.DarkBlue)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    PoppinsText(text = msg, color = InRideColors.White, fontSize = 13.sp)
                }
                Handler(Looper.getMainLooper()).postDelayed({ toastMessage = null }, 2000)
            }
        }
    }
}
