package com.inride.client.presentation.wallet

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.telephony.PhoneNumberFormattingTextWatcher
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ScrollView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.inride.client.HomeUtil
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.RechargeWalletLayoutBinding
import com.inride.client.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject

@AndroidEntryPoint
class RechargeWalletActivityNew : BaseActivity() {

    private val viewModel: WalletViewModel by viewModels()
    private lateinit var binding: RechargeWalletLayoutBinding

    private var isCardPay = true
    private var minRecharge = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = RechargeWalletLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolBar.tvToolbarTitle.text = getString(R.string.add_funds)
        binding.toolBar.rrBackView.setOnClickListener { finish() }

        binding.etPayAmount.requestFocus()
        binding.txtCurrency.text = Preferences.get(this, Preferences.CURRENCY)
        minRecharge = Preferences.getInt(this, Preferences.MIN_RECHARGE)

        setupCountryFlag()
        setupRadioButtons()
        setupAmountWatcher()
        setupPhoneWatcher()
        setupNextButton()
        observeViewModel()

        intent.getStringExtra("amountAdd")?.let { amountStr ->
            val mAmt = amountStr.toIntOrNull() ?: 0
            if (mAmt > minRecharge) {
                binding.etPayAmount.setText(amountStr)
            } else {
                binding.etPayAmount.setText("$minRecharge")
            }
        }
    }

    private fun setupCountryFlag() {
        val flag = Preferences.get(this, Preferences.COUNTRY_FLAG)
        if (!flag.isNullOrEmpty()) {
            try {
                val imageAsBytes = Base64.decode(flag.toByteArray(), Base64.DEFAULT)
                binding.ivFlag.setImageBitmap(BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.size))
            } catch (_: Exception) {}
        }
        binding.tvCountryCode.text = Preferences.get(this, Preferences.COUNTRY_CODE)
    }

    private fun setupRadioButtons() {
        if (isCardPay) {
            binding.imgCardPay.setImageResource(R.drawable.ic_selected_radio)
            binding.imgStcPay.setImageResource(R.drawable.ic_radio_button)
        } else {
            binding.imgStcPay.setImageResource(R.drawable.ic_selected_radio)
            binding.imgCardPay.setImageResource(R.drawable.ic_radio_button)
        }

        binding.rrCardPay.setOnClickListener {
            isCardPay = true
            binding.imgCardPay.setImageResource(R.drawable.ic_selected_radio)
            binding.imgStcPay.setImageResource(R.drawable.ic_radio_button)
            binding.rlPhoneNume.visibility = View.GONE
        }

        binding.rrStcPay.setOnClickListener {
            isCardPay = false
            binding.imgStcPay.setImageResource(R.drawable.ic_selected_radio)
            binding.imgCardPay.setImageResource(R.drawable.ic_radio_button)
            binding.rlPhoneNume.visibility = View.VISIBLE
            binding.editTextPhoneNumberNewStc.requestFocus()
            com.inride.client.common.Utils.showKeyboard(this, binding.editTextPhoneNumberNewStc)
            val mNumber = Preferences.get(this, Preferences.USER_MOBILE)
            binding.editTextPhoneNumberNewStc.setText(mNumber)
            binding.editTextPhoneNumberNewStc.setSelection(binding.editTextPhoneNumberNewStc.text.length)
        }

        binding.ivCancel.setOnClickListener {
            binding.editTextPhoneNumberNewStc.text.clear()
            binding.ivCancel.visibility = View.GONE
        }
    }

    private fun setupAmountWatcher() {
        binding.etPayAmount.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    val value = s.toString().toIntOrNull() ?: 0
                    if (value < minRecharge) {
                        binding.rrNext.isClickable = false
                        binding.rrNext.isEnabled = false
                        binding.rrNext.setBackgroundResource(R.drawable.button_light_capsule)
                        binding.tvErrorEnterAmount.visibility = View.VISIBLE
                        binding.tvErrorEnterAmount.text = "Invalid Amount, Please enter an amount equal to or above the minimum recharge value of $minRecharge ${Preferences.get(this@RechargeWalletActivityNew, Preferences.CURRENCY)}."
                    } else {
                        binding.rrNext.isClickable = true
                        binding.rrNext.isEnabled = true
                        binding.rrNext.setBackgroundResource(R.drawable.button_capsule)
                        binding.tvErrorEnterAmount.visibility = View.GONE
                    }
                } else {
                    binding.rrNext.isClickable = false
                    binding.rrNext.isEnabled = false
                    binding.rrNext.setBackgroundResource(R.drawable.button_light_capsule)
                    binding.tvErrorEnterAmount.visibility = View.GONE
                }
            }
        })
    }

    private fun setupPhoneWatcher() {
        binding.editTextPhoneNumberNewStc.addTextChangedListener(object : PhoneNumberFormattingTextWatcher() {
            override fun afterTextChanged(s: Editable?) {
                super.afterTextChanged(s)
                if (s != null && s.isNotEmpty()) {
                    binding.tvError.visibility = View.INVISIBLE
                    binding.rlPhoneNume.background = ContextCompat.getDrawable(this@RechargeWalletActivityNew, R.drawable.bg_edittext_border_color)
                    binding.ivCancel.visibility = View.VISIBLE
                } else {
                    binding.ivCancel.visibility = View.GONE
                }
            }
        })
    }

    private fun setupNextButton() {
        binding.rrNext.setOnClickListener {
            if (!isCardPay) {
                val mobNumber = binding.editTextPhoneNumberNewStc.text.toString()
                val phoneNumber = mobNumber.replace(Regex("[^0-9]"), "")

                when {
                    binding.etPayAmount.text.toString().isEmpty() || binding.etPayAmount.text.toString() == "0" -> {
                        binding.tvErrorEnterAmount.visibility = View.VISIBLE
                        binding.etPayAmount.requestFocus()
                        com.inride.client.common.Utils.showKeyboard(this, binding.etPayAmount)
                        binding.scrollviewPay.smoothScrollTo(binding.etPayAmount.scrollX, binding.etPayAmount.scrollY)
                    }
                    phoneNumber.isEmpty() -> {
                        binding.editTextPhoneNumberNewStc.requestFocus()
                        binding.tvError.visibility = View.VISIBLE
                        com.inride.client.common.Utils.showKeyboard(this, binding.editTextPhoneNumberNewStc)
                        binding.scrollviewPay.fullScroll(ScrollView.FOCUS_DOWN)
                        binding.rlPhoneNume.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    }
                    phoneNumber.length != 9 -> {
                        binding.editTextPhoneNumberNewStc.requestFocus()
                        binding.tvError.visibility = View.VISIBLE
                        com.inride.client.common.Utils.showKeyboard(this, binding.editTextPhoneNumberNewStc)
                        binding.scrollviewPay.fullScroll(ScrollView.FOCUS_DOWN)
                        binding.rlPhoneNume.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    }
                    else -> {
                        val onlyDigits = com.inride.client.Utils.Utils.checkIfOnlyDigits(phoneNumber)
                        if (onlyDigits) {
                            val formatted = com.inride.client.Utils.Utils.retrievePhoneNumberTenChars(
                                phoneNumber, Preferences.get(this, Preferences.COUNTRY_CODE)
                            )
                            if (com.inride.client.Utils.Utils.validPhoneNumber(formatted)) {
                                val fullPhone = Preferences.get(this, Preferences.COUNTRY_CODE) + formatted
                                val amount = binding.etPayAmount.text.toString()
                                callApiGetTransactionID(amount, fullPhone)
                            }
                        }
                    }
                }
            } else {
                if (binding.etPayAmount.text.toString().isEmpty() || binding.etPayAmount.text.toString() == "0") {
                    binding.tvErrorEnterAmount.visibility = View.VISIBLE
                    binding.etPayAmount.requestFocus()
                    com.inride.client.common.Utils.showKeyboard(this, binding.etPayAmount)
                    binding.scrollviewPay.smoothScrollTo(binding.etPayAmount.scrollX, binding.etPayAmount.scrollY)
                } else {
                    hideKeyboard(this)
                    val amount = binding.etPayAmount.text.toString()
                    val phoneNumber = Preferences.get(this, Preferences.USER_PHONE)
                    callApiGetTransactionID(amount, phoneNumber)
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.transactionIdState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                    binding.buttonRecharge.text = ""
                    binding.buttonRecharge.isEnabled = false
                    binding.buttonRecharge.isClickable = false
                }
                is BaseResult.Success -> {
                    try {
                        val jObj = JSONObject(result.data.toString())
                        if (jObj.getInt("flag") == 200) {
                            val mJSonObj = jObj.getJSONObject("data")
                            if (mJSonObj.has("tnx_id")) {
                                val tnxId = mJSonObj.getInt("tnx_id")
                                val intent = Intent(this, PayActivityNew::class.java)
                                intent.putExtra("isCard", isCardPay)
                                intent.putExtra("tnx_id", tnxId)
                                intent.putExtra("amount", binding.etPayAmount.text.toString())
                                intent.putExtra("mobile", binding.editTextPhoneNumberNewStc.text.toString().replace(Regex("[^0-9]"), ""))
                                startActivity(intent)
                                finish()
                            }
                        } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                            jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                        ) {
                            resetButton()
                            com.inride.client.Utils.Utils.logoutUser(this, this)
                        } else {
                            resetButton()
                            somethingWentWrongDialog()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        resetButton()
                    }
                }
                is BaseResult.Error -> {
                    resetButton()
                    somethingWentWrongDialog()
                }
            }
        }
    }

    private fun resetButton() {
        binding.pdLoading.visibility = View.GONE
        binding.buttonRecharge.text = getString(R.string.pay)
        binding.buttonRecharge.isEnabled = true
        binding.buttonRecharge.isClickable = true
    }

    private fun callApiGetTransactionID(amt: String, mob: String) {
        if (MyApplication.getInstance().isOnline) {
            val params = HashMap<String, String>()
            params["client_id"] = "EEBUOvQq7RRJBxJm"
            params["access_token"] = Preferences.get(this, Preferences.ACCESS_TOKEN)
            params["amount"] = amt
            params["paymentFor"] = "Testing"
            params["latitude"] = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            params["longitude"] = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
            HomeUtil().putDefaultParams(params)
            viewModel.getTransactionID(params)
        }
    }

    private fun hideKeyboard(activity: Activity) {
        val view = activity.currentFocus
        if (view != null) {
            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }
}
