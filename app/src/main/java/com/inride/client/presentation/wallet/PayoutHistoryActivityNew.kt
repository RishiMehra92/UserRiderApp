package com.inride.client.presentation.wallet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.HomeUtil
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Wallet.payoutlist.PayloutListResponse
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.FragmentWalletTransactionBinding
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PayoutHistoryActivityNew : BaseActivity() {

    private lateinit var binding: FragmentWalletTransactionBinding
    private val viewModel: WalletViewModel by viewModels()
    private var pageSize = 1
    private var totalRides = 0
    private val payoutListing = ArrayList<PayloutListResponse.Datum>()
    private lateinit var payoutHistoryAdapter: PayoutHistoryAdapterNew

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentWalletTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        binding.recyclerView.isNestedScrollingEnabled = false
        binding.recyclerView.layoutManager = layoutManager

        binding.tool.tvToolbarTitle.text = getString(R.string.withdrawl_history)
        binding.tool.rrBackView.setOnClickListener { onBackPressed() }

        payoutListing.clear()
        totalRides = 0
        payoutHistoryAdapter = PayoutHistoryAdapterNew(this, payoutListing, totalRides) {
            pageSize += 1
            getPayoutList()
        }
        binding.recyclerView.adapter = payoutHistoryAdapter

        observeViewModel()
        getPayoutList()
    }

    private fun observeViewModel() {
        viewModel.payoutListState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.relSearching.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.relSearching.visibility = View.GONE
                    try {
                        val data = result.data
                        val flag = data.flag
                        if (flag == 200) {
                            if (data.data?.data != null) {
                                val list = data.data.data as ArrayList<PayloutListResponse.Datum>
                                totalRides = list.size
                                payoutHistoryAdapter.notifyList(totalRides, list)
                            }
                            updateListData()
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.Utils.Utils.logoutUser(this, this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        updateListData()
                    }
                }
                is BaseResult.Error -> {
                    binding.relSearching.visibility = View.GONE
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    updateListData()
                }
            }
        }
    }

    private fun updateListData() {
        if (pageSize == 1 && payoutListing.size == 0) {
            binding.textViewNoItems.visibility = View.VISIBLE
        } else {
            binding.textViewNoItems.visibility = View.GONE
        }
    }

    private fun getPayoutList() {
        if (MyApplication.getInstance().isOnline) {
            val params = HashMap<String, String>()
            params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN)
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

    class PayoutHistoryAdapterNew(
        private val context: android.content.Context,
        private var payoutListing: ArrayList<PayloutListResponse.Datum>,
        private var totalRides: Int,
        private val onShowMore: () -> Unit
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        fun notifyList(total: Int, list: ArrayList<PayloutListResponse.Datum>) {
            this.totalRides = total
            this.payoutListing = list
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.list_item_wallet_transactions, parent, false)
            return object : RecyclerView.ViewHolder(view) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            // Bind payout data
        }

        override fun getItemCount(): Int = payoutListing.size
    }
}
