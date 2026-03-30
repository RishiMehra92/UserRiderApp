package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.Transaction.Tmodel.Datum
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class WalletTransactionActivityNew : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(WalletTransactionUiState())
    private var currentPage = 1
    private val pageSize = 10
    private val allGroups = mutableListOf<WalletTransactionGroup>()
    private var loading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        changeLang()
        observeViewModel()

        setContent {
            InRideTheme {
                WalletTransactionScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onShowMoreClick = {
                        if (!loading) {
                            currentPage++
                            loadTransactionHistory()
                        }
                    }
                )
            }
        }

        loadTransactionHistory()
    }

    private fun loadTransactionHistory() {
        if (!MyApplication.getInstance().isOnline()) return
        loading = true

        val model = RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(
                this@WalletTransactionActivityNew, Preferences.ACCESS_TOKEN
            )
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "0"
            deviceType = "1"
            page = currentPage
            locale = Preferences.get(
                this@WalletTransactionActivityNew, Preferences.KEY_LANGUAGE
            )
            parPageLimit = pageSize
            latitude = Preferences.get(
                this@WalletTransactionActivityNew, Preferences.KEY_LATITUDE
            )?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(
                this@WalletTransactionActivityNew, Preferences.KEY_LONGITUDE
            )?.toDoubleOrNull() ?: 0.0
        }

        viewModel.getTransactionHistory(model)
    }

    private fun observeViewModel() {
        viewModel.walletTransactionsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    if (currentPage == 1) {
                        uiState = uiState.copy(isLoading = true)
                    } else {
                        uiState = uiState.copy(isLoadingMore = true)
                    }
                }
                is BaseResult.Success -> {
                    loading = false
                    uiState = uiState.copy(isLoading = false, isLoadingMore = false)

                    try {
                        val data = result.data
                        val flag = data.flag ?: -1

                        if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                            val newData = data.data ?: emptyList()

                            if (newData.isNotEmpty()) {
                                val newGroups = mapToGroups(newData)
                                allGroups.addAll(newGroups)
                                uiState = uiState.copy(
                                    groups = allGroups.toList(),
                                    hasMore = newData.size >= pageSize
                                )
                            } else {
                                uiState = uiState.copy(hasMore = false)
                            }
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
                    loading = false
                    uiState = uiState.copy(isLoading = false, isLoadingMore = false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun mapToGroups(datumList: List<Datum>): List<WalletTransactionGroup> {
        val redColor = Color(0xFFE00000)
        val greenColor = Color(0xFF64B483)
        val payFailText = getString(R.string.payfail)

        return datumList.map { datum ->
            val monthHeader = datum.key
            val transactions = datum.data1?.flatMap { datum1 ->
                val currency = datum1.currency ?: ""
                val date = datum1.txnDate ?: ""
                val time = datum1.txnTime ?: ""

                datum1.data2?.map { datum2 ->
                    val reason = datum2.reason
                    val txnId = datum2.txnId ?: 0
                    val txnType = datum2.txnType ?: 0
                    val amount = datum2.amount ?: 0

                    val reasonText = if (!reason.isNullOrEmpty() && reason != "null") {
                        "$reason #$txnId"
                    } else {
                        " #$txnId"
                    }

                    val amountText: String
                    val amountColor: Color

                    when (txnType) {
                        2 -> {
                            amountColor = redColor
                            amountText = "-$amount $currency"
                        }
                        9 -> {
                            amountColor = redColor
                            amountText = payFailText
                        }
                        else -> {
                            amountColor = greenColor
                            amountText = "$amount $currency"
                        }
                    }

                    WalletTransactionItem(
                        txnId = txnId,
                        reason = reasonText,
                        amount = amountText,
                        amountColor = amountColor,
                        date = date,
                        time = time
                    )
                } ?: emptyList()
            } ?: emptyList()

            WalletTransactionGroup(
                monthHeader = monthHeader,
                transactions = transactions
            )
        }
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
