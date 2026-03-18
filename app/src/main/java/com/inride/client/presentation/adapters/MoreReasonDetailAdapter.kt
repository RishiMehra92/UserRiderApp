package com.inride.client.presentation.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.dialog.BottomSheetIssueDetailDialog
import com.inride.client.data.remote.response.reasonModel.Iteam

class MoreReasonDetailAdapter(
    private val context: Context,
    private val feedbackReasons: ArrayList<Iteam>,
    private val btnDone: TextView,
    private val btn_nonSelect: TextView
) : RecyclerView.Adapter<MoreReasonDetailAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val convertView = LayoutInflater.from(parent.context).inflate(R.layout.list_item_feedback_reason, parent, false)
        return ViewHolder(convertView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val feedbackReason = feedbackReasons[position]
        holder.textViewFeedbackReason.text = feedbackReason.reasonText

        if (feedbackReason.isChecked) {
            holder.textViewFeedbackReason.setBackgroundResource(R.drawable.button_capsule)
            holder.textViewFeedbackReason.setTextColor(context.getResources().getColor(R.color.white))
        } else {
            holder.textViewFeedbackReason.setBackgroundResource(R.drawable.capsule_white_stroke)
            holder.textViewFeedbackReason.setTextColor(context.getResources().getColor(R.color.text_color))
        }

        holder.textViewFeedbackReason.setOnClickListener {
            try {
                feedbackReason.isChecked = !feedbackReason.isChecked
                notifyDataSetChanged()
                BottomSheetIssueDetailDialog().showButton(btnDone, btn_nonSelect, feedbackReasons)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getSelectedReasons(): String {
        return feedbackReasons
            .filter { it.isChecked }
            .joinToString(",") { it.reasonText }
    }

    fun isLastSelected(): Boolean {
        return feedbackReasons.lastOrNull()?.isChecked ?: false
    }

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getItemCount(): Int = feedbackReasons.size

    inner class ViewHolder(convertView: View) : RecyclerView.ViewHolder(convertView) {
        val relative: LinearLayout = convertView.findViewById(R.id.textViewFeedbackReason)
        val textViewFeedbackReason: TextView = convertView.findViewById(R.id.textViewFeedbackReason)
    }

    interface FeedbackReasonsListEventHandler {
        fun onLastItemSelected(selected: Boolean, name: String)
    }
}
