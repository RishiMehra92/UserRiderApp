package com.inride.client.presentation.schedule

import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.presentation.composables.SavedPlaceItem

/**
 * NEW Kotlin version of GoogleMapScheduleAutocompleteAdapter.
 * Old GoogleMapScheduleAutocompleteAdapter.java is NOT modified or deleted.
 *
 * Uses ComposeView with SavedPlaceItem composable and lambda callbacks.
 */
class GoogleMapScheduleAutocompleteAdapterNew(
    private val context: Context,
    private var searchResults: ArrayList<Prediction>,
    private val sourceType: String,
    private val onItemSelected: (prediction: Prediction, displayName: String, sourceType: String) -> Unit
) : RecyclerView.Adapter<GoogleMapScheduleAutocompleteAdapterNew.ViewHolder>() {

    fun setList(results: ArrayList<Prediction>) {
        this.searchResults = results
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
        val prediction = searchResults[position]
        val description = prediction.description ?: ""

        // Display first part before comma as name
        val displayName = if (description.contains(",")) {
            description.split(",")[0]
        } else {
            description
        }

        holder.composeView.setContent {
            SavedPlaceItem(
                placeName = displayName,
                placeAddress = description,
                iconRes = R.drawable.ic_my_location,
                showDeleteButton = true,
                onItemClick = {
                    onItemSelected(prediction, displayName, sourceType)
                },
                onDeleteClick = {
                    val intent = Intent(context, AddPlaceActivityNew::class.java).apply {
                        putExtra("latitude", prediction.lat)
                        putExtra("longitude", prediction.lng)
                        putExtra("fulladdress", description)
                    }
                    context.startActivity(intent)
                }
            )
        }
    }

    override fun getItemCount(): Int = searchResults.size

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)
}
