package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.Toast
import com.inride.client.core.util.CurrencyUtils.formatCurrencyAmount
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class WalletBalanceActivity : BaseComposeActivity() {

    private var uiState by mutableStateOf(WalletBalanceUiState())
    private var mReceiver: BroadcastReceiver? = null
    private lateinit var apiInterface: ApiInterface

    private var isFromWhereTo = false
    private var paymentPreference = "1"
    private var cachedBankIds = ArrayList<String>()
    private var cachedBankNames = ArrayList<String>()

    companion object {
        private const val TAG = "WalletBalanceNew"
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        apiInterface = ApiClient.client.create(ApiInterface::class.java)

        isFromWhereTo = intent.getBooleanExtra("isFromWhereTo", false)
        paymentPreference = Preferences.get(this, Preferences.KEY_PAYMENT_PREFERENCE) ?: "1"

        // Wallet enabled check
        val isWalletEnabled = Preferences.getInt(this, Preferences.KEY_IS_WALLET_ENABLE) != 0
        if (!isWalletEnabled) {
            paymentPreference = "1"
            Preferences.save(this, Preferences.KEY_PAYMENT_PREFERENCE, paymentPreference)
        }

        val currency = Preferences.get(this, Preferences.CURRENCY) ?: ""

        uiState = uiState.copy(
            isWalletEnabled = isWalletEnabled,
            isWalletPaymentOn = paymentPreference == "2",
            currency = currency
        )

        setThemedContent {
                WalletBalanceScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onSeeTransactionsClick = { navigateToTransactions() },
                    onAddFundsClick = { navigateToRecharge() },
                    onCashPaymentClick = { handleCashPaymentClick() },
                    onWalletToggle = { isOn -> handleWalletToggle(isOn) },
                    onAddCardClick = { navigateToAddCards() },
                    onWithdrawalRequestClick = { navigateToWithdrawalRequest() },
                    onWithdrawalHistoryClick = { navigateToWithdrawalHistory() },
                    onSendCreditsClick = { navigateToSendCredits() },
                    onRequestCreditsClick = { navigateToRequestCredits() },
                    onTransferHistoryClick = { navigateToTransferHistory() }
                )
            }

        fetchBalance()
    }

    override fun onResume() {
        super.onResume()
        // Hide keyboard when returning from sub-activities (e.g. SendCreditActivity)

        fetchBalance()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────
    // PAYMENT PREFERENCE
    // ─────────────────────────────────────────────────────────

    private fun handleCashPaymentClick() {
        paymentPreference = "1"
        Preferences.save(this, Preferences.KEY_PAYMENT_PREFERENCE, paymentPreference)
        if (isFromWhereTo) {
            // Fast path: immediately return to caller, then sync preference in background.
            closeWhereToScreenImmediately(paymentPreference)
            window.decorView.post { updatePaymentPreferenceAPI() }
            return
        }

        uiState = uiState.copy(isWalletPaymentOn = false)
        updatePaymentPreferenceAPI()
    }

    private fun handleWalletToggle(isOn: Boolean) {
        paymentPreference = if (isOn) "2" else "1"
        Preferences.save(this, Preferences.KEY_PAYMENT_PREFERENCE, paymentPreference)
        if (isFromWhereTo) {
            // Fast path: immediately return to caller, then sync preference in background.
            closeWhereToScreenImmediately(paymentPreference)
            window.decorView.post { updatePaymentPreferenceAPI() }
            return
        }

        uiState = uiState.copy(isWalletPaymentOn = isOn)
        updatePaymentPreferenceAPI()
    }

    private fun closeWhereToScreenImmediately(preference: String) {
        val resultIntent = Intent().apply {
            putExtra("paymentPreference", preference)
        }
        setResult(1011, resultIntent)
        finish()
        // Remove activity close animation for snappier UX when returning to Where-to.
        overridePendingTransition(0, 0)
    }

    private fun updatePaymentPreferenceAPI() {
        if (!MyApplication.getInstance().isOnline()) return

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: return
        val params = HashMap<String, String>()
        params["access_token"] = accessToken
        params["payment_preference"] = Preferences.get(this, Preferences.KEY_PAYMENT_PREFERENCE) ?: "1"
        HomeUtil().putDefaultParams(params)

        apiInterface.updatePaymentPreferenceCallback(params).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                // Silent update — matches old behavior
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                // Silent failure — matches old behavior
            }
        })
    }

    // ─────────────────────────────────────────────────────────
    // FETCH BALANCE API
    // ─────────────────────────────────────────────────────────

    private fun fetchBalance() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isLoading = true)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: return
        val params = HashMap<String, String>()
        params["access_token"] = accessToken
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: "0"
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: "0"
        HomeUtil().putDefaultParams(params)

        apiInterface.fetchWalletBalanceCallback(params).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                uiState = uiState.copy(isLoading = false)
                try {
                    val jObj = JSONObject(response.body().toString())
                    val flag = jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal())

                    if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        val jObjData = jObj.getJSONObject("data")
                         val walletBalance = jObjData.getDouble("wallet_balace")
                        val walletBalanceFloat = walletBalance.toFloat()
                        Preferences.saveFloat(
                            this@WalletBalanceActivity,
                            Preferences.WALLET_BALANCE,
                            walletBalanceFloat
                        )

                        val currency = Preferences.get(
                            this@WalletBalanceActivity,
                            Preferences.CURRENCY
                        ) ?: ""

                        // Parse bank list for withdrawal screen
                        val bankArray = jObjData.optJSONArray("required_bank_details")
                        val bankIds = ArrayList<String>()
                        val bankNames = ArrayList<String>()
                        if (bankArray != null) {
                            for (i in 0 until bankArray.length()) {
                                val bankObj = bankArray.getJSONObject(i)
                                bankIds.add(bankObj.optString("id", "$i"))
                                bankNames.add(bankObj.optString("name", ""))
                            }
                        }
                        cachedBankIds = bankIds
                        cachedBankNames = bankNames

                        uiState = uiState.copy(
                            walletBalance = walletBalance.toString(),
                            currency = currency,
                            walletAmountLabel = formatCurrencyAmount(this@WalletBalanceActivity, walletBalance.toString(), currency)
                        )
                    } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                    ) {
                        com.inride.client.core.util.Utils.logoutUser(
                            this@WalletBalanceActivity,
                            this@WalletBalanceActivity
                        )
                    } else {
                        showErrorToast()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    showErrorToast()
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                uiState = uiState.copy(isLoading = false)
                showErrorToast()
            }
        })
    }

    // ─────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────

    private fun navigateToTransactions() {
        startActivity(Intent(this, WalletTransactionActivity::class.java))
    }

    private fun navigateToRecharge() {
        startActivity(Intent(this, RechargeWalletActivity::class.java))
    }

    private fun navigateToAddCards() {
        startActivity(Intent(this, AddCardsActivity::class.java))
    }

    private fun navigateToWithdrawalRequest() {
        val intent = Intent(this, RequestPayoutActivity::class.java).apply {
            putExtra("walletBalance", uiState.walletBalance)
            putStringArrayListExtra("bankIds", cachedBankIds)
            putStringArrayListExtra("bankNames", cachedBankNames)
        }
        startActivity(intent)
    }

    private fun navigateToWithdrawalHistory() {
        startActivity(Intent(this, PayoutHistoryActivity::class.java))
    }

    private fun navigateToSendCredits() {
        val intent = Intent(this, SendCreditActivity::class.java).apply {
            putExtra("From", getString(R.string.send_credits))
        }
        startActivity(intent)
    }

    private fun navigateToRequestCredits() {
        val intent = Intent(this, SendCreditActivity::class.java).apply {
            putExtra("From", getString(R.string.request_credits))
        }
        startActivity(intent)
    }

    private fun navigateToTransferHistory() {
        startActivity(Intent(this, TransferHistoryActivity::class.java))
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

    private fun performBackPressed() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        performBackPressed()
    }

    private fun showErrorToast() {
        Toast.makeText(
            this,
            getString(R.string.we_are_unable_to_process_your_request),
            Toast.LENGTH_SHORT
        ).show()
    }

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
