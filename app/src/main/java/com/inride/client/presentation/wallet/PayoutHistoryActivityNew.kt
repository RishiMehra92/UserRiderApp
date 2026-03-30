package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.DateOperations
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class PayoutHistoryActivityNew : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(PayoutHistoryUiState())

    private var pageSize = 1
    private var totalRides = 0
    private val allItems = ArrayList<PayoutHistoryItem>()
    private var currency = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()
        currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"

        observeViewModel()
        getPayoutList()

        setContent {
            InRideTheme {
                PayoutHistoryScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onShowMoreClick = {
                        pageSize += 1
                        getPayoutList()
                    }
                )
            }
        }
    }

    private fun observeViewModel() {
        viewModel.payoutListState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    try {
                        val data = result.data
                        val flag = data.flag ?: -1

                        if (flag == 200) {
                            val list = data.data?.data
                            if (list != null) {
                                totalRides = list.size
                                val newItems = list.map { datum ->
                                    mapDatumToItem(datum)
                                }
                                allItems.clear()
                                allItems.addAll(newItems)

                                uiState = uiState.copy(
                                    items = ArrayList(allItems),
                                    hasMore = totalRides > allItems.size
                                )
                            }
                            updateListData()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        updateListData()
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                    updateListData()
                }
            }
        }
    }

    private fun mapDatumToItem(datum: PayloutListResponse.Datum): PayoutHistoryItem {
        return PayoutHistoryItem(
            paymentRequest = datum.createdAt ?: "",
            amount = "$currency ${datum.amount}",
            statusText = datum.payout_status_text ?: "",
            date = DateOperations.convertDateViaFormat(datum.createdAt ?: "") ?: "",
            adminComment = datum.adminComment ?: ""
        )
    }

    private fun updateListData() {
        val showNoItems = pageSize == 1 && allItems.isEmpty()
        uiState = uiState.copy(showNoItems = showNoItems)
    }

    private fun getPayoutList() {
        if (MyApplication.getInstance().isOnline()) {
            val params = HashMap<String, String>()
            params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
            params["client_id"] = "EEBUOvQq7RRJBxJm"
            params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            params["par_page_limit"] = "10"
            params["page"] = "$pageSize"
            params["payoutFor"] = "2"
            HomeUtil().putDefaultParams(params)
            viewModel.payoutListing(params)
        }
    }

    private fun performBackPressed() {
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
