package com.inride.client.presentation.auth.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginResponse
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.LoginMobileRepository
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the new LoginMobile screen.
 * Handles generate OTP API call via coroutines.
 */
@HiltViewModel
class LoginMobileViewModel @Inject constructor(
    private val loginMobileRepository: LoginMobileRepository
) : BaseViewModel() {

    private val _otpState = MutableLiveData<BaseResult<LoginResponse>>()
    val otpState: LiveData<BaseResult<LoginResponse>> = _otpState

    /**
     * Calls generate_login_otp API.
     * Builds params matching exactly what old LoginMobileActivity sends.
     */
    fun generateLoginOtp(
        phoneNumber: String,
        countryCode: String,
        latitude: String,
        longitude: String
    ) {
        _otpState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            val params = buildOtpParams(phoneNumber, countryCode, latitude, longitude)
            val result = loginMobileRepository.generateLoginOtp(params)
            _otpState.postValue(result)
        }
    }

    /**
     * Builds OTP params matching exactly what old code sends.
     */
    private fun buildOtpParams(
        phoneNumber: String,
        countryCode: String,
        latitude: String,
        longitude: String
    ): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["phone_no"] = phoneNumber
        params[Constants.KEY_COUNTRY_CODE] = countryCode
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["latitude"] = latitude
        params["longitude"] = longitude
        params["login_type"] = "0"
        HomeUtil().putDefaultParams(params)
        return params
    }
}
