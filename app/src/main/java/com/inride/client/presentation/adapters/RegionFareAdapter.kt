package com.inride.client.presentation.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.regionfare.RegionDetail
import com.inride.client.R

class RegionFareAdapter(
    private val context: Context,
    private val regionDetails: ArrayList<RegionDetail>
) : RecyclerView.Adapter<RegionFareAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvKey: TextView = view.findViewById(R.id.tvKey)
        val tvValue: TextView = view.findViewById(R.id.tvValue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bottom_region, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val regionDetail = regionDetails[position]
        holder.tvKey.text = regionDetail.key
        holder.tvValue.text = regionDetail.value
    }

    override fun getItemCount(): Int = regionDetails.size
}
