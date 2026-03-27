package com.inride.client.data.remote

import com.google.gson.JsonObject
import com.inride.client.core.network.retrofit.Constants
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Retrofit API service for OpenStreetMap polyline/routing endpoints.
 * Base URL: https://routing.openstreetmap.de/ (or dynamic from remote config)
 * Old ApiClient.openStreetPolylineClient remains UNTOUCHED.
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

    /**
     * Dynamic-URL polyline call — builds the full URL from [Constants.POLYLINE_URL]
     * so the path is not overridden by the hardcoded endpoint above.
     * Use this when POLYLINE_URL comes from remote config.
     */
    @GET
    suspend fun createPolyLineDynamic(
        @Url fullUrl: String
    ): Response<JsonObject>
}
