package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose screen for bank withdrawal.
 * Bank list is received from intent (already fetched in WalletBalanceActivityNew).
 */
@AndroidEntryPoint
class BankWithdrawalActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(BankWithdrawalUiState())
    private var mReceiver: BroadcastReceiver? = null

    private lateinit var apiInterface: ApiInterface

    private var amount: String = "0"

    companion object {
        private const val TAG = "BankWithdrawalNew"
        const val EXTRA_AMOUNT = "amount"
    }

    // ─────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        amount = intent.getStringExtra(EXTRA_AMOUNT) ?: "0"

        // Read bank list from intent (passed from WalletBalanceActivityNew → RequestPayoutActivityNew)
        val bankIds = intent.getStringArrayListExtra("bankIds") ?: ArrayList()
        val bankNames = intent.getStringArrayListExtra("bankNames") ?: ArrayList()
        val banks = bankIds.zip(bankNames).map { (id, name) -> BankItem(id = id, name = name) }

        uiState = uiState.copy(
            amount = amount,
            bankList = banks
        )

        setContent {
            InRideTheme {
                BankWithdrawalScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onBankDropdownToggle = { toggleDropdown() },
                    onBankSelect = { selectBank(it) },
                    onIbanChange = { handleIbanChange(it) },
                    onIbanClear = { handleIbanClear() },
                    onSubmitClick = { validateAndSubmit() }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────
    // UI ACTIONS
    // ─────────────────────────────────────────────────────────

    private fun toggleDropdown() {
        uiState = uiState.copy(isDropdownOpen = !uiState.isDropdownOpen)
    }

    private fun selectBank(bank: BankItem) {
        uiState = uiState.copy(
            selectedBank = bank,
            isDropdownOpen = false,
            errorMessage = "",
            requestIbanFocus = true   // signal the screen to focus IBAN field
        )
    }

    private fun handleIbanChange(text: String) {
        uiState = uiState.copy(
            ibanNumber = text.uppercase(),
            errorMessage = ""
        )
    }

    private fun handleIbanClear() {
        uiState = uiState.copy(ibanNumber = "", errorMessage = "")
    }

    /** Called from Screen after the IBAN FocusRequester has been consumed. */
    fun onIbanFocusConsumed() {
        uiState = uiState.copy(requestIbanFocus = false)
    }

    // ─────────────────────────────────────────────────────────
    // VALIDATION & SUBMIT
    // ─────────────────────────────────────────────────────────

    private fun validateAndSubmit() {
        if (uiState.selectedBank == null) {
            uiState = uiState.copy(
                errorMessage = getString(R.string.please_enter_account_name)
            )
            return
        }

        if (uiState.ibanNumber.isBlank()) {
            uiState = uiState.copy(
                errorMessage = getString(R.string.please_enter_iban_number)
            )
            return
        }

        uiState = uiState.copy(errorMessage = "", isLoading = true)
        callPayoutApi()
    }

    private fun callPayoutApi() {
        val params = HashMap<String, String>()
        params[Constants.KEY_ACCESS_TOKEN] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params[Constants.KEY_LATITUDE] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: "0"
        params[Constants.KEY_LONGITUDE] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: "0"
        params["amount"] = amount
        params["payoutFor"] = "2"
        params["ibanNumber"] = "SA${uiState.ibanNumber.trim()}"
        params["bankName"] = uiState.selectedBank?.name ?: ""
        HomeUtil.addDefaultParams(params)

        apiInterface.requestPayout(params).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                uiState = uiState.copy(isLoading = false)
                try {
                    val jObj = JSONObject(response.body().toString())
                    Toast.makeText(
                        this@BankWithdrawalActivityNew,
                        jObj.getString("message"),
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(
                        this@BankWithdrawalActivityNew,
                        PayoutHistoryActivityNew::class.java
                    )
                    startActivity(intent)
                    setResult(RESULT_OK)
                    finish()
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing payout response", e)
                    Toast.makeText(
                        this@BankWithdrawalActivityNew,
                        getString(R.string.some_error_occured),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                Log.e(TAG, "Payout request failed", t)
                uiState = uiState.copy(isLoading = false)
                Toast.makeText(
                    this@BankWithdrawalActivityNew,
                    getString(R.string.some_error_occured),
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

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
