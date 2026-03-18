package com.inride.client.presentation.adapters

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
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
import java.util.ArrayList

import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SavedPlaceAdapter(
    private val context: Context,
    private var searchResults: ArrayList<SavedAddress>
) : RecyclerView.Adapter<SavedPlaceAdapter.HomePlaceHolder>() {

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

    fun setList(searchResults: ArrayList<SavedAddress>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_item_saved_place, parent, false)
        return HomePlaceHolder(v)
    }

    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val address = searchResults[position]

        holder.textViewSearchName.text = if (!address.addr.isNullOrEmpty()) address.addr else address.instr
        holder.textViewSearchAddress.text = address.instr

        holder.imgSaveLocation.setImageResource(R.drawable.ic_new_saved_selected_location)
        holder.imageViewType.setImageResource(R.drawable.ic_saved_location_black)

        holder.imgSaveLocation.setOnClickListener {
            deletePlace(position)
        }
    }

    override fun getItemCount(): Int = searchResults.size

    fun deletePlace(pos: Int) {
        try {
            val builder = AlertDialog.Builder(context, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT)
            builder.setMessage(context.resources.getString(R.string.address_delete_confirm_message))
                .setTitle(context.resources.getString(R.string.delete))
            builder.setCancelable(false)
            builder.setPositiveButton(context.resources.getString(R.string.ok)) { _, _ ->
                try {
                    callDeleteAddress(searchResults[pos])
                } catch (e: Exception) {
                    Log.i("exception logout", e.toString())
                }
            }
            builder.setNegativeButton(context.resources.getString(R.string.cancel)) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }

            val alertDialog = builder.create()
            alertDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun callDeleteAddress(mRecentSearchModel: SavedAddress) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

            val requestDeleteAddress = RequestDeleteAddress().apply {
                access_token = Preferences.get(context, Preferences.ACCESS_TOKEN)
                address_id = "${mRecentSearchModel.id}"
                operator_token = MyApplication.getInstance().getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                locale = LocaleHelper.getLanguage(MyApplication.getInstance())
            }

            Log.i("callAddAddress-Prams", "" + requestDeleteAddress)

            val resultCall = apiInterface.deleteAddress(requestDeleteAddress)
            resultCall.enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        when {
                            response.code() == 200 -> {
                                (context as HomeActivityNew).callFetchAddress("9")
                            }
                            response.code() == 401 || response.code() == 101 -> {
                                (context as HomeActivityNew).logoutUser()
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
