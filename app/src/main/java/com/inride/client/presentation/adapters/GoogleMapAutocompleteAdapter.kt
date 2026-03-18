package com.inride.client.presentation.adapters

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import org.json.JSONObject
import java.util.ArrayList
import java.util.HashMap

import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.hometab.List
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.AddSavedPlaceActivity
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.data.remote.response.autocompleteResponse.Prediction
import com.inride.client.data.remote.response.placeDetail.PlaceDetailsResponse
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GoogleMapAutocompleteAdapter(
    private val context: Context,
    private var searchResults: ArrayList<Prediction?>,
    private val sourceType: String?
) : RecyclerView.Adapter<GoogleMapAutocompleteAdapter.GoggleAutoHolder>() {

    init {
        if (context !is Activity) {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    class GoggleAutoHolder(v: View) : RecyclerView.ViewHolder(v) {
        val textViewSearchName: TextView = v.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = v.findViewById(R.id.textViewSearchAddress)
        val imageViewType: ImageView = v.findViewById(R.id.imageViewType)
        val imgSaved: ImageView = v.findViewById(R.id.imgSaved)
        val imgSaveLocation: ImageView = v.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = v.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = v.findViewById(R.id.llDeleteAdd)
    }

    fun setList(searchResults: ArrayList<Prediction?>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoggleAutoHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_item_google_search, parent, false)
        return GoggleAutoHolder(v)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: GoggleAutoHolder, position: Int) {
        val prediction = searchResults[position] ?: return

        val description = prediction.description ?: ""
        if (description.contains(",")) {
            val splitAddress = description.split(",")
            holder.textViewSearchName.text = splitAddress[0]
        } else {
            holder.textViewSearchName.text = description
        }

        holder.textViewSearchAddress.text = description

        holder.llDeleteAdd.setOnClickListener {
            val i = Intent(context, AddPlaceActivityNew::class.java)
            i.putExtra("latitude", prediction.lat)
            i.putExtra("longitude", prediction.lng)
            i.putExtra("fulladdress", prediction.description)
            i.putExtra("googlePlaceId", prediction.placeId)
            context.startActivity(i)
        }

        holder.relative.setOnClickListener {
            Log.e("GoogleCLick", "Click")
            when (sourceType) {
                "source" -> {
                    Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${prediction.lat}")
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${prediction.lng}")

                    if (description.contains(",")) {
                        val splitAddress = description.split(",")
                        Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, splitAddress[0].length)
                        (context as HomeActivityNew).setSourceTextFromAdapter(splitAddress[0], sourceType ?: "")
                    } else {
                        Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, description.length)
                        (context as HomeActivityNew).setSourceTextFromAdapter(description, sourceType ?: "")
                    }
                }
                "destination" -> {
                    if (description.contains(",")) {
                        val splitAddress = description.split(",")
                        (context as HomeActivityNew).setSourceTextFromAdapter(splitAddress[0], sourceType ?: "")
                    } else {
                        (context as HomeActivityNew).setSourceTextFromAdapter(description, sourceType ?: "")
                    }
                }
            }

            if (searchResults.isNotEmpty()) {
                callGoogleMapAutoCompleteApi(prediction.placeId ?: "", prediction)
            }
        }

        holder.llDeleteAdd.visibility = if (sourceType == "savedLocation") View.GONE else View.VISIBLE
    }

    override fun getItemCount(): Int = searchResults.size

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun callGoogleMapAutoCompleteApi(placeApi: String, prediction: Prediction) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val googleMapKey = Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY)
            val apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.getGooglePlaceApi(placeApi, googleMapKey)

            resultCall.enqueue(object : Callback<JsonObject> {
                @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val mObj = JSONObject(response.body().toString())
                        val placeDetailsResponse = GsonBuilder().create()
                            .fromJson(mObj.toString(), PlaceDetailsResponse::class.java)

                        if (placeDetailsResponse.status == "OK" && placeDetailsResponse.result != null) {
                            val location = placeDetailsResponse.result.geometry.location
                            prediction.lat = location.lat
                            prediction.lng = location.lng
                            Utils.setRecentList(context, prediction)

                            when (sourceType) {
                                "savedLocation" -> {
                                    val i = Intent(context, AddPlaceActivityNew::class.java)
                                    i.putExtra("isSavedLocation", true)
                                    i.putExtra("latitude", location.lat)
                                    i.putExtra("longitude", location.lng)
                                    i.putExtra("fulladdress", prediction.description)
                                    i.putExtra("address_id", (context as AddSavedPlaceActivity).addressID)
                                    i.putExtra("address_type", (context as AddSavedPlaceActivity).addressType)
                                    (context as AddSavedPlaceActivity).startActivityForResult(i, 102)
                                }
                                "source" -> {
                                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${location.lat}")
                                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${location.lng}")
                                    Preferences.save(context, Preferences.KEY_SOURCE_NAME, prediction.description ?: "")
                                }
                                else -> {
                                    Log.e("sourceTypeShubham--", sourceType ?: "")
                                    Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${location.lat}")
                                    Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${location.lng}")
                                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME, prediction.description ?: "")
                                    (context as HomeActivityNew).openFindADriverScreen("GOOGLEMAPADAPTER")

                                    val params = HashMap<String, String>()
                                    params["instructions"] = prediction.description ?: ""
                                    params["address"] = prediction.description ?: ""
                                    params["latitude"] = "${location.lat}"
                                    params["longitude"] = "${location.lng}"
                                    params["type"] = "RECENT"
                                    params["access_token"] = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
                                    params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                                    params["google_place_id"] = placeApi

                                    HomeUtil().putDefaultParams(params)
                                    Log.i("callAddAddress-Prams", "" + JSONObject(params as Map<Any?, Any?>))
                                    callAddAddress(params)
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

    private fun callAddAddress(params: HashMap<String, String>) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.addSavedLocation(params)

            Log.e("SaveAddressApi", "" + JSONObject(params as Map<Any?, Any?>))
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            val mList = List()
                            mList.setFavorite(false)
                            mList.latitude = params["latitude"]?.toDouble() ?: 0.0
                            mList.longitude = params["longitude"]?.toDouble() ?: 0.0
                            mList.addressName = params["address"]
                            mList.addressDes = params["instructions"]
                            Utils.setSavedAddressOnLocalHomeTab(context, mList, "Recent")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
