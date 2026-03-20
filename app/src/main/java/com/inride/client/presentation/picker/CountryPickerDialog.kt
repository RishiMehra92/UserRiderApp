package com.inride.client.presentation.picker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.DialogFragment

import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

import java.util.Locale

import com.inride.client.R
import com.inride.client.presentation.composables.CountryItem

/**
 * Original Kotlin version of CountryPickerDialog.
 * Converted to use ComposeView and Compose UI instead of XML layout inflation.
 * Maintains compatibility with existing callback interfaces.
 */
class CountryPickerDialog : DialogFragment() {

    private var dialogInteractionListener: CountryPickerDialogInteractionListener? = null
    private var listener: OnCountryPickerListener? = null

    companion object {
        fun newInstance(): CountryPickerDialog = CountryPickerDialog()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        dialog?.setTitle(R.string.country_picker_header)

        val composeView = ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CountryPickerScreenCompose(
                    dialogInteractionListener = dialogInteractionListener,
                    onCountrySelected = { country ->
                        listener?.let {
                            it.onSelectCountry(country)
                            dismiss()
                        }
                    }
                )
            }
        }
        return composeView
    }

    fun setCountryPickerListener(listener: OnCountryPickerListener?) {
        this.listener = listener
    }

    fun setDialogInteractionListener(dialogInteractionListener: CountryPickerDialogInteractionListener) {
        this.dialogInteractionListener = dialogInteractionListener
    }

    // ─────────────────────────────────────────────────────────────
    // COMPOSE UI
    // ─────────────────────────────────────────────────────────────

    @Composable
    private fun CountryPickerScreenCompose(
        dialogInteractionListener: CountryPickerDialogInteractionListener?,
        onCountrySelected: (Country) -> Unit
    ) {
        val searchQuery = remember { mutableStateOf("") }
        val showNoData = remember { mutableStateOf(false) }

        val allCountries = dialogInteractionListener?.getAllCountries() ?: emptyList()
        val canSearch = dialogInteractionListener?.canSearch() ?: false

        val searchResults = if (searchQuery.value.isEmpty()) {
            allCountries.toMutableList()
        } else {
            allCountries.filter {
                it.name.lowercase(Locale.ENGLISH).contains(searchQuery.value.lowercase())
            }.toMutableList()
        }

        dialogInteractionListener?.sortCountries(searchResults)
        showNoData.value = searchResults.isEmpty()

        Column(
            modifier = Modifier
                .background(Color.White)
                .fillMaxWidth()
        ) {
            if (canSearch) {
                TextField(
                    value = searchQuery.value,
                    onValueChange = { searchQuery.value = it },
                    placeholder = { Text("Search countries...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                )
            }

            if (showNoData.value) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No countries found",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn {
                    items(searchResults) { country ->
                        country.loadFlagByCode(requireContext())
                        CountryItem(
                            flagResId = if (country.flag != -1) country.flag else R.drawable.placeholder,
                            countryName = country.name,
                            countryCode = country.dialCode,
                            onClick = { onCountrySelected(country) }
                        )
                    }
                }
            }
        }
    }

    interface CountryPickerDialogInteractionListener {
        fun getAllCountries(): List<Country>
        fun sortCountries(searchResults: List<Country>)
        fun canSearch(): Boolean
    }
}
