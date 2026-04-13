package com.inride.client.data.repository

import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel
import javax.inject.Inject

/**
 * Repository for language-related API calls.
 * Mirrors old ChangeLanguageActivity network logic.
 */
class ChangeLanguageRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /** Fetches available languages from /fetch_active_locales */
    suspend fun fetchActiveLanguages(params: Map<String, String>): BaseResult<ChangeLanguageModel> {
        return execute { apiServiceNew.getLanguageList(params) }
    }

    /** Changes user language via /v8/customer/update_user_profile (callSignUpApi) */
    suspend fun changeLanguage(params: HashMap<String, String>): BaseResult<VerifyOTPResponse> {
        return execute { apiServiceNew.callSignUpApi(params) }
    }
}
