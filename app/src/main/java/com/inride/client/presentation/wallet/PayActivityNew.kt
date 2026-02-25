package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import com.inride.client.activity.BaseActivity
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityPayToWalletBinding
import com.inride.client.HomeUtil
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PayActivityNew : BaseActivity() {

    private lateinit var binding: ActivityPayToWalletBinding
    private val viewModel: WalletViewModel by viewModels()

    private var isCard: Boolean = false
    private var tnxId: String = ""
    private var amount: Double = 0.0
    private var mobile: String = ""
    private var isFromDifference: Boolean = false
    private var rideDistance: String = ""
    private var sourceLatitude: String = ""
    private var sourceLongitude: String = ""
    private var destinationLatitude: String = ""
    private var destinationLongitude: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPayToWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handleExtras()
        observeViewModel()
        startPaymentFlow()
    }

    private fun handleExtras() {
        isCard = intent.getBooleanExtra("isCard", false)
        tnxId = intent.getStringExtra("tnx_id") ?: ""
        amount = intent.getDoubleExtra("amount", 0.0)
        mobile = intent.getStringExtra("mobile") ?: ""
        isFromDifference = intent.getBooleanExtra("isFromDifference", false)

        if (isFromDifference) {
            rideDistance = intent.getStringExtra("rideDistance") ?: ""
            sourceLatitude = intent.getStringExtra("sourceLatitude") ?: ""
            sourceLongitude = intent.getStringExtra("sourceLongitude") ?: ""
            destinationLatitude = intent.getStringExtra("destinationLatitude") ?: ""
            destinationLongitude = intent.getStringExtra("destinationLongitude") ?: ""
        }
    }

    private fun startPaymentFlow() {
        if (isCard) {
            startCardPayment()
        } else {
            startSTCPayment()
        }
    }

    private fun startCardPayment() {
        val intent = Intent(this, WebViewAddCardActivityNew::class.java)
        intent.putExtra("URL", "https://hyperpay.example.com/payment?tnx_id=$tnxId&amount=$amount")
        startActivityForResult(intent, 300)
    }

    private fun startSTCPayment() {
        completePayment("success")
    }

    private fun completePayment(paymentResult: String) {
        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["tnx_id"] = tnxId
        params["result"] = paymentResult
        viewModel.updatePayment(params)
    }

    private fun observeViewModel() {
        viewModel.updatePaymentState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    // Payment processing
                }
                is BaseResult.Success -> {
                    val flag = result.data.get("success")?.toString()?.toIntOrNull() ?: -1
                    if (flag == 1) {
                        onPaymentSuccess()
                    } else {
                        Toast.makeText(this, "Payment update failed", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is BaseResult.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun onPaymentSuccess() {
        if (isFromDifference) {
            // Navigate back to ride flow
            val intent = Intent()
            intent.putExtra("rideDistance", rideDistance)
            intent.putExtra("sourceLatitude", sourceLatitude)
            intent.putExtra("sourceLongitude", sourceLongitude)
            intent.putExtra("destinationLatitude", destinationLatitude)
            intent.putExtra("destinationLongitude", destinationLongitude)
            setResult(RESULT_OK, intent)
        } else {
            val intent = Intent(this, WalletBalanceActivityNew::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 300 && resultCode == RESULT_OK) {
            completePayment("success")
        }
    }
}
