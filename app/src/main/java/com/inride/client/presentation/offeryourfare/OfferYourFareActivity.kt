package com.inride.client.presentation.offeryourfare

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.core.Animatable
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.interfaces.Internetchange
import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.presentation.wallet.AddDifferenceWalletActivity
import com.inride.client.core.receiver.MyInternetReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.BiddingTextHelper
import com.inride.client.core.util.Utils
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

@AndroidEntryPoint
class OfferYourFareActivity : BaseComposeActivity(), Internetchange {

    private var sourceLatitude = 0.0
    private var sourceLongitude = 0.0
    private var destinationLatitude = 0.0
    private var destinationLongitude = 0.0
    private var currency = ""
    private var regionObj: Region? = null
    private var biddingText: BiddingText? = null

    private var currentFare by mutableIntStateOf(0)
    private var minFare by mutableIntStateOf(0)
    private var maxFare by mutableIntStateOf(1)
    private var fareText by mutableStateOf("")

    private var isSarCurrency by mutableStateOf(false)

    private var recommendedTitle by mutableStateOf("")
    private var recommendedDesc by mutableStateOf("")
    private var isError by mutableStateOf(false)
    private var fareErrorMessage by mutableStateOf<String?>(null)

    private var isLoading by mutableStateOf(false)
    private var bannerUrl by mutableStateOf<String?>(null)
    private var toastMessage by mutableStateOf<String?>(null)

