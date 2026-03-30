package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.viewmodel.WalletViewModel
import com.inride.client.presentation.wallet.ui.*
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.wallet.TransactionModel.Tnx
import com.inride.client.presentation.wallet.UpdateP.UpdatePay
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class TransferHistoryActivityNew : BaseComposeActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private var uiState by mutableStateOf(TransferHistoryUiState())
    private var isSentTab = true
    private var rawTnxList = ArrayList<Tnx>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        changeLang()
        observeViewModel()

        setContent {
            InRideTheme {
                TransferHistoryScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onSentTabClick = {
                        if (!isSentTab) {
                            isSentTab = true
                            rawTnxList.clear()
                            uiState = uiState.copy(isSentTab = true, items = emptyList())
                            loadTransferHistory()
                        }
                    },
                    onReceivedTabClick = {
                        if (isSentTab) {
                            isSentTab = false
                            rawTnxList.clear()
                            uiState = uiState.copy(isSentTab = false, items = emptyList())
                            loadTransferHistory()
                        }
                    },
                    onAcceptClick = { id -> updateTransaction(id, "4") },
                    onRejectClick = { id -> updateTransaction(id, "2") }
                )
            }
        }

        loadTransferHistory()
    }

    fun getTransferHistory(type: String) {
        isSentTab = type == "1"
        loadTransferHistory()
    }

    private fun loadTransferHistory() {
        if (!MyApplication.getInstance().isOnline()) return

        val params = mutableMapOf<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["tnx_type"] = if (isSentTab) "2" else "1"
        params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
        HomeUtil().putDefaultParams(params)
        viewModel.getTransactionList(params)
    }

    private fun observeViewModel() {
        viewModel.transactionListState.observe(this) { result ->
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
                            val tnxList = data.data?.tnxList ?: emptyList()
                            rawTnxList.clear()

                            // Filter by tnx_type like old Java code
                            val filterType = if (isSentTab) 2 else 1
                            for (tnx in tnxList) {
                                if (tnx.tnxType == filterType) {
                                    rawTnxList.add(tnx)
                                }
                            }

                            uiState = uiState.copy(items = mapToUiItems(rawTnxList))
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.core.util.Utils.logoutUser(this, this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        uiState = uiState.copy(items = emptyList())
                    }
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun mapToUiItems(list: List<Tnx>): List<TransferHistoryItem> {
        val userId = Preferences.get(this, Preferences.KEY_USER_ID) ?: ""
        val currency = Preferences.get(this, Preferences.CURRENCY) ?: "SAR"

        return list.map { tnx ->
            val label: String
            val name: String
            val mobile: String
            val statusText: String?
            var showButtons = false

            if (isSentTab) {
                // Sent tab
                statusText = null
                if (userId == tnx.receiverId?.toString()) {
                    label = getString(R.string.received_from)
                    name = tnx.sender_name ?: ""
                    mobile = tnx.sender_no ?: ""
                } else {
                    label = getString(R.string.send_too)
                    name = tnx.receiver_name ?: ""
                    mobile = tnx.receiver_no ?: ""
                }
            } else {
                // Request tab
                if (userId == tnx.senderId?.toString()) {
                    label = getString(R.string.request_to)
                    name = tnx.receiver_name ?: ""
                    mobile = tnx.receiver_no ?: ""
                } else {
                    label = getString(R.string.request_from)
                    name = tnx.sender_name ?: ""
                    mobile = tnx.sender_no ?: ""
                }

                statusText = when (tnx.tnxStatus) {
                    1 -> {
                        // Show accept/reject only if current user is the receiver (not sender)
                        if (userId != tnx.senderId?.toString()) {
                            showButtons = true
                        }
                        getString(R.string.pending_txt)
                    }
                    2 -> getString(R.string.reject)
                    3 -> getString(R.string.timeout)
                    4 -> getString(R.string.approved)
                    else -> null
                }
            }

            TransferHistoryItem(
                id = tnx.id ?: 0,
                label = label,
                name = name,
                mobile = mobile,
                amount = "${tnx.amount ?: 0} $currency",
                date = convertDate(tnx.createdOn ?: ""),
                time = timeFormat(tnx.createdOn ?: ""),
                transactionId = (tnx.id ?: 0).toString(),
                statusText = statusText,
                showButtons = showButtons
            )
        }
    }

    private fun updateTransaction(paymentId: Int, tnxStatus: String) {
        if (!MyApplication.getInstance().isOnline()) return

        // Show loading on the specific item
        val updatedItems = uiState.items.map { item ->
            if (item.id == paymentId) {
                item.copy(
                    isAcceptLoading = tnxStatus == "4",
                    isRejectLoading = tnxStatus == "2"
                )
            } else item
        }
        uiState = uiState.copy(items = updatedItems)

        val params = mutableMapOf<String, String>()
        params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        HomeUtil().putDefaultParams(params)
        params["payment_id"] = paymentId.toString()
        params["tnx_status"] = tnxStatus

        val apiInterface = ApiClient.client.create(ApiInterface::class.java)
        apiInterface.updateTxnPayment(params).enqueue(object : Callback<UpdatePay> {
            override fun onResponse(call: Call<UpdatePay>, response: Response<UpdatePay>) {
                try {
                    val flag = response.body()?.flag ?: -1
                    if (flag == 200) {
                        // Refresh the list
                        rawTnxList.clear()
                        loadTransferHistory()
                    } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                    ) {
                        resetItemLoading(paymentId)
                        com.inride.client.core.util.Utils.logoutUser(
                            this@TransferHistoryActivityNew,
                            this@TransferHistoryActivityNew
                        )
                    } else {
                        resetItemLoading(paymentId)
                        Toast.makeText(
                            this@TransferHistoryActivityNew,
                            response.body()?.message ?: "",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    resetItemLoading(paymentId)
                }
            }

            override fun onFailure(call: Call<UpdatePay>, t: Throwable) {
                t.printStackTrace()
                resetItemLoading(paymentId)
            }
        })
    }

    private fun resetItemLoading(paymentId: Int) {
        val updatedItems = uiState.items.map { item ->
            if (item.id == paymentId) {
                item.copy(isAcceptLoading = false, isRejectLoading = false)
            } else item
        }
        uiState = uiState.copy(items = updatedItems)
    }

    private fun convertDate(originalDateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            val date = inputFormat.parse(originalDateString)
            val outputFormat = SimpleDateFormat("dd-MMMM-yyyy", Locale.ENGLISH)
            outputFormat.format(date!!)
        } catch (e: ParseException) {
            originalDateString
        }
    }

    private fun timeFormat(originalDateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
            val date = inputFormat.parse(originalDateString)
            val outputFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
            outputFormat.format(date!!)
        } catch (e: ParseException) {
            originalDateString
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
