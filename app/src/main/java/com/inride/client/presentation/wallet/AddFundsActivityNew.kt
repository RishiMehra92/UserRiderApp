package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Wallet.AmountModel.AmountListWallet
import com.inride.client.Wallet.Fund.ImageCardListAdapter
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityAddFundsBinding
import com.inride.client.HomeUtil
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddFundsActivityNew : BaseActivity() {

    private lateinit var binding: ActivityAddFundsBinding
    private val viewModel: WalletViewModel by viewModels()
    private var selectedAmount: Int = 0
    private var currency: String = ""
    private var amountListWalletList: List<AmountListWallet> = ArrayList()
    private var minRecharge: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFundsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        minRecharge = Preferences.getInt(this, Preferences.MIN_RECHARGE)

        initializeUI()
        observeViewModel()
        loadAmountList()
    }

    private fun initializeUI() {
        binding.recyclerViewImage.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(this@AddFundsActivityNew)
        }

        binding.llAddFundNext.setOnClickListener {
            validateAndPay()
        }

        binding.llAddSTCNext.setOnClickListener {
            validateAndPaySTC()
        }
    }

    private fun validateAndPay() {
        val amountText = binding.etAmountAdd.text.toString().trim()

        if (amountText.isEmpty() || (amountText.toIntOrNull() ?: 0) <= 0) {
            Toast.makeText(this, getString(R.string.please_enter_valid_amount), Toast.LENGTH_SHORT).show()
            return
        }

        selectedAmount = amountText.toIntOrNull() ?: 0

        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["amount"] = selectedAmount.toString()
        viewModel.getTransactionID(params)
    }

    private fun validateAndPaySTC() {
        val amountText = binding.etAmountAdd.text.toString().trim()

        if (amountText.isEmpty() || (amountText.toIntOrNull() ?: 0) <= 0) {
            Toast.makeText(this, getString(R.string.please_enter_valid_amount), Toast.LENGTH_SHORT).show()
            return
        }

        selectedAmount = amountText.toIntOrNull() ?: 0

        val intent = Intent(this, PayActivityNew::class.java)
        intent.putExtra("isCard", false)
        intent.putExtra("amount", selectedAmount.toDouble())
        startActivity(intent)
    }

    private fun loadAmountList() {
        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        viewModel.getAmountList(params)
    }

    private fun observeViewModel() {
        viewModel.amountListState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> showProgressBar(true)
                is BaseResult.Success -> {
                    showProgressBar(false)
                    try {
                        val data = result.data
                        val flag = data.flag ?: -1

                        if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                            currency = data.currency ?: ""
                            amountListWalletList = data.amountList ?: emptyList()

                            val adapter = ImageCardListAdapter(amountListWalletList, this@AddFundsActivityNew)
                            binding.recyclerViewImage.adapter = adapter
                        } else if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            com.inride.client.Utils.Utils.logoutUser(this, this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                is BaseResult.Error -> {
                    showProgressBar(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.transactionIdState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> showProgressBar(true)
                is BaseResult.Success -> {
                    showProgressBar(false)
                    val tnxId = result.data.get("tnx_id")?.toString() ?: ""
                    if (tnxId.isNotEmpty()) {
                        navigateToPayment(tnxId)
                    } else {
                        Toast.makeText(this, "Failed to get transaction ID", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    showProgressBar(false)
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

    private fun showProgressBar(show: Boolean) {
        binding.pdLoading.visibility = if (show) View.VISIBLE else View.GONE
    }
}
