package com.inride.client.presentation.adapters

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.util.ArrayList

import com.inride.client.presentation.account.SavedLocationActivity
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.savedlocation.SavedLocationActivityNew
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SavedLocationListAdapter(
    private val context: Context,
    private var searchResults: ArrayList<SavedAddress>
) : RecyclerView.Adapter<SavedLocationListAdapter.HomePlaceHolder>() {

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
        val relative: RelativeLayout = v.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = v.findViewById(R.id.llDeleteAdd)
    }

    fun setList(searchResults: ArrayList<SavedAddress>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_item_add_place, parent, false)
        return HomePlaceHolder(v)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val address = searchResults[position]

        holder.textViewSearchName.text = if (!address.addr.isNullOrEmpty()) address.addr else address.instr
        holder.textViewSearchAddress.text = address.instr

        holder.llDeleteAdd.setOnClickListener {
            deletePlace(position)
        }
    }

    override fun getItemCount(): Int = searchResults.size

    private fun deletePlace(pos: Int) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_delete_address)
        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))

        val btnBack: TextView = dialog.findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            dialog.dismiss()
        }

        val brnCancel: TextView = dialog.findViewById(R.id.brnCancel)
        brnCancel.setOnClickListener {
            dialog.dismiss()
            try {
                callDeleteAddress(searchResults[pos])
            } catch (e: Exception) {
                Log.i("exception logout", e.toString())
            }
        }

        dialog.show()
    }

    private fun callDeleteAddress(mRecentSearchModel: SavedAddress) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val currentLatitude = Preferences.get(context, Preferences.KEY_LATITUDE)
            val currentLongitude = Preferences.get(context, Preferences.KEY_LONGITUDE)
            val local = LocaleHelper.getLanguage(MyApplication.getInstance())

            val requestDeleteAddress = RequestDeleteAddress().apply {
                access_token = Preferences.get(context, Preferences.ACCESS_TOKEN)
                address_id = "${mRecentSearchModel.id}"
                operator_token = MyApplication.getInstance().getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                locale = local
                app_version = "${MyApplication.getInstance().appVersion()}"
                login_type = "0"
                device_type = "0"
                latitude = currentLatitude
                longitude = currentLongitude
            }

            Log.i("callAddAddress-Prams", "" + requestDeleteAddress.toString())
            val gson = Gson()
            val successResponsesa = gson.toJson(requestDeleteAddress)

            val resultCall = apiInterface.deleteAddress(requestDeleteAddress)
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val gson = Gson()
                        val successResponse = gson.toJson(response.body())

                        when {
                            response.code() == 200 -> {
                                com.inride.client.core.util.Utils.deleteSavedAddres(context, mRecentSearchModel.id ?: 0, "Saved")
                                (context as SavedLocationActivityNew).callFetchAddress()
                            }
                            response.code() == 401 || response.code() == 101 -> {
                                (context as SavedLocationActivityNew).logoutUser()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(context, context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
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
