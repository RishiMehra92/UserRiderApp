package com.inride.client.presentation.picker

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.databinding.ItemCountryBinding

/**
 * NEW Kotlin version of CountriesAdapter (MVVM + Hilt migration).
 * Replaces the old CountriesAdapter.java for migrated flow.
 * Old CountriesAdapter.java is NOT modified or deleted.
 *
 * Uses ViewBinding and lambda callback instead of interface.
 * Reuses the existing Country.java model and item_country.xml layout.
 */
class CountriesAdapterNew(
    private val context: Context,
    private val countries: List<Country>,
    private val onItemClick: (Country) -> Unit
) : RecyclerView.Adapter<CountriesAdapterNew.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCountryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(countries[position])
    }

    override fun getItemCount(): Int = countries.size

    inner class ViewHolder(
        private val binding: ItemCountryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(country: Country) {
            binding.countryTitle.text = country.name
            binding.countryCode.text = country.dialCode

            country.loadFlagByCode(context)
            if (country.flag != -1) {
                binding.countryFlag.setImageResource(country.flag)
            }

            binding.rootView.setOnClickListener {
                onItemClick(country)
            }
        }
    }
}
