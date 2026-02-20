package com.inride.client.data.remote

import com.google.gson.JsonObject
import com.inride.client.Models.verifyOTP.VerifyOTPResponse
import retrofit2.Response
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * New Retrofit API service interface for migrated screens.
 * Mirrors the old ApiInterface endpoints but uses suspend functions.
 * Old ApiInterface remains UNTOUCHED.
 */
interface ApiServiceNew {

    @FormUrlEncoded
    @POST("/v8/customer/login_using_access_token")
    suspend fun loginUsingAccessToken(
        @FieldMap params: HashMap<String, String>
    ): Response<VerifyOTPResponse>

    @FormUrlEncoded
    @POST("/v8/customer/generate_login_otp")
    suspend fun generateLoginOtp(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.LoginResponse>

    @FormUrlEncoded
    @POST("/v8/customer/verify_otp")
    suspend fun verifyOtp(
        @FieldMap params: HashMap<String, String>
    ): Response<VerifyOTPResponse>

    @GET("/v8/general/operater-settings?device_type=0")
    suspend fun getOperatingSetting(
        @Query("locale") locale: String,
        @Query("latitude") latitude: String,
        @Query("longitude") longitude: String
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/update_user_profile")
    suspend fun callSignUpApi(
        @FieldMap params: HashMap<String, String>
    ): Response<VerifyOTPResponse>
}
