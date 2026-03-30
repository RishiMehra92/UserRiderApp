package com.inride.client.presentation.changelocation

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.hometab.List
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.SaveLocationActivityNew
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.changelocation.ChangeDropLocationActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.composables.GoogleSearchPlaceItem
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.ArrayList
import java.util.HashMap

class SelfSearchEditLocationAdapter(
    private var context: Context,
    private var searchResults: ArrayList<SelfServerSearchModel>,
    private var sourceType: String
) : RecyclerView.Adapter<SelfSearchEditLocationAdapter.GoggleAutoHolder>() {

    init {
        if (context !is Activity) {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    class GoggleAutoHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)

    fun setList(searchResults: ArrayList<SelfServerSearchModel>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoggleAutoHolder {
        val composeView = ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return GoggleAutoHolder(composeView)
    }

    override fun onBindViewHolder(holder: GoggleAutoHolder, position: Int) {
        val searchModel = searchResults[position]
        val addressName = searchModel.address_name

        val displayName = if (addressName.contains(",")) {
            addressName.split(",")[0]
        } else {
            addressName
        }

        val showSaveButton = sourceType != "savedLocation"

        holder.composeView.setContent {
            GoogleSearchPlaceItem(
                placeName = displayName,
                placeAddress = addressName,
                iconRes = R.drawable.search,
                showSaveButton = showSaveButton,
                onItemClick = {
                    (context as? ChangeDropLocationActivityNew)?.setSourceTextFromAdapter(addressName, sourceType)

                    searchResults.takeIf { it.isNotEmpty() }?.let {
                        (context as? ChangeDropLocationActivityNew)?.estimateFire(
                            searchModel.lat,
                            searchModel.lon,
                            addressName
                        )
                    }
                },
                onSaveClick = {
                    val params = HashMap<String, String>().apply {
                        put("google_place_id", "")
                        put("address", if (addressName.contains(",")) addressName.split(",")[0] else addressName)
                        put("instructions", addressName)
                        put("latitude", searchModel.lat.toString())
                        put("longitude", searchModel.lon.toString())
                        put("type", "SAVED")
                        put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN) ?: "")
                        HomeUtil().putDefaultParams(this)
                    }
                    callAddAddress(params)
                }
            )
        }
    }


    override fun getItemCount(): Int = searchResults.size

    private fun callGoogleMapAutoCompleteApi(prediction: SelfServerSearchModel) {
        try {
            when (sourceType) {
                "savedLocation" -> {
                    val params = HashMap<String, String>().apply {
                        put("google_place_id", "")
                        put("address", if (prediction.address_name.contains(",")) prediction.address_name.split(",")[0] else prediction.address_name)
                        put("instructions", prediction.address_name)
                        put("latitude", prediction.lat.toString())
                        put("longitude", prediction.lon.toString())
                        put("type", "SAVED")
                        put("address_id", (context as? SaveLocationActivityNew)?.addressID?.toString() ?: "")
                        put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN) ?: "")
                        HomeUtil().putDefaultParams(this)
                    }
                    Utils.saveAddress(context, params) {
                        (context as? SaveLocationActivityNew)?.setResult(Activity.RESULT_OK)
                        (context as? SaveLocationActivityNew)?.finish()
                    }
                }

                "source" -> {
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, prediction.lat.toString())
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, prediction.lon.toString())
                    Preferences.save(context, Preferences.KEY_SOURCE_NAME, prediction.address_name)
                }
                else -> {
                    Log.e("sourceTypeShubham--", sourceType)
                    Preferences.save(context, Preferences.KEY_DESTINATION_LAT, prediction.lat.toString())
                    Preferences.save(context, Preferences.KEY_DESTINATION_LONG, prediction.lon.toString())
                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME, prediction.address_name)

                    (context as? HomeActivityNew)?.openFindADriverScreen("SELFSEARCHEDIT")

                    val params = HashMap<String, String>().apply {
                        put("instructions", prediction.address_name)
                        put("address", prediction.address_name)
                        put("latitude", prediction.lat.toString())
                        put("longitude", prediction.lon.toString())
                        put("type", "RECENT")
                        put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN) ?: "")
                        put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                        put("google_place_id", "")
                    }

                    HomeUtil().putDefaultParams(params)
                    Log.i("callAddAddress-Prams", JSONObject(params as Map<Any?, Any?>).toString())

                    callAddAddress(params)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callAddAddress(params: HashMap<String, String>) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            apiInterface.addSavedLocation(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            val mList = List().apply {
                                isFavorite = false
                                latitude = params["latitude"]?.toDoubleOrNull() ?: 0.0
                                longitude = params["longitude"]?.toDoubleOrNull() ?: 0.0
                                addressName = params["address"] ?: ""
                                addressDes = params["instructions"] ?: ""
                            }
                            Utils.setSavedAddressOnLocalHomeTab(context, mList, "Recent")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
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
