package com.inride.client.presentation.schedule

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.R
 import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.data.remote.response.autocompleteResponse.Prediction

/**
 * NEW Kotlin version of GoogleMapScheduleAutocompleteAdapter.
 * Old GoogleMapScheduleAutocompleteAdapter.java is NOT modified or deleted.
 *
 * Uses lambda callbacks instead of casting to specific activity.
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
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_item_saved_place, parent, false)
        return ViewHolder(v)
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
        holder.textViewSearchName.text = displayName
        holder.textViewSearchAddress.text = description

        // Save location button
        holder.llDeleteAdd.setOnClickListener {
            val intent = Intent(context, AddPlaceActivityNew::class.java).apply {
                putExtra("latitude", prediction.lat)
                putExtra("longitude", prediction.lng)
                putExtra("fulladdress", description)
            }
            context.startActivity(intent)
        }

        // Item click — delegate to callback
        holder.relative.setOnClickListener {
            onItemSelected(prediction, displayName, sourceType)
        }
    }

    override fun getItemCount(): Int = searchResults.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewSearchName: TextView = itemView.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = itemView.findViewById(R.id.textViewSearchAddress)
        val imageViewType: ImageView = itemView.findViewById(R.id.imageViewType)
        val imgSaved: ImageView = itemView.findViewById(R.id.imgSaved)
        val imgSaveLocation: ImageView = itemView.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = itemView.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = itemView.findViewById(R.id.llDeleteAdd)
    }
}
