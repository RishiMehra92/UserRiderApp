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
import retrofit2.http.Url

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

    // ─────────────────────────────────────────────────────────────
    // HomeActivity endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/v8/city/city_address")
    suspend fun callHomeTabList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.hometab.HomeTabListModel>

    @FormUrlEncoded
    @POST("/v8/city/get_settings")
    suspend fun getSetting(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.settingModel.SettingResponse>

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    suspend fun scheduleNewRide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.NewSchedule.ScheduleNewModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/get_region_fare")
    suspend fun getRegionFare(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.regionfare.RegionFareModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/driver_lookup")
    suspend fun getDriverLookUp(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.responseModel.driverLook.DriverLookUpModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/isIn_ride")
    suspend fun isInRide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.isInRide.IsInRideModel>

    @FormUrlEncoded
    @POST("/get_current_user_status")
    suspend fun getUserCurrentStatus(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.RideResponse.RideStatusResponse>

    @FormUrlEncoded
    @POST("/v8/customer/rides/enter_code")
    suspend fun enterPromoCodeHome(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/start_my_bid")
    suspend fun startBid(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/get_wallet_info")
    suspend fun fetchWalletBalance(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    // ─────────────────────────────────────────────────────────────
    // StartBidActivity endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/v8/customer/rides/decline_driver_fare")
    suspend fun declineDriver(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/accept_driver_fare")
    suspend fun acceptDriver(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/cancel_my_bid")
    suspend fun cancelBid(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    // ─────────────────────────────────────────────────────────────
    // SupportChatActivity endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/generate_support_ticket")
    suspend fun generateSupportTicket(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.SettleUserDebt>

    @FormUrlEncoded
    @POST
    suspend fun getRideChat(
        @Url url: String,
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.Models.supportchat.SupportHistoryModel>

    @Multipart
    @POST
    suspend fun uploadVoiceNote(
        @Url url: String,
        @PartMap params: HashMap<String, RequestBody>,
        @Part voiceNote: MultipartBody.Part
    ): Response<JsonObject>

    // ─────────────────────────────────────────────────────────────
    // ChangeLocation endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_locationV8")
    suspend fun updateLocation(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/get_fare_estimate_with_new_drop_location")
    suspend fun fareEstimateWithNewDrop(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.ChangeLocation.EstimateFairModel>

    @FormUrlEncoded
    @POST("/add_drop_location")
    suspend fun addDropLocation(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.ChangeLocation.LocChangeModel>

    @FormUrlEncoded
    @POST("/v8/customer/save_address")
    suspend fun addSavedLocation(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>
}
