package com.inride.client.presentation.home.repository

import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor() {

    private val apiInterface: ApiInterface by lazy {
        ApiClient.getClient().create(ApiInterface::class.java)
    }

    private val googleApiInterface: ApiInterface by lazy {
        ApiClient.getGoogleMapClient().create(ApiInterface::class.java)
    }

    fun searchOpenPremises(url: String?): Call<JsonArray> {
        return apiInterface.searchAutoCompleteOpenPremises(url)
    }

    fun searchSelfServer(url: String?): Call<JsonObject> {
        return apiInterface.searchAutoComplete(url)
    }

    fun searchGoogleAutoComplete(url: String?): Call<JsonObject> {
        return googleApiInterface.searchAutoComplete(url)
    }
}