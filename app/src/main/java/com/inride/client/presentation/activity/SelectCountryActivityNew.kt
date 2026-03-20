package com.inride.client.presentation.activity

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.adapters.ComposeAdapterHelper
import com.inride.client.presentation.composables.SelectCountryScreen
import com.mukesh.countrypicker.Country
import java.util.ArrayList

class SelectCountryActivityNew : ComponentActivity() {

    private var countries: List<Country> = ArrayList()
    private var searchQuery by mutableStateOf("")
    private var filteredList: List<Country> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        countries = Country.getAllCountries()
        filteredList = countries

        androidx.compose.ui.platform.ComposeView(this).apply {
            setContent {
                SelectCountryScreen(
                    searchQuery = searchQuery,
                    onSearchChange = { newQuery ->
                        searchQuery = newQuery
                        filter(newQuery)
                    },
                    onBackClick = {
                        finish()
                    },
                    onClearClick = {
                        searchQuery = ""
                        filteredList = countries
                    },
                    listContent = {
                        CountryRecyclerView(filteredList)
                    }
                )
            }
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }.also { setContentView(it) }
    }

    @Composable
    private fun CountryRecyclerView(countryList: List<Country>) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { context ->
                    RecyclerView(context).apply {
                        setHasFixedSize(true)
                        layoutManager = LinearLayoutManager(context)
                        ComposeAdapterHelper.setupCustomCountryAdapter(
                            this,
                            context,
                            countryList,
                            this@SelectCountryActivityNew
                        )
                    }
                },
                update = { recyclerView ->
                    ComposeAdapterHelper.updateCustomCountryAdapter(
                        recyclerView,
                        this@SelectCountryActivityNew,
                        countryList,
                        this@SelectCountryActivityNew
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    private fun filter(text: String) {
        filteredList = if (text.isEmpty()) {
            countries
        } else {
            val filteredList = ArrayList<Country>()
            for (country in countries) {
                if (country.name.lowercase().contains(text.lowercase())) {
                    filteredList.add(country)
                }
            }
            filteredList
        }
    }
}
