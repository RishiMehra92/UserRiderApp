package com.inride.client.presentation.changelocation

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
import com.inride.client.presentation.changelocation.ChangeDropLocationActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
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

    class GoggleAutoHolder(v: View) : RecyclerView.ViewHolder(v) {
        val textViewSearchName: TextView = v.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = v.findViewById(R.id.textViewSearchAddress)
        val imageViewType: ImageView = v.findViewById(R.id.imageViewType)
        val imgSaved: ImageView = v.findViewById(R.id.imgSaved)
        val imgSaveLocation: ImageView = v.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = v.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = v.findViewById(R.id.llDeleteAdd)
    }

    fun setList(searchResults: ArrayList<SelfServerSearchModel>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoggleAutoHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_item_google_search, parent, false)
        return GoggleAutoHolder(v)
    }

    override fun onBindViewHolder(holder: GoggleAutoHolder, position: Int) {
        val searchModel = searchResults[position]
        val addressName = searchModel.address_name

        if (addressName.contains(",")) {
            val splitAddress = addressName.split(",")
            holder.textViewSearchName.text = splitAddress[0]
        } else {
            holder.textViewSearchName.text = addressName
        }

        holder.textViewSearchAddress.text = addressName

        holder.llDeleteAdd.setOnClickListener {
            val intent = Intent(context, AddPlaceActivityNew::class.java)
            intent.putExtra("latitude", searchModel.lat)
            intent.putExtra("longitude", searchModel.lat)
            intent.putExtra("fulladdress", addressName)
            intent.putExtra("googlePlaceId", "")
            context.startActivity(intent)
        }

        holder.relative.setOnClickListener {
            (context as? ChangeDropLocationActivityNew)?.setSourceTextFromAdapter(addressName, sourceType)

            searchResults.takeIf { it.isNotEmpty() }?.let {
                (context as? ChangeDropLocationActivityNew)?.estimateFire(
                    searchModel.lat,
                    searchModel.lon,
                    addressName
                )
            }
        }

        holder.llDeleteAdd.visibility = if (sourceType == "savedLocation") View.GONE else View.VISIBLE
    }

    override fun getItemCount(): Int = searchResults.size

    private fun callGoogleMapAutoCompleteApi(prediction: SelfServerSearchModel) {
        try {
            when (sourceType) {
                "savedLocation" -> {
                    val intent = Intent(context, AddPlaceActivityNew::class.java)
                    intent.putExtra("isSavedLocation", true)
                    intent.putExtra("latitude", prediction.lat)
                    intent.putExtra("longitude", prediction.lon)
                    intent.putExtra("fulladdress", prediction.address_name)
                    intent.putExtra("address_id", (context as? AddSavedPlaceActivity)?.getAddressID())
                    intent.putExtra("address_type", (context as? AddSavedPlaceActivity)?.getAddressType())
                    (context as? AddSavedPlaceActivity)?.startActivityForResult(intent, 102)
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
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            apiInterface.addSavedLocation(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        if (response.code() == 200) {
                            val mList = List().apply {
                                setFavorite(false)
                                setLatitude(params["latitude"]?.toDoubleOrNull() ?: 0.0)
                                setLongitude(params["longitude"]?.toDoubleOrNull() ?: 0.0)
                                setAddressName(params["address"] ?: "")
                                setAddressDes(params["instructions"] ?: "")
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
