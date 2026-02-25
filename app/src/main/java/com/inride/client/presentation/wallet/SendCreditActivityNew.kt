package com.inride.client.presentation.wallet

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.RechargeSendCreditLayoutBinding
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.HomeUtil
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SendCreditActivityNew : BaseActivity() {

    private lateinit var binding: RechargeSendCreditLayoutBinding
    private val viewModel: WalletViewModel by viewModels()
    private var fromType: String = ""
    private var selectedPhone: String = ""
    private var selectedName: String = ""
    private var noteText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = RechargeSendCreditLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        observeViewModel()
        handleExtras()
    }

    private fun initializeUI() {
        binding.toolBar.rrBackView.setOnClickListener {
            finish()
        }

        binding.rrAddNotes.setOnClickListener {
            startActivityForResult(
                Intent(this, AddNotesActivityNew::class.java), 101
            )
        }

        binding.txtChangeContact.setOnClickListener {
            startActivityForResult(
                Intent(this, AccessContactActivityNew::class.java), 200
            )
        }

        binding.rrNext.setOnClickListener {
            validateAndSend()
        }
    }

    private fun handleExtras() {
        fromType = intent.getStringExtra("From") ?: "send_credits"
        val title = if (fromType == "send_credits") {
            getString(R.string.send_credits)
        } else {
            getString(R.string.request_credits)
        }
        binding.toolBar.tvToolbarTitle.text = title
    }

    @SuppressLint("MissingPermission")
    private fun validateAndSend() {
        val amount = binding.etPayAmount.text.toString().trim()

        if (amount.isEmpty()) {
            binding.tvErrorEnterAmount.visibility = View.VISIBLE
            return
        }

        binding.tvErrorEnterAmount.visibility = View.INVISIBLE

        if (selectedPhone.isEmpty()) {
            Toast.makeText(this, "Please select a contact", Toast.LENGTH_SHORT).show()
            return
        }

        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["phone"] = selectedPhone
        viewModel.checkUser(params)
    }

    private fun observeViewModel() {
        viewModel.checkUserState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> showProgressBar(true)
                is BaseResult.Success -> {
                    showProgressBar(false)
                    val flag = result.data.flag ?: -1
                    if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        performMoneyTransfer()
                    } else {
                        Toast.makeText(this, "User check failed", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    showProgressBar(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.sendMoneyState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> showProgressBar(true)
                is BaseResult.Success -> {
                    showProgressBar(false)
                    val flag = result.data.flag ?: -1
                    if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        navigateToSuccess()
                    } else {
                        Toast.makeText(this, "Send failed", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    showProgressBar(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.requestMoneyState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> showProgressBar(true)
                is BaseResult.Success -> {
                    showProgressBar(false)
                    val flag = result.data.flag ?: -1
                    if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
                        navigateToSuccess()
                    } else {
                        Toast.makeText(this, "Request failed", Toast.LENGTH_SHORT).show()
                    }
                }
                is BaseResult.Error -> {
                    showProgressBar(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun performMoneyTransfer() {
        val amount = binding.etPayAmount.text.toString().trim()

        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["recipientPhone"] = selectedPhone
        params["amount"] = amount
        params["note"] = noteText

        if (fromType == "send_credits") {
            viewModel.sendMoney(params)
        } else {
            viewModel.requestMoney(params)
        }
    }

    private fun navigateToSuccess() {
        val intent = Intent(this, MoneyTransferSuccessActivityNew::class.java)
        intent.putExtra("From", fromType)
        startActivity(intent)
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data != null) {
            when (requestCode) {
                200 -> {
                    selectedPhone = data.getStringExtra("phoneNumber") ?: ""
                    selectedName = data.getStringExtra("name") ?: ""
                    binding.txtContact.text = selectedPhone
                    binding.rrSecond.visibility = View.VISIBLE
                    Preferences.save(this, Preferences.CreditUserName, selectedName)
                    Preferences.save(this, Preferences.CreditUserNumber, selectedPhone)
                }
                101 -> {
                    noteText = data.getStringExtra("note") ?: ""
                    if (noteText.isNotEmpty()) {
                        binding.rrAddNotes.visibility = View.GONE
                        binding.noteText.visibility = View.VISIBLE
                        binding.rrViewNotes.visibility = View.VISIBLE
                        binding.etNotes.text = noteText
                    }
                }
            }
        }
    }

    private fun showProgressBar(show: Boolean) {
        binding.pdLoading.visibility = if (show) View.VISIBLE else View.GONE
        binding.buttonRecharge.visibility = if (show) View.GONE else View.VISIBLE
    }
}
