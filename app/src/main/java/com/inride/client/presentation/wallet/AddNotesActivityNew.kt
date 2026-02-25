package com.inride.client.presentation.wallet

import android.content.Intent
import android.os.Bundle
import com.inride.client.R
import com.inride.client.activity.BaseActivity
import com.inride.client.databinding.AdddNoteLayoutBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddNotesActivityNew : BaseActivity() {

    private lateinit var binding: AdddNoteLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AdddNoteLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolBar.tvToolbarTitle.text = getString(R.string.add_notes)
        binding.toolBar.rrBackView.setOnClickListener { finish() }

        binding.rrNext.setOnClickListener {
            val note = binding.editTextMessage.text.toString().trim()
            val resultIntent = Intent()
            resultIntent.putExtra("note", note)
            setResult(101, resultIntent)
            finish()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }
}
