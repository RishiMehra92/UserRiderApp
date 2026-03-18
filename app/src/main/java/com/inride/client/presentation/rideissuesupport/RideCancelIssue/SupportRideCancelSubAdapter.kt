package com.inride.client.presentation.rideissuesupport.RideCancelIssue

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.ridehistory.RideSummaryModel._4

class SupportRideCancelSubAdapter(
    private var items: ArrayList<_4>?,
    private val activity: Activity,
    private val rowLayout: Int,
    private val callback: Callback
) : RecyclerView.Adapter<SupportRideCancelSubAdapter.ViewHolder>() {

    fun setResults(items: ArrayList<_4>?) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(rowLayout, parent, false)
        val layoutParams = RecyclerView.LayoutParams(
            RecyclerView.LayoutParams.MATCH_PARENT,
            RecyclerView.LayoutParams.WRAP_CONTENT
        )
        v.layoutParams = layoutParams
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items?.get(position) ?: return
        
        holder.textViewFaqItemName.text = item.items?.get(0)?.text ?: ""
        holder.root.setOnClickListener {
            callback.onClick(position, item)
        }

        if (position == itemCount - 1) {
            holder.imageViewSep.visibility = View.GONE
        } else {
            holder.imageViewSep.visibility = View.VISIBLE
        }
    }

    override fun getItemCount(): Int = items?.size ?: 0

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val root: RelativeLayout = itemView.findViewById(R.id.root)
        val textViewFaqItemName: TextView = itemView.findViewById(R.id.textViewFaqItemName)
        val imageViewSep: ImageView = itemView.findViewById(R.id.imageViewSep)
    }

    interface Callback {
        fun onClick(position: Int, supportFAq: _4)
    }
}
