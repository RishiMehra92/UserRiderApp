package com.inride.client.presentation.picker

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView

import com.inride.client.R

class CountriesAdapter(
    private val context: Context,
    private val countries: List<Country>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<CountriesAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_country, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val country = countries[position]
        holder.countryNameText.text = country.name
        holder.countryCode.text = country.dialCode
        country.loadFlagByCode(context)
        if (country.flag != -1) {
            holder.countryFlagImageView.setImageResource(country.flag)
        }
        holder.rootView.setOnClickListener { listener.onItemClicked(country) }
    }

    override fun getItemCount(): Int = countries.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val countryFlagImageView: ImageView = itemView.findViewById(R.id.country_flag)
        val countryNameText: TextView = itemView.findViewById(R.id.country_title)
        val countryCode: TextView = itemView.findViewById(R.id.country_code)
        val rootView: RelativeLayout = itemView.findViewById(R.id.rootView)
    }
}
