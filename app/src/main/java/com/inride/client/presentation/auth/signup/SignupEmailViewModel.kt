package com.inride.client.presentation.auth.signup

import android.content.Context
import android.text.TextUtils
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.SignupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the new SignupEmailActivity.
 * Handles signup (update_user_profile) and login_using_access_token API calls.
 */
@HiltViewModel
class SignupEmailViewModel @Inject constructor(
    private val signupRepository: SignupRepository
) : BaseViewModel() {

    private val _signupState = MutableLiveData<BaseResult<VerifyOTPResponse>>()
    val signupState: LiveData<BaseResult<VerifyOTPResponse>> = _signupState

    private val _loginAccessTokenState = MutableLiveData<BaseResult<VerifyOTPResponse>>()
    val loginAccessTokenState: LiveData<BaseResult<VerifyOTPResponse>> = _loginAccessTokenState

    /**
     * Calls signup / update_user_profile API.
     * Builds params matching old SignupEmailActivity.callApisignUp() exactly.
     */
    fun signUp(
        context: Context,
        name: String,
        email: String,
        referralCode: String,
        gender: String,
        phoneNumber: String,
        countryCode: String
    ) {
        _signupState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            try {
                val params = buildSignupParams(context, name, email, referralCode, gender, phoneNumber, countryCode)
                val result = signupRepository.signUp(params)
                _signupState.postValue(result)
            } catch (e: Exception) {
                _signupState.postValue(BaseResult.Error(e.localizedMessage ?: "Unknown error"))
            }
        }
    }

    /**
     * Calls login_using_access_token API.
     * Builds params matching old SignupEmailActivity.callApiLoginAccessToken() exactly.
     */
    fun loginUsingAccessToken(context: Context) {
        _loginAccessTokenState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            val params = buildLoginAccessTokenParams(context)
            val result = signupRepository.loginUsingAccessToken(params)
            _loginAccessTokenState.postValue(result)
        }
    }

    /**
     * Builds signup params matching old code exactly.
     */
    private fun buildSignupParams(
        context: Context,
        name: String,
        email: String,
        referralCode: String,
        gender: String,
        phoneNumber: String,
        countryCode: String
    ): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["is_access_token_new"] = "1"
        params["signup_onboarding"] = "1"
        if (!TextUtils.isEmpty(name)) {
            params["user_name"] = name
        }
        if (!TextUtils.isEmpty(email)) {
            params["user_email"] = email
        }
        if (!TextUtils.isEmpty(referralCode)) {
            params["referral_by"] = ""
        }
        params["gender"] = gender

        val accessToken = Preferences.get(context, Preferences.ACCESS_TOKEN)
        if (!accessToken.isNullOrEmpty()) {
            params["access_token"] = accessToken
        } else {
            params["phone_no"] = phoneNumber
        }

        params["longitude"] = Preferences.get(context, Preferences.KEY_LONGITUDE) ?: ""
        params["latitude"] = Preferences.get(context, Preferences.KEY_LATITUDE) ?: ""
        params["country_code"] = countryCode
        params["integrated"] = "1"
        params["date_of_birth"] = "1993-12-07T00:00:00.000Z"
        params["referral_code"] = referralCode
        params["country"] = ""
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["device_token"] = Preferences.get(context, Preferences.KEY_DEVICE_TOKEN) ?: ""
        params["unique_device_id"] = "322384d17b8fadd1"
        params["os_version"] = MyApplication.getInstance().osVersion()
        HomeUtil().putDefaultParams(params)
        return params
    }

    /**
     * Builds login access token params matching old code exactly.
     */
    private fun buildLoginAccessTokenParams(context: Context): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["access_token"] = Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["latitude"] = Preferences.get(context, Preferences.KEY_LATITUDE) ?: ""
        params["longitude"] = Preferences.get(context, Preferences.KEY_LONGITUDE) ?: ""
        params["login_type"] = "0"
        HomeUtil().putDefaultParams(params)
        return params
    }
}
