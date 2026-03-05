package com.inride.client.presentation.home.repository

import android.content.Context
import android.util.Log
import com.inride.client.HomeUtil
import com.inride.client.Models.fetchaddress.FetchAddress
import com.inride.client.Models.hometab.HomeTabListModel
import com.inride.client.Models.settingModel.SettingResponse
import com.inride.client.common.Preferences
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.google.gson.JsonObject
import org.json.JSONObject
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepository @Inject constructor() {

    private val apiInterface: ApiInterface by lazy {
        ApiClient.getClient().create(ApiInterface::class.java)
    }

    fun fetchUserAddress(context: Context): Call<FetchAddress> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
        }
        HomeUtil().putDefaultParams(params)
        Log.i("HomeRepo-FetchAddress", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.fetchUserAddressNew(params)
    }

    fun fetchHomeTabList(context: Context): Call<HomeTabListModel> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
        }
        HomeUtil().putDefaultParams(params)
        Log.i("HomeRepo-TabList", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.callHomeTabList(params)
    }

    fun getSettings(context: Context): Call<SettingResponse> {
        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
        }
        HomeUtil().putDefaultParams(params)
        Log.i("HomeRepo-Settings", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.getSetting(params)
    }

    fun fetchWalletBalance(context: Context): Call<JsonObject> {
        val params = HashMap<String?, String?>().apply {
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
        }
        HomeUtil().putDefaultParams(params)
        return apiInterface.fetchWalletBalance(params)
    }

    fun enterPromoCode(context: Context, code: String): Call<JsonObject> {
        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("code", code)
        }
        HomeUtil().putDefaultParams(params)
        return apiInterface.enterPromoCode(params)
    }
}