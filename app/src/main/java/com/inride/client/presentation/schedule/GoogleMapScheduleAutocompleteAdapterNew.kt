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
                    val params = HashMap<String, String>().apply {
                        put("google_place_id", prediction.placeId ?: "google_place_id")
                        put("address", displayName)
                        put("instructions", description)
                        put("latitude", prediction.lat.toString())
                        put("longitude", prediction.lng.toString())
                        put("type", "SAVED")
                        put("access_token", com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.ACCESS_TOKEN) ?: "")
                        com.inride.client.core.util.HomeUtil().putDefaultParams(this)
                    }
                    com.inride.client.core.util.Utils.saveAddress(context, params)
                }
            )
        }
    }


    override fun getItemCount(): Int = searchResults.size

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)
}
