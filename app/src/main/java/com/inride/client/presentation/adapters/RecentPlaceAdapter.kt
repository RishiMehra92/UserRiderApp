package com.inride.client.presentation.adapters

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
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
import com.inride.client.core.util.LocaleHelper
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivityNew
import com.squareup.picasso.Picasso
import java.util.ArrayList

import com.inride.client.domain.models.fetchaddress.Recent
import com.inride.client.domain.models.settingModel.DefaultCity
import com.inride.client.presentation.schedule.ScheduleSearchPickupPlaceActivity
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Utils
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecentPlaceAdapter(
    private val context: Context,
    private var searchResults: ArrayList<Recent>,
    private val mDefaultCity: List<DefaultCity>
) : RecyclerView.Adapter<RecentPlaceAdapter.HomePlaceHolder>() {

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
        val imgRecentIcon: ImageView = v.findViewById(R.id.imgRecentIcon)
        val imgSaveLocation: ImageView = v.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = v.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = v.findViewById(R.id.llDeleteAdd)
    }

    fun setList(searchResults: ArrayList<Recent>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.adapter_item_saved_place, parent, false)
        return HomePlaceHolder(v)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val recentSearchModel = searchResults[position]
        holder.textViewSearchAddress.text = recentSearchModel.addr

        if (!recentSearchModel.addr.isNullOrEmpty()) {
            holder.textViewSearchName.text = recentSearchModel.addr
        } else {
            if (!recentSearchModel.instr.isNullOrEmpty() && !recentSearchModel.instr.contains(",")) {
                val splitAddress = searchResults[position].instr.split(",")
                holder.textViewSearchName.text = splitAddress[0]
            } else {
                holder.textViewSearchName.text = searchResults[position].instr
            }
        }

        when (searchResults[position].type) {
            "default" -> {
                holder.imgRecentIcon.visibility = View.GONE
                holder.imageViewType.visibility = View.VISIBLE
                Picasso.get()
                    .load(mDefaultCity[0].getANDROIDIcon())
                    .into(holder.imageViewType)
            }
            "SAVED" -> {
                holder.imgRecentIcon.visibility = View.GONE
                holder.imageViewType.visibility = View.VISIBLE
                holder.imageViewType.setImageResource(R.drawable.ic_saved_home)
            }
            "RECENT" -> {
                holder.imgRecentIcon.visibility = View.VISIBLE
                holder.imageViewType.visibility = View.GONE
                holder.imageViewType.setImageResource(R.drawable.ic_recent_home)
            }
            else -> {
                holder.imgRecentIcon.visibility = View.GONE
                holder.imageViewType.visibility = View.VISIBLE
                holder.imageViewType.setImageResource(R.drawable.ic_recent_home)
            }
        }

        holder.textViewSearchAddress.text = searchResults[position].addr

        holder.imgSaveLocation.setImageResource(
            if (searchResults[position].isFavorite) R.drawable.ic_new_saved_selected_location
            else R.drawable.new_saved_location
        )

        holder.llDeleteAdd.setOnClickListener {
            if (searchResults[position].isFavorite) {
                deletePlace(position)
            } else {
                val i = Intent(context, AddPlaceActivityNew::class.java)
                i.putExtra("latitude", searchResults[position].lat)
                i.putExtra("longitude", searchResults[position].lng)
                i.putExtra("fulladdress", searchResults[position].addr)
                context.startActivity(i)
            }
        }

        holder.relative.setOnClickListener {
            when (context) {
                is HomeActivityNew -> Utils.hideKeyboard(context as HomeActivityNew)
                is ScheduleSearchPickupPlaceActivity -> Utils.hideKeyboard(context as ScheduleSearchPickupPlaceActivity)
                is EditLocationSearchPickupPlaceActivityNew -> Utils.hideKeyboard(context as EditLocationSearchPickupPlaceActivityNew)
            }

            Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${Preferences.get(context, Preferences.KEY_LATITUDE)}")
            Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${Preferences.get(context, Preferences.KEY_LONGITUDE)}")

            Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${recentSearchModel.lat}")
            Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${recentSearchModel.lng}")
            Preferences.save(context, Preferences.KEY_DESTINATION_NAME, recentSearchModel.addr)
            (context as HomeActivityNew).openFindADriverScreen("RECENTADAPTER")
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

    private fun callDeleteAddress(mRecentSearchModel: Recent) {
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
                                when (context) {
                                    is HomeActivityNew -> (context as HomeActivityNew).callFetchAddress("7")
                                    is ScheduleSearchPickupPlaceActivity -> {
                                        // Handle if needed
                                    }
                                    is EditLocationSearchPickupPlaceActivityNew -> {
                                        // Handle if needed
                                    }
                                }
                            }
                            response.code() == 401 || response.code() == 101 -> {
                                when (context) {
                                    is HomeActivityNew -> (context as HomeActivityNew).logoutUser()
                                    is ScheduleSearchPickupPlaceActivity -> (context as ScheduleSearchPickupPlaceActivity).logoutUser()
                                    is EditLocationSearchPickupPlaceActivityNew -> (context as EditLocationSearchPickupPlaceActivityNew).logoutUser()
                                }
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
