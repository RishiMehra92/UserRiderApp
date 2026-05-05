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
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.Utils
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.inride.client.presentation.activity.SelectCountryActivity
import com.inride.client.presentation.components.CountryState
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject

@AndroidEntryPoint
class RechargeWalletActivity : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(RechargeWalletUiState())

    private var isCardPay = true
    private var minRecharge = 0
    private var isRequiredAmountFlow = false
    private var mFullPhone: String = ""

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

        val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"
        val countryCode = Preferences.get(this, Preferences.COUNTRY_CODE) ?: ""
        minRecharge = Preferences.getInt(this, Preferences.MIN_RECHARGE)
        isRequiredAmountFlow = intent.getBooleanExtra("isRequiredAmountFlow", false)

        uiState = uiState.copy(
            currency = currency,
            countryState = CountryState(
                dialCode = if (countryCode.isEmpty()) "+966" else countryCode,
                flagResId = if (countryCode == "+966" || countryCode.isEmpty()) 
                    com.mukesh.countrypicker.R.drawable.flag_sa 
                else 
                    0
            )
        )

        // Pre-fill amount from intent
        intent.getStringExtra("amountAdd")?.let { amountStr ->
            val mAmt = amountStr.toIntOrNull() ?: 0
            val finalAmount = if (isRequiredAmountFlow || mAmt > minRecharge) amountStr else "$minRecharge"
            onAmountChanged(finalAmount)
        }

        observeViewModel()

        setThemedContent {
                RechargeWalletScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onAmountChange = { onAmountChanged(it) },
                    onCardPaySelected = {

                        isCardPay = true
                        uiState = uiState.copy(
                            isCardPayment = true,
                            showPhoneInput = false,
                            phoneError = ""
                        )
                    },
                    onStcPaySelected = {
                        isCardPay = false
                        val userMobile = Preferences.get(this, Preferences.USER_MOBILE) ?: ""
                        uiState = uiState.copy(
                            isCardPayment = false,
                            showPhoneInput = true,
                            phoneNumber = userMobile,
                            phoneError = ""
                        )
                    },
                    onPhoneChange = { onPhoneChanged(it) },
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

    private fun onAmountChanged(text: String) {
        val value = text.toIntOrNull() ?: 0
        val error = when {
            text.isEmpty() -> ""
            !isRequiredAmountFlow && value < minRecharge -> {
                val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"
                "Invalid Amount, Please enter an amount equal to or above the minimum recharge value of $minRecharge $currency."
            }
            else -> ""
        }
        val isEnabled = if (isRequiredAmountFlow) {
            text.isNotEmpty() && value > 0
        } else {
            text.isNotEmpty() && value >= minRecharge
        }

        uiState = uiState.copy(
            amountText = text,
            amountError = error,
            isPayEnabled = isEnabled
        )
    }

    private fun onPhoneChanged(text: String) {
        uiState = uiState.copy(
            phoneNumber = text,
            phoneError = ""
        )
    }

    private fun validateAndPay() {
        val amountStr = uiState.amountText
        if (amountStr.isEmpty() || amountStr == "0") {
            uiState = uiState.copy(amountError = getString(R.string.please_enter_valid_amount))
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
                        callApiGetTransactionID(amountStr, fullPhoneDigits)
                    }
                }
            }
        } else {
            val phoneNumber = (Preferences.get(this, Preferences.USER_PHONE) ?: "").replace("[^0-9]".toRegex(), "")
            callApiGetTransactionID(amountStr, phoneNumber)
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
                                intent.putExtra("isCard", isCardPay)
                                intent.putExtra("tnx_id", tnxId)
                                intent.putExtra("amount", uiState.amountText)
                                intent.putExtra("mobile", mFullPhone)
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

    private fun performBackPressed() {
        Utils.hideKeyboard(this)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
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
