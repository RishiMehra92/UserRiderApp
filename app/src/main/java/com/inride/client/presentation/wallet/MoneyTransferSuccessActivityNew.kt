package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.databinding.MoneySuccessLayoutBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MoneyTransferSuccessActivityNew : BaseActivity() {

    private lateinit var binding: MoneySuccessLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MoneySuccessLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fromType = intent.getStringExtra("From") ?: getString(R.string.send_credits)

        binding.txtMEssage.text = if (fromType == getString(R.string.send_credits)) {
            getString(R.string.credit_sent_successfully)
        } else {
            getString(R.string.credit_request_sent)
        }

        binding.btnHome.setOnClickListener {
            val intent = Intent(this, com.inride.client.activity.HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finishAffinity()
        }

        binding.btnNewRequest.setOnClickListener {
            val intent = Intent(this, SendCreditActivityNew::class.java)
            intent.putExtra("From", fromType)
            startActivity(intent)
            finish()
        }
    }
}
