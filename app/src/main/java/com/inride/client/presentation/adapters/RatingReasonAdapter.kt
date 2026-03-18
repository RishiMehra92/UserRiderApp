package com.inride.client.presentation.adapters

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.dialog.BottomSheetIssueDetailDialog
import com.inride.client.presentation.rating.RatingScreenActivityNew
import com.inride.client.data.remote.response.reasonModel.Iteam
import com.inride.client.data.remote.response.reasonModel.MoreReason
import com.squareup.picasso.Picasso

class RatingReasonAdapter(
    private val context: Context,
    private var searchResults: ArrayList<MoreReason>
) : RecyclerView.Adapter<RatingReasonAdapter.RatingReasonViewHolder>() {

    init {
        require(context is Activity) { "context passed is not of Activity type" }
    }

    fun setList(searchResults: ArrayList<MoreReason>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RatingReasonViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_feedback_reason, parent, false)
        return RatingReasonViewHolder(v)
    }

    override fun onBindViewHolder(holder: RatingReasonViewHolder, position: Int) {
        val feedbackReason = searchResults[position]
        holder.textViewFeedbackReason.text = feedbackReason.reasonText

        val selectedCount = countSelectedReason(feedbackReason)
        holder.tvSelectedCount.visibility = if (selectedCount == "0") View.GONE else View.VISIBLE
        holder.tvSelectedCount.text = selectedCount

        feedbackReason.icon?.takeIf { it.isNotEmpty() }?.let {
            Picasso.get()
                .load(it)
                .placeholder(R.drawable.ic_rating_vehicle_icon)
                .into(holder.imgIcon)
        } ?: run {
            Picasso.get()
                .load(R.drawable.ic_rating_vehicle_icon)
                .placeholder(R.drawable.ic_rating_vehicle_icon)
                .into(holder.imgIcon)
        }

        holder.frameClick.setOnClickListener {
            if (searchResults.isNotEmpty() && position < searchResults.size) {
                val bottomSheet = BottomSheetIssueDetailDialog.newInstance(
                    searchResults[position].iteam as? ArrayList<Iteam> ?: ArrayList(),
                    searchResults[position].reasonText
                )
                bottomSheet.isCancelable = true
                bottomSheet.show((context as RatingScreenActivityNew).mFragmentManager(), "ModalBottomSheet")

                bottomSheet.lifecycle.addObserver(LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_DESTROY) {
                        Log.e("dheeeeeeeee", "Dismiss")
                        notifyDataSetChanged()
                    }
                })
            }
        }
    }

    private fun countSelectedReason(moreReason: MoreReason): String {
        var cnt = 0
        moreReason.iteam?.let { items ->
            if (items.isNotEmpty()) {
                cnt = items.count { it.isChecked }
            }
        }
        return cnt.toString()
    }

    override fun getItemCount(): Int = searchResults.size

    inner class RatingReasonViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val textViewFeedbackReason: TextView = v.findViewById(R.id.textViewFeedbackReason)
        val frameClick: RelativeLayout = v.findViewById(R.id.frameClick)
        val imgIcon: ImageView = v.findViewById(R.id.imgIcon)
        val tvSelectedCount: TextView = v.findViewById(R.id.tvSelectedCount)
    }
}
