package com.inride.client.presentation.picker

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.databinding.CountryPickerBinding
import java.util.Locale

/**
 * NEW Kotlin version of CountryPickerDialog (MVVM + Hilt migration).
 * Replaces the old CountryPickerDialog.java for migrated flow.
 * Old CountryPickerDialog.java is NOT modified or deleted.
 *
 * Uses ViewBinding and Kotlin idioms.
 * Reuses the existing country_picker.xml layout and Country.java model.
 */
class CountryPickerDialogNew : DialogFragment() {

    private var _binding: CountryPickerBinding? = null
    private val binding get() = _binding!!

    private var dialogInteractionListener: CountryPickerDialogInteractionListener? = null
    private var listener: OnCountryPickerListener? = null
    private val searchResults: MutableList<Country> = mutableListOf()
    private lateinit var adapter: CountriesAdapterNew

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CountryPickerBinding.inflate(inflater, container, false)
        dialog?.setTitle(R.string.country_picker_header)

        setupRecyclerView()
        setupSearch()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ─────────────────────────────────────────────────────────────
    // SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        val interactionListener = dialogInteractionListener ?: return

        searchResults.clear()
        searchResults.addAll(interactionListener.getAllCountries())

        adapter = CountriesAdapterNew(
            context = requireActivity(),
            countries = searchResults,
            onItemClick = { country ->
                listener?.onSelectCountry(country)
                dismiss()
            }
        )

        binding.countriesRecyclerView.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = this@CountryPickerDialogNew.adapter
        }
    }

    private fun setupSearch() {
        val interactionListener = dialogInteractionListener ?: return

        if (!interactionListener.canSearch()) {
            binding.countryCodePickerSearch.visibility = View.GONE
            return
        }

        binding.countryCodePickerSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(editable: Editable?) {
                search(editable?.toString() ?: "")
            }
        })

        // Request focus with slight delay (matches old behavior)
        binding.countryCodePickerSearch.postDelayed({
            if (activity != null && view != null) {
                binding.countryCodePickerSearch.requestFocus()
                Utils.showKeyboard(requireActivity(), binding.countryCodePickerSearch)
            }
        }, 500)
    }

    // ─────────────────────────────────────────────────────────────
    // SEARCH
    // ─────────────────────────────────────────────────────────────

    private fun search(query: String) {
        val interactionListener = dialogInteractionListener ?: return

        searchResults.clear()
        interactionListener.getAllCountries()
            .filter { it.name.lowercase(Locale.ENGLISH).contains(query.lowercase()) }
            .let { searchResults.addAll(it) }

        interactionListener.sortCountries(searchResults)

        if (searchResults.isNotEmpty()) {
            binding.llNoData.visibility = View.GONE
            binding.countriesRecyclerView.visibility = View.VISIBLE
        } else {
            binding.llNoData.visibility = View.VISIBLE
            binding.countriesRecyclerView.visibility = View.GONE
        }

        adapter.notifyDataSetChanged()
    }

    // ─────────────────────────────────────────────────────────────
    // SETTERS
    // ─────────────────────────────────────────────────────────────

    fun setCountryPickerListener(listener: OnCountryPickerListener) {
        this.listener = listener
    }

    fun setDialogInteractionListener(listener: CountryPickerDialogInteractionListener) {
        this.dialogInteractionListener = listener
    }

    // ─────────────────────────────────────────────────────────────
    // INTERFACE
    // ─────────────────────────────────────────────────────────────

    interface CountryPickerDialogInteractionListener {
        fun getAllCountries(): List<Country>
        fun sortCountries(countries: MutableList<Country>)
        fun canSearch(): Boolean
    }

    companion object {
        fun newInstance(): CountryPickerDialogNew = CountryPickerDialogNew()
    }
}
