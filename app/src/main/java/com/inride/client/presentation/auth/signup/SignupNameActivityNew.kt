package com.inride.client.presentation.auth.signup

import android.app.Activity
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.analytics.FirebaseAnalytics
import com.inride.client.R
import com.inride.client.Utils.Utils
import com.inride.client.databinding.LayoutSignupNameBinding
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.Signup.Gender
import com.inride.client.activity.Signup.GenderDropdownAdapter
import com.inride.client.common.Preferences
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.auth.signup.SignupEmailActivityNew
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of SignupNameActivity (Hilt migration).
 * Replaces the old SignupNameActivity for migrated flow.
 * Old SignupNameActivity.java is NOT modified or deleted.
 *
 * This is a pure UI screen — no API calls, so no Repository or ViewModel needed.
 * Collects user name + gender, then navigates to SignupEmailActivityNew.
 *
 * Flow: OTPConfirmScreenNew → SignupNameActivityNew → SignupEmailActivityNew
 */
@AndroidEntryPoint
class SignupNameActivityNew : BaseActivity() {

    private lateinit var binding: LayoutSignupNameBinding
    private lateinit var analytics: FirebaseAnalytics

    private var selectedGenderPosition = 0
    private var phoneNumber = ""
    private var countryCode = ""

    companion object {
        private const val TAG = "SignupNameNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LayoutSignupNameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        analytics = FirebaseAnalytics.getInstance(this)

        phoneNumber = intent?.getStringExtra("phoneNumber") ?: ""
        countryCode = intent?.getStringExtra("countryCode") ?: ""

        initViews()
        setupGenderSpinner()
        setupTextWatchers()
        setupClickListeners()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.enter_your_info)

        // Pre-fill name from Google sign-in data (if available)
        val googleName = Preferences.get(this, ChooseLoginActivityNew.PREF_GOOGLE_NAME)
        if (!googleName.isNullOrEmpty()) {
            binding.etName.setText(googleName)
            binding.etName.setSelection(binding.etName.text!!.length)
        }

        binding.etName.requestFocus()
    }

    // ─────────────────────────────────────────────────────────────
    // GENDER SPINNER (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun setupGenderSpinner() {
        val genders = arrayListOf(
            Gender(0, getString(R.string.select_gender)),
            Gender(1, getString(R.string.male)),
            Gender(2, getString(R.string.female)),
            Gender(3, getString(R.string.prefer_not_say))
        )
        val adapter = GenderDropdownAdapter(this, R.layout.simple_spinner, genders, selectedGenderPosition)
        binding.spinnerGender.adapter = adapter
        binding.spinnerGender.setSelection(selectedGenderPosition, true)
        adapter.notifyDataSetChanged()

        binding.spinnerGender.setOnTouchListener { _, _ ->
            binding.rlGender.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
            false
        }

        binding.spinnerGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedGenderPosition = position
                binding.rlGender.background = ContextCompat.getDrawable(this@SignupNameActivityNew, R.drawable.bg_edittext_border_color)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // ─────────────────────────────────────────────────────────────
    // TEXT WATCHERS (mirrors old code exactly)
    // ─────────────────────────────────────────────────────────────

    private fun setupTextWatchers() {
        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (s.toString().isEmpty()) {
                    binding.imgCross.visibility = View.GONE
                } else {
                    binding.imgCross.visibility = View.VISIBLE
                    binding.relName.background = ContextCompat.getDrawable(this@SignupNameActivityNew, R.drawable.bg_edittext_border_color)
                }
            }
        })

        binding.etName.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.imgCross.visibility = View.VISIBLE
                binding.relName.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
                binding.rlGender.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            } else {
                binding.imgCross.visibility = View.GONE
                binding.relName.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CLICK LISTENERS
    // ─────────────────────────────────────────────────────────────

    private fun setupClickListeners() {
        binding.toolBar.rrBackView.setOnClickListener { finish() }

        binding.imgCross.setOnClickListener { binding.etName.setText("") }

        binding.btnContinue.setOnClickListener {
            try {
                val firstName = binding.etName.text.toString().trim()

                if (TextUtils.isEmpty(firstName)) {
                    binding.relName.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    return@setOnClickListener
                }

                if (binding.spinnerGender.selectedItemPosition == 0) {
                    binding.rlGender.background = ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                    return@setOnClickListener
                }

                Utils.hideSoftKeyboard(this, binding.etName)

                val intent = Intent(this, SignupEmailActivityNew::class.java).apply {
                    putExtra("fullname", binding.etName.text.toString().trim())
                    putExtra("phoneNumber", phoneNumber)
                    putExtra("countryCode", countryCode)
                    putExtra("gender", (binding.spinnerGender.selectedItem as Gender).type.toString())
                }
                startActivity(intent)

                // Firebase analytics: registration step 2
                val bundle = Bundle().apply {
                    putString("screen", "SignupName Screen")
                    putString("event", "Next Click")
                }
                analytics.logEvent("Customer_registration_step2", bundle)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // TOUCH DISPATCH (mirrors old code — dismiss keyboard on outside touch)
    // ─────────────────────────────────────────────────────────────

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        binding.rlGender.background = ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)

        if (ev.action == MotionEvent.ACTION_DOWN) {
            val view = currentFocus
            if (view is EditText) {
                val rect = Rect()
                view.getGlobalVisibleRect(rect)
                if (!rect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                    view.clearFocus()
                    val imm = getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(view.windowToken, 0)
                }
            }
        }

        return super.dispatchTouchEvent(ev)
    }
}
