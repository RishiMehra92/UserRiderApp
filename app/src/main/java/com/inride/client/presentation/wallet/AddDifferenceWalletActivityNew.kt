package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class AddDifferenceWalletActivityNew : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(AddDifferenceWalletUiState())

    private var fixedAmount: Double = 0.0
    private var rideDistance: String = ""
    private var sourceLatitude: String = ""
    private var sourceLongitude: String = ""
    private var destinationLatitude: String = ""
    private var destinationLongitude: String = ""
    private var isCardPayment: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()
        handleExtras()
        observeViewModel()

        setContent {
            InRideTheme {
                AddDifferenceWalletScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onCardPaySelected = {
                        isCardPayment = true
                        uiState = uiState.copy(isCardPayment = true)
                    },
                    onStcPaySelected = {
                        isCardPayment = false
                        uiState = uiState.copy(isCardPayment = false)
                    },
                    onPayClick = { getTransactionID() }
                )
            }
        }
    }

    private fun handleExtras() {
        fixedAmount = intent.getDoubleExtra("amount", 0.0)
        rideDistance = intent.getStringExtra("rideDistance") ?: ""
        sourceLatitude = intent.getStringExtra("sourceLatitude") ?: ""
        sourceLongitude = intent.getStringExtra("sourceLongitude") ?: ""
        destinationLatitude = intent.getStringExtra("destinationLatitude") ?: ""
        destinationLongitude = intent.getStringExtra("destinationLongitude") ?: ""

        val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"
        val walletBalanceLow = getString(R.string.wallet_balance_low)

        uiState = uiState.copy(
            amount = fixedAmount.toString(),
            currency = currency,
            errorMessage = walletBalanceLow
        )
    }

    private fun getTransactionID() {
        val params = mutableMapOf<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        HomeUtil().putDefaultParams(params)
        params["amount"] = fixedAmount.toString()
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
                    val tnxId = result.data.get("tnx_id")?.toString() ?: ""
                    if (tnxId.isNotEmpty()) {
                        navigateToPayment(tnxId)
                    } else {
                        Toast.makeText(this, "Failed to get transaction ID", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun navigateToPayment(tnxId: String) {
        val intent = Intent(this, PayActivityNew::class.java)
        intent.putExtra("isCard", isCardPayment)
        intent.putExtra("tnx_id", tnxId)
        intent.putExtra("amount", fixedAmount)
        intent.putExtra("isFromDifference", true)
        intent.putExtra("rideDistance", rideDistance)
        intent.putExtra("sourceLatitude", sourceLatitude)
        intent.putExtra("sourceLongitude", sourceLongitude)
        intent.putExtra("destinationLatitude", destinationLatitude)
        intent.putExtra("destinationLongitude", destinationLongitude)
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
