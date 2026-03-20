package com.inride.client.presentation.schedule

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import android.widget.Toast

import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject

import org.json.JSONObject

import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.composables.SavedPlaceItem
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class GoogleMapScheduleAutocompleteAdapter(
    private val context: Context,
    private var searchResults: ArrayList<Prediction>,
    private var sourceType: String = ""
) : RecyclerView.Adapter<GoogleMapScheduleAutocompleteAdapter.HomePlaceHolder>() {

    init {
        require(context is Activity) { "context passed is not of Activity type" }
    }

    fun setList(searchResults: ArrayList<Prediction>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    class HomePlaceHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val composeView = ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return HomePlaceHolder(composeView)
    }

    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val description = searchResults[position].description.orEmpty()
        val displayName = if (description.contains(",")) description.split(",")[0] else description

        holder.composeView.setContent {
            SavedPlaceItem(
                placeName = displayName,
                placeAddress = description,
                iconRes = R.drawable.ic_my_location,
                showDeleteButton = false,
                onItemClick = {
                    (context as ScheduleSearchPickupPlaceActivityNew).setSourceTextFromAdapter(displayName, sourceType)
                    callGoogleMapAutoCompleteApi(searchResults[position].placeId.orEmpty(), searchResults[position])
                },
                onDeleteClick = null
            )
        }
    }

    override fun getItemCount(): Int = searchResults.size

    private fun callGoogleMapAutoCompleteApi(placeApi: String, prediction: Prediction) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val googleMapKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY)
                val apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
                val resultCall = apiInterface.getGooglePlaceApi(placeApi, googleMapKey)

                resultCall.enqueue(object : Callback<JsonObject> {
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val placeDetailsResponse = GsonBuilder().create()
                                .fromJson(mObj.toString(), PlaceDetailsResponse::class.java)

                            if (placeDetailsResponse.status == "OK") {
                                placeDetailsResponse.result?.let { result ->
                                    val lat = result.geometry.location.lat
                                    val lng = result.geometry.location.lng
                                    prediction.lat = lat
                                    prediction.lng = lng
                                    Utils.setRecentList(context, prediction)

                                    if (sourceType == "source") {
                                        Preferences.save(context, Preferences.KEY_SOURCE_LAT, "$lat")
                                        Preferences.save(context, Preferences.KEY_SOURCE_LONG, "$lng")
                                        Preferences.save(context, Preferences.KEY_SOURCE_NAME, prediction.description.orEmpty())
                                        (context as ScheduleSearchPickupPlaceActivityNew).estimateFire(placeDetailsResponse)
                                    } else {
                                        Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "$lat")
                                        Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "$lng")
                                        Preferences.save(context, Preferences.KEY_DESTINATION_NAME, prediction.description.orEmpty())
                                        (context as ScheduleSearchPickupPlaceActivityNew).estimateFire(placeDetailsResponse)
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
