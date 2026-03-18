package com.inride.client.presentation.adapters

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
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
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.hometab.List
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.account.AccountActivityNew
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddedPlaceAdapter(context: Context, searchResults: MutableList<List>) :
    RecyclerView.Adapter<AddedPlaceAdapter.HomePlaceHolder?>() {
    private var context: Context? = null

    private var searchResults: MutableList<List>? = null

    init {
        if (context is Activity) {
            this.context = context
            this.searchResults = searchResults
        } else {
            throw IllegalStateException("context passed is not of Activity type")
        }
    }

    class HomePlaceHolder(v: View) : RecyclerView.ViewHolder(v) {
        var textViewSearchName: TextView
        var textViewSearchAddress: TextView
        var imageViewType: ImageView
        var imgSaved: ImageView
        var imageViewSep: ImageView
        var relative: RelativeLayout
        var llDeleteAdd: RelativeLayout
        var id: Int = 0

        init {
            textViewSearchName = v.findViewById<TextView>(R.id.textViewSearchName)
            textViewSearchAddress = v.findViewById<TextView>(R.id.textViewSearchAddress)
            imageViewType = v.findViewById<ImageView>(R.id.imageViewType)
            imgSaved = v.findViewById<ImageView>(R.id.imgSaved)
            relative = v.findViewById<RelativeLayout>(R.id.relative)
            llDeleteAdd = v.findViewById<RelativeLayout>(R.id.llDeleteAdd)
            imageViewSep = v.findViewById<ImageView>(R.id.imageViewSep)
        }
    }

    fun setList(searchResults: MutableList<List>) {
        this.searchResults = searchResults
        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HomePlaceHolder {
        val v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.adapter_item_add_place, parent, false)
        val vh = HomePlaceHolder(v)
        return vh
    }

    override fun onBindViewHolder(
        holder: HomePlaceHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {
        val address = searchResults!!.get(position)
        if (address.getAddressName() != null && address.getAddressName() != "") {
            holder.textViewSearchName.setText(address.getAddressName())
        } else {
            holder.textViewSearchName.setText(address.getAddressDes())
        }

        holder.textViewSearchAddress.setText(address.getAddressDes())
        holder.llDeleteAdd.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                deletePlace(position)
            }
        })


        /* if(searchResults.size() == 1){
             holder.imageViewSep.setVisibility(View.GONE);
        }*/
        /*else{
            // holder.imageViewSep.setVisibility(View.VISIBLE);
        }*/
        if (searchResults!!.size == 1) {
            holder.imageViewSep.setVisibility(View.GONE)
        }

        if (searchResults!!.size == 2) {
            if (position == 0) {
                holder.imageViewSep.setVisibility(View.VISIBLE)
            } else {
                holder.imageViewSep.setVisibility(View.GONE)
            }
        }

        if (searchResults!!.size > 2) {
            holder.imageViewSep.setVisibility(View.VISIBLE)
        }
    }

    override fun getItemCount(): Int {
        return if (searchResults!!.size > 2) 2 else searchResults!!.size
    }


    private fun deletePlace(pos: Int) {
        val dialog = Dialog(context!!)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_delete_address)
        dialog.getWindow()!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val btnBack = dialog.findViewById<TextView>(R.id.btnBack)

        btnBack.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                dialog.dismiss()
            }
        })

        val brnCancel = dialog.findViewById<TextView>(R.id.brnCancel)

        brnCancel.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                dialog.dismiss()
                try {
                    callDeleteAddress(searchResults!!.get(pos))
                } catch (e: Exception) {
                    Log.i(
                        "excption logout",
                        e.toString()
                    )
                }
            }
        })

        dialog.show()
    }


    private fun callDeleteAddress(mRecentSearchModel: List) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                val apiInterface =
                    ApiClient.getClient().create<ApiInterface>(ApiInterface::class.java)
                val local = LocaleHelper.getLanguage(MyApplication.getInstance())
                val currentLatitude = Preferences.get(context!!, Preferences.KEY_LATITUDE)
                val currentLongitude = Preferences.get(context!!, Preferences.KEY_LONGITUDE)

                val requestDeleteAddress = RequestDeleteAddress()
                requestDeleteAddress.setAccess_token(
                    Preferences.get(
                        context!!,
                        Preferences.ACCESS_TOKEN
                    )
                )
                requestDeleteAddress.setAddress_id(
                    mRecentSearchModel.getAddressID().toString() + ""
                )
                requestDeleteAddress.setOperator_token(
                    MyApplication.getInstance().getString(R.string.operator_token)
                )
                requestDeleteAddress.setClient_id("EEBUOvQq7RRJBxJm")
                requestDeleteAddress.setLocale(local)
                requestDeleteAddress.setApp_version(
                    MyApplication.getInstance().appVersion().toString()
                )
                requestDeleteAddress.setLogin_type(0.toString())
                requestDeleteAddress.setDevice_type(0.toString())
                requestDeleteAddress.setLatitude(currentLatitude)
                requestDeleteAddress.setLongitude(currentLongitude)

                Log.i("callAddAddress-Prams", "" + requestDeleteAddress)

                val resultCall = apiInterface.deleteAddress(requestDeleteAddress)
                resultCall.enqueue(object : Callback<JsonObject?> {
                    override fun onResponse(
                        call: Call<JsonObject?>,
                        response: Response<JsonObject?>
                    ) {
                        try {
                            val gson = Gson()
                            val successResponse = gson.toJson(response.body())
                            if (response.code() == 200) {
                                Utils.deleteSavedAddres(
                                    context!!,
                                    mRecentSearchModel.getAddressID(),
                                    "Saved"
                                )
                                (context!! as AccountActivityNew).setLocalList()
                            } else if (response.code() == 401 || response.code() == 101) {
                                (context as AccountActivityNew).logoutUser()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(
                                context,
                                context!!.getString(R.string.we_are_unable_to_process_your_request),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                        t.printStackTrace()
                        Toast.makeText(
                            context,
                            context!!.getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
