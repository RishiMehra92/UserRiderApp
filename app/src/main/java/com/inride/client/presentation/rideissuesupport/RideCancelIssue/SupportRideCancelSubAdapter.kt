package com.inride.client.presentation.rideissuesupport.RideCancelIssue

import android.app.Activity
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.ridehistory.RideSummaryModel._4

class SupportRideCancelSubAdapter(
    private var items: ArrayList<_4>?,
    private val activity: Activity,
    private val rowLayout: Int,
    private val callback: Callback
) : RecyclerView.Adapter<SupportRideCancelSubAdapter.ComposeViewHolder>() {

    fun setResults(items: ArrayList<_4>?) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComposeViewHolder {
        val composeView = androidx.compose.ui.platform.ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return ComposeViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ComposeViewHolder, position: Int) {
        val item = items?.get(position) ?: return
        holder.composeView.setContent {
            com.inride.client.presentation.composables.SupportFaqItem(
                faqName = item.items?.get(0)?.text ?: "",
                showSeparator = position != itemCount - 1,
                onClick = { callback.onClick(position, item) }
            )
        }
    }

    override fun getItemCount(): Int = items?.size ?: 0

    class ComposeViewHolder(val composeView: androidx.compose.ui.platform.ComposeView) :
        RecyclerView.ViewHolder(composeView)

    interface Callback {
        fun onClick(position: Int, supportFAq: _4)
    }
}
