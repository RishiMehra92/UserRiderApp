package com.inride.client.data.remote

import com.google.gson.JsonObject
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.presentation.auth.account.ProfileModel
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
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
    ): Response<com.inride.client.domain.models.LoginResponse>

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
    ): Response<com.inride.client.domain.models.LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/logout_user")
    suspend fun logoutUser(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/delete_account")
    suspend fun deleteAccount(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.LogouResponse>

    @FormUrlEncoded
    @POST("/reload_my_profile")
    suspend fun reloadMyProfile(
        @FieldMap params: Map<String, String>
    ): Response<ProfileModel>

    @FormUrlEncoded
    @POST("/fetch_active_locales")
    suspend fun getLanguageList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel>

    @Multipart
    @POST("/v8/customer/upload_image")
    suspend fun uploadUserProfileImageOld(
        @PartMap params: HashMap<String, RequestBody>,
        @Part image: MultipartBody.Part
    ): Response<com.inride.client.domain.models.LogouResponse>

    @Multipart
    @POST
    suspend fun uploadUserProfileImage(
        @Url url: String,
        @PartMap params: HashMap<String, RequestBody>,
        @Part image: MultipartBody.Part
    ): Response<com.inride.client.domain.models.LogouResponse>

    @FormUrlEncoded
    @POST("/enter_code")
    suspend fun enterCode(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.PromocodeResponse>

    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    suspend fun fetchUserAddress(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.fetchaddress.FetchAddress>

    @FormUrlEncoded
    @POST("/get_current_city")
    suspend fun getCurrentCity(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel>

    @FormUrlEncoded
    @POST("/request_ride")
    suspend fun requestARide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.RequestRideModel>

    // ─────────────────────────────────────────────────────────────
    // HomeActivity endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/v8/city/city_address")
    suspend fun callHomeTabList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.hometab.HomeTabListModel>

    @FormUrlEncoded
    @POST("/v8/city/get_settings")
    suspend fun getSetting(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.settingModel.SettingResponse>

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    suspend fun scheduleNewRide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.schedule.ScheduleNewModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/get_region_fare")
    suspend fun getRegionFare(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.regionfare.RegionFareModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/driver_lookup")
    suspend fun getDriverLookUp(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.data.remote.response.driverLook.DriverLookUpModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/isIn_ride")
    suspend fun isInRide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.isInRide.IsInRideModel>

    @FormUrlEncoded
    @POST("/get_current_user_status")
    suspend fun getUserCurrentStatus(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.RideResponse.RideStatusResponse>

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
    // Schedule endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/v2/customer/find_a_driver")
    suspend fun getFindADriver(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.data.remote.response.finddriver.FindADriverResponse>

    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    suspend fun fetchUserAddressSchedule(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.FetchAddressModel>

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
    ): Response<com.inride.client.domain.models.SettleUserDebt>

    @FormUrlEncoded
    @POST("v8/customer/rides/get-ride-chat")
    suspend fun getRideChat(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.supportchat.SupportHistoryModel>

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
    ): Response<com.inride.client.presentation.changelocation.EstimateFairModel>

    @FormUrlEncoded
    @POST("/add_drop_location")
    suspend fun addDropLocation(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.changelocation.LocChangeModel>

    @FormUrlEncoded
    @POST("/v8/customer/save_address")
    suspend fun addSavedLocation(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    // ─────────────────────────────────────────────────────────────
    // RideIssueSupport endpoints
    // ─────────────────────────────────────────────────────────────

    // ─────────────────────────── Ride History ──────────────────────────────

    @POST("/v8/customer/rides/get_ride_history")
    suspend fun getRecentRides(
        @Body params: com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
    ): Response<com.inride.client.domain.models.rideHistory.RideHistoryModel>

    @POST("/v8/customer/rides/get_schedules_ride")
    suspend fun upcomingRides(
        @Body params: com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
    ): Response<com.inride.client.presentation.ridehistory.UpcomingRideResponse>

    @FormUrlEncoded
    @POST("/remove_pickup_schedule")
    suspend fun deleteScheduleRide(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.ridehistory.UpcomingRideResponse>

    @POST("/v8/customer/support/getRideIssue")
    suspend fun getRideIssue(
        @Body params: com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
    ): Response<com.inride.client.data.remote.response.rideissue.RideIssueListModel>

    @POST("/v8/customer/rides/get_ride_history")
    suspend fun getRideDetails(
        @Body params: com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
    ): Response<com.inride.client.domain.models.ridedetails.RideHistoryDetails>

    // ─────────────────────────────────────────────────────────────
    // Wallet endpoints
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/get-card-list")
    suspend fun getCardList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.CardList>

    @POST("/hyperpay/card/add")
    suspend fun addCards(
        @Body params: com.inride.client.presentation.wallet.CardItem
    ): Response<com.inride.client.presentation.wallet.AddCardModel>

    @POST("/hyperpay/card/update")
    suspend fun deleteCardHyperpay(
        @Body params: com.inride.client.presentation.wallet.CardItemDelete
    ): Response<com.inride.client.presentation.wallet.model.StripeCardResponse>

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_payment_preference")
    suspend fun updatePaymentPreference(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/payment/init")
    suspend fun getTransactionID(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/payment/updated_payment")
    suspend fun updatePayment(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @POST("/v8/customer/payment/get_transaction_history")
    suspend fun getTransactionHistory(
        @Body params: com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
    ): Response<com.inride.client.presentation.wallet.Transaction.Tmodel.TransactionModel>

    @FormUrlEncoded
    @POST("/get-amountList ")
    suspend fun getAmountList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.AmountModel.AmountListModel>

    @POST("/hyperpay/payUsingCard")
    suspend fun payCards(
        @Body params: com.inride.client.presentation.wallet.Fund.CardItemForPay
    ): Response<com.inride.client.presentation.wallet.AddCardModel>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/check_user")
    suspend fun checkUser(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.CheckUserM.UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/send_money")
    suspend fun sendMoney(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.CheckUserM.UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/request_money")
    suspend fun requestMoney(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.CheckUserM.UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/tnx_list")
    suspend fun getTransactionList(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.TransactionModel.TranModel>

    @FormUrlEncoded
    @POST("/v8/payout/list")
    suspend fun payoutListing(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.presentation.wallet.payoutlist.PayloutListResponse>

    @FormUrlEncoded
    @POST("/v8/payout/init")
    suspend fun requestPayout(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    // ─────────────────────────────────────────────────────────────
    // RatingScreen endpoints
    // ─────────────────────────────────────────────────────────────

    @POST("/get-ride-reason")
    suspend fun getRideReason(
        @Body params: com.inride.client.data.remote.request.RequestRideReasoneModel
    ): Response<com.inride.client.data.remote.response.reasonModel.ReasonListModel>

    @FormUrlEncoded
    @POST("/rate_the_driver")
    suspend fun rateTheDriver(
        @FieldMap params: Map<String, String>
    ): Response<com.inride.client.domain.models.FeedCommonResponse>

    @FormUrlEncoded
    @POST("/polyline/add_update")
    suspend fun updatePolyLine(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    // ─── Search Autocomplete ─────────────────────────────────────
    @GET
    suspend fun searchAutoComplete(@Url url: String): Response<JsonObject>

    @GET
    suspend fun searchAutoCompleteOpenPremises(@Url url: String): Response<com.google.gson.JsonArray>
}
