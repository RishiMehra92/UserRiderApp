
package com.inride.client.domain.models.LoginOtp;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class UserData {

    @SerializedName("user_name")
    @Expose
    private String userName;
    @SerializedName("user_email")
    @Expose
    private String userEmail;
    @SerializedName("user_image")
    @Expose
    private String userImage;
    @SerializedName("phone_no")
    @Expose
    private String phoneNo;
    @SerializedName("country_code")
    @Expose
    private Integer countryCode;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("wallet_balance")
    @Expose
    private WalletBalance walletBalance;
    @SerializedName("email_verification_status")
    @Expose
    private Integer emailVerificationStatus;
    @SerializedName("auth_key")
    @Expose
    private String authKey;
    @SerializedName("referral_code")
    @Expose
    private String referralCode;
    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("user_identifier")
    @Expose
    private String userIdentifier;
    @SerializedName("meals_enabled")
    @Expose
    private Integer mealsEnabled;
    @SerializedName("fresh_enabled")
    @Expose
    private Integer freshEnabled;
    @SerializedName("grocery_enabled")
    @Expose
    private Integer groceryEnabled;
    @SerializedName("menus_enabled")
    @Expose
    private Integer menusEnabled;
    @SerializedName("pay_enabled")
    @Expose
    private Integer payEnabled;
    @SerializedName("feed_enabled")
    @Expose
    private Integer feedEnabled;
    @SerializedName("pros_enabled")
    @Expose
    private Integer prosEnabled;
    @SerializedName("autos_enabled")
    @Expose
    private Integer autosEnabled;
    @SerializedName("delivery_customer_enabled")
    @Expose
    private Integer deliveryCustomerEnabled;
    @SerializedName("emergency_contacts")
    @Expose
    private List<Object> emergencyContacts = null;
    @SerializedName("default_client_id")
    @Expose
    private String defaultClientId;
    @SerializedName("promotions")
    @Expose
    private List<Promotion> promotions = null;
    @SerializedName("coupons")
    @Expose
    private List<Object> coupons = null;
    @SerializedName("sharing_og_title")
    @Expose
    private String sharingOgTitle;
    @SerializedName("slide_checkout_pay_enabled")
    @Expose
    private Integer slideCheckoutPayEnabled;
    @SerializedName("show_jeanie_help_text")
    @Expose
    private String showJeanieHelpText;
    @SerializedName("payment_gateway_mode_config_data")
    @Expose
    private List<Object> paymentGatewayModeConfigData = null;
    @SerializedName("expand_jeanie")
    @Expose
    private Integer expandJeanie;
    @SerializedName("expanded_genie_text")
    @Expose
    private String expandedGenieText;
    @SerializedName("show_home")
    @Expose
    private Integer showHome;
    @SerializedName("referrals_count")
    @Expose
    private Integer referralsCount;
    @SerializedName("referral_earned_total")
    @Expose
    private Integer referralEarnedTotal;
    @SerializedName("referral_earned_today")
    @Expose
    private Integer referralEarnedToday;
    @SerializedName("operator_name")
    @Expose
    private String operatorName;
    @SerializedName("user_ratings")
    @Expose
    private Double userRatings;

    @SerializedName("signup_onboarding")
    @Expose
    private Integer signup_onboarding;
    @SerializedName("manual_select")
    @Expose
    private String manualSelect;
//    @SerializedName("popup")
//    @Expose
//    private Popup popup;
    @SerializedName("gcm_intent")
    @Expose
    private Integer gcmIntent;
    @SerializedName("support_number")
    @Expose
    private String supportNumber;
    @SerializedName("user_saved_addresses")
    @Expose
    private List<Object> userSavedAddresses = null;
    @SerializedName("invite_earn_screen_image_ios")
    @Expose
    private String inviteEarnScreenImageIos;
    @SerializedName("invite_earn_screen_image_android")
    @Expose
    private String inviteEarnScreenImageAndroid;
    @SerializedName("public_access_token")
    @Expose
    private String publicAccessToken;
    @SerializedName("menu")
    @Expose
    private List<Menu> menu = null;
    @SerializedName("city")
    @Expose
    private String city;
    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("topup_card_enabled")
    @Expose
    private Integer topupCardEnabled;
    @SerializedName("referral_activity_enabled")
    @Expose
    private String referralActivityEnabled;
    @SerializedName("referral_leaderboard_enabled")
    @Expose
    private String referralLeaderboardEnabled;
    @SerializedName("show_home_screen")
    @Expose
    private Integer showHomeScreen;
    @SerializedName("notification_preference_enabled")
    @Expose
    private String notificationPreferenceEnabled;
    @SerializedName("c2d_referral_enabled")
    @Expose
    private Integer c2dReferralEnabled;
    @SerializedName("city_reg")
    @Expose
    private String cityReg;
    @SerializedName("rate_app")
    @Expose
    private Integer rateApp;
    @SerializedName("rate_app_dialog_content")
    @Expose
    private RateAppDialogContent rateAppDialogContent;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public Integer getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(Integer countryCode) {
        this.countryCode = countryCode;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public WalletBalance getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(WalletBalance walletBalance) {
        this.walletBalance = walletBalance;
    }

    public Integer getEmailVerificationStatus() {
        return emailVerificationStatus;
    }

    public void setEmailVerificationStatus(Integer emailVerificationStatus) {
        this.emailVerificationStatus = emailVerificationStatus;
    }

    public String getAuthKey() {
        return authKey;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserIdentifier() {
        return userIdentifier;
    }

    public void setUserIdentifier(String userIdentifier) {
        this.userIdentifier = userIdentifier;
    }

    public Integer getMealsEnabled() {
        return mealsEnabled;
    }

    public void setMealsEnabled(Integer mealsEnabled) {
        this.mealsEnabled = mealsEnabled;
    }

    public Integer getFreshEnabled() {
        return freshEnabled;
    }

    public void setFreshEnabled(Integer freshEnabled) {
        this.freshEnabled = freshEnabled;
    }

    public Integer getGroceryEnabled() {
        return groceryEnabled;
    }

    public void setGroceryEnabled(Integer groceryEnabled) {
        this.groceryEnabled = groceryEnabled;
    }

    public Integer getMenusEnabled() {
        return menusEnabled;
    }

    public void setMenusEnabled(Integer menusEnabled) {
        this.menusEnabled = menusEnabled;
    }

    public Integer getPayEnabled() {
        return payEnabled;
    }

    public void setPayEnabled(Integer payEnabled) {
        this.payEnabled = payEnabled;
    }

    public Integer getFeedEnabled() {
        return feedEnabled;
    }

    public void setFeedEnabled(Integer feedEnabled) {
        this.feedEnabled = feedEnabled;
    }

    public Integer getProsEnabled() {
        return prosEnabled;
    }

    public void setProsEnabled(Integer prosEnabled) {
        this.prosEnabled = prosEnabled;
    }

    public Integer getAutosEnabled() {
        return autosEnabled;
    }

    public void setAutosEnabled(Integer autosEnabled) {
        this.autosEnabled = autosEnabled;
    }

    public Integer getDeliveryCustomerEnabled() {
        return deliveryCustomerEnabled;
    }

    public void setDeliveryCustomerEnabled(Integer deliveryCustomerEnabled) {
        this.deliveryCustomerEnabled = deliveryCustomerEnabled;
    }

    public List<Object> getEmergencyContacts() {
        return emergencyContacts;
    }

    public void setEmergencyContacts(List<Object> emergencyContacts) {
        this.emergencyContacts = emergencyContacts;
    }

    public String getDefaultClientId() {
        return defaultClientId;
    }

    public void setDefaultClientId(String defaultClientId) {
        this.defaultClientId = defaultClientId;
    }

    public List<Promotion> getPromotions() {
        return promotions;
    }

    public void setPromotions(List<Promotion> promotions) {
        this.promotions = promotions;
    }

    public List<Object> getCoupons() {
        return coupons;
    }

    public void setCoupons(List<Object> coupons) {
        this.coupons = coupons;
    }

    public String getSharingOgTitle() {
        return sharingOgTitle;
    }

    public void setSharingOgTitle(String sharingOgTitle) {
        this.sharingOgTitle = sharingOgTitle;
    }

    public Integer getSlideCheckoutPayEnabled() {
        return slideCheckoutPayEnabled;
    }

    public void setSlideCheckoutPayEnabled(Integer slideCheckoutPayEnabled) {
        this.slideCheckoutPayEnabled = slideCheckoutPayEnabled;
    }

    public String getShowJeanieHelpText() {
        return showJeanieHelpText;
    }

    public void setShowJeanieHelpText(String showJeanieHelpText) {
        this.showJeanieHelpText = showJeanieHelpText;
    }

    public List<Object> getPaymentGatewayModeConfigData() {
        return paymentGatewayModeConfigData;
    }

    public void setPaymentGatewayModeConfigData(List<Object> paymentGatewayModeConfigData) {
        this.paymentGatewayModeConfigData = paymentGatewayModeConfigData;
    }

    public Integer getExpandJeanie() {
        return expandJeanie;
    }

    public void setExpandJeanie(Integer expandJeanie) {
        this.expandJeanie = expandJeanie;
    }

    public String getExpandedGenieText() {
        return expandedGenieText;
    }

    public void setExpandedGenieText(String expandedGenieText) {
        this.expandedGenieText = expandedGenieText;
    }

    public Integer getShowHome() {
        return showHome;
    }

    public void setShowHome(Integer showHome) {
        this.showHome = showHome;
    }

    public Integer getReferralsCount() {
        return referralsCount;
    }

    public void setReferralsCount(Integer referralsCount) {
        this.referralsCount = referralsCount;
    }

    public Integer getReferralEarnedTotal() {
        return referralEarnedTotal;
    }

    public void setReferralEarnedTotal(Integer referralEarnedTotal) {
        this.referralEarnedTotal = referralEarnedTotal;
    }

    public Integer getReferralEarnedToday() {
        return referralEarnedToday;
    }

    public void setReferralEarnedToday(Integer referralEarnedToday) {
        this.referralEarnedToday = referralEarnedToday;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public Double getUserRatings() {
        return userRatings;
    }

    public Integer getSignup_onboarding() {
        return signup_onboarding;
    }

    public void setSignup_onboarding(Integer signup_onboarding) {
        this.signup_onboarding = signup_onboarding;
    }

    public void setUserRatings(Double userRatings) {
        this.userRatings = userRatings;
    }

    public String getManualSelect() {
        return manualSelect;
    }

    public void setManualSelect(String manualSelect) {
        this.manualSelect = manualSelect;
    }

//    public Popup getPopup() {
//        return popup;
//    }
//
//    public void setPopup(Popup popup) {
//        this.popup = popup;
//    }

    public Integer getGcmIntent() {
        return gcmIntent;
    }

    public void setGcmIntent(Integer gcmIntent) {
        this.gcmIntent = gcmIntent;
    }

    public String getSupportNumber() {
        return supportNumber;
    }

    public void setSupportNumber(String supportNumber) {
        this.supportNumber = supportNumber;
    }

    public List<Object> getUserSavedAddresses() {
        return userSavedAddresses;
    }

    public void setUserSavedAddresses(List<Object> userSavedAddresses) {
        this.userSavedAddresses = userSavedAddresses;
    }

    public String getInviteEarnScreenImageIos() {
        return inviteEarnScreenImageIos;
    }

    public void setInviteEarnScreenImageIos(String inviteEarnScreenImageIos) {
        this.inviteEarnScreenImageIos = inviteEarnScreenImageIos;
    }

    public String getInviteEarnScreenImageAndroid() {
        return inviteEarnScreenImageAndroid;
    }

    public void setInviteEarnScreenImageAndroid(String inviteEarnScreenImageAndroid) {
        this.inviteEarnScreenImageAndroid = inviteEarnScreenImageAndroid;
    }

    public String getPublicAccessToken() {
        return publicAccessToken;
    }

    public void setPublicAccessToken(String publicAccessToken) {
        this.publicAccessToken = publicAccessToken;
    }

    public List<Menu> getMenu() {
        return menu;
    }

    public void setMenu(List<Menu> menu) {
        this.menu = menu;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public Integer getTopupCardEnabled() {
        return topupCardEnabled;
    }

    public void setTopupCardEnabled(Integer topupCardEnabled) {
        this.topupCardEnabled = topupCardEnabled;
    }

    public String getReferralActivityEnabled() {
        return referralActivityEnabled;
    }

    public void setReferralActivityEnabled(String referralActivityEnabled) {
        this.referralActivityEnabled = referralActivityEnabled;
    }

    public String getReferralLeaderboardEnabled() {
        return referralLeaderboardEnabled;
    }

    public void setReferralLeaderboardEnabled(String referralLeaderboardEnabled) {
        this.referralLeaderboardEnabled = referralLeaderboardEnabled;
    }

    public Integer getShowHomeScreen() {
        return showHomeScreen;
    }

    public void setShowHomeScreen(Integer showHomeScreen) {
        this.showHomeScreen = showHomeScreen;
    }

    public String getNotificationPreferenceEnabled() {
        return notificationPreferenceEnabled;
    }

    public void setNotificationPreferenceEnabled(String notificationPreferenceEnabled) {
        this.notificationPreferenceEnabled = notificationPreferenceEnabled;
    }

    public Integer getC2dReferralEnabled() {
        return c2dReferralEnabled;
    }

    public void setC2dReferralEnabled(Integer c2dReferralEnabled) {
        this.c2dReferralEnabled = c2dReferralEnabled;
    }

    public String getCityReg() {
        return cityReg;
    }

    public void setCityReg(String cityReg) {
        this.cityReg = cityReg;
    }

    public Integer getRateApp() {
        return rateApp;
    }

    public void setRateApp(Integer rateApp) {
        this.rateApp = rateApp;
    }

    public RateAppDialogContent getRateAppDialogContent() {
        return rateAppDialogContent;
    }

    public void setRateAppDialogContent(RateAppDialogContent rateAppDialogContent) {
        this.rateAppDialogContent = rateAppDialogContent;
    }

}
