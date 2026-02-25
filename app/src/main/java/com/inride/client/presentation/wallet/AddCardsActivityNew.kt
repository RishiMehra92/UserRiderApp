package com.inride.client.presentation.wallet

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.databinding.AddCardLayoutBinding
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar

@AndroidEntryPoint
class AddCardsActivityNew : BaseActivity() {

    private lateinit var binding: AddCardLayoutBinding

    private var cardNumber = "0"
    private var cardMonth = "0"
    private var cardYear = "0"
    private var cardCVV = "0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AddCardLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolBar.tvToolbarTitle.text = getString(R.string.add_card)
        binding.toolBar.rrBackView.setOnClickListener { performBackPressed() }

        binding.imgExpInfo.setOnClickListener { showExpDateDialog() }
        binding.imgCvv.setOnClickListener { showCVVCode() }

        setupTextWatchers()

        binding.buttonPay.setOnClickListener {
            val month = cardMonth.toIntOrNull() ?: 0
            val year = cardYear.toIntOrNull() ?: 0
            val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString().substring(2).toInt()

            when {
                cardNumber == "0" || cardNumber.length != 16 ->
                    Toast.makeText(this, "Please enter valid card", Toast.LENGTH_SHORT).show()
                month > 12 || month == 0 ->
                    Toast.makeText(this, "Please enter valid month", Toast.LENGTH_SHORT).show()
                year < currentYear ->
                    Toast.makeText(this, "Please enter valid year", Toast.LENGTH_SHORT).show()
                cardCVV == "0" || cardCVV.length != 3 ->
                    Toast.makeText(this, "Please enter valid CVV", Toast.LENGTH_SHORT).show()
                else ->
                    Toast.makeText(this, "Done", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupTextWatchers() {
        binding.etCardNumber.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    cardNumber = s.toString()
                    val first = s[0].toString()
                    when (first) {
                        "4" -> binding.etCardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visa, 0)
                        "5" -> binding.etCardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_master, 0)
                        else -> binding.etCardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_debitcard, 0)
                    }
                } else {
                    cardNumber = "0"
                    binding.etCardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_debitcard, 0)
                }
            }
        })

        binding.etExpMonth.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    cardMonth = s.toString()
                    if (s.length == 2) binding.etExpYear.requestFocus()
                } else {
                    cardMonth = "0"
                }
            }
        })

        binding.etExpYear.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    cardYear = s.toString()
                    if (s.length == 2) binding.etCvv.requestFocus()
                } else {
                    cardYear = "0"
                    binding.etExpMonth.requestFocus()
                }
            }
        })

        binding.etCvv.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    cardCVV = s.toString()
                } else {
                    cardCVV = "0"
                    binding.etExpYear.requestFocus()
                }
            }
        })
    }

    private fun showExpDateDialog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.card_instruction_dialog)
        val buttonGotit = dialog.findViewById<TextView>(R.id.buttonGotit)
        dialog.show()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        buttonGotit?.setOnClickListener { dialog.dismiss() }
    }

    private fun showCVVCode() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.card_cvv_dialog)
        val buttonGotit = dialog.findViewById<TextView>(R.id.button_cvvGotit)
        dialog.show()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        buttonGotit?.setOnClickListener { dialog.dismiss() }
    }

    private fun performBackPressed() {
        finish()
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    override fun onBackPressed() {
        performBackPressed()
    }
}
