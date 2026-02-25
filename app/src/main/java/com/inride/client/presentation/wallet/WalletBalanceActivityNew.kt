package com.inride.client.presentation.wallet

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.inride.client.HomeUtil
import com.inride.client.R
import com.inride.client.Utils.Utils
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityWalletBalanceBinding
import com.inride.client.retrofit.ApiResponseFlags
import com.google.gson.JsonObject
import com.inride.client.Wallet.AddCardModel
import com.inride.client.Wallet.CardItem
import com.inride.client.Wallet.CardItemDelete
import com.inride.client.Wallet.CardList
import com.inride.client.Wallet.model.StripeCardResponse
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletBalanceActivityNew : AppCompatActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private lateinit var binding: ActivityWalletBalanceBinding

    // Data
    private var currentWalletBalance: String = "0"
    private var currentPaymentPreference: Int = 1 // 1=cash, 2=wallet
    private var progressDialog: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBalanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeUI()
        setupListeners()
        observeViewModel()
        loadWalletData()
    }

    private fun initializeUI() {
        binding.txtWalletBalance.text = currentWalletBalance
        binding.swtWallet.isChecked = (currentPaymentPreference == 2)
    }

    private fun setupListeners() {
        binding.toolBar.rrBackView.setOnClickListener {
            finish()
        }

        binding.llRecharge.setOnClickListener {
            navigateTo(RechargeWalletActivityNew::class.java)
        }

        binding.llSendCredits.setOnClickListener {
            navigateTo(SendCreditActivityNew::class.java)
        }

        binding.txtViewTransaction.setOnClickListener {
            navigateTo(WalletTransactionActivityNew::class.java)
        }

        binding.llTransferHistory.setOnClickListener {
            navigateTo(TransferHistoryActivityNew::class.java)
        }

        binding.llWithdrawalHistory.setOnClickListener {
            navigateTo(PayoutHistoryActivityNew::class.java)
        }

        binding.llWithdrawalRequest.setOnClickListener {
            navigateTo(RequestPayoutActivityNew::class.java)
        }

        binding.llAddCard.setOnClickListener {
            navigateTo(AddCardsActivityNew::class.java)
        }

        binding.swtWallet.setOnCheckedChangeListener { _, isChecked ->
            val newPreference = if (isChecked) 2 else 1
            updatePaymentPreference(newPreference)
        }
    }

    private fun observeViewModel() {
        viewModel.walletBalanceState.observe(this, Observer { state ->
            when (state) {
                is BaseResult.Loading -> {
                    showProgressDialog()
                }
                is BaseResult.Success -> {
                    dismissProgressDialog()
                    handleWalletBalanceSuccess(state.data)
                }
                is BaseResult.Error -> {
                    dismissProgressDialog()
                    somethingWentWrongDialog(state.message ?: "Failed to fetch wallet balance")
                }
            }
        })

        viewModel.cardListState.observe(this, Observer { state ->
            when (state) {
                is BaseResult.Loading -> { }
                is BaseResult.Success -> {
                    handleCardListSuccess(state.data)
                }
                is BaseResult.Error -> { }
            }
        })

        viewModel.addCardsState.observe(this, Observer { state ->
            when (state) {
                is BaseResult.Loading -> {
                    showProgressDialog()
                }
                is BaseResult.Success -> {
                    dismissProgressDialog()
                    handleAddCardsSuccess(state.data)
                }
                is BaseResult.Error -> {
                    dismissProgressDialog()
                    somethingWentWrongDialog(state.message ?: "Failed to add card")
                }
            }
        })

        viewModel.deleteCardState.observe(this, Observer { state ->
            when (state) {
                is BaseResult.Loading -> {
                    showProgressDialog()
                }
                is BaseResult.Success -> {
                    dismissProgressDialog()
                    Toast.makeText(this, "Card deleted successfully", Toast.LENGTH_SHORT).show()
                    loadCardList()
                }
                is BaseResult.Error -> {
                    dismissProgressDialog()
                    somethingWentWrongDialog(state.message ?: "Failed to delete card")
                }
            }
        })

        viewModel.updatePaymentPrefState.observe(this, Observer { state ->
            when (state) {
                is BaseResult.Loading -> {
                    showProgressDialog()
                }
                is BaseResult.Success -> {
                    dismissProgressDialog()
                    handleUpdatePaymentPrefSuccess(state.data)
                }
                is BaseResult.Error -> {
                    dismissProgressDialog()
                    binding.swtWallet.isChecked = (currentPaymentPreference == 2)
                    somethingWentWrongDialog(state.message ?: "Failed to update payment preference")
                }
            }
        })
    }

    private fun loadWalletData() {
        loadWalletBalance()
        loadCardList()
    }

    private fun loadWalletBalance() {
        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        viewModel.fetchWalletBalance(params)
    }

    private fun loadCardList() {
        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        viewModel.getCardList(params)
    }

    private fun handleWalletBalanceSuccess(response: JsonObject) {
        try {
            val flag = response.get("flag").asInt
            if (flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal()) {
                val data = response.getAsJsonObject("data")
                val walletBalance = data.get("wallet_balance").asString
                currentWalletBalance = walletBalance
                val currency = Preferences.get(this, "currency_symbol") ?: "SR"
                binding.txtWalletBalance.text = walletBalance
                binding.txtCurrency.text = currency
            } else if (flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() ||
                       flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal()) {
                Utils.logoutUser(this, this)
            } else {
                somethingWentWrongDialog("Unable to fetch wallet balance")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            somethingWentWrongDialog("Error parsing wallet balance")
        }
    }

    private fun handleCardListSuccess(cardList: CardList) {
        try {
            // Process card list as needed
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleAddCardsSuccess(addCardModel: AddCardModel) {
        try {
            val htmlLink = addCardModel.htmlLink
            if (!htmlLink.isNullOrEmpty()) {
                val intent = Intent(this, WebViewAddCardActivityNew::class.java)
                intent.putExtra("htmlLink", htmlLink)
                startActivity(intent)
            } else {
                somethingWentWrongDialog("Failed to get card addition link")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            somethingWentWrongDialog("Error processing card addition")
        }
    }

    private fun handleUpdatePaymentPrefSuccess(response: JsonObject) {
        try {
            val flag = response.get("flag").asInt
            if (flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal()) {
                Toast.makeText(this, "Payment preference updated successfully", Toast.LENGTH_SHORT).show()
                loadWalletData()
            } else if (flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() ||
                       flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal()) {
                Utils.logoutUser(this, this)
            } else {
                somethingWentWrongDialog("Failed to update payment preference")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            somethingWentWrongDialog("Error updating payment preference")
        }
    }

    private fun updatePaymentPreference(preference: Int) {
        val params = mutableMapOf<String, String>()
        HomeUtil().putDefaultParams(params)
        params["payment_preference"] = preference.toString()
        currentPaymentPreference = preference
        viewModel.updatePaymentPreference(params)
    }

    private fun navigateTo(activity: Class<*>) {
        startActivity(Intent(this, activity))
    }

    private fun showProgressDialog() {
        if (progressDialog == null) {
            progressDialog = Dialog(this).apply {
                requestWindowFeature(Window.FEATURE_NO_TITLE)
                setContentView(R.layout.dialog_loading_box)
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                setCancelable(false)
                show()
            }
        }
    }

    private fun dismissProgressDialog() {
        progressDialog?.let { if (it.isShowing) it.dismiss() }
        progressDialog = null
    }

    private fun somethingWentWrongDialog(message: String) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_issue)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val tvMsg: TextView = dialog.findViewById(R.id.tvMsg11)
        val btnOk: TextView = dialog.findViewById(R.id.btnOk)
        val btnSendInvite: TextView = dialog.findViewById(R.id.btnSendinvite)

        tvMsg.text = message
        btnSendInvite.visibility = View.GONE
        btnOk.setOnClickListener { dialog.dismiss(); loadWalletData() }
        dialog.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1011) {
            loadWalletData()
        }
    }
}
