package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.presentation.wallet.RequestPayout.BottomSheetSTCPayDialog
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.util.Utils
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * Compose version of RequestPayoutActivity (Hilt + Compose).
 * Old RequestPayoutActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class RequestPayoutActivity : AppCompatActivity() {

    private var uiState by mutableStateOf(RequestPayoutUiState())
    private var mReceiver: BroadcastReceiver? = null

    private var walletBalance: Double = 0.0
    private var bankIds = ArrayList<String>()
    private var bankNames = ArrayList<String>()

    private val addNoteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == 101) {
            val note = result.data?.getStringExtra("note") ?: ""
            uiState = uiState.copy(payoutNote = note)
        }
    }

    companion object {
        private const val TAG = "RequestPayoutNew"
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

        // Read extras
        val balanceExtra = intent.getStringExtra("walletBalance")
        walletBalance = balanceExtra?.toDoubleOrNull() ?: 0.0
        bankIds = intent.getStringArrayListExtra("bankIds") ?: ArrayList()
        bankNames = intent.getStringArrayListExtra("bankNames") ?: ArrayList()

        val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"
        val payoutNote = Preferences.get(this, Preferences.KEY_PAYOUT_NOTE) ?: ""

        uiState = uiState.copy(
            currency = currency,
            walletBalance = walletBalance.toString(),
            payoutNote = payoutNote
        )

        setContent {
            InRideTheme {
                RequestPayoutScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onAmountChange = { handleAmountChange(it) },
                    onMethodSelect = { handleMethodSelect(it) },
                    onNextClick = { validateAndRequest() },
                    onAddNoteClick = { openAddNotes() }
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
    // AMOUNT HANDLING
    // ─────────────────────────────────────────────────────────

    private fun handleAmountChange(text: String) {
        // Only allow digits, max 3 chars
        val filtered = text.filter { it.isDigit() }.take(3)
        val amount = filtered.toDoubleOrNull() ?: 0.0
        val walletBalanceInt = Math.ceil(walletBalance).toInt()
        val payoutErrorMsg = Preferences.get(this, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET) ?: ""

        val exceedsBalance = filtered.isNotEmpty() && amount > walletBalanceInt
        val isNextEnabled = filtered.isNotEmpty() && amount > 0 && !exceedsBalance

        uiState = uiState.copy(
            amount = filtered,
            isError = exceedsBalance,
            errorMessage = if (exceedsBalance) payoutErrorMsg else "",
            isNextEnabled = isNextEnabled
        )
    }

    private fun handleMethodSelect(method: String) {
        uiState = uiState.copy(selectedMethod = method)
    }

    // ─────────────────────────────────────────────────────────
    // VALIDATION & DIALOG
    // ─────────────────────────────────────────────────────────

    private fun validateAndRequest() {
        val amountText = uiState.amount.trim()

        if (amountText.isEmpty() || amountText == "0") {
            uiState = uiState.copy(
                isError = true,
                errorMessage = getString(R.string.please_enter_valid_amount)
            )
            return
        }

        val amount = amountText.toDoubleOrNull() ?: 0.0

        if (amount <= 0.0) {
            Toast.makeText(this, getString(R.string.please_enter_valid_amount), Toast.LENGTH_SHORT).show()
            return
        }

        if (amount > walletBalance) {
            val msg = Preferences.get(this, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET)
                ?: getString(R.string.please_enter_valid_amount)
            uiState = uiState.copy(isError = true, errorMessage = msg)
            return
        }

        if (uiState.selectedMethod.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_select_withdrawal_method), Toast.LENGTH_SHORT).show()
            return
        }

        uiState = uiState.copy(isError = false, errorMessage = "")

        if (uiState.selectedMethod == "stcpay") {
            showSTCPayDialog(amount)
        } else {
            showAccountDialog(amount)
        }
    }

    private fun showAccountDialog(amount: Double) {
        val intent = Intent(this, BankWithdrawalActivity::class.java).apply {
            putExtra(BankWithdrawalActivity.EXTRA_AMOUNT, amount.toInt().toString())
            putStringArrayListExtra("bankIds", bankIds)
            putStringArrayListExtra("bankNames", bankNames)
        }
        startActivity(intent)
    }

    private fun showSTCPayDialog(amount: Double) {
        val dialog = BottomSheetSTCPayDialog(this, this, amount.toInt().toString())
        dialog.isCancelable = false
        dialog.show(supportFragmentManager, "BottomSheetSTCPayDialog")
    }

    // ─────────────────────────────────────────────────────────
    // ADD NOTE
    // ─────────────────────────────────────────────────────────

    private fun openAddNotes() {
        val intent = Intent(this, AddNotesActivity::class.java)
        intent.putExtra("getData", uiState.payoutNote)
        addNoteLauncher.launch(intent)
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

    private fun performBackPressed() {
        Utils.hideKeyboard(this)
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
