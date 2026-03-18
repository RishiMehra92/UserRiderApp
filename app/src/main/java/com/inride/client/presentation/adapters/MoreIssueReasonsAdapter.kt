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
import com.inride.client.presentation.dialog.BottomSheetMoreIssueDialog
import com.inride.client.data.remote.response.reasonModel.MoreReason
import com.squareup.picasso.Picasso

class MoreIssueReasonsAdapter(
    private val context: Context,
    private val feedbackReasons: ArrayList<MoreReason>,
    private val bottomSheetMoreIssueDialog: BottomSheetMoreIssueDialog
) : RecyclerView.Adapter<MoreIssueReasonsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val convertView = LayoutInflater.from(parent.context).inflate(R.layout.list_item_more_issue, parent, false)
        return ViewHolder(convertView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val feedbackReason = feedbackReasons[position]
        holder.tvMoreIssueReason.text = feedbackReason.reasonText

        Picasso.get()
            .load(feedbackReason.icon)
            .placeholder(R.drawable.ic_fresh_item_placeholder)
            .into(holder.imgIcon)

        holder.llMoreIssueMaster.setOnClickListener {
            feedbackReason.iteam?.forEach { it.isChecked = false }
            bottomSheetMoreIssueDialog.dismiss()
        }
    }

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getItemCount(): Int = feedbackReasons.size

    inner class ViewHolder(convertView: View) : RecyclerView.ViewHolder(convertView) {
        val llMoreIssueMaster: LinearLayout = convertView.findViewById(R.id.llMoreIssueMaster)
        val tvMoreIssueReason: TextView = convertView.findViewById(R.id.tvMoreIssueReason)
        val imgIcon: ImageView = convertView.findViewById(R.id.imgIcon)
    }

    interface FeedbackReasonsListEventHandler {
        fun onLastItemSelected(selected: Boolean, name: String)
    }
}
