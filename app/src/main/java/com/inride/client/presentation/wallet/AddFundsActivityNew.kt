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
import com.inride.client.presentation.wallet.AmountModel.AmountListWallet
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class AddFundsActivityNew : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(AddFundsUiState())
    private var selectedAmount: Int = 0
    private var currency: String = ""
    private var amountListWalletList: List<AmountListWallet> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()
        observeViewModel()
        loadAmountList()

        setContent {
            InRideTheme {
                AddFundsScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onAmountChange = { onAmountTextChanged(it) },
                    onAmountOptionClick = { index -> onAmountOptionSelected(index) },
                    onPayWithCardClick = { validateAndPay() },
                    onPayWithSTCClick = { validateAndPaySTC() }
                )
            }
        }
    }

    /**
     * Called from ImageCardListAdapter when user selects an amount card.
     * Updates Compose state to reflect the selected amount.
     */
    fun checkNextButton(amt: Int) {
        selectedAmount = amt
        val updatedOptions = uiState.amountOptions.map { it.copy(isSelected = false) }
        uiState = uiState.copy(
            amountText = "",
            amountOptions = updatedOptions,
            selectedOptionIndex = -1,
            isButtonsEnabled = true,
            buttonLabel = "${getString(R.string.add)} $amt"
        )
    }

    private fun onAmountTextChanged(text: String) {
        val amount = text.toIntOrNull() ?: 0
        selectedAmount = amount

        // Deselect all options when typing manually
        val updatedOptions = uiState.amountOptions.map { it.copy(isSelected = false) }
        val isEnabled = text.isNotEmpty() && amount > 0
        val label = if (isEnabled) "${getString(R.string.add)} $amount" else getString(R.string.add)

        uiState = uiState.copy(
            amountText = text,
            amountOptions = updatedOptions,
            selectedOptionIndex = -1,
            isButtonsEnabled = isEnabled,
            buttonLabel = label
        )
    }

    private fun onAmountOptionSelected(index: Int) {
        val options = uiState.amountOptions.mapIndexed { i, option ->
            option.copy(isSelected = i == index)
        }
        val amt = options[index].amount
        selectedAmount = amt

        uiState = uiState.copy(
            amountText = "",
            amountOptions = options,
            selectedOptionIndex = index,
            isButtonsEnabled = true,
            buttonLabel = "${getString(R.string.add)} $amt"
        )
    }

    private fun validateAndPay() {
        if (selectedAmount <= 0) {
            Toast.makeText(this, getString(R.string.please_enter_valid_amount), Toast.LENGTH_SHORT).show()
            return
        }

        val params = mutableMapOf<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        HomeUtil().putDefaultParams(params)
        params["amount"] = selectedAmount.toString()
        viewModel.getTransactionID(params)
    }

    private fun validateAndPaySTC() {
        if (selectedAmount <= 0) {
            Toast.makeText(this, getString(R.string.please_enter_valid_amount), Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, PayActivityNew::class.java)
        intent.putExtra("isCard", false)
        intent.putExtra("amount", selectedAmount.toDouble())
        startActivity(intent)
    }

    private fun loadAmountList() {
        val params = mutableMapOf<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["city_id"] = Preferences.get(this, com.inride.client.core.network.retrofit.Constants.cityID) ?: ""
        HomeUtil().putDefaultParams(params)
        viewModel.getAmountList(params)
    }

    private fun observeViewModel() {
        viewModel.amountListState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    try {
                        val data = result.data
                        val flag = data.flag ?: -1

                        if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                            currency = data.currency ?: ""
                            amountListWalletList = data.amountList ?: emptyList()

                            val options = amountListWalletList.map { item ->
                                AmountOption(
                                    amount = item.amount ?: 0,
                                    imageUrl = item.image ?: ""
                                )
                            }

                            uiState = uiState.copy(
                                currency = currency,
                                amountOptions = options
                            )
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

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
        intent.putExtra("isCard", true)
        intent.putExtra("tnx_id", tnxId)
        intent.putExtra("amount", selectedAmount.toDouble())
        startActivity(intent)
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
