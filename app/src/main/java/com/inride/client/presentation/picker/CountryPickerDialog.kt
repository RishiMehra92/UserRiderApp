package com.inride.client.presentation.picker

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout

import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import java.util.Locale

import com.inride.client.R
import com.inride.client.core.util.Utils

class CountryPickerDialog : DialogFragment(), OnItemClickListener {

    private var dialogInteractionListener: CountryPickerDialogInteractionListener? = null
    private lateinit var searchEditText: EditText
    private lateinit var countriesRecyclerView: RecyclerView
    private lateinit var adapter: CountriesAdapter
    private lateinit var searchResults: MutableList<Country>
    private var listener: OnCountryPickerListener? = null
    private lateinit var llNoData: LinearLayout

    companion object {
        fun newInstance(): CountryPickerDialog = CountryPickerDialog()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.country_picker, null)
        dialog?.setTitle(R.string.country_picker_header)
        searchEditText = view.findViewById(R.id.country_code_picker_search)
        countriesRecyclerView = view.findViewById(R.id.countries_recycler_view)
        llNoData = view.findViewById(R.id.llNoData)
        setupRecyclerView()

        if (dialogInteractionListener?.canSearch() == false) {
            searchEditText.visibility = View.GONE
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(searchQuery: Editable) {
                search(searchQuery.toString())
            }
        })

        searchEditText.postDelayed({
            if (activity != null && view.isAttachedToWindow) {
                searchEditText.requestFocus()
                Utils.showKeyboard(requireActivity(), searchEditText)
            }
        }, 500)

        return view
    }

    override fun onItemClicked(country: Country) {
        listener?.let {
            it.onSelectCountry(country)
            dismiss()
        }
    }

    fun setCountryPickerListener(listener: OnCountryPickerListener?) {
        this.listener = listener
    }

    fun setDialogInteractionListener(dialogInteractionListener: CountryPickerDialogInteractionListener) {
        this.dialogInteractionListener = dialogInteractionListener
    }

    private fun search(searchQuery: String) {
        searchResults.clear()
        dialogInteractionListener?.getAllCountries()?.forEach { country ->
            if (country.name.lowercase(Locale.ENGLISH).contains(searchQuery.lowercase())) {
                searchResults.add(country)
            }
        }
        dialogInteractionListener?.sortCountries(searchResults)
        if (searchResults.isNotEmpty()) {
            llNoData.visibility = View.GONE
            countriesRecyclerView.visibility = View.VISIBLE
        } else {
            llNoData.visibility = View.VISIBLE
            countriesRecyclerView.visibility = View.GONE
        }
        adapter.notifyDataSetChanged()
    }

    private fun setupRecyclerView() {
        searchResults = (dialogInteractionListener?.getAllCountries()?.toMutableList() ?: mutableListOf())
        adapter = CountriesAdapter(requireActivity(), searchResults, this)
        countriesRecyclerView.setHasFixedSize(true)
        countriesRecyclerView.layoutManager = LinearLayoutManager(requireContext()).apply {
            orientation = LinearLayoutManager.VERTICAL
        }
        countriesRecyclerView.adapter = adapter
    }

    interface CountryPickerDialogInteractionListener {
        fun getAllCountries(): List<Country>
        fun sortCountries(searchResults: List<Country>)
        fun canSearch(): Boolean
    }
}
