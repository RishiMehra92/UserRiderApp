package com.inride.client.presentation.changelocation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R

/**
 * Generic search results adapter for ChangeLocation screens.
 * Replaces old adapters (GoogleMapEditLocationAutocompleteAdapter,
 * GoogleMapChangeLocationAutocompleteAdapter, SelfSearchEditLocationAdapter)
 * that cast context to specific old activities.
 *
 * Uses callback lambdas instead of activity casting.
 * Old adapters remain UNTOUCHED.
 */
class ChangeLocationSearchAdapter(
    private var items: List<SearchResultItem> = emptyList(),
    private val onItemClick: (SearchResultItem) -> Unit,
    private val onSaveClick: ((SearchResultItem) -> Unit)? = null,
    private val showSaveButton: Boolean = true
) : RecyclerView.Adapter<ChangeLocationSearchAdapter.ViewHolder>() {

    /**
     * Unified data class representing a search result from any provider.
     */
    data class SearchResultItem(
        val name: String,
        val fullAddress: String,
        val latitude: String,
        val longitude: String,
        val placeId: String = "",
        val sourceProvider: String = "" // "GOOGLE", "ONPREMISES", "SELFSERVER"
    )

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textViewSearchName: TextView = view.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = view.findViewById(R.id.textViewSearchAddress)
        val imgSaveLocation: ImageView = view.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = view.findViewById(R.id.relative)
    }

    fun updateList(newItems: List<SearchResultItem>?) {
        if (newItems != null) {
            items = newItems
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_item_saved_place, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // Show first part before comma as name
        if (item.fullAddress.contains(",")) {
            holder.textViewSearchName.text = item.fullAddress.split(",")[0]
        } else {
            holder.textViewSearchName.text = item.fullAddress
        }
        holder.textViewSearchAddress.text = item.fullAddress

        // Save/bookmark button
        if (showSaveButton && onSaveClick != null) {
            holder.imgSaveLocation.visibility = View.VISIBLE
            holder.imgSaveLocation.setOnClickListener {
                onSaveClick.invoke(item)
            }
        } else {
            holder.imgSaveLocation.visibility = View.GONE
        }

        // Main item click
        holder.relative.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}
