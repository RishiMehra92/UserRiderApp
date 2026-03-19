package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("authId") @Expose var authId: Int? = null,
    @SerializedName("is_blocked") @Expose var isBlocked: Int? = null,
    @SerializedName("can_request") @Expose var canRequest: Int? = null,
    @SerializedName("user_name") @Expose var userName: String? = null,
    @SerializedName("country_code") @Expose var countryCode: Int? = null,
    @SerializedName("phone_no") @Expose var phoneNo: String? = null,
    @SerializedName("user_email") @Expose var userEmail: String? = null,
    @SerializedName("user_image") @Expose var userImage: String? = null,
    @SerializedName("referral_code") @Expose var referralCode: String? = null,
    @SerializedName("referral_code_used") @Expose var referralCodeUsed: String? = null,
    @SerializedName("date_registered") @Expose var dateRegistered: String? = null,
    @SerializedName("city_reg") @Expose var cityReg: Int? = null,
    @SerializedName("verification_status") @Expose var verificationStatus: Int? = null,
    @SerializedName("rideVerification_status") @Expose var rideVerificationStatus: Int? = null,
    @SerializedName("email_verification_status") @Expose var emailVerificationStatus: Int? = null,
    @SerializedName("operator_id") @Expose var operatorId: Int? = null,
    @SerializedName("access_token") @Expose var accessToken: String? = null,
    @SerializedName("money_in_wallet") @Expose var moneyInWallet: Int? = null,
    @SerializedName("user_id") @Expose var userId: Int? = null,
    @SerializedName("os_version") @Expose var osVersion: String? = null,
    @SerializedName("country") @Expose var country: String? = null,
    @SerializedName("user_debt") @Expose var userDebt: Int? = null,
    @SerializedName("date_verified") @Expose var dateVerified: Any? = null,
    @SerializedName("current_user_status") @Expose var currentUserStatus: Int? = null,
    @SerializedName("userCurrentStatus") @Expose var userCurrentStatus: UserCurrentStatus? = null
)
