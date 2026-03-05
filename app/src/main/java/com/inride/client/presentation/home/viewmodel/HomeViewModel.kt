package com.inride.client.presentation.home.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.inride.client.Models.fetchaddress.FetchAddress
import com.inride.client.Models.hometab.HomeTabListModel
import com.inride.client.Models.settingModel.SettingResponse
import com.inride.client.presentation.home.repository.HomeRepository
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _fetchAddress = MutableLiveData<FetchAddress?>()
    val fetchAddress: LiveData<FetchAddress?> = _fetchAddress

    private val _homeTabList = MutableLiveData<HomeTabListModel?>()
    val homeTabList: LiveData<HomeTabListModel?> = _homeTabList

    private val _settings = MutableLiveData<SettingResponse?>()
    val settings: LiveData<SettingResponse?> = _settings

    private val _walletBalance = MutableLiveData<JsonObject?>()
    val walletBalance: LiveData<JsonObject?> = _walletBalance

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchUserAddress(context: Context) {
        homeRepository.fetchUserAddress(context).enqueue(object : Callback<FetchAddress> {
            override fun onResponse(call: Call<FetchAddress>, response: Response<FetchAddress>) {
                _fetchAddress.postValue(response.body())
            }

            override fun onFailure(call: Call<FetchAddress>, t: Throwable) {
                Log.e("HomeViewModel", "fetchUserAddress failed", t)
                _error.postValue(t.message)
            }
        })
    }

    fun fetchHomeTabList(context: Context) {
        homeRepository.fetchHomeTabList(context).enqueue(object : Callback<HomeTabListModel> {
            override fun onResponse(call: Call<HomeTabListModel>, response: Response<HomeTabListModel>) {
                _homeTabList.postValue(response.body())
            }

            override fun onFailure(call: Call<HomeTabListModel>, t: Throwable) {
                Log.e("HomeViewModel", "fetchHomeTabList failed", t)
                _error.postValue(t.message)
            }
        })
    }

    fun getSettings(context: Context) {
        homeRepository.getSettings(context).enqueue(object : Callback<SettingResponse> {
            override fun onResponse(call: Call<SettingResponse>, response: Response<SettingResponse>) {
                _settings.postValue(response.body())
            }

            override fun onFailure(call: Call<SettingResponse>, t: Throwable) {
                Log.e("HomeViewModel", "getSettings failed", t)
                _error.postValue(t.message)
            }
        })
    }

    fun fetchWalletBalance(context: Context) {
        homeRepository.fetchWalletBalance(context).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                _walletBalance.postValue(response.body())
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                Log.e("HomeViewModel", "fetchWalletBalance failed", t)
                _error.postValue(t.message)
            }
        })
    }
}