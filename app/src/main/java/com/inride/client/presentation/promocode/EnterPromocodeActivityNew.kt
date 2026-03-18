package com.inride.client.presentation.promocode

import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityEnterCodeBinding
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint

/**
 * MVVM + Hilt replacement for EnterPromocodeActivity.
 * Old EnterPromocodeActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class EnterPromocodeActivityNew : BaseActivity() {

    private lateinit var binding: ActivityEnterCodeBinding
    private val viewModel: EnterPromocodeViewModel by viewModels()
    private var mReceiver: BroadcastReceiver? = null

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEnterCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mReceiver = MyReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        setupToolbar()
        setupPromoCodeField()
        setupApplyButton()
        observeViewModel()

        binding.etPromocode.requestFocus()
    }

    // ─────────────────────────────────────────────────────────────
    // UI SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupToolbar() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.promo_code)
        binding.toolBar.rrBackView.setOnClickListener {
            Utils.hideKeyboard(this)
            onBackPressed()
        }
    }

    private fun setupPromoCodeField() {
        binding.imgCross.setOnClickListener {
            binding.etPromocode.setText("")
        }

        binding.etPromocode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val promocode = binding.etPromocode.text.toString()
                if (promocode.isEmpty()) {
                    binding.tvWeSent.setText(R.string.please_enter_code)
                    binding.tvWeSent.setTextColor(Color.parseColor("#E00000"))
                    binding.relEmail.background =
                        ContextCompat.getDrawable(this@EnterPromocodeActivityNew, R.drawable.bg_edittext_border_color_red)
                } else {
                    binding.tvWeSent.setText(R.string.the_promocode_applied)
                    binding.tvWeSent.setTextColor(Color.parseColor("#818391"))
                }
            }

            override fun afterTextChanged(s: Editable?) {
                binding.imgCross.visibility =
                    if (s.toString().isEmpty()) View.GONE else View.VISIBLE
            }
        })

        binding.etPromocode.setOnFocusChangeListener { _, hasFocus ->
            binding.relEmail.background = ContextCompat.getDrawable(
                this,
                if (hasFocus) R.drawable.bg_edittext_border_color
                else R.drawable.bg_menu_item_color_f7_r
            )
        }
    }

    private fun setupApplyButton() {
        binding.btnVerify.setOnClickListener {
            val promocode = binding.etPromocode.text.toString()
            if (promocode.isEmpty()) {
                binding.tvWeSent.setText(R.string.please_enter_code)
                binding.tvWeSent.setTextColor(Color.parseColor("#E00000"))
                binding.relEmail.background =
                    ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
            } else {
                binding.relEmail.background =
                    ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
                callEnterPromoCode(promocode)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.promoCodeState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    handlePromoCodeResponse(result.data)
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    Toast.makeText(this, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ENTER PROMO CODE (mirrors old callEnterPromoCode)
    // ─────────────────────────────────────────────────────────────

    private fun callEnterPromoCode(promoCode: String) {
        val params = HashMap<String, String>().apply {
            put(Constants.KEY_ACCESS_TOKEN, Preferences.get(this@EnterPromocodeActivityNew, Preferences.ACCESS_TOKEN))
            put("code", promoCode)
            HomeUtil().putDefaultParams(this)
        }
        viewModel.enterCode(params)
    }

    private fun handlePromoCodeResponse(data: com.inride.client.domain.models.PromocodeResponse?) {
        if (data == null) return

        val flag = data.flag
        when {
            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                com.inride.client.core.util.Utils.logoutUser(this, this)
            }
            else -> {
                if (data.message == "referrals.code_unvalid") {
                    binding.tvWeSent.text = "Invalid Promo code"
                    binding.tvWeSent.setTextColor(Color.parseColor("#E00000"))
                    binding.relEmail.background =
                        ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                } else {
                    binding.tvWeSent.text = data.message
                    binding.tvWeSent.setTextColor(Color.parseColor("#818391"))
                }
                Utils.hideKeyboard(this)
            }
        }
    }
}
