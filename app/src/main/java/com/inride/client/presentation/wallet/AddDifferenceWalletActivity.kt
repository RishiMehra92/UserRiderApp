package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.presentation.components.CountryState
import com.inride.client.R
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseComposeActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.activity.SelectCountryActivity
import com.inride.client.core.util.Utils
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Locale

@AndroidEntryPoint
class AddDifferenceWalletActivity : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(AddDifferenceWalletUiState())

    private var fixedAmount: Double = 0.0
    private var rideDistance: String = ""
    private var sourceLatitude: String = ""
    private var sourceLongitude: String = ""
    private var destinationLatitude: String = ""
    private var destinationLongitude: String = ""
    var isCardPay = true
    private var isRequiredAmountFlow = false
    private var mFullPhone: String = ""
    
    // Ride-related extras to relay to PayActivity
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

    // ── Country Picker Launcher ──────────────────────────────
    private val countryPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.data != null) {
            val returnValue = result.data?.getStringExtra("countryCode")
            val flag = result.data?.getIntExtra("flag", 0) ?: 0

            val newCountryState = uiState.countryState.copy(
                dialCode = returnValue ?: uiState.countryState.dialCode,
                flagResId = if (flag != 0) flag else uiState.countryState.flagResId
            )

            uiState = uiState.copy(countryState = newCountryState)

            if (returnValue != null) {
                Preferences.save(this, Preferences.COUNTRY_CODE, returnValue)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()
        handleExtras()
        observeViewModel()

        setThemedContent {
                AddDifferenceWalletScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onCardPaySelected = {
                        isCardPay = true
                        uiState = uiState.copy(
                            isCardPay = true,
                            showPhoneInput = false,
                            phoneError = ""
                        )
                    },
                    onStcPaySelected = {
                        isCardPay = false
                        val userMobile = Preferences.get(this, Preferences.USER_MOBILE) ?: ""
                        uiState = uiState.copy(
                            isCardPay = false,
                            showPhoneInput = true,
                            phoneNumber = userMobile,
                            phoneError = ""
                        )
                    },
                    onPhoneChange = { newValue -> 
                        uiState = uiState.copy(phoneNumber = newValue, phoneError = "")
                    },
                    onClearPhone = {
                        uiState = uiState.copy(phoneNumber = "", phoneError = "")
                    },
                    onCountryCodeClick = {
                        val intent = Intent(this, SelectCountryActivity::class.java)
                        countryPickerLauncher.launch(intent)
                    },
                    onPayClick = { validateAndPay() }
                )
            }
    }

    private fun handleExtras() {
        // Try to get amount from "amount" (Double) or "amountAdd" (String)
        val amtDouble = intent.getDoubleExtra("amount", 0.0)
        val amtString = intent.getStringExtra("amountAdd") ?: ""
        
        fixedAmount = when {
            amtDouble != 0.0 -> amtDouble
            amtString.isNotEmpty() -> amtString.replace("[^0-9.]".toRegex(), "").toDoubleOrNull() ?: 0.0
            else -> 0.0
        }

        rideDistance = intent.getStringExtra("rideDistance") ?: ""
        sourceLatitude = intent.getStringExtra("sourceLatitude") ?: ""
        sourceLongitude = intent.getStringExtra("sourceLongitude") ?: ""
        destinationLatitude = intent.getStringExtra("destinationLatitude") ?: ""
        destinationLongitude = intent.getStringExtra("destinationLongitude") ?: ""
        
        // Relay extras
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
        isRequiredAmountFlow = intent.getBooleanExtra("isRequiredAmountFlow", false)

        val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"
        var countryCode = Preferences.get(this, Preferences.COUNTRY_CODE) ?: ""
        if (countryCode.isEmpty()) countryCode = "+966"
        
        val savedMobile = (Preferences.get(this, Preferences.USER_MOBILE) ?: "").replace("[^0-9]".toRegex(), "")
        val walletBalanceLow = getString(R.string.wallet_balance_low)

        uiState = uiState.copy(
            amount = fixedAmount.toString(),
            currency = currency,
            countryState = CountryState(
                dialCode = countryCode,
                flagResId = if (countryCode == "+966" || countryCode.isEmpty()) com.mukesh.countrypicker.R.drawable.flag_sa else 0
            ),
            phoneNumber = savedMobile,
            errorMessage = walletBalanceLow
        )
    }

    private fun validateAndPay() {
        val amountStr = fixedAmount
        if (amountStr <= 0.0) {
            Toast.makeText(this, getString(R.string.please_enter_valid_amount), Toast.LENGTH_SHORT).show()
            return
        }


        if (!isCardPay) {
            val phoneDigits = uiState.phoneNumber.replace(Regex("[^0-9]"), "")

            when {
                phoneDigits.isEmpty() -> {
                    uiState = uiState.copy(phoneError = getString(R.string.incorrect_number))
                    return
                }
                phoneDigits.length != 9 -> {
                    uiState = uiState.copy(phoneError = getString(R.string.incorrect_number))
                    return
                }
                else -> {
                    val onlyDigits = com.inride.client.core.util.Utils.checkIfOnlyDigits(phoneDigits)
                    if (onlyDigits) {
                        val formatted = com.inride.client.core.util.Utils.retrievePhoneNumberTenChars(
                            phoneDigits,
                            Preferences.get(this, Preferences.COUNTRY_CODE)
                        )
                        if (!com.inride.client.core.util.Utils.validPhoneNumber(formatted)) {
                            uiState = uiState.copy(phoneError = getString(R.string.incorrect_number))
                            return
                        }
                        val countryCodeDigits = uiState.countryState.dialCode.replace("[^0-9]".toRegex(), "")
                        val fullPhoneDigits = countryCodeDigits + formatted
                        callApiGetTransactionID(fixedAmount.toString(), fullPhoneDigits)
                    }
                }
            }
        } else {
            val phoneNumber = (Preferences.get(this, Preferences.USER_PHONE) ?: "").replace("[^0-9]".toRegex(), "")
            callApiGetTransactionID(amountStr.toString(), phoneNumber)
        }
    }

    private fun callApiGetTransactionID(amt: String, mob: String) {
        if (!MyApplication.getInstance().isOnline()) return
        this.mFullPhone = mob

        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["amount"] = amt
        params["paymentFor"] = "Testing"
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        HomeUtil().putDefaultParams(params)
        viewModel.getTransactionID(params)
    }

    private fun observeViewModel() {
        viewModel.transactionIdState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    try {
                        val jObj = JSONObject(result.data.toString())
                        val flag = jObj.getInt("flag")

                        if (flag == 200) {
                            val mJSonObj = jObj.getJSONObject("data")
                            if (mJSonObj.has("tnx_id")) {
                                val tnxId = mJSonObj.getInt("tnx_id")
                                val intent = Intent(this, PayActivity::class.java)
//                                intent.putExtra("isCard", isCardPay)
//                                intent.putExtra("tnx_id", tnxId)
//                                intent.putExtra("amount", fixedAmount)
//                                intent.putExtra("mobile", mFullPhone)
                                intent.putExtra("isCard", isCardPay)
                                intent.putExtra("tnx_id", tnxId)
                                intent.putExtra("amount", fixedAmount)
                                intent.putExtra("mobile", mFullPhone)
                                intent.putExtra("isFromDifference", true)
                                intent.putExtra("rideDistance", rideDistance)
                                intent.putExtra("sourceLatitude", sourceLatitude)
                                intent.putExtra("sourceLongitude", sourceLongitude)
                                intent.putExtra("destinationLatitude", destinationLatitude)
                                intent.putExtra("destinationLongitude", destinationLongitude)

                                // Relay ride details
                                intent.putExtra("regionId", regionId)
                                intent.putExtra("vehicleTax", vehicleTax)
                                intent.putExtra("customerBaseFare", customerBaseFare)
                                intent.putExtra("fare", fare)
                                intent.putExtra("biddingStructure", biddingStructure)
                                intent.putExtra("nearestDriverEta", nearestDriverEta)
                                intent.putExtra("maxFare", maxFare)
                                intent.putExtra("minFare", minFare)
                                intent.putExtra("mCurrency", mCurrency)
                                intent.putExtra("fareInterval", fareInterval)
                                intent.putExtra("appliedPromo", appliedPromo)
                                startActivity(intent)
                                finish()
                            }
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            Utils.logoutUser(this, this)
                        } else {
                            Toast.makeText(
                                this,
                                getString(R.string.something_went_wrong),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this,
                        getString(R.string.something_went_wrong),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


//    private fun validateAndPay() {
//        if (fixedAmount <= 0.0) {
//            Toast.makeText(this, "Amount missing", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        if (isCardPay) {
//            val phoneNumber = (Preferences.get(this, Preferences.USER_PHONE) ?: "").replace("[^0-9]".toRegex(), "")
//            mFullPhone = phoneNumber
//            getTransactionID()
//        } else {
//            // STC Pay specific validation mirroring RechargeWalletActivity
//            val phoneDigits = uiState.phoneNumber.replace(Regex("[^0-9]"), "")
//
//            when {
//                phoneDigits.isEmpty() || phoneDigits.length != 9 -> {
//                    uiState = uiState.copy(phoneError = getString(R.string.incorrect_number))
//                    return
//                }
//                else -> {
//                    val onlyDigits = Utils.checkIfOnlyDigits(phoneDigits)
//                    if (onlyDigits) {
//                        val formatted = Utils.retrievePhoneNumberTenChars(
//                            phoneDigits,
//                            Preferences.get(this, Preferences.COUNTRY_CODE)
//                        )
//                        if (!Utils.validPhoneNumber(formatted)) {
//                            uiState = uiState.copy(phoneError = getString(R.string.incorrect_number))
//                            return
//                        }
//                        val countryCodeDigits = uiState.countryCode.replace("[^0-9]".toRegex(), "")
//                        mFullPhone = countryCodeDigits + formatted
//                        getTransactionID()
//                    } else {
//                        uiState = uiState.copy(phoneError = getString(R.string.incorrect_number))
//                    }
//                }
//            }
//        }
//    }
//
//    private fun getTransactionID() {
//        val params = mutableMapOf<String, String>()
//        params["client_id"] = "EEBUOvQq7RRJBxJm"
//        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
//        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
//        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
//        HomeUtil().putDefaultParams(params)
//        params["amount"] = fixedAmount.toString()
//        params["paymentFor"] = "Testing"
//        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
//        viewModel.getTransactionID(params)
//    }
//
//    private fun observeViewModel() {
//        viewModel.transactionIdState.observe(this) { result ->
//            when (result) {
//                is BaseResult.Loading -> {
//                    uiState = uiState.copy(isLoading = true)
//                }
//                is BaseResult.Success -> {
//                    uiState = uiState.copy(isLoading = false)
//                    val tnxId = result.data.get("tnx_id")?.toString() ?: ""
//                    if (tnxId.isNotEmpty()) {
//                        navigateToPayment(tnxId)
//                    } else {
//                        Toast.makeText(this, "Failed to get transaction ID", Toast.LENGTH_SHORT).show()
//                    }
//                }
//                is BaseResult.Error -> {
//                    uiState = uiState.copy(isLoading = false)
//                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//    }

    private fun navigateToPayment(tnxId: String) {
        val intent = Intent(this, PayActivity::class.java)
        intent.putExtra("isCard", isCardPay)
        intent.putExtra("tnx_id", tnxId)
        intent.putExtra("amount", fixedAmount)
        intent.putExtra("mobile", mFullPhone)
        intent.putExtra("isFromDifference", true)
        intent.putExtra("rideDistance", rideDistance)
        intent.putExtra("sourceLatitude", sourceLatitude)
        intent.putExtra("sourceLongitude", sourceLongitude)
        intent.putExtra("destinationLatitude", destinationLatitude)
        intent.putExtra("destinationLongitude", destinationLongitude)
        
        // Relay ride details
        intent.putExtra("regionId", regionId)
        intent.putExtra("vehicleTax", vehicleTax)
        intent.putExtra("customerBaseFare", customerBaseFare)
        intent.putExtra("fare", fare)
        intent.putExtra("biddingStructure", biddingStructure)
        intent.putExtra("nearestDriverEta", nearestDriverEta)
        intent.putExtra("maxFare", maxFare)
        intent.putExtra("minFare", minFare)
        intent.putExtra("mCurrency", mCurrency)
        intent.putExtra("fareInterval", fareInterval)
        intent.putExtra("appliedPromo", appliedPromo)
        
        startActivity(intent)
        finish()
    }

    private fun performBackPressed() {
        val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(window.decorView.windowToken, 0)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        performBackPressed()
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
