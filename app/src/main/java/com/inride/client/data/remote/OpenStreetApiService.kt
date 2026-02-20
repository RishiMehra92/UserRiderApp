package com.inride.client.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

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
}
