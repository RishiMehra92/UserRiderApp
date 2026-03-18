package com.inride.client.presentation.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.picker.Country

class CountryCodeAdapter(
    private val context: Context,
    private val locales: Array<Country>
) : RecyclerView.Adapter<CountryCodeAdapter.MyViewHolder>() {

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.textView)
        val tvCountryCode: TextView = view.findViewById(R.id.tvCountryCode)
        val imgFlag: ImageView = view.findViewById(R.id.imgFlag)
        val llCountryMaster: LinearLayout = view.findViewById(R.id.llCountryMaster)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_country, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val country = locales[position]
        holder.textView.text = country.name
        holder.tvCountryCode.text = country.dialCode
        holder.imgFlag.background = context.getDrawable(country.flag)

        holder.llCountryMaster.setOnClickListener { }
    }

    override fun getItemCount(): Int = locales.size
}
