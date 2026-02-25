package com.inride.client.presentation.wallet

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.core.base.BaseResult
import com.inride.client.HomeUtil
import com.inride.client.Wallet.RequestPayout.BottomSheetAccountDialog
import com.inride.client.Wallet.RequestPayout.BottomSheetSTCPayDialog
import com.inride.client.databinding.ActivityRequestPayoutBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RequestPayoutActivityNew : BaseActivity() {

    private lateinit var binding: ActivityRequestPayoutBinding
    private val viewModel: WalletViewModel by viewModels()
    private var walletBalance: Double = 0.0
    private var selectedMethod: String = "account"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestPayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        handleExtras()
        observeViewModel()
    }

    private fun initializeUI() {
        binding.topBar.rrBackView.setOnClickListener {
            finish()
        }
        binding.topBar.tvToolbarTitle.text = getString(R.string.withdrawl_request)

        // Default: withdrawal account selected
        selectedMethod = "account"
        binding.imgWithdraw.setBackgroundResource(R.drawable.ic_selected_radio)
        binding.imgStcPay.setBackgroundResource(R.drawable.ic_radio_button)

        binding.llWithdrawlAccount.setOnClickListener {
            selectedMethod = "account"
            binding.imgWithdraw.setBackgroundResource(R.drawable.ic_selected_radio)
            binding.imgStcPay.setBackgroundResource(R.drawable.ic_radio_button)
        }

        binding.llStcPay.setOnClickListener {
            selectedMethod = "stcpay"
            binding.imgStcPay.setBackgroundResource(R.drawable.ic_selected_radio)
            binding.imgWithdraw.setBackgroundResource(R.drawable.ic_radio_button)
        }

        binding.rrNext.setOnClickListener {
            validateAndRequest()
        }
    }

    private fun handleExtras() {
        walletBalance = intent.getDoubleExtra("walletBalance", 0.0)
    }

    private fun validateAndRequest() {
        val amountText = binding.etAmountAdd.text.toString().trim()

        if (amountText.isEmpty()) {
            binding.tvErrorEnterAmount.visibility = View.VISIBLE
            return
        }

        binding.tvErrorEnterAmount.visibility = View.INVISIBLE

        val amount = amountText.toDoubleOrNull() ?: 0.0

        if (amount <= 0.0) {
            Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show()
            return
        }

        if (amount > walletBalance) {
            Toast.makeText(this, "Amount exceeds wallet balance", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedMethod == "account") {
            showAccountDialog(amount)
        } else {
            showSTCPayDialog(amount)
        }
    }

    private fun showAccountDialog(amount: Double) {
        val dialog = BottomSheetAccountDialog(this, this, amount.toInt().toString())
        dialog.show(supportFragmentManager, "BottomSheetAccountDialog")
    }

    private fun showSTCPayDialog(amount: Double) {
        val dialog = BottomSheetSTCPayDialog(this, this, amount.toInt().toString())
        dialog.show(supportFragmentManager, "BottomSheetSTCPayDialog")
    }

    private fun observeViewModel() {
        viewModel.requestPayoutState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> showProgressBar(true)
                is BaseResult.Success -> {
                    showProgressBar(false)
                    val success = result.data.get("success")?.toString()?.toIntOrNull() ?: -1
                    if (success == 1) {
                        Toast.makeText(this, "Payout request submitted successfully", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Payout request failed", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    showProgressBar(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showProgressBar(show: Boolean) {
        binding.pdLoading.visibility = if (show) View.VISIBLE else View.GONE
        binding.ttxNextButton.visibility = if (show) View.GONE else View.VISIBLE
    }
}
