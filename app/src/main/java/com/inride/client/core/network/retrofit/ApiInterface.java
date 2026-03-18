package com.inride.client.core.network.retrofit;



import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.Map;

import com.inride.client.presentation.account.ProfileModel;
import com.inride.client.presentation.changelocation.EstimateFairModel;
import com.inride.client.presentation.changelocation.LocChangeModel;
import com.inride.client.domain.models.FeedCommonResponse;
import com.inride.client.domain.models.FetchAddressModel;
import com.inride.client.domain.models.IPCountryCheckModel;
import com.inride.client.domain.models.LoginResponse;
import com.inride.client.domain.models.LogouResponse;
import com.inride.client.domain.models.PromocodeResponse;
import com.inride.client.domain.models.RequestETAModel;
import com.inride.client.domain.models.RequestRideModel;
import com.inride.client.domain.models.RideResponse.RideStatusResponse;
import com.inride.client.domain.models.SettleUserDebt;
import com.inride.client.domain.models.TicketResponse;
import com.inride.client.domain.models.driveNearby.NearDriverModel;
import com.inride.client.domain.models.fetchaddress.FetchAddress;
import com.inride.client.domain.models.hometab.HomeTabListModel;
import com.inride.client.domain.models.isInRide.IsInRideModel;
import com.inride.client.domain.models.regionfare.RegionFareModel;
import com.inride.client.domain.models.rideHistory.RideHistoryModel;
import com.inride.client.domain.models.ridedetails.RideHistoryDetails;
import com.inride.client.domain.models.settingModel.SettingResponse;
import com.inride.client.domain.models.supportchat.SupportHistoryModel;
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse;
import com.inride.client.presentation.schedule.ScheduleNewModel;
import com.inride.client.presentation.ridehistory.UpcomingRideResponse;
import com.inride.client.presentation.wallet.AddCardModel;
import com.inride.client.presentation.wallet.AmountModel.AmountListModel;
import com.inride.client.presentation.wallet.CardItem;
import com.inride.client.presentation.wallet.CardItemDelete;
import com.inride.client.presentation.wallet.CardList;
import com.inride.client.presentation.wallet.CheckUserM.UserCheckResponse;
import com.inride.client.presentation.wallet.Fund.CardItemForPay;
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.client.presentation.wallet.Transaction.Tmodel.TransactionModel;
import com.inride.client.presentation.wallet.TransactionModel.TranModel;
import com.inride.client.presentation.wallet.UpdateP.UpdatePay;
import com.inride.client.presentation.wallet.model.StripeCardResponse;
import com.inride.client.presentation.promotion.Pmodel.PromotionModel;
import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse;
import com.inride.client.presentation.placepicker.legacy.CurrentModel.GetCurrenCityModel;
import com.inride.client.presentation.incomingcall.ChatNotificationRequest;
import com.inride.client.data.remote.request.RequestDeleteAddress;
import com.inride.client.data.remote.request.RequestRideReasoneModel;
import com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel;
import com.inride.client.data.remote.response.driverLook.DriverLookUpModel;
import com.inride.client.data.remote.response.finddriver.FindADriverResponse;
import com.inride.client.data.remote.response.notification.NotificationModel;
import com.inride.client.data.remote.response.reasonModel.ReasonListModel;
import com.inride.client.data.remote.response.rideissue.RideIssueListModel;

import org.json.JSONArray;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Url;


public interface ApiInterface {

//    @POST("signup")
//    @FormUrlEncoded
//    Call<SignupResponse> signup(@FieldMap HashMap<String, String> params);

    @GET
    Call<IPCountryCheckModel> getCountry(@Url String url);



