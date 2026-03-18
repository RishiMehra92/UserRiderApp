package com.inride.client.presentation.schedule

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.R

/**
 * NEW Kotlin adapter for self-server / on-premises search results in Schedule flow.
 * Old SelfSearchAutocompleteAdapter.java casts to HomeActivity and is NOT suitable
 * for schedule activities. This adapter uses a lambda callback instead.
 */
class SelfSearchScheduleAdapterNew(
    private var searchResults: ArrayList<SelfServerSearchModel>,
    private val sourceType: String,
    private val onItemSelected: (model: SelfServerSearchModel, displayName: String, sourceType: String) -> Unit
) : RecyclerView.Adapter<SelfSearchScheduleAdapterNew.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_item_saved_place, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = searchResults[position]
        val address = model.address_name ?: ""

        val displayName = if (address.contains(",")) {
            address.split(",")[0]
        } else {
            address
        }
        holder.textViewSearchName.text = displayName
        holder.textViewSearchAddress.text = address
        holder.llDeleteAdd.visibility = View.GONE

        holder.relative.setOnClickListener {
            onItemSelected(model, displayName, sourceType)
        }
    }

    override fun getItemCount(): Int = searchResults.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewSearchName: TextView = itemView.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = itemView.findViewById(R.id.textViewSearchAddress)
        val relative: RelativeLayout = itemView.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = itemView.findViewById(R.id.llDeleteAdd)
    }
}
