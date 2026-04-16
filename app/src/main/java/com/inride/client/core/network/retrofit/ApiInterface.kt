package com.inride.client.core.network.retrofit

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.data.remote.request.RequestDeleteAddress
import com.inride.client.data.remote.request.RequestRideReasoneModel
import com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel
import com.inride.client.data.remote.response.driverLook.DriverLookUpModel
import com.inride.client.data.remote.response.finddriver.FindADriverResponse
import com.inride.client.data.remote.response.notification.NotificationModel
import com.inride.client.data.remote.response.reasonModel.ReasonListModel
import com.inride.client.data.remote.response.rideissue.RideIssueListModel
import com.inride.client.domain.models.FeedCommonResponse
import com.inride.client.domain.models.FetchAddressModel
import com.inride.client.domain.models.IPCountryCheckModel
import com.inride.client.domain.models.LoginResponse
import com.inride.client.domain.models.LogouResponse
import com.inride.client.domain.models.PromocodeResponse
import com.inride.client.domain.models.RequestETAModel
import com.inride.client.domain.models.RequestRideModel
import com.inride.client.domain.models.RideResponse.RideStatusResponse
import com.inride.client.domain.models.SettleUserDebt
import com.inride.client.domain.models.TicketResponse
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.domain.models.hometab.HomeTabListModel
import com.inride.client.domain.models.isInRide.IsInRideModel
import com.inride.client.domain.models.regionfare.RegionFareModel
import com.inride.client.domain.models.rideHistory.RideHistoryModel
import com.inride.client.domain.models.ridedetails.RideHistoryDetails
import com.inride.client.domain.models.settingModel.SettingResponse
import com.inride.client.domain.models.supportchat.SupportHistoryModel
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.presentation.auth.account.ProfileModel
import com.inride.client.presentation.changelocation.EstimateFairModel
import com.inride.client.presentation.changelocation.LocChangeModel
import com.inride.client.presentation.incomingcall.ChatNotificationRequest
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel
import com.inride.client.presentation.promotion.Pmodel.PromotionModel
import com.inride.client.presentation.ridehistory.UpcomingRideResponse
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.presentation.wallet.AddCardModel
import com.inride.client.presentation.wallet.AmountModel.AmountListModel
import com.inride.client.presentation.wallet.CardItem
import com.inride.client.presentation.wallet.CardItemDelete
import com.inride.client.presentation.wallet.CardList
import com.inride.client.presentation.wallet.CheckUserM.UserCheckResponse
import com.inride.client.presentation.wallet.Fund.CardItemForPay
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel
import com.inride.client.presentation.wallet.Transaction.Tmodel.TransactionModel
import com.inride.client.presentation.wallet.TransactionModel.TranModel
import com.inride.client.presentation.wallet.UpdateP.UpdatePay
import com.inride.client.presentation.wallet.model.StripeCardResponse
import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url


interface ApiInterface {
    //    @POST("signup")
    //    @FormUrlEncoded
    //    Call<SignupResponse> signup(@FieldMap Hash@JvmSuppressWildcards Map<String, String> params);
    @GET
    fun getCountry(@Url url: String?): Call<IPCountryCheckModel>


    @FormUrlEncoded
    @POST("/v8/customer/generate_login_otp")
    fun generateLoginOtpCallback(@FieldMap params: java.util.HashMap<String, String>): Call<LoginResponse>


    @FormUrlEncoded
    @POST("/v8/customer/verify_otp")
    fun verifyOtpCallback(@FieldMap params: java.util.HashMap<String, String>): Call<VerifyOTPResponse>


    @FormUrlEncoded
    @POST("/v8/customer/login_using_access_token")
    fun loginUsingAccessTokenCallback(@FieldMap params: java.util.HashMap<String, String>): Call<VerifyOTPResponse>

