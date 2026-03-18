package com.inride.client.presentation.promotion

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.promotion.Pmodel.Cashbackey
import com.inride.client.R

class PromotionCashbackAdapter(
    private val listArrayList: ArrayList<Cashbackey>,
    private val mcContext: Context,
    private val font_color: String
) : RecyclerView.Adapter<PromotionCashbackAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.cashback_item, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listArrayList[position]
        holder.lblMaxPromo.text = item.key
        holder.tvMaxPromo.text = item.values

        if (font_color.isNotEmpty()) {
            try {
                val color = Color.parseColor(font_color)
                holder.lblMaxPromo.setTextColor(color)
                holder.tvMaxPromo.setTextColor(color)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun getItemCount(): Int = listArrayList.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val lblMaxPromo: TextView = itemView.findViewById(R.id.lblMaxPromo)
        val tvMaxPromo: TextView = itemView.findViewById(R.id.tvMaxPromo)
    }
}
