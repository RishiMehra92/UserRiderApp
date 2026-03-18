
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Data {

    @SerializedName("authId")
    @Expose
    private Integer authId;
    @SerializedName("is_blocked")
    @Expose
    private Integer isBlocked;
    @SerializedName("can_request")
    @Expose
    private Integer canRequest;
    @SerializedName("user_name")
    @Expose
    private String userName;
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
    @SerializedName("referral_code")
    @Expose
    private String referralCode;
    @SerializedName("referral_code_used")
    @Expose
    private String referralCodeUsed;
    @SerializedName("date_registered")
    @Expose
    private String dateRegistered;
    @SerializedName("city_reg")
    @Expose
    private Integer cityReg;
    @SerializedName("verification_status")
    @Expose
    private Integer verificationStatus;
    @SerializedName("rideVerification_status")
    @Expose
    private Integer rideVerificationStatus;
    @SerializedName("email_verification_status")
    @Expose
    private Integer emailVerificationStatus;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("access_token")
    @Expose
    private String accessToken;
    @SerializedName("money_in_wallet")
    @Expose
    private Integer moneyInWallet;
    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("os_version")
    @Expose
    private String osVersion;
    @SerializedName("country")
    @Expose
    private String country;
    @SerializedName("user_debt")
    @Expose
    private Integer userDebt;
    @SerializedName("date_verified")
    @Expose
    private Object dateVerified;
    @SerializedName("current_user_status")
    @Expose
    private Integer currentUserStatus;
    @SerializedName("userCurrentStatus")
    @Expose
    private UserCurrentStatus userCurrentStatus;




    public Integer getAuthId() {
        return authId;
    }

    public void setAuthId(Integer authId) {
        this.authId = authId;
    }

    public Integer getIsBlocked() {
        return isBlocked;
    }

    public void setIsBlocked(Integer isBlocked) {
        this.isBlocked = isBlocked;
    }

    public Integer getCanRequest() {
        return canRequest;
    }

    public void setCanRequest(Integer canRequest) {
        this.canRequest = canRequest;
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

    public String getReferralCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public String getReferralCodeUsed() {
        return referralCodeUsed;
    }

    public void setReferralCodeUsed(String referralCodeUsed) {
        this.referralCodeUsed = referralCodeUsed;
    }

    public String getDateRegistered() {
        return dateRegistered;
    }

    public void setDateRegistered(String dateRegistered) {
        this.dateRegistered = dateRegistered;
    }

    public Integer getCityReg() {
        return cityReg;
    }

    public void setCityReg(Integer cityReg) {
        this.cityReg = cityReg;
    }

    public Integer getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(Integer verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public Integer getRideVerificationStatus() {
        return rideVerificationStatus;
    }

    public void setRideVerificationStatus(Integer rideVerificationStatus) {
        this.rideVerificationStatus = rideVerificationStatus;
    }

    public Integer getEmailVerificationStatus() {
        return emailVerificationStatus;
    }

    public void setEmailVerificationStatus(Integer emailVerificationStatus) {
        this.emailVerificationStatus = emailVerificationStatus;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public Integer getMoneyInWallet() {
        return moneyInWallet;
    }

    public void setMoneyInWallet(Integer moneyInWallet) {
        this.moneyInWallet = moneyInWallet;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Integer getUserDebt() {
        return userDebt;
    }

    public void setUserDebt(Integer userDebt) {
        this.userDebt = userDebt;
    }

    public Object getDateVerified() {
        return dateVerified;
    }

    public void setDateVerified(Object dateVerified) {
        this.dateVerified = dateVerified;
    }

    public Integer getCurrentUserStatus() {
        return currentUserStatus;
    }

    public void setCurrentUserStatus(Integer currentUserStatus) {
        this.currentUserStatus = currentUserStatus;
    }

    public UserCurrentStatus getUserCurrentStatus() {
        return userCurrentStatus;
    }

    public void setUserCurrentStatus(UserCurrentStatus userCurrentStatus) {
        this.userCurrentStatus = userCurrentStatus;
    }

}