    @FormUrlEncoded
    @POST("/v8/customer/login_using_access_token")
    fun loginUsingAccessTokens(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/get_current_user_status")
    fun getUserCurrentStatusCallback(@FieldMap params: java.util.HashMap<String, String>): Call<RideStatusResponse>

    @FormUrlEncoded
    @POST("/v8/customer/update_user_profile")
    fun callSignUpApiCallback(@FieldMap params: java.util.HashMap<String, String>): Call<VerifyOTPResponse>


    @FormUrlEncoded
    @POST("/v8/customer/logout_user")
    fun logoutUserCallback(@FieldMap params: java.util.HashMap<String, String>): Call<LogouResponse>


    @FormUrlEncoded
    @POST("/v8/customer/delete_account")
    fun DeleteAccount(@FieldMap params: java.util.HashMap<String, String>): Call<LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_locationV8")
    fun UpdateLocationAPI(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>


    @GET("/routed-car/route/v1/driving/{srcLng},{srcLat};{destLng},{destLat}")
    fun createPolyLine(
        @Path("srcLng") srcLng: String?,
        @Path("srcLat") srcLat: String?,
        @Path("destLng") destLng: String?,
        @Path("destLat") srdestLatcLat: String?,
        @Query("overview") overview: String?,
        @Query("geometries") geometries: String?,
        @Query("steps") steps: String?
    ): Call<JsonObject>


    @FormUrlEncoded
    @POST("/get_current_city")
    fun getCurrentCityCallback(@FieldMap params: java.util.HashMap<String, String>): Call<GetCurrenCityModel>


    @GET("maps/api/place/autocomplete/json")
    fun getAutoCompleteApi(
        @Query("input") input: String?,
        @Query("location") location: String?,
        @Query("radius") radius: String?,
        @Query("language") language: String?,
        @Query("key") key: String?,
        @Query("locale") locale: String?
    ): Call<JsonObject>


    @GET("maps/api/geocode/json")
    fun GeoCodeApi(
        @Query("latlng") latlng: String?,
        @Query("key") key: String?
    ): Call<JsonObject>


    @GET("/reverse")
    fun geoCodeNew(
        @Query("format") `val`: String?,
        @Query("lat") lat: String?,
        @Query("lon") longt: String?,
        @Query("locale") locale: String?
    ): Call<JsonObject>

    /**v8/customer/upload_image */
    @Multipart
    @POST("/v8/customer/upload_image")
    fun updateUserProfile(
        @PartMap params: java.util.HashMap<String, RequestBody>,
        @Part voiceNote: MultipartBody.Part?
    ): Call<LogouResponse>


    //    void updateUserProfile(@Body MultipartTypedOutput params,
    //                           Callback<SettleUserDebt> callback);
    @FormUrlEncoded
    @POST("/v8/customer/send_verify_email")
    fun sendVerifyEmailCallback(@FieldMap params: java.util.HashMap<String, String>): Call<LogouResponse>

    @FormUrlEncoded
    @POST("/reload_my_profile")
    fun reloadMyProfileCallback(@FieldMap params: java.util.HashMap<String, String>): Call<ProfileModel>

    @FormUrlEncoded
    @POST("/emergency/alert")
    fun emergencyAlert(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/emergency/disable")
    fun emergencyAlertDisable(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/get_coupons_and_promotions")
    fun getCouponsAndPromotions(@FieldMap params: java.util.HashMap<String, String>): Call<PromotionModel>

    @FormUrlEncoded
    @POST("/v2/customer/find_a_driver")
    fun getFindADriverCallback(@FieldMap params: java.util.HashMap<String, String>): Call<FindADriverResponse>

    @FormUrlEncoded
    @POST("/v8/customer/rides/get_region_fare")
    fun getRegionFareCallback(@FieldMap params: java.util.HashMap<String, String>): Call<RegionFareModel>


    @FormUrlEncoded
    @POST("/v8/customer/rides/driver_lookup")
    fun getDriverLookUpCallback(@FieldMap params: java.util.HashMap<String, String>): Call<DriverLookUpModel>

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    fun scheduleRide(@FieldMap params: java.util.HashMap<String, String>): Call<ScheduleNewModel>

    @FormUrlEncoded
    @POST("/v2/customer/find_a_driver_mini")
    fun getFindADriverMini(@FieldMap params: java.util.HashMap<String, String>): Call<FindADriverResponse>


    @FormUrlEncoded
    @POST("/request_ride")
    fun requestARideCallback(@FieldMap params: java.util.HashMap<String, String>): Call<RequestRideModel>

    @FormUrlEncoded
    @POST("/cancel_the_request")
    fun cancelRide(@FieldMap params: java.util.HashMap<String, String>): Call<FeedCommonResponse>


    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    fun fetchUserAddressCallback(@FieldMap params: java.util.HashMap<String, String>): Call<FetchAddressModel>


    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    fun fetchUserAddressNew(@FieldMap params: java.util.HashMap<String, String>): Call<FetchAddress>


    @FormUrlEncoded
    @POST("/v8/city/city_address")
    fun callHomeTabListCallback(@FieldMap params: java.util.HashMap<String, String>): Call<HomeTabListModel>


    @HTTP(method = "DELETE", path = "/v8/customer/delete_address", hasBody = true)
    fun deleteAddress(@Body requestDeleteAddress: RequestDeleteAddress?): Call<JsonObject>


    @POST("/v8/customer/rides/get_schedules_ride")
    fun upcomingRidesCallback(@Body params: RequestTransactionHistoryModel?): Call<UpcomingRideResponse>

    @POST("/v8/customer/rides/get_ride_history")
    fun getRecentRidesCallback(@Body params: RequestTransactionHistoryModel?): Call<RideHistoryModel>


    @POST("/v8/customer/payment/get_transaction_history")
    fun getTransactionHistoryCallback(@Body params: RequestTransactionHistoryModel?): Call<TransactionModel>


    @POST("/v8/customer/rides/get_ride_history")
    fun getRideDetailsCallback(@Body params: RequestTransactionHistoryModel?): Call<RideHistoryDetails>


    @GET("maps/api/place/details/json?fields=geometry")
    fun getGooglePlaceApi(
        @Query(value = "place_id") placeId: String?,
        @Query(value = "key") key: String?
    ): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/save_address")
    fun addSavedLocationCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/remove_pickup_schedule")
    fun deleteScheduleRideCallback(@FieldMap params: java.util.HashMap<String, String>): Call<UpcomingRideResponse>

    @FormUrlEncoded
    @POST("/v8/customer/get_wallet_info")
    fun fetchWalletBalanceCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_payment_preference")
    fun updatePaymentPreferenceCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/get-card-list")
    fun getCardListCallback(@FieldMap params: java.util.HashMap<String, String>): Call<CardList>

    //  @FormUrlEncoded
    @POST("/hyperpay/card/add")
    fun addCardsCallback(@Body params: CardItem?): Call<AddCardModel>

    @POST("/hyperpay/card/update")
    fun deleteCardHyperpayNew(@Body params: CardItemDelete?): Call<StripeCardResponse>

    @POST("/hyperpay/payUsingCard")
    fun payCardsCallback(@Body params: CardItemForPay?): Call<AddCardModel>

    @FormUrlEncoded
    @POST("/get-amountList ")
    fun getAmountListCallback(@FieldMap params: java.util.HashMap<String, String>): Call<AmountListModel>

    @FormUrlEncoded
    @POST("/enter_code")
    fun enterCodeCallback(@FieldMap params: java.util.HashMap<String, String>): Call<PromocodeResponse>

    //    @POST("/get-tickets")
    //    Call<TicketResponse> getTicket(@Query("reg_as") String overview,@Query("access_token") String accesstoken);
    @POST("/v8/customer/tickets/get_tickets")
    fun getTicket(@Body ticketModelClass: RequestTransactionHistoryModel?): Call<TicketResponse>


    @POST("/v8/customer/support/getRideIssue")
    fun getRideSummary(@Body params: RequestTransactionHistoryModel?): Call<RideIssueListModel>


    @Headers("Content-Type: application/json")
    @POST("/get-driver-eta")
    fun getDriverETA(@Body mRequestETAModel: RequestETAModel?): Call<JsonObject>

    @FormUrlEncoded
    @POST("/generate_support_ticket")
    fun generateSupportTicketCallback(@FieldMap params: java.util.HashMap<String, String>): Call<SettleUserDebt>


    @Headers("Content-Type: application/json")
    @POST("/get-ride-reason")
    fun getRideReasonCallback(@Body mRequestRideReasoneModel: RequestRideReasoneModel?): Call<ReasonListModel>

    @FormUrlEncoded
    @POST("/rate_the_driver")
    fun rateTheDriverCallback(@FieldMap params: java.util.HashMap<String, String>): Call<FeedCommonResponse>

    @FormUrlEncoded
    @POST("/refresh_device_token")
    fun refreshDeviceToken(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/cancel_ride_by_customer")
    fun cancelRideByCustomer(@FieldMap params: java.util.HashMap<String, String>): Call<SettleUserDebt>


    @FormUrlEncoded
    @POST("/fetch_active_locales")
    fun getLanguageListCallback(@FieldMap params: java.util.HashMap<String, String>): Call<ChangeLanguageModel>


    @FormUrlEncoded
    @POST("/get_fare_estimate_with_new_drop_location")
    fun fareEstimateWithNewDropCallback(@FieldMap params: java.util.HashMap<String, String>): Call<EstimateFairModel>

    @FormUrlEncoded
    @POST("/add_drop_location")
    fun addDropLocationCallback(@FieldMap params: java.util.HashMap<String, String>): Call<LocChangeModel>

    @GET("/v8/general/operater-settings?device_type=0")
    fun getOperatingSettingCallback(
        @Query("locale") locale: String?,
        @Query("latitude") latitude: String?,
        @Query("longitude") longitude: String?
    ): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/city/get_settings")
    fun getSettingCallback(@FieldMap params: java.util.HashMap<String, String>): Call<SettingResponse>


    @FormUrlEncoded
    @POST("/polyline/add_update")
    fun updatePolyLineCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/start_my_bid")
    fun startBidCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/decline_driver_fare")
    fun decilneDriver(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/accept_driver_fare")
    fun acceptDriverCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>


    @FormUrlEncoded
    @POST("/v8/customer/rides/cancel_my_bid")
    fun cancleRequestBid(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/accept_updated_fare")
    fun acceptUpdatedFare(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/decline_updated_fare")
    fun declinedUpdatedFare(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/updated_my_fare")
    fun updatedMyFare(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/payment/init")
    fun getTransactionIDCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/payment/updated_payment")
    fun updatePaymentCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>


    @GET
    fun getGoogleDirection(@Url url: String?): Call<JsonObject>

    @GET
    fun getOpenStreetDirection(@Url url: String?): Call<JsonObject>

    @GET
    fun getSelfDirection(@Url url: String?): Call<JsonObject>

    @GET
    fun reverseGeocode(@Url url: String?): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/city/get_city_on_set_on_map")
    fun getCityOnSetOnMap(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    fun scheduleNewRideCallback(@FieldMap params: java.util.HashMap<String, String>): Call<ScheduleNewModel>


    @FormUrlEncoded
    @POST("/v8/customer/rides/isIn_ride")
    fun isInRideCallback(@FieldMap params: java.util.HashMap<String, String>): Call<IsInRideModel>

    @GET
    fun searchAutoCompleteCallback(@Url url: String?): Call<JsonObject>

    @GET
    fun searchAutoCompleteOpenPremisesCallback(@Url url: String?): Call<JsonArray>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/check_user")
    fun checkUserCallback(@FieldMap params: java.util.HashMap<String, String>): Call<UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/send_money")
    fun sendMoneyCallback(@FieldMap params: java.util.HashMap<String, String>): Call<UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/request_money")
    fun requestMoneyCallback(@FieldMap params: java.util.HashMap<String, String>): Call<UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payout/init")
    fun requestPayoutCallback(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @FormUrlEncoded
    @POST("/v8/payout/list")
    fun payoutListingCallback(@FieldMap params: java.util.HashMap<String, String>): Call<PayloutListResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/tnx_list")
    fun getTransactionlist(@FieldMap params: java.util.HashMap<String, String>): Call<TranModel>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/update_payment")
    fun updateTxnPayment(@FieldMap params: java.util.HashMap<String, String>): Call<UpdatePay>


    @FormUrlEncoded
    @POST("/v8/customer/rides/enter_code")
    fun enterPromoCode(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>

    @Multipart
    @POST
    fun uploadVoiceNoteCallback(
        @Url url: String?,
        @PartMap params: java.util.HashMap<String, RequestBody>,
        @Part voiceNote: MultipartBody.Part?
    ): Call<JsonObject>

    @FormUrlEncoded
    @POST("/generate_support_ticket")
    fun generateSupportTicketVoice(@FieldMap params: java.util.HashMap<String, String>): Call<JsonObject>


    @POST("v8/driver/chat_notification")
    fun sendChatNotification(@Body request: ChatNotificationRequest?): Call<JsonObject>

    @FormUrlEncoded
    @POST("/fetch_pushes_for_user")
    fun notificationInbox(@FieldMap params: java.util.HashMap<String, String>): Call<NotificationModel>

    @FormUrlEncoded
    @POST
    fun getRideChatCallback(
        @Url url: String?,
        @FieldMap params: java.util.HashMap<String, String>
    ): Call<SupportHistoryModel>


    @GET
    fun downloadFile(@Url fileUrl: String?): Call<ResponseBody>

    // ─────────────────────────────────────────────────────────────
    // Coroutine-based APIs (Migrated from ApiServiceNew)
    // ─────────────────────────────────────────────────────────────

    @FormUrlEncoded
    @POST("/v8/customer/login_using_access_token")
    suspend fun loginUsingAccessToken(
        @FieldMap params: HashMap<String, String>
    ): Response<VerifyOTPResponse>

    @FormUrlEncoded
    @POST("/v8/customer/generate_login_otp")
    suspend fun generateLoginOtp(
        @FieldMap params: Map<String, String>
    ): Response<LoginResponse>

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
    ): Response<LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/logout_user")
    suspend fun logoutUser(
        @FieldMap params: Map<String, String>
    ): Response<LogouResponse>

    @FormUrlEncoded
    @POST("/v8/customer/delete_account")
    suspend fun deleteAccount(
        @FieldMap params: Map<String, String>
    ): Response<LogouResponse>

    @FormUrlEncoded
    @POST("/reload_my_profile")
    suspend fun reloadMyProfile(
        @FieldMap params: Map<String, String>
    ): Response<ProfileModel>

    @FormUrlEncoded
    @POST("/fetch_active_locales")
    suspend fun getLanguageList(
        @FieldMap params: Map<String, String>
    ): Response<ChangeLanguageModel>

    @Multipart
    @POST("/v8/customer/upload_image")
    suspend fun uploadUserProfileImageOld(
        @PartMap params: HashMap<String, RequestBody>,
        @Part image: MultipartBody.Part
    ): Response<LogouResponse>

    @Multipart
    @POST
    suspend fun uploadUserProfileImage(
        @Url url: String,
        @PartMap params: HashMap<String, RequestBody>,
        @Part image: MultipartBody.Part
    ): Response<LogouResponse>

    @FormUrlEncoded
    @POST("/enter_code")
    suspend fun enterCode(
        @FieldMap params: Map<String, String>
    ): Response<PromocodeResponse>

    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    suspend fun fetchUserAddress(
        @FieldMap params: Map<String, String>
    ): Response<FetchAddress>

    @FormUrlEncoded
    @POST("/get_current_city")
    suspend fun getCurrentCity(
        @FieldMap params: Map<String, String>
    ): Response<GetCurrenCityModel>

    @FormUrlEncoded
    @POST("/request_ride")
    suspend fun requestARide(
        @FieldMap params: Map<String, String>
    ): Response<RequestRideModel>

    @FormUrlEncoded
    @POST("/v8/city/city_address")
    suspend fun callHomeTabList(
        @FieldMap params: Map<String, String>
    ): Response<HomeTabListModel>

    @FormUrlEncoded
    @POST("/v8/city/get_settings")
    suspend fun getSetting(
        @FieldMap params: Map<String, String>
    ): Response<SettingResponse>

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    suspend fun scheduleNewRide(
        @FieldMap params: Map<String, String>
    ): Response<ScheduleNewModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/get_region_fare")
    suspend fun getRegionFare(
        @FieldMap params: Map<String, String>
    ): Response<RegionFareModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/driver_lookup")
    suspend fun getDriverLookUp(
        @FieldMap params: Map<String, String>
    ): Response<DriverLookUpModel>

    @FormUrlEncoded
    @POST("/v8/customer/rides/isIn_ride")
    suspend fun isInRide(
        @FieldMap params: Map<String, String>
    ): Response<IsInRideModel>

    @FormUrlEncoded
    @POST("/get_current_user_status")
    suspend fun getUserCurrentStatus(
        @FieldMap params: Map<String, String>
    ): Response<RideStatusResponse>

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

    @FormUrlEncoded
    @POST("/v2/customer/find_a_driver")
    suspend fun getFindADriver(
        @FieldMap params: Map<String, String>
    ): Response<FindADriverResponse>

    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    suspend fun fetchUserAddressSchedule(
        @FieldMap params: Map<String, String>
    ): Response<FetchAddressModel>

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

    @FormUrlEncoded
    @POST("/generate_support_ticket")
    suspend fun generateSupportTicket(
        @FieldMap params: Map<String, String>
    ): Response<SettleUserDebt>

    @FormUrlEncoded
    @POST("v8/customer/rides/get-ride-chat")
    suspend fun getRideChat(
        @FieldMap params: Map<String, String>
    ): Response<SupportHistoryModel>

    @Multipart
    @POST
    suspend fun uploadVoiceNote(
        @Url url: String,
        @PartMap params: HashMap<String, RequestBody>,
        @Part voiceNote: MultipartBody.Part
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_locationV8")
    suspend fun updateLocation(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @FormUrlEncoded
    @POST("/get_fare_estimate_with_new_drop_location")
    suspend fun fareEstimateWithNewDrop(
        @FieldMap params: Map<String, String>
    ): Response<EstimateFairModel>

    @FormUrlEncoded
    @POST("/add_drop_location")
    suspend fun addDropLocation(
        @FieldMap params: Map<String, String>
    ): Response<LocChangeModel>

    @FormUrlEncoded
    @POST("/v8/customer/save_address")
    suspend fun addSavedLocation(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @POST("/v8/customer/rides/get_ride_history")
    suspend fun getRecentRides(
        @Body params: RequestTransactionHistoryModel
    ): Response<RideHistoryModel>

    @POST("/v8/customer/rides/get_schedules_ride")
    suspend fun upcomingRides(
        @Body params: RequestTransactionHistoryModel
    ): Response<UpcomingRideResponse>

    @FormUrlEncoded
    @POST("/remove_pickup_schedule")
    suspend fun deleteScheduleRide(
        @FieldMap params: Map<String, String>
    ): Response<UpcomingRideResponse>

    @POST("/v8/customer/support/getRideIssue")
    suspend fun getRideIssue(
        @Body params: RequestTransactionHistoryModel
    ): Response<RideIssueListModel>

    @POST("/v8/customer/rides/get_ride_history")
    suspend fun getRideDetails(
        @Body params: RequestTransactionHistoryModel
    ): Response<RideHistoryDetails>

    @FormUrlEncoded
    @POST("/get-card-list")
    suspend fun getCardList(
        @FieldMap params: Map<String, String>
    ): Response<CardList>

    @POST("/hyperpay/card/add")
    suspend fun addCards(
        @Body params: CardItem
    ): Response<AddCardModel>

    @POST("/hyperpay/card/update")
    suspend fun deleteCardHyperpay(
        @Body params: CardItemDelete
    ): Response<StripeCardResponse>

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
        @Body params: RequestTransactionHistoryModel
    ): Response<TransactionModel>

    @FormUrlEncoded
    @POST("/get-amountList ")
    suspend fun getAmountList(
        @FieldMap params: Map<String, String>
    ): Response<AmountListModel>

    @POST("/hyperpay/payUsingCard")
    suspend fun payCards(
        @Body params: CardItemForPay
    ): Response<AddCardModel>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/check_user")
    suspend fun checkUser(
        @FieldMap params: Map<String, String>
    ): Response<UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/send_money")
    suspend fun sendMoney(
        @FieldMap params: Map<String, String>
    ): Response<UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/request_money")
    suspend fun requestMoney(
        @FieldMap params: Map<String, String>
    ): Response<UserCheckResponse>

    @FormUrlEncoded
    @POST("/v8/payment/wallet/tnx_list")
    suspend fun getTransactionList(
        @FieldMap params: Map<String, String>
    ): Response<TranModel>

    @FormUrlEncoded
    @POST("/v8/payout/list")
    suspend fun payoutListing(
        @FieldMap params: Map<String, String>
    ): Response<PayloutListResponse>

    @FormUrlEncoded
    @POST("/v8/payout/init")
    suspend fun requestPayout(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @POST("/get-ride-reason")
    suspend fun getRideReason(
        @Body params: RequestRideReasoneModel
    ): Response<ReasonListModel>

    @FormUrlEncoded
    @POST("/rate_the_driver")
    suspend fun rateTheDriver(
        @FieldMap params: Map<String, String>
    ): Response<FeedCommonResponse>

    @FormUrlEncoded
    @POST("/polyline/add_update")
    suspend fun updatePolyLine(
        @FieldMap params: Map<String, String>
    ): Response<JsonObject>

    @GET
    suspend fun searchAutoComplete(@Url url: String): Response<JsonObject>

    @GET
    suspend fun searchAutoCompleteOpenPremises(@Url url: String): Response<JsonArray>
}
