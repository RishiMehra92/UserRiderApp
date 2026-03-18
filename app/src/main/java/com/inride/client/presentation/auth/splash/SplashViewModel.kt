package com.inride.client.presentation.auth.splash

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.SplashRepositoryNew
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the new Splash screen.
 * Handles access-token login via coroutines.
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val splashRepository: SplashRepositoryNew
) : BaseViewModel() {

    private val _loginState = MutableLiveData<BaseResult<VerifyOTPResponse>>()
    val loginState: LiveData<BaseResult<VerifyOTPResponse>> = _loginState

    /**
     * Calls the login API with access token.
     * Builds params exactly like the old SplashScreenActivity.callApiLoginAccessToken().
     */
    fun loginWithAccessToken(
        accessToken: String,
        latitude: String,
        longitude: String,
        deviceToken: String
    ) {
        _loginState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            val params = buildLoginParams(accessToken, latitude, longitude, deviceToken)
            val result = splashRepository.loginUsingAccessToken(params)
            _loginState.postValue(result)
        }
    }

    /**
     * Builds login params matching exactly what old code sends.
     * Reuses HomeUtil.addDefaultParams() to add app_version, device_type, locale, etc.
     */
    private fun buildLoginParams(
        accessToken: String,
        latitude: String,
        longitude: String,
        deviceToken: String
    ): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["access_token"] = accessToken
        params["device_name"] = MyApplication.getInstance().deviceName()
        params["os_version"] = MyApplication.getInstance().osVersion()
        params["country"] = MyApplication.getInstance().country()
        params["latitude"] = latitude
        params["longitude"] = longitude
        params["login_type"] = "0"
        params["initial_login_after_restart"] = "1"
        params["device_token"] = deviceToken

        // Add default params (app_version, device_type, locale, operator_token, package_name)
        HomeUtil.addDefaultParams(params)

        return params
    }
}
