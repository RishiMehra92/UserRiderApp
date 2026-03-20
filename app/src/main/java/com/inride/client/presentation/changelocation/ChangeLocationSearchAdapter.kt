package com.inride.client.presentation.changelocation

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.composables.SavedPlaceItem

/**
 * Generic search results adapter for ChangeLocation screens.
 * Replaces old adapters (GoogleMapEditLocationAutocompleteAdapter,
 * GoogleMapChangeLocationAutocompleteAdapter, SelfSearchEditLocationAdapter)
 * that cast context to specific old activities.
 *
 * Uses ComposeView with SavedPlaceItem composable and callback lambdas.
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

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)

    fun updateList(newItems: List<SearchResultItem>?) {
        if (newItems != null) {
            items = newItems
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val composeView = ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // Show first part before comma as name
        val displayName = if (item.fullAddress.contains(",")) {
            item.fullAddress.split(",")[0]
        } else {
            item.fullAddress
        }

        holder.composeView.setContent {
            SavedPlaceItem(
                placeName = displayName,
                placeAddress = item.fullAddress,
                iconRes = R.drawable.ic_my_location,
                showDeleteButton = showSaveButton && onSaveClick != null,
                onItemClick = { onItemClick(item) },
                onDeleteClick = if (showSaveButton && onSaveClick != null) {
                    { onSaveClick?.invoke(item) }
                } else {
                    null
                }
            )
        }
    }

    override fun getItemCount(): Int = items.size
}
