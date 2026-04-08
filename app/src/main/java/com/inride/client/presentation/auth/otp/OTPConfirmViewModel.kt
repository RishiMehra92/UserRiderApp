package com.inride.client.presentation.auth.otp

import com.inride.client.core.util.AppLogger

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.UniqueIMEIID
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.OTPConfirmRepository
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the new OTPConfirmScreen.
 * Handles resend OTP and verify OTP API calls via coroutines.
 */
@HiltViewModel
class OTPConfirmViewModel @Inject constructor(
    private val otpConfirmRepository: OTPConfirmRepository
) : BaseViewModel() {

    private val logger = AppLogger.create<OTPConfirmViewModel>()

    private val _resendOtpState = MutableLiveData<BaseResult<LoginResponse>>()
    val resendOtpState: LiveData<BaseResult<LoginResponse>> = _resendOtpState

    private val _verifyOtpState = MutableLiveData<BaseResult<VerifyOTPResponse>>()
    val verifyOtpState: LiveData<BaseResult<VerifyOTPResponse>> = _verifyOtpState

    /**
     * Resends login OTP.
     * Builds params matching exactly what old OTPConfirmScreen.apiGenerateLoginOtp() sends.
     */
    fun resendLoginOtp(
        phoneNumber: String,
        countryCode: String,
        latitude: String,
        longitude: String
    ) {
        _resendOtpState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            try {
                val params = buildResendOtpParams(phoneNumber, countryCode, latitude, longitude)
                val result = otpConfirmRepository.resendLoginOtp(params)
                _resendOtpState.postValue(result)
            } catch (e: Exception) {
                logger.e("resendLoginOtp failed", e)
                _resendOtpState.postValue(BaseResult.Error(e.localizedMessage ?: "Resend OTP failed"))
            }
        }
    }

    /**
     * Verifies OTP for login.
     * Builds params matching exactly what old OTPConfirmScreen.apiLoginUsingOtp() sends.
     */
    fun verifyOtp(
        phoneNumber: String,
        countryCode: String,
        otp: String,
        deviceToken: String,
        uniqueDeviceId: String,
        latitude: String,
        longitude: String
    ) {
        _verifyOtpState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            try {
                val params = buildVerifyOtpParams(
                    phoneNumber, countryCode, otp,
                    deviceToken, uniqueDeviceId, latitude, longitude
                )
                val result = otpConfirmRepository.verifyOtp(params)
                _verifyOtpState.postValue(result)
            } catch (e: Exception) {
                logger.e("verifyOtp failed", e)
                _verifyOtpState.postValue(BaseResult.Error(e.localizedMessage ?: "OTP verification failed"))
            }
        }
    }

    /**
     * Builds resend OTP params matching old code exactly.
     */
    private fun buildResendOtpParams(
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

    /**
     * Builds verify OTP params matching old code exactly.
     */
    private fun buildVerifyOtpParams(
        phoneNumber: String,
        countryCode: String,
        otp: String,
        deviceToken: String,
        uniqueDeviceId: String,
        latitude: String,
        longitude: String
    ): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["phone_no"] = phoneNumber
        params[Constants.KEY_COUNTRY_CODE] = countryCode
        params["device_token"] = deviceToken
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["unique_device_id"] = uniqueDeviceId
        params["latitude"] = latitude
        params["longitude"] = longitude
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["login_otp"] = otp
        params["login_type"] = "0"
        HomeUtil().putDefaultParams(params)
        return params
    }
}
