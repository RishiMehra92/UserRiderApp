package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.core.base.BaseResult
import com.inride.client.HomeUtil
import com.inride.client.databinding.RechargeWalletLayoutBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddDifferenceWalletActivityNew : BaseActivity() {

    private lateinit var binding: RechargeWalletLayoutBinding
    private val viewModel: WalletViewModel by viewModels()

    private var fixedAmount: Double = 0.0
    private var rideDistance: String = ""
    private var sourceLatitude: String = ""
    private var sourceLongitude: String = ""
    private var destinationLatitude: String = ""
    private var destinationLongitude: String = ""
    private var isCardPayment: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = RechargeWalletLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        handleExtras()
        observeViewModel()
    }

    private fun initializeUI() {
        binding.toolBar.rrBackView.setOnClickListener {
            finish()
        }

        binding.imgCardPay.setImageResource(R.drawable.ic_selected_radio)
        binding.imgStcPay.setImageResource(R.drawable.ic_radio_button)

        binding.rrCardPay.setOnClickListener {
            isCardPayment = true
            binding.imgCardPay.setImageResource(R.drawable.ic_selected_radio)
            binding.imgStcPay.setImageResource(R.drawable.ic_radio_button)
        }

        binding.rrStcPay.setOnClickListener {
            isCardPayment = false
            binding.imgStcPay.setImageResource(R.drawable.ic_selected_radio)
            binding.imgCardPay.setImageResource(R.drawable.ic_radio_button)
        }

        binding.rrNext.setOnClickListener {
            getTransactionID()
        }
    }

    private fun handleExtras() {
        fixedAmount = intent.getDoubleExtra("amount", 0.0)
        rideDistance = intent.getStringExtra("rideDistance") ?: ""
        sourceLatitude = intent.getStringExtra("sourceLatitude") ?: ""
        sourceLongitude = intent.getStringExtra("sourceLongitude") ?: ""
        destinationLatitude = intent.getStringExtra("destinationLatitude") ?: ""
        destinationLongitude = intent.getStringExtra("destinationLongitude") ?: ""

        binding.etPayAmount.setText(fixedAmount.toString())
        binding.etPayAmount.isEnabled = false
    }

    private fun getTransactionID() {
        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["amount"] = fixedAmount.toString()
        viewModel.getTransactionID(params)
    }

    private fun observeViewModel() {
        viewModel.transactionIdState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    val tnxId = result.data.get("tnx_id")?.toString() ?: ""
                    if (tnxId.isNotEmpty()) {
                        navigateToPayment(tnxId)
                    } else {
                        Toast.makeText(this, "Failed to get transaction ID", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun navigateToPayment(tnxId: String) {
        val intent = Intent(this, PayActivityNew::class.java)
        intent.putExtra("isCard", isCardPayment)
        intent.putExtra("tnx_id", tnxId)
        intent.putExtra("amount", fixedAmount)
        intent.putExtra("isFromDifference", true)
        intent.putExtra("rideDistance", rideDistance)
        intent.putExtra("sourceLatitude", sourceLatitude)
        intent.putExtra("sourceLongitude", sourceLongitude)
        intent.putExtra("destinationLatitude", destinationLatitude)
        intent.putExtra("destinationLongitude", destinationLongitude)
        startActivity(intent)
        finish()
    }
}
