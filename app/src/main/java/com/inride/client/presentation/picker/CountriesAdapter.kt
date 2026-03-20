package com.inride.client.presentation.picker

import android.content.Context
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.composables.CountryItem

class CountriesAdapter(
    private val context: Context,
    private val countries: List<Country>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<CountriesAdapter.ViewHolder>() {

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)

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
        holder.composeView.setContent {
            CountryItem(
                flagResId = if (country.flag != -1) country.flag else R.drawable.placeholder,
                countryName = country.name,
                countryCode = country.dialCode,
                onClick = { listener.onItemClicked(country) }
            )
        }
    }

    override fun getItemCount(): Int = countries.size
}
