package com.inride.client.presentation.schedule

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.R
import com.inride.client.presentation.composables.SavedPlaceItem

/**
 * NEW Kotlin adapter for self-server / on-premises search results in Schedule flow.
 * Old SelfSearchAutocompleteAdapter.java casts to HomeActivity and is NOT suitable
 * for schedule activities. Uses ComposeView with SavedPlaceItem composable.
 */
class SelfSearchScheduleAdapterNew(
    private var searchResults: ArrayList<SelfServerSearchModel>,
    private val sourceType: String,
    private val onItemSelected: (model: SelfServerSearchModel, displayName: String, sourceType: String) -> Unit
) : RecyclerView.Adapter<SelfSearchScheduleAdapterNew.ViewHolder>() {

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
        val model = searchResults[position]
        val address = model.address_name ?: ""

        val displayName = if (address.contains(",")) {
            address.split(",")[0]
        } else {
            address
        }

        holder.composeView.setContent {
            SavedPlaceItem(
                placeName = displayName,
                placeAddress = address,
                iconRes = R.drawable.ic_my_location,
                showDeleteButton = false,
                onItemClick = {
                    onItemSelected(model, displayName, sourceType)
                }
            )
        }
    }

    override fun getItemCount(): Int = searchResults.size

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)
}
