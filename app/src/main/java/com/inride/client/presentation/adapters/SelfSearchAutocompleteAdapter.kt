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
import androidx.annotation.NonNull
import androidx.annotation.RequiresPermission
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.hometab.List
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.AddSavedPlaceActivity
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import org.json.JSONObject
import java.util.ArrayList
import java.util.HashMap
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SelfSearchAutocompleteAdapter(
    private val context: Context,
    private var searchResults: ArrayList<SelfServerSearchModel?>,
    private val sourceType: String?
) : RecyclerView.Adapter<SelfSearchAutocompleteAdapter.GoggleAutoHolder>() {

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

    fun setList(searchResults: ArrayList<SelfServerSearchModel?>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoggleAutoHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_item_google_search, parent, false)
        return GoggleAutoHolder(v)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: GoggleAutoHolder, position: Int) {
        val item = searchResults[position] ?: return
        val addressName = item.address_name

        if (addressName.contains(",")) {
            val splitAddress = addressName.split(",")
            holder.textViewSearchName.text = splitAddress[0]
        } else {
            holder.textViewSearchName.text = addressName
        }

        holder.textViewSearchAddress.text = addressName

        holder.llDeleteAdd.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val clicked = searchResults[pos] ?: return@setOnClickListener
            val i = Intent(context, AddPlaceActivityNew::class.java)
            i.putExtra("latitude", clicked.lat)
            i.putExtra("longitude", clicked.lon)
            i.putExtra("fulladdress", clicked.address_name)
            i.putExtra("googlePlaceId", "")
            context.startActivity(i)
        }

        holder.relative.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val clicked = searchResults[pos] ?: return@setOnClickListener
            Log.e("GoogleCLick", "Click")
            when (sourceType) {
                "source" -> {
                    Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${clicked.lat}")
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${clicked.lon}")

                    if (addressName.contains(",")) {
                        val splitAddress = addressName.split(",")
                        Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, splitAddress[0].length)
                        (context as HomeActivityNew).setSourceTextFromAdapter(splitAddress[0], sourceType ?: "")
                    } else {
                        Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, addressName.length)
                        (context as HomeActivityNew).setSourceTextFromAdapter(addressName, sourceType ?: "")
                    }
                }
                "destination" -> {
                    if (addressName.contains(",")) {
                        val splitAddress = addressName.split(",")
                        (context as HomeActivityNew).setSourceTextFromAdapter(splitAddress[0], sourceType ?: "")
                    } else {
                        (context as HomeActivityNew).setSourceTextFromAdapter(addressName, sourceType ?: "")
                    }
                }
            }

            if (searchResults.isNotEmpty()) {
                callGoogleMapAutoCompleteApi(clicked)
            }
        }

        holder.llDeleteAdd.visibility = if (sourceType == "savedLocation") View.GONE else View.VISIBLE
    }

    override fun getItemCount(): Int = searchResults.size

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun callGoogleMapAutoCompleteApi(prediction: SelfServerSearchModel) {
        try {
            Utils.setRecentListFromSelfServer(context, prediction)

            when (sourceType) {
                "savedLocation" -> {
                    val i = Intent(context, AddPlaceActivityNew::class.java)
                    i.putExtra("isSavedLocation", true)
                    i.putExtra("latitude", prediction.lat)
                    i.putExtra("longitude", prediction.lon)
                    i.putExtra("fulladdress", prediction.address_name)
                    i.putExtra("address_id", (context as AddSavedPlaceActivity).addressID)
                    i.putExtra("address_type", (context as AddSavedPlaceActivity).addressType)
                    (context as AddSavedPlaceActivity).startActivityForResult(i, 102)
                }
                "source" -> {
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${prediction.lat}")
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${prediction.lon}")
                    Preferences.save(context, Preferences.KEY_SOURCE_NAME, prediction.address_name ?: "")
                }
                else -> {
                     Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${prediction.lat}")
                    Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${prediction.lon}")
                    Preferences.save(context, Preferences.KEY_DESTINATION_NAME, prediction.address_name ?: "")
                    (context as HomeActivityNew).openFindADriverScreen("SELFSEARCH")

                    val params = HashMap<String, String>()
                    params["instructions"] = prediction.address_name ?: ""
                    params["address"] = prediction.address_name ?: ""
                    params["latitude"] = "${prediction.lat}"
                    params["longitude"] = "${prediction.lon}"
                    params["type"] = "RECENT"
                    params["access_token"] = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
                    params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
                    params["google_place_id"] = ""

                    HomeUtil().putDefaultParams(params)
                    Log.i("callAddAddress-Prams", "" + JSONObject(params as Map<Any?, Any?>))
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
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.addSavedLocation(params)

            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            val mList = List().apply {
                                isFavorite = false
                                latitude = params["latitude"]?.toDouble() ?: 0.0
                                longitude = params["longitude"]?.toDouble() ?: 0.0
                                addressName = params["address"]
                                addressDes = params["instructions"]
                            }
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
