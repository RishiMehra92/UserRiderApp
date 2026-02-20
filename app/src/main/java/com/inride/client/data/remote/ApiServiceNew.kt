package com.inride.client.data.remote

import com.google.gson.JsonObject
import com.inride.client.Models.verifyOTP.VerifyOTPResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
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

    @FormUrlEncoded
    @POST("/v8/customer/send_verify_email")
    suspend fun sendVerifyEmail(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/logout_user")
    suspend fun logoutUser(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/delete_account")
    suspend fun deleteAccount(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.LogouResponse>

    @FormUrlEncoded
    @POST("/reload_my_profile")
    suspend fun reloadMyProfile(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Account.ProfileModel>

    @FormUrlEncoded
    @POST("/fetch_active_locales")
    suspend fun getLanguageList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.responseModel.changelangugage.ChangeLanguageModel>

    @Multipart
    @POST("/v8/customer/upload_image")
    suspend fun uploadUserProfileImage(
        @PartMap params: HashMap<String, RequestBody>,
        @Part image: MultipartBody.Part
    ): Response<com.inride.client.Models.LogouResponse>

    @FormUrlEncoded
    @POST("/enter_code")
    suspend fun enterCode(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.PromocodeResponse>

    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    suspend fun fetchUserAddress(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.fetchaddress.FetchAddress>

    @FormUrlEncoded
    @POST("/get_current_city")
    suspend fun getCurrentCity(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.activity.placepicker.CurrentModel.GetCurrenCityModel>

    @FormUrlEncoded
    @POST("/request_ride")
    suspend fun requestARide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.RequestRideModel>
}
