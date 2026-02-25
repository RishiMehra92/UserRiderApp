package com.inride.client.presentation.wallet

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.Wallet.Transaction.Tmodel.Datum
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.Wallet.Transaction.WalletTransactionsAdapter
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.FragmentWalletTransactionsBinding
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletTransactionActivityNew : BaseActivity(), WalletTransactionsAdapter.Callback {

    private lateinit var binding: FragmentWalletTransactionsBinding
    private val viewModel: WalletViewModel by viewModels()
    private var currentPage = 1
    private val pageSize = 10
    private val transactionList = ArrayList<Datum>()
    private var totalRides = 0
    private var loading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentWalletTransactionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        observeViewModel()
        loadTransactionHistory()
    }

    private fun initializeUI() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.wallet_transactions)
        binding.toolBar.rrBackView.setOnClickListener {
            finish()
        }

        binding.recyclerViewWalletTransactions.apply {
            layoutManager = LinearLayoutManager(this@WalletTransactionActivityNew)
            isNestedScrollingEnabled = false
        }
    }

    private fun loadTransactionHistory() {
        if (!MyApplication.getInstance().isOnline) return
        loading = true

        val model = RequestTransactionHistoryModel().apply {
            accessToken = Preferences.get(this@WalletTransactionActivityNew, Preferences.ACCESS_TOKEN)
            appVersion = MyApplication.getInstance().appVersion().toString()
            clientId = "EEBUOvQq7RRJBxJm"
            operatorToken = "249469694e7e17f335cf23e203dd64ba"
            loginType = "0"
            deviceType = "1"
            page = currentPage
            locale = Preferences.get(this@WalletTransactionActivityNew, Preferences.KEY_LANGUAGE)
            parPageLimit = pageSize
            latitude = Preferences.get(this@WalletTransactionActivityNew, Preferences.KEY_LATITUDE)?.toDoubleOrNull() ?: 0.0
            longitude = Preferences.get(this@WalletTransactionActivityNew, Preferences.KEY_LONGITUDE)?.toDoubleOrNull() ?: 0.0
        }

        viewModel.getTransactionHistory(model)
    }

    private fun observeViewModel() {
        viewModel.walletTransactionsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.shimmerViewContainer.startShimmer()
                    binding.shimmerViewContainer.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.shimmerViewContainer.stopShimmer()
                    binding.shimmerViewContainer.visibility = View.GONE
                    binding.rrProgress.visibility = View.GONE
                    loading = false

                    try {
                        val data = result.data
                        val flag = data.flag ?: -1

                        if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                            val newTransactions = data.data ?: emptyList()
                            transactionList.addAll(newTransactions)
                            totalRides = transactionList.size

                            val adapter = WalletTransactionsAdapter(this, transactionList, this, totalRides)
                            binding.recyclerViewWalletTransactions.adapter = adapter

                            updateEmptyState()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            Utils.logoutUser(this, this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        updateEmptyState()
                    }
                }
                is BaseResult.Error -> {
                    binding.shimmerViewContainer.stopShimmer()
                    binding.shimmerViewContainer.visibility = View.GONE
                    binding.rrProgress.visibility = View.GONE
                    loading = false

                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    updateEmptyState()
                }
            }
        }
    }

    private fun updateEmptyState() {
        if (transactionList.isEmpty()) {
            binding.linearLayoutNoItems.visibility = View.VISIBLE
            binding.recyclerViewWalletTransactions.visibility = View.GONE
        } else {
            binding.linearLayoutNoItems.visibility = View.GONE
            binding.recyclerViewWalletTransactions.visibility = View.VISIBLE
        }
    }

    override fun onShowMoreClick() {
        currentPage++
        loadTransactionHistory()
    }
}
