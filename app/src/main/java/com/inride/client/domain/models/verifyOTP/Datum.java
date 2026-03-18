
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class Datum {

    public final @NotNull Object userRatings;
    @SerializedName("is_socket")
    @Expose
    private Boolean is_socket = false;
    @SerializedName("user_name")
    @Expose
    private String userName;

    @SerializedName("invite_message")
    @Expose
    private String invite_message;

    @SerializedName("min_recharge_amount")
    @Expose
    private int min_recharge_amount  = 0;

    public Datum(@NotNull Object userRatings) {
        this.userRatings = userRatings;
    }


    public int getMin_recharge_amount() {
        return min_recharge_amount;
    }

    public void setMin_recharge_amount(int min_recharge_amount) {
        this.min_recharge_amount = min_recharge_amount;
    }

    public String getInvite_message() {
        return invite_message;
    }

    public void setInvite_message(String invite_message) {
        this.invite_message = invite_message;
    }

    @SerializedName("country_code")
    @Expose
    private Integer countryCode;
    @SerializedName("phone_no")
    @Expose
    private String phoneNo;
    @SerializedName("user_email")
    @Expose
    private String userEmail;
    @SerializedName("user_image")
    @Expose
    private String userImage;

    @SerializedName("email_verification_status")
    @Expose
    private String emailVerificationStatus;

    @SerializedName("access_token")
    @Expose
    private String accessToken;

    @SerializedName("user_id")
    @Expose
    private String userId;

    @SerializedName("country")
    @Expose
    private String country;


    @SerializedName("userCurrentStatus")
    @Expose
    private UserCurrentStatus userCurrentStatus;
    @SerializedName("is_new_user")
    @Expose
    private Boolean is_new_user;

    @SerializedName("user_gender")
    @Expose
    private String gender;

    @SerializedName("locale")
    @Expose
    private String locale;

    @SerializedName("force_upate_popup")
    @Expose
    private ForceUpdate forceUpdate;

    public ForceUpdate getForceUpdate() {
        return forceUpdate;
    }

    public void setForceUpdate(ForceUpdate forceUpdate) {
        this.forceUpdate = forceUpdate;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    @SerializedName("popup_data")
    @Expose
    private PopupData popupData;

    @SerializedName("inApp_popup_data")
    @Expose
    private InAppPopupData inAppPopupData;

    @SerializedName("referralUsed")
    @Expose
    private String referralUsed;

    @SerializedName("session_timer")
    @Expose
    private Integer session_timer;

    public Integer getSession_timer() {
        return session_timer;
    }

    public void setSession_timer(Integer session_timer) {
        this.session_timer = session_timer;
    }

    @SerializedName("referral_code_used")
    @Expose
    private String referral_code_used;


    @SerializedName("referral")
    @Expose
    private Referral referral;

    @SerializedName("mapPriority")
    @Expose
    private List<MapPriority> mapPriority;


    @SerializedName("APP_TEXT")
    @Expose
    private APP_TEXT APP_TEXT;

    @SerializedName("reverseApiPriority")
    @Expose
    private List<ReverseApiPriority> reverseApiPriority;

    @SerializedName("searchPriority")
    @Expose
    private List<ReverseApiPriority> searchPriority;

    @SerializedName("google_key")
    @Expose
    private String googleKey;

    @SerializedName("update_customer_ride_location_timer")
    @Expose
    private String update_customer_ride_location_timer;

    @SerializedName("sip_server")
    @Expose
    private String sip_server;

    @SerializedName("is_new_promo")
    @Expose
    private Integer is_new_promo = 0;

    @SerializedName("blackListAPI")
    @Expose
    private List<String> blackListAPI;


    @SerializedName("min_payout_amount")
    @Expose
    private int min_payout_amount;

    @SerializedName("payout_note")
    @Expose
    private String payout_note;

    @SerializedName("payout_error_message")
    @Expose
    private String payout_error_message;


    @SerializedName("payout_error_message_low_wallet")
    @Expose
    private String payout_error_message_low_wallet;


    @SerializedName("promo_code_setting")
    @Expose
    private PromoSetting promo_code_setting;

    @SerializedName("is_houry_ride_enabled")
    @Expose
    private int is_houry_ride_enabled = 1;

    @SerializedName("is_wallet_enabled")
    @Expose
    private int is_wallet_enabled = 1;

    @SerializedName("pay_tab")
    @Expose
    private String pay_tab;


    public int getIs_wallet_enabled() {
        return is_wallet_enabled;
    }

    public void setIs_wallet_enabled(int is_wallet_enabled) {
        this.is_wallet_enabled = is_wallet_enabled;
    }

    public String getPay_tab() {
        return pay_tab;
    }

    public void setPay_tab(String pay_tab) {
        this.pay_tab = pay_tab;
    }

    public int getIs_houry_ride_enabled() {
        return is_houry_ride_enabled;
    }

    public void setIs_houry_ride_enabled(int is_houry_ride_enabled) {
        this.is_houry_ride_enabled = is_houry_ride_enabled;
    }

    public int getMin_payout_amount() {
        return min_payout_amount;
    }

    public void setMin_payout_amount(int min_payout_amount) {
        this.min_payout_amount = min_payout_amount;
    }

    public String getPayout_note() {
        return payout_note;
    }

    public void setPayout_note(String payout_note) {
        this.payout_note = payout_note;
    }

    public String getPayout_error_message() {
        return payout_error_message;
    }

    public void setPayout_error_message(String payout_error_message) {
        this.payout_error_message = payout_error_message;
    }

    public String getPayout_error_message_low_wallet() {
        return payout_error_message_low_wallet;
    }

    public void setPayout_error_message_low_wallet(String payout_error_message_low_wallet) {
        this.payout_error_message_low_wallet = payout_error_message_low_wallet;
    }

    public List<String> getBlackListAPI() {
        return blackListAPI;
    }

    public void setBlackListAPI(List<String> blackListAPI) {
        this.blackListAPI = blackListAPI;
    }

    public String getUpdate_customer_ride_location_timer() {
        return update_customer_ride_location_timer;
    }

    public void setUpdate_customer_ride_location_timer(String update_customer_ride_location_timer) {
        this.update_customer_ride_location_timer = update_customer_ride_location_timer;
    }

    public List<ReverseApiPriority> getReverseApiPriority() {
        return reverseApiPriority;
    }

    public void setReverseApiPriority(List<ReverseApiPriority> reverseApiPriority) {
        this.reverseApiPriority = reverseApiPriority;
    }

    public String getGoogleKey() {
        return googleKey;
    }

    public void setGoogleKey(String googleKey) {
        this.googleKey = googleKey;
    }

    public List<MapPriority> getMapPriority() {
        return mapPriority;
    }

    public void setMapPriority(List<MapPriority> mapPriority) {
        this.mapPriority = mapPriority;
    }

    public Referral getReferral() {
        return referral;
    }

    public void setReferral(Referral referral) {
        this.referral = referral;
    }

    public String getReferralUsed() {
        return referralUsed;
    }

    public void setReferralUsed(String referralUsed) {
        this.referralUsed = referralUsed;
    }

    public String getReferral_code_used() {
        return referral_code_used;
    }

    public void setReferral_code_used(String referral_code_used) {
        this.referral_code_used = referral_code_used;
    }

    public Boolean getIs_new_user() {
        return is_new_user;
    }


    public void setIs_new_user(Boolean is_new_user) {
        this.is_new_user = is_new_user;
    }


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(Integer countryCode) {
        this.countryCode = countryCode;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public List<ReverseApiPriority> getSearchPriority() {
        return searchPriority;
    }

    public void setSearchPriority(List<ReverseApiPriority> searchPriority) {
        this.searchPriority = searchPriority;
    }

    public String getEmailVerificationStatus() {
        return emailVerificationStatus;
    }

    public void setEmailVerificationStatus(String emailVerificationStatus) {
        this.emailVerificationStatus = emailVerificationStatus;
    }

    public com.inride.client.domain.models.verifyOTP.APP_TEXT getAPP_TEXT() {
        return APP_TEXT;
    }

    public void setAPP_TEXT(com.inride.client.domain.models.verifyOTP.APP_TEXT APP_TEXT) {
        this.APP_TEXT = APP_TEXT;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }



    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }



    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }



    public UserCurrentStatus getUserCurrentStatus() {
        return userCurrentStatus;
    }

    public void setUserCurrentStatus(UserCurrentStatus userCurrentStatus) {
        this.userCurrentStatus = userCurrentStatus;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public PopupData getPopupData() {
        return popupData;
    }

    public void setPopupData(PopupData popupData) {
        this.popupData = popupData;
    }

    public InAppPopupData getInAppPopupData() {
        return inAppPopupData;
    }

    public void setInAppPopupData(InAppPopupData inAppPopupData) {
        this.inAppPopupData = inAppPopupData;
    }

    public Boolean getIs_socket() {
        return is_socket;
    }

    public void setIs_socket(Boolean is_socket) {
        this.is_socket = is_socket;
    }

    public PromoSetting getPromo_code_setting() {
        return promo_code_setting;
    }

    public void setPromo_code_setting(PromoSetting promo_code_setting) {
        this.promo_code_setting = promo_code_setting;
    }

    public String getSip_server() {
        return sip_server;
    }

    public void setSip_server(String sip_server) {
        this.sip_server = sip_server;
    }


    public Integer getIs_new_promo() {
        return is_new_promo;
    }

    public void setIs_new_promo(Integer is_new_promo) {
        this.is_new_promo = is_new_promo;
    }
}
