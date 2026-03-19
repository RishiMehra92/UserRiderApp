package com.inride.client.presentation.adapters

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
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
import androidx.annotation.RequiresPermission
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonObject
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.hometab.List
import com.inride.client.presentation.schedule.ScheduleSearchPickupPlaceActivity
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.addplace.AddPlaceActivityNew
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.Utils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeTabAdapter(
    private val context: Context,
    private var searchResults: ArrayList<List>,
    private val tabName: String,
    private val listType: String,
    private val typeId: Int
) : RecyclerView.Adapter<HomeTabAdapter.HomePlaceHolder>() {

    private var selectedCursor = "DESTINATION"

    init {
        require(context is Activity) { "context passed is not of Activity type" }
    }

    class HomePlaceHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvDistance: TextView = v.findViewById(R.id.tvDistance)
        val textViewSearchName: TextView = v.findViewById(R.id.textViewSearchName)
        val textViewSearchAddress: TextView = v.findViewById(R.id.textViewSearchAddress)
        val imageViewType: ImageView = v.findViewById(R.id.imageViewType)
        val imgCurrentLocation: ImageView = v.findViewById(R.id.imgCurrentLocation)
        val imgSaved: ImageView = v.findViewById(R.id.imgSaved)
        val imgRecentIcon: ImageView = v.findViewById(R.id.imgRecentIcon)
        val imgSaveLocation: ImageView = v.findViewById(R.id.imgSaveLocation)
        val relative: RelativeLayout = v.findViewById(R.id.relative)
        val llDeleteAdd: RelativeLayout = v.findViewById(R.id.llDeleteAdd)
        val imageViewSep: ImageView = v.findViewById(R.id.imageViewSep)
    }

    fun setList(results: ArrayList<List>) {
        searchResults = results
        notifyDataSetChanged()
    }

    fun setSelectedCursor(cursorAt: String) {
        selectedCursor = cursorAt
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomePlaceHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_item_saved_place, parent, false)
        return HomePlaceHolder(v)
    }

    override fun onBindViewHolder(holder: HomePlaceHolder, position: Int) {
        val item = searchResults[position]

        if (item != null && item.latitude == 0.0) {
            holder.relative.visibility = View.GONE
            holder.imageViewSep.visibility = View.GONE
        } else {
            holder.tvDistance.visibility = View.GONE
            holder.relative.visibility = View.VISIBLE

            val addressName = item.addressName ?: ""

            // Hide "Current Location" and "Set On Map" in collapsed (listType "1") view
            if (addressName == "Current Location" && listType == "1") {
                holder.relative.visibility = View.GONE
                holder.imageViewSep.visibility = View.GONE
            } else if (addressName == "Set On Map" && listType == "1") {
                holder.relative.visibility = View.GONE
                holder.imageViewSep.visibility = View.GONE
            } else {
                if (!(context as HomeActivityNew).currentEditFocus && addressName == "Current Location") {
                    holder.relative.visibility = View.GONE
                    holder.imageViewSep.visibility = View.GONE
                } else {
                    holder.relative.visibility = View.VISIBLE
                    holder.imageViewSep.visibility = View.VISIBLE
                }
            }

            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.grey_dark))
            holder.textViewSearchAddress.text = item.addressDes ?: ""

            holder.imgSaveLocation.setImageResource(
                if (item.isFavorite) R.drawable.new_saved_selected_location
                else R.drawable.new_saved_location
            )

            when {
                addressName == "Current Location" -> {
                    holder.llDeleteAdd.visibility = View.GONE
                    holder.imgRecentIcon.visibility = View.GONE
                    holder.imageViewType.visibility = View.GONE
                    holder.imgCurrentLocation.visibility = View.VISIBLE
                    holder.imgSaved.visibility = View.GONE
                }
                addressName == "Set On Map" -> {
                    holder.llDeleteAdd.visibility = View.GONE
                    holder.imgRecentIcon.visibility = View.GONE
                    holder.imageViewType.visibility = View.VISIBLE
                    holder.imgCurrentLocation.visibility = View.GONE
                    holder.imgSaved.visibility = View.GONE
                }
                tabName == "Recent" -> {
                    holder.imgRecentIcon.visibility = View.VISIBLE
                    holder.imageViewType.visibility = View.GONE
                    holder.llDeleteAdd.visibility = View.VISIBLE
                    holder.imgCurrentLocation.visibility = View.GONE
                    holder.imgSaved.visibility = View.GONE
                }
                tabName == "Saved" -> {
                    holder.imgRecentIcon.visibility = View.GONE
                    holder.imgSaved.visibility = View.VISIBLE
                    holder.imageViewType.visibility = View.GONE
                    holder.llDeleteAdd.visibility = View.VISIBLE
                    holder.imgCurrentLocation.visibility = View.GONE
                }
                else -> {
                    // Metro stations (typeId 13 or 22)
                    if (typeId == 13 || typeId == 22) {
                        holder.tvDistance.visibility = View.VISIBLE
                        holder.tvDistance.text = "${item.distanceBetween}${context.getString(R.string.km)}"
                        val bgColor = item.bg_color
                        val (textColor, drawable) = when (bgColor) {
                            1 -> R.color.metro_green to R.drawable.metro_green
                            2 -> R.color.metro_yellow to R.drawable.metro_yellow
                            3 -> R.color.metro_orange to R.drawable.metro_orange
                            4 -> R.color.metro_red to R.drawable.metro_red
                            5 -> R.color.metro_blue to R.drawable.metro_blue
                            6 -> R.color.metro_purple to R.drawable.metro_purple
                            else -> null to null
                        }
                        if (textColor != null) {
                            holder.textViewSearchAddress.setTextColor(context.getColor(textColor))
                            holder.imageViewType.setImageDrawable(context.getDrawable(drawable!!))
                        }
                    } else {
                        holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.ic_search_place))
                    }

                    holder.imgRecentIcon.visibility = View.GONE
                    holder.imageViewType.visibility = View.VISIBLE
                    holder.llDeleteAdd.visibility = View.VISIBLE
                    holder.imgCurrentLocation.visibility = View.GONE
                    holder.imgSaved.visibility = View.GONE
                }
            }

            holder.textViewSearchName.text = addressName
        }

        holder.llDeleteAdd.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            if (searchResults[pos].isFavorite) {
                deletePlace(pos)
            } else {
                val intent = Intent(context, AddPlaceActivityNew::class.java).apply {
                    putExtra("latitude", searchResults[pos].latitude)
                    putExtra("longitude", searchResults[pos].longitude)
                    putExtra("fulladdress", searchResults[pos].addressName)
                }
                context.startActivity(intent)
            }
        }

        holder.relative.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val clickedItem = searchResults[pos]

            when {
                clickedItem.addressName == "Current Location" -> {
                    (context as HomeActivityNew).showLocation(true)
                }
                clickedItem.addressName == "Set On Map" -> {
                    (context as HomeActivityNew).setOnMapDestinationClick()
                }
                else -> {
                    when (context) {
                        is HomeActivityNew -> Utils.hideKeyboard(context as HomeActivityNew)
                        is ScheduleSearchPickupPlaceActivity -> Utils.hideKeyboard(context as ScheduleSearchPickupPlaceActivity)
                        is EditLocationSearchPickupPlaceActivityNew -> Utils.hideKeyboard(context as EditLocationSearchPickupPlaceActivityNew)
                    }

                    if (selectedCursor == "DESTINATION") {
                        Preferences.save(context, Preferences.KEY_DESTINATION_LAT, "${clickedItem.latitude}")
                        Preferences.save(context, Preferences.KEY_DESTINATION_LONG, "${clickedItem.longitude}")
                        Preferences.save(context, Preferences.KEY_DESTINATION_NAME, clickedItem.addressName ?: "")
                        Preferences.save(context, Preferences.KEY_DESTINATION_NAME_DISPLAY, clickedItem.addressName ?: "")
                        (context as HomeActivityNew).openFindADriverScreen("HOMEADAPTER")
                    } else {
                        Preferences.save(context, Preferences.KEY_SOURCE_LAT, "${clickedItem.latitude}")
                        Preferences.save(context, Preferences.KEY_SOURCE_LONG, "${clickedItem.longitude}")
                        Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK")
                        Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, clickedItem.addressName?.length ?: 0)
                        (context as HomeActivityNew).setSourceTextFromAdapter(clickedItem.addressName ?: "", "source")
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int = searchResults?.size ?: 0

    // ── Delete saved place ──

    private fun deletePlace(pos: Int) {
        val dialog = Dialog(context).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(false)
            setContentView(R.layout.dialog_delete_address)
            window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
        }

        dialog.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<TextView>(R.id.brnCancel).setOnClickListener {
            dialog.dismiss()
            try {
                callDeleteAddress(searchResults[pos])
            } catch (e: Exception) {
                Log.i("excption logout", e.toString())
            }
        }

        dialog.show()
    }

    private fun callDeleteAddress(item: List) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val request = RequestDeleteAddress().apply {
                access_token = Preferences.get(context, Preferences.ACCESS_TOKEN)
                operator_token = MyApplication.getInstance().getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                address_id = "${item.addressID}"
                locale = LocaleHelper.getLanguage(MyApplication.getInstance())
            }

            apiInterface.deleteAddress(request).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        when {
                            response.code() == 200 -> {
                                com.inride.client.core.util.Utils.deleteSavedAddres(context, item.addressID, "Saved")
                                when (context) {
                                    is HomeActivityNew -> (context as HomeActivityNew).updateTabAddress()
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
