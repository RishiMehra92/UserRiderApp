package com.inride.client.presentation.auth.verifyemail

import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.inride.client.LocaleHelper
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.activity.BaseActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityVerifyEmailBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of VerifyEmailActivity (MVVM + Hilt migration).
 * Replaces the old VerifyEmailActivity for migrated flow.
 * Old VerifyEmailActivity.java is NOT modified or deleted.
 *
 * Flow: AccountActivity → VerifyEmailActivityNew
 */
@AndroidEntryPoint
class VerifyEmailActivityNew : BaseActivity() {

    private val viewModel: VerifyEmailViewModel by viewModels()
    private lateinit var binding: ActivityVerifyEmailBinding

    private var currentMail = ""

    companion object {
        private const val TAG = "VerifyEmailNew"
        private const val OPERATOR_TOKEN = "249469694e7e17f335cf23e203dd64ba"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerifyEmailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setupClickListeners()
        setupTextWatcher()
        observeVerifyEmailState()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.your_email)

        val userEmail = Preferences.get(this, Preferences.USER_EMAIL) ?: ""
        if (userEmail.isNotEmpty()) {
            binding.etEmail.setText(userEmail)
            currentMail = userEmail

            val emailVerifyStatus = try {
                Preferences.get(this, Preferences.EmailVerify)?.toIntOrNull() ?: 0
            } catch (e: Exception) {
                0
            }

            if (emailVerifyStatus == 1) {
                binding.tvWeSent.visibility = View.GONE
                binding.llVerifiedMailView.visibility = View.VISIBLE
            } else {
                binding.tvWeSent.visibility = View.VISIBLE
                binding.llVerifiedMailView.visibility = View.GONE
            }
        }

        binding.etEmail.requestFocus()
    }

    // ─────────────────────────────────────────────────────────────
    // CLICK LISTENERS
    // ─────────────────────────────────────────────────────────────

    private fun setupClickListeners() {
        binding.toolBar.rrBackView.setOnClickListener {
            Utils.hideKeyboard(this)
            onBackPressed()
        }

        binding.imgCross.setOnClickListener {
            binding.etEmail.setText("")
        }

        binding.llVerifiedMailView.setOnClickListener {
            // No-op (mirrors old commented-out code)
        }

        binding.btnVerify.setOnClickListener {
            val mailId = binding.etEmail.text.toString()
            if (isValidEmail(mailId)) {
                sendVerifyEmail(mailId, "0")
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
            } else {
                binding.tvWeSent.setText(R.string.please_enter_valid_email_id)
                binding.tvdontReceived.visibility = View.GONE
                binding.tcSendAgain.visibility = View.GONE
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
            }
        }

        binding.tcSendAgain.setOnClickListener {
            val mailId = binding.etEmail.text.toString()
            if (isValidEmail(mailId)) {
                sendVerifyEmail(mailId, "1")
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
            } else {
                binding.tvWeSent.setText(R.string.please_enter_valid_email_id)
                binding.tvdontReceived.visibility = View.GONE
                binding.tcSendAgain.visibility = View.GONE
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // TEXT WATCHER (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun setupTextWatcher() {
        binding.etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (currentMail == s.toString()) {
                    val emailVerifyStatus = try {
                        Preferences.get(this@VerifyEmailActivityNew, Preferences.EmailVerify)?.toIntOrNull() ?: 0
                    } catch (e: Exception) {
                        0
                    }

                    if (emailVerifyStatus == 1) {
                        binding.llVerifiedMailView.visibility = View.VISIBLE
                        binding.btnVerify.visibility = View.GONE
                        binding.tvWeSent.visibility = View.GONE
                    } else {
                        binding.llVerifiedMailView.visibility = View.GONE
                        binding.btnVerify.visibility = View.GONE
                    }
                } else {
                    if (isValidEmail(s.toString())) {
                        binding.llVerifiedMailView.visibility = View.GONE
                        binding.btnVerify.visibility = View.VISIBLE
                        binding.tvWeSent.setText(R.string.verify_email_message)
                        binding.tvWeSent.visibility = View.VISIBLE
                        binding.tvdontReceived.visibility = View.GONE
                        binding.tcSendAgain.visibility = View.GONE
                        binding.relEmail.background = ContextCompat.getDrawable(
                            this@VerifyEmailActivityNew, R.drawable.bg_edittext_border_color
                        )
                    } else {
                        binding.llVerifiedMailView.visibility = View.GONE
                        binding.btnVerify.visibility = View.GONE
                        binding.tvWeSent.setText(R.string.please_enter_valid_email_id)
                        binding.tvWeSent.visibility = View.VISIBLE
                        binding.tvdontReceived.visibility = View.GONE
                        binding.tcSendAgain.visibility = View.GONE
                        binding.relEmail.background = ContextCompat.getDrawable(
                            this@VerifyEmailActivityNew, R.drawable.bg_edittext_border_color_red
                        )
                    }
                }
            }

            override fun afterTextChanged(s: Editable) {
                binding.imgCross.visibility = if (s.toString().isEmpty()) View.GONE else View.VISIBLE
            }
        })

        binding.etEmail.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
            } else {
                binding.relEmail.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // API CALL VIA VIEWMODEL
    // ─────────────────────────────────────────────────────────────

    private var pendingSendType = "0"

    private fun sendVerifyEmail(email: String, type: String) {
        if (!MyApplication.getInstance().isOnline) return

        pendingSendType = type
        binding.pdLoading.visibility = View.VISIBLE
        Utils.hideKeyboard(this)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val locale = LocaleHelper.getLanguage(MyApplication.getInstance())

        viewModel.sendVerifyEmail(accessToken, email, locale, OPERATOR_TOKEN)
    }

    private fun observeVerifyEmailState() {
        viewModel.verifyEmailState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Sending verification email...")
                }

                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE

                    val response = result.data
                    Log.i(TAG, "Verify response: flag=${response.flag}, message=${response.message}")

                    binding.tvWeSent.setText(R.string.verify_email_message_success)
                    binding.tvWeSent.visibility = View.VISIBLE
                    binding.llVerifiedMailView.visibility = View.GONE
                    binding.btnVerify.visibility = View.GONE
                    Preferences.save(this, Preferences.EmailVerify, "0")

                    binding.tvdontReceived.visibility = View.VISIBLE
                    binding.tcSendAgain.visibility = View.VISIBLE

                    // Show "A new email sent" toast for resend
                    if (pendingSendType == "1") {
                        if (binding.llNoRegionFound.visibility != View.VISIBLE) {
                            binding.llNoRegionFound.visibility = View.VISIBLE
                            binding.llNoRegionFound.postDelayed({
                                binding.llNoRegionFound.visibility = View.GONE
                            }, 3000)
                        }
                    }
                }

                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────────────────────

    private fun isValidEmail(target: CharSequence): Boolean {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches()
    }
}
