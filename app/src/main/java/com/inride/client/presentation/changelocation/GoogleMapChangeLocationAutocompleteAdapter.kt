package com.inride.client.presentation.changelocation

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivityNew
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList

class GoogleMapChangeLocationAutocompleteAdapter(
    private var context: Context,
    private var searchResults: ArrayList<Prediction>,
    private var sourceType: String
) : RecyclerView.Adapter<GoogleMapChangeLocationAutocompleteAdapter.HomePlaceHolder>() {

    init {
        if (context !is Activity) {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    class HomePlaceHolder(v: View) : RecyclerView.ViewHolder(v) {
        val textViewSearchName: TextView = v.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = v.findViewById(R.id.textViewSearchAddress)
        val imageViewType: ImageView = v.findViewById(R.id.imageViewType)
        val imgSaved: ImageView = v.findViewById(R.id.imgSaved)
        val imgSaveLocation: ImageView = v.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = v.findViewById(R.id.relative)
    }

    fun setList(searchResults: ArrayList<Prediction>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_item_saved_place, parent, false)
        return HomePlaceHolder(v)
    }

    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val prediction = searchResults[position]
        val description = prediction.description ?: ""

        if (description.contains(",")) {
            val splitAddress = description.split(",")
            holder.textViewSearchName.text = splitAddress[0]
        } else {
            holder.textViewSearchName.text = description
        }

        holder.textViewSearchAddress.text = description

        holder.imgSaveLocation.setOnClickListener {
            val intent = Intent(context, AddPlaceActivityNew::class.java)
            intent.putExtra("latitude", prediction.lat)
            intent.putExtra("longitude", prediction.lng)
            intent.putExtra("fulladdress", description)
            context.startActivity(intent)
        }

        holder.relative.setOnClickListener {
            val textToSet = if (description.contains(",")) {
                description.split(",")[0]
            } else {
                description
            }

            (context as? EditLocationSearchPickupPlaceActivityNew)?.setSourceTextFromAdapter(
                textToSet ?: "",
                sourceType
            )

            searchResults.takeIf { it.isNotEmpty() }?.let {
                callGoogleMapAutoCompleteApi(prediction.placeId ?: "", prediction)
            }
        }
    }

    override fun getItemCount(): Int = searchResults.size

    private fun callGoogleMapAutoCompleteApi(placeApi: String, prediction: Prediction) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val googleMapKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY) ?: return
            val apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface::class.java)

            apiInterface.getGooglePlaceApi(placeApi, googleMapKey)
                .enqueue(object : Callback<JsonObject> {
                    override fun onResponse(
                        call: Call<JsonObject>,
                        response: Response<JsonObject>
                    ) {
                        try {
                            val mObj = JSONObject(response.body().toString())
                            val placeDetailsResponse = GsonBuilder().create()
                                .fromJson(mObj.toString(), PlaceDetailsResponse::class.java)
                            if (placeDetailsResponse.status == "OK") {
                                placeDetailsResponse.result?.let { result ->
                                    val location = result.geometry.location
                                    prediction.lat = location.lat
                                    prediction.lng = location.lng
                                    Utils.setRecentList(context, prediction)

                                    if (sourceType == "source") {
                                        Preferences.save(
                                            context,
                                            Preferences.KEY_SOURCE_LAT,
                                            location.lat.toString()
                                        )
                                        Preferences.save(
                                            context,
                                            Preferences.KEY_SOURCE_LONG,
                                            location.lng.toString()
                                        )
                                        Preferences.save(
                                            context,
                                            Preferences.KEY_SOURCE_NAME,
                                            prediction.description ?: ""
                                        )

                                        (context as? EditLocationSearchPickupPlaceActivityNew)?.estimateFire(
                                            placeDetailsResponse,
                                            prediction.description ?: ""
                                        )
                                    } else {
                                        Preferences.save(
                                            context,
                                            Preferences.KEY_DESTINATION_LAT,
                                            location.lat.toString()
                                        )
                                        Preferences.save(
                                            context,
                                            Preferences.KEY_DESTINATION_LONG,
                                            location.lng.toString()
                                        )
                                        Preferences.save(
                                            context,
                                            Preferences.KEY_DESTINATION_NAME,
                                            prediction.description ?: ""
                                        )

                                        (context as? EditLocationSearchPickupPlaceActivityNew)?.estimateFire(
                                            placeDetailsResponse,
                                            prediction.description ?: ""
                                        )
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
