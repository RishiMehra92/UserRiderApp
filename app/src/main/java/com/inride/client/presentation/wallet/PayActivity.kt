package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.startbid.StartBidActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.core.util.AddressUtil
import com.payment.paymentsdk.PaymentSdkActivity
import com.payment.paymentsdk.PaymentSdkConfigBuilder
import com.payment.paymentsdk.integrationmodels.PaymentSdkApms
import com.payment.paymentsdk.integrationmodels.PaymentSdkBillingDetails
import com.payment.paymentsdk.integrationmodels.PaymentSdkError
import com.payment.paymentsdk.integrationmodels.PaymentSdkLanguageCode
import com.payment.paymentsdk.integrationmodels.PaymentSdkShippingDetails
import com.payment.paymentsdk.integrationmodels.PaymentSdkTokenFormat
import com.payment.paymentsdk.integrationmodels.PaymentSdkTokenise
import com.payment.paymentsdk.integrationmodels.PaymentSdkTransactionDetails
import com.payment.paymentsdk.sharedclasses.interfaces.CallbackPaymentInterface
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class PayActivity : BaseComposeActivity(), CallbackPaymentInterface {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(PayUiState())

    private var isCard: Boolean = false
    private var tnxId: Int = 0
    private var amount: Double = 0.0
    private var mobile: String = ""
    private var isFromDifference: Boolean = false
    private var rideDistance: String = ""
    private var sourceLatitude: String = ""
    private var sourceLongitude: String = ""
    private var destinationLatitude: String = ""
    private var destinationLongitude: String = ""
    private var regionId: String = ""
    private var vehicleTax: String = ""
    private var customerBaseFare: String = ""
    private var fare: String = ""
    private var biddingStructure: String = ""
    private var nearestDriverEta: String = ""
    private var maxFare: String = ""
    private var minFare: String = ""
    private var mCurrency: String = ""
    private var fareInterval: String = ""
    private var appliedPromo: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()
        handleExtras()
        startPayment()

        setThemedContent {
                PayScreen(
                    uiState = uiState,
                    onDoneClick = { finish() }
                )
            }
    }

    private fun handleExtras() {
        isCard = intent.getBooleanExtra("isCard", true)
        tnxId = intent.getIntExtra("tnx_id", 0)
        val addAmount = intent.getStringExtra("amount") ?: intent.getDoubleExtra("amount", 0.0).toString()
        amount = addAmount.toDoubleOrNull() ?: 0.0
        mobile = intent.getStringExtra("mobile") ?: ""
        isFromDifference = intent.getBooleanExtra("isFromDifference", false)

        if (isFromDifference) {
            rideDistance = intent.getStringExtra("rideDistance") ?: ""
            sourceLatitude = intent.getStringExtra("sourceLatitude") ?: ""
            sourceLongitude = intent.getStringExtra("sourceLongitude") ?: ""
            destinationLatitude = intent.getStringExtra("destinationLatitude") ?: ""
            destinationLongitude = intent.getStringExtra("destinationLongitude") ?: ""
            regionId = intent.getStringExtra("regionId") ?: ""
            vehicleTax = intent.getStringExtra("vehicleTax") ?: ""
            customerBaseFare = intent.getStringExtra("customerBaseFare") ?: ""
            fare = intent.getStringExtra("fare") ?: ""
            biddingStructure = intent.getStringExtra("biddingStructure") ?: ""
            nearestDriverEta = intent.getStringExtra("nearestDriverEta") ?: ""
            maxFare = intent.getStringExtra("maxFare") ?: ""
            minFare = intent.getStringExtra("minFare") ?: ""
            mCurrency = intent.getStringExtra("mCurrency") ?: ""
            fareInterval = intent.getStringExtra("fareInterval") ?: ""
            appliedPromo = intent.getIntExtra("appliedPromo", 0)
        }
    }

    private fun startPayment() {
        val locale = PaymentSdkLanguageCode.EN
        val screenTitle = "INRIDE PAYMENTS"
        val cartId = "$tnxId"
        val cartDesc = "cart description"
        val currency = "SAR"
        val merchantCountryCode = "SA"
        val userEmail = Preferences.get(this, Preferences.USER_EMAIL) ?: ""
        val userName = Preferences.get(this, Preferences.USER_NAME) ?: ""

        val billingData = PaymentSdkBillingDetails(
            "MADINAH", "SA", userEmail, userName, mobile,
            "MADINAH", "MADINAH", "112314"
        )
        val shippingData = PaymentSdkShippingDetails(
            "MADINAH", "SA", userEmail, userName, mobile,
            "3510", "MADINAH", "112314"
        )

        // Decrypt PayTabs keys
        try {
            val secretKeyPaytab = Preferences.get(this, Preferences.KEY_PAY_TAB) ?: ""
            val decryptSecret = EncryptionUtils.decrypt(secretKeyPaytab) ?: ""
            val jsonObject = JSONObject(decryptSecret)
            Constants.serverKey = jsonObject.getString("payTabServerKey")
            Constants.clientKey = jsonObject.getString("payTabClientKey")
            Constants.profileId = jsonObject.getString("payTabProfileID")
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (!isCard) {
            // STC Pay
            val alternativePaymentMethods = arrayListOf(PaymentSdkApms.STC_PAY)
            val configData = PaymentSdkConfigBuilder(
                Constants.profileId, Constants.serverKey, Constants.clientKey, amount, currency
            )
                .setCartDescription(cartDesc)
                .setLanguageCode(locale)
                .setBillingData(billingData)
                .setMerchantCountryCode(merchantCountryCode)
                .setCartId(cartId)
                .setShippingData(shippingData)
                .setTokenise(PaymentSdkTokenise.USER_OPTIONAL, PaymentSdkTokenFormat.Hex32Format())
                .setAlternativePaymentMethods(alternativePaymentMethods)
                .setMerchantIcon(resources.getDrawable(R.mipmap.ic_launcher_round))
                .setScreenTitle(screenTitle)
                .isDigitalProduct(false) // Changed to false for better APM stability
                .hideCardScanner(true)
                .showBillingInfo(false)
                .showShippingInfo(false)
                .build()

            PaymentSdkActivity.startAlternativePaymentMethods(this, configData, this)
        } else {
            // Card Payment
            val configData = PaymentSdkConfigBuilder(
                Constants.profileId, Constants.serverKey, Constants.clientKey, amount, currency
            )
                .setCartDescription(cartDesc)
                .setLanguageCode(locale)
                .setBillingData(billingData)
                .setMerchantCountryCode(merchantCountryCode)
                .setCartId(cartId)
                .setShippingData(shippingData)
                .setTokenise(PaymentSdkTokenise.USER_OPTIONAL, PaymentSdkTokenFormat.Hex32Format())
                .setMerchantIcon(resources.getDrawable(R.mipmap.ic_launcher_round))
                .showBillingInfo(false)
                .showShippingInfo(false)
                .isDigitalProduct(true)
                .forceShippingInfo(true)
                .setScreenTitle(screenTitle)
                .hideCardScanner(true)
                .build()

            PaymentSdkActivity.startCardPayment(this, configData, this)
        }
    }

    // ── PayTabs Callbacks ──

    override fun onError(paymentSdkError: PaymentSdkError) {
        try {
            val json = JSONObject()
            json.put("transactionReference", "NA")
            val paymentResult = JSONObject()
            paymentResult.put("responseMessage", "Payment Cancel")
            json.put("paymentResult", paymentResult)
            val failResponse = Gson().toJson(json.toString())

            callUpdateTransaction(
                amount.toString(), tnxId.toString(), failResponse, "FAIL", ""
            )
        } catch (e: Exception) {
            Log.e("PayActivity", "PayTabs Error: ${paymentSdkError.msg}")
            e.printStackTrace()
        }
    }

    override fun onPaymentCancel() {
        try {
            val json = JSONObject()
            json.put("transactionReference", "NA")
            val paymentResult = JSONObject()
            paymentResult.put("responseMessage", "Payment Cancel")
            json.put("paymentResult", paymentResult)
            val failResponse = Gson().toJson(json.toString())

            callUpdateTransaction(
                amount.toString(), tnxId.toString(), failResponse, "FAIL", ""
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onPaymentFinish(paymentSdkTransactionDetails: PaymentSdkTransactionDetails) {
        val gson = Gson()
        val json = gson.toJson(paymentSdkTransactionDetails)
        Log.d("PayActivity", "Payment result: $json")

        if (paymentSdkTransactionDetails.isSuccess == true) {
            val amt = paymentSdkTransactionDetails.cartAmount ?: amount.toString()
            val txnId = paymentSdkTransactionDetails.cartID ?: tnxId.toString()
            val token = paymentSdkTransactionDetails.token ?: ""
            callUpdateTransaction(amt, txnId, json, "SUCCESS", token)
        } else {
            val amt = paymentSdkTransactionDetails.cartAmount ?: amount.toString()
            val txnId = paymentSdkTransactionDetails.cartID ?: tnxId.toString()
            val token = paymentSdkTransactionDetails.token ?: ""
            callUpdateTransaction(amt, txnId, json, "FAIL", token)
        }
    }

    // ── API Call: Update Transaction ──

    private fun callUpdateTransaction(
        amt: String, txnId: String, response: String, status: String, token: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            uiState = uiState.copy(screenState = PaymentScreenState.PROCESSING)

            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, String>()
            params["client_id"] = "EEBUOvQq7RRJBxJm"
            params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
            params["amount"] = amt
            params["response_json"] = response
            params["tnx_id"] = txnId
            params["card_token"] = token
            params["payment_status"] = status
            params["paymentFor"] = "Testing"
            params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"

            HomeUtil().putDefaultParams(params)

            val resultCall = apiInterface.updatePaymentCallback(params)
            resultCall.enqueue(object : Callback<com.google.gson.JsonObject> {
                override fun onResponse(
                    call: Call<com.google.gson.JsonObject>,
                    resp: Response<com.google.gson.JsonObject>
                ) {
                    try {
                        val jObj = JSONObject(resp.body().toString())
                        val flag = jObj.getInt("flag")

                        if (flag == 200) {
                            val mJSonObj = jObj.getJSONObject("data")

                            if (status.equals("SUCCESS", ignoreCase = true)) {
                                if (isFromDifference) {
                                    callApiStartBid()
                                } else {
                                    val walletBalance = mJSonObj.getInt("wallet_balance")
                                    val rawCurrency = Preferences.get(
                                        this@PayActivity, Preferences.CURRENCY
                                    ) ?: "SAR"
                                    val displayCurrency = if (rawCurrency.equals("SAR", ignoreCase = true)) {
                                        getString(R.string.sar)
                                    } else {
                                        rawCurrency
                                    }

                                    uiState = uiState.copy(
                                        screenState = PaymentScreenState.SUCCESS,
                                        statusText = getString(R.string.transaction_successful),
                                        paymentMessage = "${getString(R.string.updated_wallet_balance)} $walletBalance $displayCurrency"
                                    )
                                }
                            } else {
                                uiState = uiState.copy(
                                    screenState = PaymentScreenState.FAILED,
                                    statusText = getString(R.string.transaction_failed),
                                    paymentMessage = getString(R.string.something_went_wrong)
                                )
                            }
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.core.util.Utils.logoutUser(
                                this@PayActivity, this@PayActivity
                            )
                        } else {
                            showFailedState()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        showFailedState()
                    }
                }

                override fun onFailure(call: Call<com.google.gson.JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    showFailedState()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            showFailedState()
        }
    }

    private fun showFailedState() {
        uiState = uiState.copy(
            screenState = PaymentScreenState.FAILED,
            statusText = getString(R.string.transaction_failed),
            paymentMessage = getString(R.string.something_went_wrong)
        )
    }

    // ── API Call: Start Bid (for difference flow) ──

    private fun callApiStartBid() {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, String>()
            params["client_id"] = "EEBUOvQq7RRJBxJm"
            params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
            params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
            val destSource = Preferences.get(this, Preferences.KEY_DESTINATION_SOURCE) ?: ""
            val dropLoc = if (destSource == "SEARCH_RESULT") {
                Preferences.get(this, Preferences.KEY_SELECTED_DEST_FULL_ADDRESS) ?: ""
            } else {
                AddressUtil.safeAddress(Preferences.get(this, Preferences.KEY_DESTINATION_NAME) ?: "", "")
            }
            params["drop_location_address"] = dropLoc
            params["ride_distance"] = rideDistance
            params["latitude"] = sourceLatitude
            params["op_drop_latitude"] = destinationLatitude
            params["pickup_location_address"] = AddressUtil.safeAddress(Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: "", "")

            if (appliedPromo != 0) {
                params["promo_to_apply"] = "$appliedPromo"
                params["promo_applied"] = "1"
            } else {
                params["promo_to_apply"] = "-1"
                params["promo_applied"] = "0"
            }

            params["ride_time"] = "20"
            params["op_drop_longitude"] = destinationLongitude
            params["longitude"] = sourceLongitude
            params["region_id"] = regionId
            params["customer_vat"] = vehicleTax
            val roundedFare = fare.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: fare
            params["fare"] = roundedFare
            params["customer_base_fare"] = customerBaseFare
            params["current_latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            params["current_longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            params["payment_preference"] = Preferences.get(this, Preferences.KEY_PAYMENT_PREFERENCE) ?: ""

            if (!biddingStructure.isNullOrEmpty()) {
                params["bidding_structure"] = biddingStructure
            }

            val shortPickup = Preferences.get(this, Preferences.KEY_SOURCE_NAME_SHORT) ?: ""
            params["short_picup_address"] = AddressUtil.safeAddress(shortPickup.ifEmpty {
                Preferences.get(this, Preferences.KEY_SOURCE_NAME) ?: ""
            }, "")

            val shortDrop = if (destSource == "SEARCH_RESULT") {
                Preferences.get(this, Preferences.KEY_SELECTED_DEST_DISPLAY_NAME) ?: ""
            } else {
                Preferences.get(this, Preferences.KEY_DESTINATION_NAME_SHORT) ?: ""
            }
            params["short_drop_address"] = AddressUtil.safeAddress(shortDrop.ifEmpty {
                Preferences.get(this, Preferences.KEY_DESTINATION_NAME) ?: ""
            }, "")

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

            val resultCall = apiInterface.startBidCallback(params)
            resultCall.enqueue(object : Callback<com.google.gson.JsonObject> {
                override fun onResponse(
                    call: Call<com.google.gson.JsonObject>,
                    resp: Response<com.google.gson.JsonObject>
                ) {
                    try {
                        val jObj = JSONObject(resp.body().toString())
                        val flag = jObj.getInt("flag")

                        if (flag == 200) {
                            val mJSonObj = jObj.getJSONObject("data")
                            val sessionId = mJSonObj.getInt("session_id")

                            val i = Intent(this@PayActivity, StartBidActivity::class.java)
                            i.putExtra("isFromFindDriver", true)
                            i.putExtra("sessionId", sessionId)
                            i.putExtra("drop_location_address", AddressUtil.safeAddress(Preferences.get(this@PayActivity, Preferences.KEY_DESTINATION_NAME) ?: "", ""))
                            i.putExtra("ride_distance", rideDistance)
                            i.putExtra("latitude", sourceLatitude.toDoubleOrNull() ?: 0.0)
                            i.putExtra("op_drop_latitude", destinationLatitude.toDoubleOrNull() ?: 0.0)
                            i.putExtra("pickup_location_address", AddressUtil.safeAddress(Preferences.get(this@PayActivity, Preferences.KEY_SOURCE_NAME) ?: "", ""))

                            i.putExtra("promo_to_apply", if (appliedPromo != 0) "$appliedPromo" else "-1")
                            i.putExtra("customer_vat", vehicleTax.toIntOrNull() ?: 0)
                            i.putExtra("ride_time", "20")
                            i.putExtra("driver_eta_time", nearestDriverEta)
                            i.putExtra("op_drop_longitude", destinationLongitude.toDoubleOrNull() ?: 0.0)
                            i.putExtra("longitude", sourceLongitude.toDoubleOrNull() ?: 0.0)
                            i.putExtra("maxFare", maxFare.toDoubleOrNull() ?: 0.0)
                            i.putExtra("minFare", minFare.toDoubleOrNull() ?: 0.0)
                            i.putExtra("enteredAmount", fare.toDoubleOrNull() ?: 0.0)
                            i.putExtra("fare_interval", fareInterval.toDoubleOrNull() ?: 0.0)
                            i.putExtra("mainFare", fare)
                            i.putExtra("currency", mCurrency)
                            i.putExtra("region_id", regionId.toIntOrNull() ?: 0)

                            if (!biddingStructure.isNullOrEmpty()) {
                                i.putExtra("bidding_structure", biddingStructure)
                            }

                            startActivity(i)
                            finish()
                        } else if (flag == 426) {
                            val resultIntent = Intent()
                            resultIntent.putExtra("msg", jObj.getString("message"))
                            setResult(1001, resultIntent)
                            finish()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.core.util.Utils.logoutUser(
                                this@PayActivity, this@PayActivity
                            )
                        } else {
                            showFailedState()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        showFailedState()
                    }
                }

                override fun onFailure(call: Call<com.google.gson.JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    showFailedState()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            showFailedState()
        }
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
