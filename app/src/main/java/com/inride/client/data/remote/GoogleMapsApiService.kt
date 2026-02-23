package com.inride.client.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit API service for Google Maps Platform endpoints.
 * Base URL: https://maps.googleapis.com/
 * Old ApiClient.getGoogleMapClient() remains UNTOUCHED.
 */
interface GoogleMapsApiService {

    @GET("maps/api/place/autocomplete/json")
    suspend fun getAutoCompleteApi(
        @Query("input") input: String,
        @Query("location") location: String,
        @Query("radius") radius: String,
        @Query("language") language: String,
        @Query("key") key: String
    ): Response<JsonObject>

    @GET("maps/api/geocode/json")
    suspend fun geoCodeApi(
        @Query("latlng") latlng: String,
        @Query("key") key: String
    ): Response<JsonObject>

    @GET("maps/api/place/details/json?fields=geometry")
    suspend fun getGooglePlaceApi(
        @Query("place_id") placeId: String,
        @Query("key") key: String
    ): Response<JsonObject>
}