    @FormUrlEncoded
    @POST("/v8/customer/generate_login_otp")
    Call<LoginResponse> generateLoginOtp(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/verify_otp")
    Call<VerifyOTPResponse> verifyOtp(@FieldMap HashMap<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/login_using_access_token")
    Call<VerifyOTPResponse> loginUsingAccessToken(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/login_using_access_token")
    Call<JsonObject> loginUsingAccessTokens(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/get_current_user_status")
    Call<RideStatusResponse> getUserCurrentStatus(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/update_user_profile")
    Call<VerifyOTPResponse> callSignUpApi(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/logout_user")
    Call<LogouResponse> logoutUser(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/delete_account")
    Call<LogouResponse> DeleteAccount(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_locationV8")
    Call<JsonObject> UpdateLocationAPI(@FieldMap Map<String, String> params);


    @GET("/routed-car/route/v1/driving/{srcLng},{srcLat};{destLng},{destLat}")
    Call<JsonObject> createPolyLine(@Path("srcLng") String srcLng, @Path("srcLat") String srcLat, @Path("destLng") String destLng, @Path("destLat") String srdestLatcLat,
                                    @Query("overview") String overview
            , @Query("geometries") String geometries, @Query("steps") String steps );


    @FormUrlEncoded
    @POST("/get_current_city")
    Call<GetCurrenCityModel> getCurrentCity(@FieldMap Map<String, String> params);



    @GET("maps/api/place/autocomplete/json")
    Call<JsonObject> getAutoCompleteApi(@Query("input") String input,
                                        @Query("location") String location,
                                        @Query("radius") String radius,
                                        @Query("language") String language,
                                        @Query("key") String key,
                                        @Query("locale") String locale);


    @GET("maps/api/geocode/json")
    Call<JsonObject> GeoCodeApi(@Query("latlng") String latlng,
                                        @Query("key") String key);



    @GET("/reverse")
    Call<JsonObject> geoCodeNew(@Query("format") String val,
                                @Query("lat") String lat,
                                @Query("lon") String longt,
                                @Query("locale") String locale);

    @Multipart
    @POST("/v8/customer/upload_image")
    Call<LogouResponse> updateUserProfile(@PartMap HashMap<String, RequestBody> params, @Part MultipartBody.Part voiceNote);
//    void updateUserProfile(@Body MultipartTypedOutput params,
//                           Callback<SettleUserDebt> callback);





    @FormUrlEncoded
    @POST("/v8/customer/send_verify_email")
    Call<LogouResponse> sendVerifyEmail(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/reload_my_profile")
    Call<ProfileModel> reloadMyProfile(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/emergency/alert")
    Call<JsonObject> emergencyAlert(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/emergency/disable")
    Call<JsonObject> emergencyAlertDisable(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/get_coupons_and_promotions")
    Call<PromotionModel> getCouponsAndPromotions(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v2/customer/find_a_driver")
    Call<FindADriverResponse> getFindADriver(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/get_region_fare")
    Call<RegionFareModel> getRegionFare(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/rides/driver_lookup")
    Call<DriverLookUpModel> getDriverLookUp(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    Call<ScheduleNewModel> scheduleRide(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v2/customer/find_a_driver_mini")
    Call<FindADriverResponse> getFindADriverMini(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/request_ride")
    Call<RequestRideModel> requestARide(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/cancel_the_request")
    Call<FeedCommonResponse> cancelRide(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    Call<FetchAddressModel> fetchUserAddress(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/fetch_user_address")
    Call<FetchAddress> fetchUserAddressNew(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/city/city_address")
    Call<HomeTabListModel> callHomeTabList(@FieldMap Map<String, String> params);



    @HTTP(method = "DELETE", path = "/v8/customer/delete_address", hasBody = true)
    Call<JsonObject> deleteAddress(@Body RequestDeleteAddress requestDeleteAddress);



    @POST("/v8/customer/rides/get_schedules_ride")
    Call<UpcomingRideResponse> upcomingRides(@Body RequestTransactionHistoryModel params);

    @POST("/v8/customer/rides/get_ride_history")
    Call<RideHistoryModel> getRecentRides(@Body RequestTransactionHistoryModel params);


    @POST("/v8/customer/payment/get_transaction_history")
    Call<TransactionModel> getTransactionHistory(@Body RequestTransactionHistoryModel params);


    @POST("/v8/customer/rides/get_ride_history")
    Call<RideHistoryDetails> getRideDetails(@Body RequestTransactionHistoryModel params);


    @GET("maps/api/place/details/json?fields=geometry")
    Call<JsonObject> getGooglePlaceApi(@Query(value = "place_id") String placeId,
                                       @Query(value = "key") String key);

    @FormUrlEncoded
    @POST("/v8/customer/save_address")
    Call<JsonObject> addSavedLocation(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/remove_pickup_schedule")
    Call<UpcomingRideResponse>  deleteScheduleRide(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/get_wallet_info")
    Call<JsonObject> fetchWalletBalance(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/update_payment_preference")
    Call<JsonObject> updatePaymentPreference(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/get-card-list")
    Call<CardList> getCardList(@FieldMap Map<String, String> params);

    //  @FormUrlEncoded
    @POST("/hyperpay/card/add")
    Call<AddCardModel> addCards(@Body CardItem params);

    @POST("/hyperpay/card/update")
    Call<StripeCardResponse> deleteCardHyperpayNew(@Body CardItemDelete params);

    @POST("/hyperpay/payUsingCard")
    Call<AddCardModel> payCards(@Body CardItemForPay params);

    @FormUrlEncoded
    @POST("/get-amountList ")
    Call<AmountListModel> getAmountList(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/enter_code")
    Call<PromocodeResponse> enterCode(@FieldMap Map<String, String> params);

//    @POST("/get-tickets")
//    Call<TicketResponse> getTicket(@Query("reg_as") String overview,@Query("access_token") String accesstoken);
    @POST("/v8/customer/tickets/get_tickets")
    Call<TicketResponse> getTicket(@Body RequestTransactionHistoryModel ticketModelClass);


    @POST("/v8/customer/support/getRideIssue")
    Call<RideIssueListModel> getRideSummary(@Body RequestTransactionHistoryModel params);


    @Headers("Content-Type: application/json")
    @POST("/get-driver-eta")
    Call<JsonObject>  getDriverETA(@Body RequestETAModel mRequestETAModel);

    @FormUrlEncoded
    @POST("/generate_support_ticket")
    Call<SettleUserDebt>  generateSupportTicket(@FieldMap Map<String, String> params);


    @Headers("Content-Type: application/json")
    @POST("/get-ride-reason")
    Call<ReasonListModel> getRideReason(@Body RequestRideReasoneModel mRequestRideReasoneModel );

    @FormUrlEncoded
    @POST("/rate_the_driver")
    Call<FeedCommonResponse> rateTheDriver(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/refresh_device_token")
    Call<JsonObject> refreshDeviceToken(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/cancel_ride_by_customer")
    Call<SettleUserDebt> cancelRideByCustomer(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/fetch_active_locales")
    Call<ChangeLanguageModel> getLanguageList(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/get_fare_estimate_with_new_drop_location")
    Call<EstimateFairModel> fareEstimateWithNewDrop(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/add_drop_location")
    Call<LocChangeModel> addDropLocation(@FieldMap Map<String, String> params);

    @GET("/v8/general/operater-settings?device_type=0")
    Call<JsonObject> getOperatingSetting(@Query("locale") String locale,@Query("latitude") String latitude,@Query("longitude") String longitude);

    @FormUrlEncoded
    @POST("/v8/city/get_settings")
    Call<SettingResponse> getSetting(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/polyline/add_update")
    Call<JsonObject> updatePolyLine(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/start_my_bid")
    Call<JsonObject> startBid(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/decline_driver_fare")
    Call<JsonObject> decilneDriver(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/accept_driver_fare")
    Call<JsonObject> acceptDriver(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/rides/cancel_my_bid")
    Call<JsonObject> cancleRequestBid(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/accept_updated_fare")
    Call<JsonObject> acceptUpdatedFare(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/decline_updated_fare")
    Call<JsonObject> declinedUpdatedFare(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/v8/customer/rides/updated_my_fare")
    Call<JsonObject> updatedMyFare(@FieldMap HashMap<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payment/init")
    Call<JsonObject> getTransactionID(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payment/updated_payment")
    Call<JsonObject> updatePayment(@FieldMap Map<String, String> params);


    @GET
    Call<JsonObject> getGoogleDirection(@Url String url);

    @GET
    Call<JsonObject> getOpenStreetDirection(@Url String url);

    @GET
    Call<JsonObject> getSelfDirection(@Url String url);

    @GET
    Call<JsonObject> reverseGeocode(@Url String url);

    @FormUrlEncoded
    @POST("/v8/city/get_city_on_set_on_map")
    Call<JsonObject> getCityOnSetOnMap(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/insert_pickup_schedule")
    Call<ScheduleNewModel> scheduleNewRide(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/rides/isIn_ride")
    Call<IsInRideModel> isInRide(@FieldMap Map<String, String> params);

    @GET
    Call<JsonObject> searchAutoComplete(@Url String url);

    @GET
    Call<JsonArray> searchAutoCompleteOpenPremises(@Url String url);

    @FormUrlEncoded
    @POST("/v8/payment/wallet/check_user")
    Call<UserCheckResponse> checkUser(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payment/wallet/send_money")
    Call<UserCheckResponse> sendMoney(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payment/wallet/request_money")
    Call<UserCheckResponse> requestMoney(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payout/init")
    Call<JsonObject> requestPayout(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payout/list")
    Call<PayloutListResponse> payoutListing(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payment/wallet/tnx_list")
    Call<TranModel> getTransactionlist(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST("/v8/payment/wallet/update_payment")
    Call<UpdatePay> updateTxnPayment(@FieldMap Map<String, String> params);


    @FormUrlEncoded
    @POST("/v8/customer/rides/enter_code")
    Call<JsonObject> enterPromoCode(@FieldMap HashMap<String, String> params);

    @Multipart
    @POST
    Call<JsonObject> uploadVoiceNote(@Url String url, @PartMap HashMap<String, RequestBody> params, @Part MultipartBody.Part voiceNote);

    @FormUrlEncoded
    @POST("/generate_support_ticket")
    Call<JsonObject>  generateSupportTicketVoice(@FieldMap Map<String, String> params);


    @POST("v8/driver/chat_notification")
    Call<JsonObject> sendChatNotification(@Body ChatNotificationRequest request);

    @FormUrlEncoded
    @POST("/fetch_pushes_for_user")
    Call<NotificationModel> notificationInbox(@FieldMap Map<String, String> params);

    @FormUrlEncoded
    @POST
    Call<SupportHistoryModel> getRideChat(@Url String url, @FieldMap Map<String, String> params);


    @GET
    Call<ResponseBody> downloadFile(@Url String fileUrl);

}
