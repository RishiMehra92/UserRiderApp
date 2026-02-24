package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import android.widget.RelativeLayout
import android.widget.TextView
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MoneyTransferSuccessActivityNew : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.money_success_layout)

        val fromType = intent.getStringExtra("From") ?: getString(R.string.send_credits)
        val txtMessage = findViewById<TextView>(R.id.txt_message)
        val btnHome = findViewById<TextView>(R.id.btn_home)
        val btnNewRequest = findViewById<TextView>(R.id.btn_newRequest)
        val rrBack = findViewById<RelativeLayout>(R.id.rr_backView)

        txtMessage.text = if (fromType == getString(R.string.send_credits)) {
            getString(R.string.credit_sent_successfully)
        } else {
            getString(R.string.credit_request_sent)
        }

        rrBack.setOnClickListener { finish() }

        btnHome.setOnClickListener {
            val intent = Intent(this, com.inride.client.activity.HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finishAffinity()
        }

        btnNewRequest.setOnClickListener {
            val intent = Intent(this, SendCreditActivityNew::class.java)
            intent.putExtra("From", fromType)
            startActivity(intent)
            finish()
        }
    }
}
