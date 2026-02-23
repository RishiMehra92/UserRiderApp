package com.inride.client.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API service for OpenStreetMap polyline/routing endpoints.
 * Base URL: https://routing.openstreetmap.de/
 * Old ApiClient.getOpenStreetPolylineClient() remains UNTOUCHED.
 */
interface PolylineApiService {

    @GET("/routed-car/route/v1/driving/{srcLng},{srcLat};{destLng},{destLat}")
    suspend fun createPolyLine(
        @Path("srcLng") srcLng: String,
        @Path("srcLat") srcLat: String,
        @Path("destLng") destLng: String,
        @Path("destLat") destLat: String,
        @Query("overview") overview: String,
        @Query("geometries") geometries: String,
        @Query("steps") steps: String
    ): Response<JsonObject>
}
