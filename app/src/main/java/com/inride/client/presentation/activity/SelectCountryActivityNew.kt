package com.inride.client.presentation.activity

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.adapters.ComposeAdapterHelper
import com.mukesh.countrypicker.Country
import java.util.ArrayList

class SelectCountryActivityNew : ComponentActivity() {

    private lateinit var editTextCountry: EditText
    private lateinit var ivCancel: ImageView
    private lateinit var recyclerView: RecyclerView
    private lateinit var rr_backView: RelativeLayout
    private lateinit var tvToolbarTitle: android.widget.TextView

    private var countries: List<Country> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_country)

        editTextCountry = findViewById(R.id.editTextCountry)
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)
        ivCancel = findViewById(R.id.iv_cancel)
        rr_backView = findViewById(R.id.rr_backView)
        recyclerView = findViewById(R.id.recyclerView)

        tvToolbarTitle.text = getString(R.string.select_forur_a_country)

        rr_backView.setOnClickListener {
            finish()
        }

        countries = Country.getAllCountries()

        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        ComposeAdapterHelper.setupCustomCountryAdapter(recyclerView, this, countries, this)

        editTextCountry.requestFocus()

        ivCancel.setOnClickListener {
            editTextCountry.text.clear()
            ivCancel.visibility = View.GONE
        }

        editTextCountry.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}

            override fun afterTextChanged(editable: Editable) {
                if (editable.length > 0) {
                    ivCancel.visibility = View.VISIBLE
                } else {
                    ivCancel.visibility = View.GONE
                }
                filter(editable.toString())
            }
        })
    }

    private fun filter(text: String) {
        val filteredList = ArrayList<Country>()
        for (country in countries) {
            if (country.name.toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(country)
            }
        }
        ComposeAdapterHelper.updateCustomCountryAdapter(recyclerView, this, filteredList, this)
    }
}
