package com.inride.client.data.remote

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Retrofit API service for OpenStreetMap Nominatim endpoints.
 * Separate from ApiServiceNew because it uses a different base URL
 * (https://nominatim.openstreetmap.org/).
 * Old ApiClient.getOpenStreetClient() remains UNTOUCHED.
 */
interface OpenStreetApiService {

    @GET("/reverse")
    suspend fun geoCodeNew(
        @Query("format") format: String,
        @Query("lat") lat: String,
        @Query("lon") lon: String,
        @Query("locale") locale: String
    ): Response<JsonObject>

    /**
     * Dynamic-URL GET for various polyline / geocode / direction calls.
     * Uses @Url so it ignores the base URL entirely.
     * Old ApiInterface.getGoogleDirection() remains UNTOUCHED.
     */
    @GET
    suspend fun getGoogleDirection(@Url url: String): Response<JsonObject>

    /**
     * Dynamic-URL GET for self-server search autocomplete.
     * Returns JsonObject (has "data" array inside).
     * Old ApiInterface.searchAutoComplete() remains UNTOUCHED.
     */
    @GET
    suspend fun searchAutoComplete(@Url url: String): Response<JsonObject>

    /**
     * Dynamic-URL GET for on-premises search autocomplete.
     * Returns JsonArray directly.
     * Old ApiInterface.searchAutoCompleteOpenPremises() remains UNTOUCHED.
     */
    @GET
    suspend fun searchAutoCompleteOpenPremises(@Url url: String): Response<JsonArray>
}