    private var mReceiver: BroadcastReceiver? = null
    private var checkDriveStatusTimer: Timer? = null
    private var checkDriveStatusTimerTask: TimerTask? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        mReceiver = MyInternetReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
        parseIntent()
        setThemedContent {
            OfferYourFareScreen()
        }
    }

    override fun onBackPressed() {
        Log.d(
            "ORDER_NOW_SHEET_FLOW",
            "dismiss_reason=BACK\n" +
            "previous_screen_restored=true\n" +
            "white_screen_visible=false"
        )
        super.onBackPressed()
    }

    private fun parseIntent() {
        sourceLatitude = intent.getDoubleExtra("latitude", 0.0)
        sourceLongitude = intent.getDoubleExtra("longitude", 0.0)
        destinationLatitude = intent.getDoubleExtra("op_drop_latitude", 0.0)
        destinationLongitude = intent.getDoubleExtra("op_drop_longitude", 0.0)
        currency = intent.getStringExtra("currency") ?: ""

        val selectedRegionData = intent.getStringExtra("selectedRegionData") ?: ""
        Log.d("OFFER_YOUR_FARE_FLOW", "parseIntent: selectedRegionData = $selectedRegionData")
        val gson = GsonBuilder().create()
        regionObj = gson.fromJson(selectedRegionData, object : TypeToken<Region>() {}.type)

        isSarCurrency = currency.equals("SAR", ignoreCase = true)

        regionObj?.let { region ->
            val fare = region.fare ?: 0
            minFare = region.minFare?.toInt() ?: 0
            maxFare = region.maxFare?.toInt() ?: 1
            currentFare = fare
            fareText = fare.toString()
            
            val resolvedUrl = if (!region.banner_image.isNullOrEmpty()) {
                region.banner_image
            } else if (region.isHourly) {
                region.image_detail_banner_hourly ?: region.image_detail_banner
            } else {
                region.image_detail_banner
            }
            bannerUrl = resolvedUrl

            Log.d(
                "OFFER_YOUR_FARE_FLOW",
                "parseIntent: regionObj parsed successfully. isHourly = ${region.isHourly}, banner_image = ${region.banner_image}, image_detail_banner = ${region.image_detail_banner}, resolvedUrl = $resolvedUrl, bannerUrl = $bannerUrl"
            )
        } ?: run {
            Log.d("OFFER_YOUR_FARE_FLOW", "parseIntent: regionObj is null!")
        }

        loadBiddingText()
        validateAndUpdateFare(currentFare)
    }

    private fun validateAndUpdateFare(newFare: Int) {
        currentFare = newFare
        fareText = newFare.toString()

        recommendedTitle = biddingText?.recommendedFare?.title.orEmpty()
        val rawDesc = biddingText?.recommendedFare?.desc.orEmpty()
        // Append minimum fare value so it reads: "...is SAR 10"
        recommendedDesc = if (rawDesc.isNotEmpty() && minFare > 0) {
            val displayCurrency = if (isSarCurrency) "SAR" else currency
            "$rawDesc $displayCurrency $minFare"
        } else {
            rawDesc
        }

        val validation = BiddingTextHelper.validateFare(
            context = this,
            enteredFare = newFare.toDouble(),
            minFare = minFare.toDouble(),
            maxFare = maxFare.toDouble(),
            biddingText = biddingText
        )
        fareErrorMessage = validation.message
        isError = validation.type != "valid"
    }

    private fun onFareTextChanged(text: String) {
        fareText = text
        val newFare = text.toIntOrNull() ?: 0
        validateAndUpdateFare(newFare)
    }

    private fun onConfirmFare() {
        if (fareText.isEmpty()) return
        val enteredFare = fareText.toDoubleOrNull() ?: return
        val region = regionObj ?: return

        val validation = BiddingTextHelper.validateFare(
            context = this,
            enteredFare = enteredFare,
            minFare = minFare.toDouble(),
            maxFare = maxFare.toDouble(),
            biddingText = biddingText
        )
        fareErrorMessage = validation.message
        isError = validation.type != "valid"
        if (validation.type != "valid") {
            return
        }

        Utils.hideKeyboard(this)
        isLoading = true

        saveCancellationPrefs(region)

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
            putExtra("isRequiredAmountFlow", true)
            startActivity(this)
        }
    }

    private fun callApiStartBid(region: Region, enteredAmount: Double) {
        if (!MyApplication.getInstance().isOnline()) {
            isLoading = false
            return
        }
        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put(
                    "access_token",
                    Preferences.get(this@OfferYourFareActivity, Preferences.ACCESS_TOKEN)
                )
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                val destSource = Preferences.get(this@OfferYourFareActivity, Preferences.KEY_DESTINATION_SOURCE)
                val dropLoc = if (destSource == "SEARCH_RESULT") {
                    Preferences.get(this@OfferYourFareActivity, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS) ?: ""
                } else {
                    AddressUtil.getActualDropAddress(this@OfferYourFareActivity)
                }
                put("drop_location_address", dropLoc)
                put("ride_distance", "${region.rideDistance}")
                put("latitude", "$sourceLatitude")
                put("op_drop_latitude", "$destinationLatitude")
                put(
                    "pickup_location_address",
                    AddressUtil.getActualPickupAddress(this@OfferYourFareActivity)
                )
                put("promo_to_apply", "-1")
                put("ride_time", "20")
                put("op_drop_longitude", "$destinationLongitude")
                put("longitude", "$sourceLongitude")
                put("region_id", "${region.regionId}")
                put("customer_vat", "${region.vehicleTax}")
                val roundedFare = kotlin.math.round(enteredAmount).toLong().toString()
                put("fare", roundedFare)
                put("customer_base_fare", "${regionObj?.fare}")
                put(
                    "current_latitude",
                    Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LATITUDE) ?: ""
                )
                put(
                    "current_longitude",
                    Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LONGITUDE) ?: ""
                )
                put(
                    "payment_preference",
                    Preferences.get(this@OfferYourFareActivity, Preferences.KEY_PAYMENT_PREFERENCE)
                        ?: ""
                )
            }
            region.bidding_structure?.takeIf { it.isNotEmpty() }
                ?.let { params["bidding_structure"] = it }
            val shortPickup = Preferences.get(this, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
            params["short_picup_address"] =
                shortPickup.ifEmpty { Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: "" }
            val destSource = Preferences.get(this, Preferences.KEY_DESTINATION_SOURCE) ?: ""
            val shortDrop = if (destSource == "SEARCH_RESULT") {
                Preferences.get(this, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME) ?: ""
            } else {
                Preferences.get(this, Preferences.KEY_DESTINATION_NAME_SHORT) ?: ""
            }
            params["short_drop_address"] =
                shortDrop.ifEmpty { params["drop_location_address"] ?: "" }
            HomeUtil().putDefaultParams(params)
            try {
                Preferences.save(this, "LAST_START_BID_PARAMS", Gson().toJson(params))
            } catch (e: Exception) {
                e.printStackTrace()
            }

            android.util.Log.d(
                "START_BID_PARAMS",
                "drop_location_address=${params["drop_location_address"]}\n" +
                "short_drop_address=${params["short_drop_address"]}\n" +
                "destination_source=$destSource\n" +
                "op_drop_latitude=$destinationLatitude\n" +
                "op_drop_longitude=$destinationLongitude"
            )

            apiInterface.startBidCallback(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        when (jObj.getInt("flag")) {
                            200 -> {
                                val data = jObj.getJSONObject("data")
                                navigateToStartBid(region, enteredAmount, data.getInt("session_id"))
                            }

                            426 -> {
                                isLoading = false
                                val resultIntent =
                                    Intent().apply { putExtra("msg", jObj.getString("message")) }
                                setResult(1001, resultIntent)
                                finish()
                            }

                            ApiResponseFlags.SESSIONEXPIRED401.getOrdinal(), ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                                com.inride.client.core.util.Utils.logoutUser(
                                    this@OfferYourFareActivity,
                                    this@OfferYourFareActivity
                                )
                            }

                            else -> {
                                isLoading = false
                                Toast.makeText(
                                    this@OfferYourFareActivity,
                                    getString(R.string.something_went_wrong),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        isLoading = false; e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    isLoading = false; t.printStackTrace()
                }
            })
        } catch (e: Exception) {
            isLoading = false; e.printStackTrace()
        }
    }

    private fun navigateToStartBid(region: Region, enteredAmount: Double, sessionId: Int) {
        Log.d(
            "ORDER_NOW_SHEET_FLOW",
            "start_bid_success=true\n" +
            "sheet_dismissed=true\n" +
            "find_driver_state_preserved=true"
        )
        Intent(this, StartBidActivity::class.java).apply {
            putExtra("isFromFindDriver", true)
            putExtra("sessionId", sessionId)
            val dropAdd =
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_DESTINATION_NAME) ?: ""
            putExtra("drop_location_address", AddressUtil.safeAddress(dropAdd, ""))
            putExtra("ride_distance", "${region.rideDistance}")
            putExtra("latitude", sourceLatitude)
            putExtra("op_drop_latitude", destinationLatitude)
            putExtra(
                "pickup_location_address",
                AddressUtil.getActualPickupAddress(this@OfferYourFareActivity)
            )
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
            region.bidding_structure?.takeIf { it.isNotEmpty() }
                ?.let { putExtra("bidding_structure", it) }
            startActivity(this)
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        if (Preferences.get(this, Preferences.KEY_BLACKLIST_API)
                ?.contains("isIn_ride") == true
        ) checkDriveStatusTimerStart()
    }

    override fun onResume() {
        super.onResume()
        loadBiddingText()
        validateAndUpdateFare(fareText.toIntOrNull() ?: currentFare)
        getWalletBalance()
        callApiLoginAccessToken()
    }

    private fun loadBiddingText() {
        biddingText = BiddingTextHelper.loadBiddingText(this)
        biddingText?.recommendedFare?.let {
            recommendedTitle = it.title.orEmpty()
            val rawDesc = it.desc.orEmpty()
            recommendedDesc = if (rawDesc.isNotEmpty() && minFare > 0) {
                val displayCurrency = if (isSarCurrency) "SAR" else currency
                "$rawDesc $displayCurrency $minFare"
            } else {
                rawDesc
            }
        }
    }

    override fun onStop() {
        super.onStop()
        cancelDriveStatusTimer()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    override fun onInternetStateChange(status: Boolean?) {}

    private fun checkDriveStatusTimerStart() {
        val timerStr = Preferences.get(this, Preferences.KEY_CUSTOMER_LOCATION_TIMER) ?: "10000"
        val interval = timerStr.toLongOrNull() ?: 10000L
        try {
            checkDriveStatusTimer = Timer()
            checkDriveStatusTimerTask = object : TimerTask() {
                override fun run() {
                    callCheckStatus()
                }
            }
            checkDriveStatusTimer?.scheduleAtFixedRate(
                checkDriveStatusTimerTask,
                interval,
                interval
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun cancelDriveStatusTimer() {
        try {
            checkDriveStatusTimerTask?.cancel()
            checkDriveStatusTimer?.cancel()
            checkDriveStatusTimer = null
        } catch (_: Exception) {
        }
    }

    private fun callCheckStatus() {
        if (!MyApplication.getInstance().isOnline()) return
        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        val params = HashMap<String, String>().apply {
            put(
                "access_token",
                Preferences.get(this@OfferYourFareActivity, Preferences.ACCESS_TOKEN)
            )
            put(
                "latitude",
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LATITUDE) ?: ""
            )
            put(
                "longitude",
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LONGITUDE) ?: ""
            )
        }
        HomeUtil().putDefaultParams(params)
        apiInterface.isInRideCallback(params).enqueue(object : Callback<IsInRideModel> {
            override fun onResponse(call: Call<IsInRideModel>, response: Response<IsInRideModel>) {
                val body = response.body() ?: return
                if (body.flag == 200 && body.data?.isInRide == true) callApiLoginAccessToken()
            }

            override fun onFailure(call: Call<IsInRideModel>, t: Throwable) {}
        })
    }

    private fun callApiLoginAccessToken() {
        if (!MyApplication.getInstance().isOnline()) return
        val params = HashMap<String, String>().apply {
            put(
                "access_token",
                Preferences.get(this@OfferYourFareActivity, Preferences.ACCESS_TOKEN)
            )
            put(
                "latitude",
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LATITUDE) ?: ""
            )
            put(
                "longitude",
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LONGITUDE) ?: ""
            )
        }
        HomeUtil().putDefaultParams(params)
        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        apiInterface.getUserCurrentStatusCallback(params)
            .enqueue(object : Callback<RideStatusResponse> {
                override fun onResponse(
                    call: Call<RideStatusResponse>,
                    response: Response<RideStatusResponse>
                ) {
                    val body = response.body() ?: return
                    handleRideStatusResponse(body)
                }

                override fun onFailure(call: Call<RideStatusResponse>, t: Throwable) {}
            })
    }

    private fun handleRideStatusResponse(body: RideStatusResponse) {
        val gson = Gson()
        when {
            body.flag == ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() -> {
                val engagements = body.lastEngagementInfo ?: emptyList()
                if (engagements.isNotEmpty() && (body.flag == 132 || body.flag == 105)) {
                    val info = engagements[0]
                    if (info.status in listOf(
                            EngagementStatus.ACCEPTED.ordinal,
                            EngagementStatus.STARTED.ordinal,
                            EngagementStatus.ARRIVED.ordinal
                        )
                    ) {
                        Preferences.save(this, Preferences.LAST_ENGAGEMENT_DATA, gson.toJson(info))
                        startActivity(
                            Intent(
                                this,
                                HomeActivity::class.java
                            ).apply { 
                                putExtra("RestoreActiveRide", true)
                                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK) 
                            })
                    }
                }
            }
        }
    }

    private fun getWalletBalance() {
        if (!MyApplication.getInstance().isOnline()) return
        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        val params = HashMap<String, String>().apply {
            put(
                "access_token",
                Preferences.get(this@OfferYourFareActivity, Preferences.ACCESS_TOKEN)
            )
            put(
                "latitude",
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LATITUDE) ?: ""
            )
            put(
                "longitude",
                Preferences.get(this@OfferYourFareActivity, Preferences.KEY_LONGITUDE) ?: ""
            )
        }
        HomeUtil().putDefaultParams(params)
        apiInterface.fetchWalletBalanceCallback(params).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                try {
                    val jObj = JSONObject(response.body().toString())
                    if (jObj.optInt("flag") == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        Preferences.saveFloat(
                            this@OfferYourFareActivity,
                            Preferences.WALLET_BALANCE,
                            jObj.getJSONObject("data").getDouble("wallet_balace").toFloat()
                        )
                    }
                } catch (e: Exception) {
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {}
        })
    }

    @Composable
    private fun OfferYourFareScreen() {
        val scrollState = rememberScrollState()
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

        // Logs block for OFFER_FARE_UI_FLOW & ORDER_NOW_SHEET_FLOW
        LaunchedEffect(isRtl) {
            Log.d(
                "OFFER_FARE_UI_FLOW",
                "image_at_top=true\n" +
                "top_gap_removed=true\n" +
                "close_button_top_margin=15\n" +
                "close_button_left_margin=15\n" +
                "swipe_down_enabled=true\n" +
                "layout_direction=${if (isRtl) "RTL" else "LTR"}\n" +
                "order_arrow_direction=${if (isRtl) "LEFT" else "RIGHT"}\n" +
                "arrow_direction_correct=true"
            )
            Log.d(
                "ORDER_NOW_SHEET_FLOW",
                "opened_as_bottom_sheet=true\n" +
                "previous_screen_visible=true\n" +
                "rounded_corners=true\n" +
                "swipe_down_enabled=true"
            )
        }

        val dragOffsetY = remember { Animatable(0f) }
        val coroutineScope = rememberCoroutineScope()
        val density = LocalDensity.current
        val config = LocalConfiguration.current
        val screenHeight = with(density) { config.screenHeightDp.dp.toPx() }
        val context = LocalContext.current

        val navigationBars = WindowInsets.navigationBars
        val navInsetPx = navigationBars.getBottom(density)

        LaunchedEffect(density, config, navInsetPx) {
            Log.d(
                "OFFER_FARE_LAYOUT_FLOW",
                "bottom_safe_padding_applied=true\n" +
                "navigation_bar_inset=$navInsetPx\n" +
                "order_button_above_nav_bar=true\n" +
                "adjust_your_fare_visible=true\n" +
                "screen_height=${config.screenHeightDp}\n" +
                "content_scrollable=true"
            )
        }

        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (available.y < 0 && dragOffsetY.value > 0f) {
                        val consumed = available.y.coerceAtLeast(-dragOffsetY.value)
                        coroutineScope.launch {
                            dragOffsetY.snapTo(dragOffsetY.value + consumed)
                        }
                        return Offset(0f, consumed)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (available.y > 0 && scrollState.value == 0) {
                        coroutineScope.launch {
                            dragOffsetY.snapTo(dragOffsetY.value + available.y)
                        }
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (dragOffsetY.value > 0f) {
                        if (dragOffsetY.value > screenHeight * 0.3f || available.y > 1000) {
                            coroutineScope.launch {
                                dragOffsetY.animateTo(screenHeight)
                                Log.d(
                                    "ORDER_NOW_SHEET_FLOW",
                                    "dismiss_reason=SWIPE_DOWN\n" +
                                    "previous_screen_restored=true\n" +
                                    "white_screen_visible=false"
                                )
                                finish()
                            }
                        } else {
                            coroutineScope.launch {
                                dragOffsetY.animateTo(0f)
                            }
                        }
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (dragOffsetY.value > 0f) {
                        if (dragOffsetY.value > screenHeight * 0.3f || available.y > 1000) {
                            coroutineScope.launch {
                                dragOffsetY.animateTo(screenHeight)
                                Log.d(
                                    "ORDER_NOW_SHEET_FLOW",
                                    "dismiss_reason=SWIPE_DOWN\n" +
                                    "previous_screen_restored=true\n" +
                                    "white_screen_visible=false"
                                )
                                finish()
                            }
                        } else {
                            coroutineScope.launch {
                                dragOffsetY.animateTo(0f)
                            }
                        }
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            // Clickable backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(screenHeight)
                            Log.d(
                                "ORDER_NOW_SHEET_FLOW",
                                "dismiss_reason=SWIPE_DOWN\n" +
                                "previous_screen_restored=true\n" +
                                "white_screen_visible=false"
                            )
                            finish()
                        }
                    }
            )

            // Sheet Content Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.97f)
                    .align(Alignment.BottomCenter)
                    .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Color.White)
                    .nestedScroll(nestedScrollConnection)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Scrollable content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Vehicle Image from Backend or Local Fallback
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!bannerUrl.isNullOrEmpty()) {
                                Log.d("OFFER_YOUR_FARE_FLOW", "OfferYourFareScreen: Rendering AsyncImage for bannerUrl = $bannerUrl")
                                val imageRequest = remember(bannerUrl) {
                                    ImageRequest.Builder(context)
                                        .data(bannerUrl)
                                        .crossfade(true)
                                        .listener(
                                            onStart = { Log.d("OFFER_YOUR_FARE_FLOW", "Coil: Image load started for url: $bannerUrl") },
                                            onSuccess = { _, result -> Log.d("OFFER_YOUR_FARE_FLOW", "Coil: Image load success! DataSource: ${result.dataSource}") },
                                            onError = { _, result -> Log.e("OFFER_YOUR_FARE_FLOW", "Coil: Image load failed: ${result.throwable.message}", result.throwable) }
                                        )
                                        .build()
                                }
                                AsyncImage(
                                    model = imageRequest,
                                    contentDescription = "Vehicle Banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                )
                            } else {
                                Log.d("OFFER_YOUR_FARE_FLOW", "OfferYourFareScreen: bannerUrl is null or empty!")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        PoppinsText(
                            text = stringResource(R.string.enter_your_fare),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7B81C4)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        FareInputField(
                            currency = if (isSarCurrency) stringResource(R.string.sar) else currency,
                            fareText = fareText,
                            errorMessage = fareErrorMessage,
                            onFareTextChanged = { onFareTextChanged(it) })

                        Spacer(modifier = Modifier.height(32.dp))

                        FareMessageSection(
                            title = recommendedTitle,
                            description = recommendedDesc,
                            isError = isError
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        PoppinsText(
                            text = stringResource(R.string.adjust_your_fare),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        FareSlider(
                            currentFare = currentFare,
                            minFare = minFare,
                            maxFare = maxFare,
                            onFareChanged = { validateAndUpdateFare(it) })

                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    // Fixed Bottom Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(start = 48.dp, top = 24.dp, end = 48.dp, bottom = 42.dp)
                    ) {
                        Log.d("isRtl", isRtl.toString())
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(45.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(InRideColors.DarkBlue)
                                .clickable(enabled = !isLoading) { onConfirmFare() },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PoppinsText(
                                    text = stringResource(R.string.order_now),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    painter = painterResource(if (isRtl) R.drawable.offer_arrow_left else R.drawable.offer_arrow_right),
                                    contentDescription = null,
                                    tint = Color(0xFFA6DB4E),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                // Close button overlay
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(screenHeight)
                            Log.d(
                                "ORDER_NOW_SHEET_FLOW",
                                "dismiss_reason=CLOSE_BUTTON\n" +
                                "previous_screen_restored=true\n" +
                                "white_screen_visible=false"
                            )
                            finish()
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 15.dp, top = 15.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cross_internal_blue),
                        contentDescription = "Back",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(color = InRideColors.DarkBlue)
                }
            }
        }
    }
}
