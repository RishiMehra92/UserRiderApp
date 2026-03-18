package com.inride.client.presentation.rideissuesupport

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.presentation.ridehistory.RideSummaryModel._4
import com.inride.client.core.base.BaseActivity
import com.inride.client.databinding.ActivityRideCancelIssueBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of RideCancelIssueActivity (MVVM + Hilt migration).
 * Old RideCancelIssueActivity.java is NOT modified or deleted.
 *
 * Displays cancel issue sub-selection list.
 */
@AndroidEntryPoint
class RideCancelIssueActivityNew : BaseActivity() {

    private lateinit var binding: ActivityRideCancelIssueBinding

    // Intent extras
    private var issueHeading = ""
    private var phone = ""
    private var engagementID = ""
    private var rideCancel = ""
    private var supportID = ""
    private var date = ""
    private var successResponse = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRideCancelIssueBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Extract intent extras
        issueHeading = intent.getStringExtra("Issue") ?: ""
        phone = intent.getStringExtra("phone") ?: ""
        engagementID = intent.getStringExtra("engagementID") ?: ""
        rideCancel = intent.getStringExtra("rideCancel") ?: ""
        supportID = intent.getStringExtra("supportID") ?: ""
        date = intent.getStringExtra("date") ?: ""
        successResponse = intent.getStringExtra("successResponse") ?: ""

        // Setup toolbar (layout uses <include> with id "toolBar")
        binding.toolBar.tvToolbarTitle.text = getString(R.string.support_main_title)
        binding.toolBar.imageViewBack.setOnClickListener { finish() }

        // Parse successResponse JSON to list of _4
        val listFromGson: ArrayList<_4> = try {
            Gson().fromJson(
                successResponse,
                object : TypeToken<ArrayList<_4>>() {}.type
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ArrayList()
        }

        // Setup RecyclerView
        binding.recyclerViewSupportFaq.apply {
            layoutManager = LinearLayoutManager(this@RideCancelIssueActivityNew)
            itemAnimator = DefaultItemAnimator()
            setHasFixedSize(false)

            val adapter = CancelSubFaqAdapter(listFromGson) { _, item ->
                handleItemClick(item)
            }
            this.adapter = adapter
        }
    }

    private fun handleItemClick(item: _4) {
        val intent = Intent(this, RideSuccessIssueSupportActivityNew::class.java).apply {
            putExtra("Issue", item.items?.get(0)?.text ?: "")
            putExtra("description", item.items?.get(0)?.items?.get(0)?.text ?: "")
            putExtra("engagementID", engagementID)
            putExtra("date", date)
            putExtra("supportID", item.items?.get(0)?.items?.get(0)?.supportId?.toString() ?: "")
        }
        startActivity(intent)
    }
}

// ─────────────────────────────────────────────────────────────
// CancelSubFaqAdapter — uses existing list_item_support_faq layout
// Replaces old SupportRideCancelSubAdapter.java with lambda callbacks
// Note: displays first sub-item text (item.items[0].text), matching original
// ─────────────────────────────────────────────────────────────

class CancelSubFaqAdapter(
    private val items: ArrayList<_4>,
    private val onItemClick: (Int, _4) -> Unit
) : RecyclerView.Adapter<CancelSubFaqAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_support_faq, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        // Original SupportRideCancelSubAdapter shows first sub-item's text
        holder.textViewFaqItemName.text = item.items?.get(0)?.text ?: ""
        holder.root.setOnClickListener {
            onItemClick(position, item)
        }

        // Hide separator on last item
        if (position == itemCount - 1) {
            holder.imageViewSep.visibility = View.GONE
        } else {
            holder.imageViewSep.visibility = View.VISIBLE
        }
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val root: RelativeLayout = itemView.findViewById(R.id.root)
        val textViewFaqItemName: TextView = itemView.findViewById(R.id.textViewFaqItemName)
        val imageViewSep: ImageView = itemView.findViewById(R.id.imageViewSep)
    }
}
