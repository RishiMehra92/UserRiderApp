package com.inride.client.data.repository

import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import javax.inject.Inject

/**
 * Repository for Splash screen login.
 * Calls the same endpoint as old SplashScreenActivity
 * but uses coroutines + BaseResult pattern.
 */
class SplashRepositoryNew @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /**
     * Performs access-token-based login.
     * Parameters mirror exactly what the old SplashScreenActivity sends.
     */
    suspend fun loginUsingAccessToken(
        params: HashMap<String, String>
    ): BaseResult<VerifyOTPResponse> {
        return execute { apiServiceNew.loginUsingAccessToken(params) }
    }
}
