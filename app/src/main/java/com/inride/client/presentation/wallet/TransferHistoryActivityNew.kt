package com.inride.client.presentation.wallet

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.Wallet.Transaction.TransactionHistoryAdapter
import com.inride.client.Wallet.TransactionModel.Tnx
import com.inride.client.activity.BaseActivity
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.TransferHistoryLayoutBinding
import com.inride.client.HomeUtil
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TransferHistoryActivityNew : BaseActivity() {

    private lateinit var binding: TransferHistoryLayoutBinding
    private val viewModel: WalletViewModel by viewModels()
    private val transactionInfoList = ArrayList<Tnx>()
    private var isRecentRideClick = true // true = sent, false = received

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TransferHistoryLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        observeViewModel()
        loadTransferHistory()
    }

    private fun initializeUI() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.transfer_history)
        binding.toolBar.rrBackView.setOnClickListener {
            finish()
        }

        binding.recyclerViewTransferHistory.apply {
            layoutManager = LinearLayoutManager(this@TransferHistoryActivityNew)
            isNestedScrollingEnabled = false
        }

        // Sent tab
        binding.llRecentRide.setOnClickListener {
            isRecentRideClick = true
            binding.llRecentRide.setBackgroundResource(R.drawable.button_tab_bg)
            binding.llScheduleRide.background = null
            transactionInfoList.clear()
            loadTransferHistory()
        }

        // Received tab
        binding.llScheduleRide.setOnClickListener {
            isRecentRideClick = false
            binding.llScheduleRide.setBackgroundResource(R.drawable.button_tab_bg)
            binding.llRecentRide.background = null
            transactionInfoList.clear()
            loadTransferHistory()
        }

        // Default: sent tab selected
        binding.llRecentRide.setBackgroundResource(R.drawable.button_tab_bg)
    }

    private fun loadTransferHistory() {
        if (!MyApplication.getInstance().isOnline) return

        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["tnx_type"] = if (isRecentRideClick) "2" else "1"
        viewModel.getTransactionList(params)
    }

    private fun observeViewModel() {
        viewModel.transactionListState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.relSearching.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.relSearching.visibility = View.GONE
                    try {
                        val data = result.data
                        val flag = data.flag ?: -1

                        if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                            val tnxList = data.data?.tnxList ?: emptyList()
                            transactionInfoList.addAll(tnxList)

                            if (transactionInfoList.isNotEmpty()) {
                                binding.textViewNoItems.visibility = View.GONE
                                binding.recyclerViewTransferHistory.visibility = View.VISIBLE
                                val adapter = TransactionHistoryAdapter(
                                    this, transactionInfoList, isRecentRideClick
                                )
                                binding.recyclerViewTransferHistory.adapter = adapter
                            } else {
                                binding.textViewNoItems.visibility = View.VISIBLE
                                binding.recyclerViewTransferHistory.visibility = View.GONE
                            }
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
                    binding.relSearching.visibility = View.GONE
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    updateEmptyState()
                }
            }
        }
    }

    private fun updateEmptyState() {
        if (transactionInfoList.isEmpty()) {
            binding.textViewNoItems.visibility = View.VISIBLE
            binding.recyclerViewTransferHistory.visibility = View.GONE
        } else {
            binding.textViewNoItems.visibility = View.GONE
            binding.recyclerViewTransferHistory.visibility = View.VISIBLE
        }
    }
}
