package com.inride.client.presentation.wallet

import com.inride.client.R
import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.util.Utils
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class SendCreditActivity : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(SendCreditUiState())
    private var fromType: String = "send_credits"

    private val contactLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val phone = result.data?.getStringExtra("phoneNumber") ?: ""
            val name = result.data?.getStringExtra("name") ?: ""
            if (phone.isNotEmpty()) {
                Preferences.save(this, Preferences.CreditUserName, name)
                Preferences.save(this, Preferences.CreditUserNumber, phone)
                uiState = uiState.copy(
                    selectedPhone = phone,
                    selectedName = name,
                    isContactSelected = true
                )
                updateButtonState()
            }
        }
    }

    private val noteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val note = result.data?.getStringExtra("note") ?: ""
        if (note.isNotEmpty()) {
            uiState = uiState.copy(
                noteText = note,
                showNoteView = true
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        changeLang()

        fromType = intent.getStringExtra("From") ?: "send_credits"
        val isSend = fromType == "send_credits" ||
                fromType == getString(R.string.send_credits)

        // Clear previous credit user data
        Preferences.save(this, Preferences.CreditUserName, "")
        Preferences.save(this, Preferences.CreditUserNumber, "")

        val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"

        uiState = uiState.copy(
            isSendCredits = isSend,
            currency = currency
        )

        observeViewModel()

        setThemedContent {
                SendCreditScreen(
                    uiState = uiState,
                    onBackClick = {
                        Utils.hideKeyboard(this)
                        finish()
                                  },
                    onAmountChange = { newAmount ->
                        val error = if (newAmount.isNotEmpty()) {
                            val value = newAmount.toIntOrNull() ?: 0
                            val walletBalance = Preferences.getDouble(this, Preferences.WALLET_BALANCE)
                            if (value < 1) {
                                "Invalid Amount, Please enter an amount equal to or above the minimum recharge value of 1 $currency."
                            } else if (uiState.isSendCredits && (walletBalance <= 0f || value > walletBalance)) {
                                "Your wallet balance is low"
                            } else null
                        } else null

                        uiState = uiState.copy(
                            amountText = newAmount,
                            amountError = error
                        )
                        updateButtonState()
                    },
                    onAddNoteClick = {
                        noteLauncher.launch(
                            Intent(this, AddNotesActivity::class.java)
                        )
                    },
                    onViewNoteClick = {
                        val intent = Intent(this, AddNotesActivity::class.java)
                        intent.putExtra("getData", uiState.noteText)
                        noteLauncher.launch(intent)
                    },
                    onChangeContactClick = {
                        val intent = Intent(this, AccessContactActivity::class.java)
                        intent.putExtra("From", fromType)
                        contactLauncher.launch(intent)
                    },
                    onNextClick = {
//                        if (uiState.isContactSelected) {
//                            validateAndSend()
//                        } else {
                            val intent = Intent(this, AccessContactActivity::class.java)
                            intent.putExtra("From", fromType)
                            contactLauncher.launch(intent)
                      //  }
                    },
                    onDialogDismiss = {
                        uiState = uiState.copy(
                            dialogMessage = null,
                            showInviteInDialog = false
                        )
                    },
                    onSendInviteClick = {
                        uiState = uiState.copy(
                            dialogMessage = null,
                            showInviteInDialog = false
                        )
                        val message = Preferences.get(this, Preferences.KEY_INVITE_MESSAGE) ?: ""
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, message)
                            type = "text/plain"
                        }
                        startActivity(sendIntent)
                    }
                )
            }
    }

    private fun updateButtonState() {
        val amount = uiState.amountText
        val hasValidAmount = amount.isNotEmpty() && (amount.toIntOrNull() ?: 0) >= 1
        uiState = uiState.copy(
            isNextEnabled = hasValidAmount && uiState.amountError == null
        )
    }

    private fun validateAndSend() {
        val amount = uiState.amountText.trim()
        if (amount.isEmpty()) {
            uiState = uiState.copy(amountError = getString(R.string.please_enter_valid_amount))
            return
        }

        if (uiState.isSendCredits) {
            val walletBalance = Preferences.getDouble(this, Preferences.WALLET_BALANCE)
            val sendAmount = amount.toIntOrNull() ?: 0
            if (walletBalance <= 0f || sendAmount > walletBalance) {
                uiState = uiState.copy(
                    amountError = getString(R.string.your_wallet_balance_is_low),
                    isNextEnabled = false
                )
                return
            }
        }

        if (uiState.selectedPhone.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_select_contact), Toast.LENGTH_SHORT).show()
            return
        }

        val params = mutableMapOf<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        params["user_id"] = Preferences.get(this, Preferences.KEY_USER_ID) ?: ""
        HomeUtil().putDefaultParams(params)
        params["phoneNumber"] = uiState.selectedPhone
        viewModel.checkUser(params)
    }

    private fun observeViewModel() {
        viewModel.checkUserState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    val flag = result.data.flag ?: -1
                    when {
                        flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> {
                            performMoneyTransfer()
                        }
                        flag == 100 -> {
                            uiState = uiState.copy(
                                isLoading = false,
                                dialogMessage = result.data.message ?: "",
                                showInviteInDialog = false
                            )
                        }
                        flag == 103 -> {
                            uiState = uiState.copy(
                                isLoading = false,
                                dialogMessage = result.data.message ?: "",
                                showInviteInDialog = true
                            )
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            uiState = uiState.copy(isLoading = false)
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                        else -> {
                            uiState = uiState.copy(isLoading = false)
                            Toast.makeText(this, getString(R.string.user_check_failed), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.sendMoneyState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    val flag = result.data.flag ?: -1
                    when {
                        flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> {
                            navigateToSuccess()
                        }
                        flag == 100 || flag == 103 -> {
                            uiState = uiState.copy(
                                dialogMessage = result.data.message ?: "",
                                showInviteInDialog = false
                            )
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                        else -> {
                            Toast.makeText(this, getString(R.string.send_failed), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.requestMoneyState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    val flag = result.data.flag ?: -1
                    when {
                        flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> {
                            navigateToSuccess()
                        }
                        flag == 100 || flag == 103 -> {
                            uiState = uiState.copy(
                                dialogMessage = result.data.message ?: "",
                                showInviteInDialog = false
                            )
                        }
                        flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                        else -> {
                            Toast.makeText(this, getString(R.string.request_failed), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun performMoneyTransfer() {
        val amount = uiState.amountText.trim()
        val phone = uiState.selectedPhone.replace(" ", "")

        val params = mutableMapOf<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        HomeUtil().putDefaultParams(params)
        params["recipientPhone"] = phone
        params["amount"] = amount
        params["paymentNots"] = uiState.noteText
        params["phoneNumber"] = phone

        if (uiState.isSendCredits) {
            viewModel.sendMoney(params)
        } else {
            viewModel.requestMoney(params)
        }
    }

    private fun navigateToSuccess() {
        val intent = Intent(this, MoneyTransferSuccessActivity::class.java)
        intent.putExtra("From", fromType)
        startActivity(intent)
        finish()
    }

    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
