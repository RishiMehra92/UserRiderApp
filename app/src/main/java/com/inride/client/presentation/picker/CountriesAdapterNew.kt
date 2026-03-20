package com.inride.client.presentation.picker

import android.content.Context
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.composables.CountryItem

/**
 * NEW Kotlin version of CountriesAdapter (MVVM + Hilt migration).
 * Replaces the old CountriesAdapter.java for migrated flow.
 * Old CountriesAdapter.java is NOT modified or deleted.
 *
 * Uses ComposeView with CountryItem composable.
 */
class CountriesAdapterNew(
    private val context: Context,
    private val countries: List<Country>,
    private val onItemClick: (Country) -> Unit
) : RecyclerView.Adapter<CountriesAdapterNew.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val composeView = ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val country = countries[position]
        country.loadFlagByCode(context)
        val flagRes = if (country.flag != -1) country.flag else android.R.drawable.ic_menu_gallery

        holder.composeView.setContent {
            CountryItem(
                flagResId = flagRes,
                countryName = country.name,
                countryCode = country.dialCode,
                onClick = { onItemClick(country) }
            )
        }
    }

    override fun getItemCount(): Int = countries.size

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)
}
