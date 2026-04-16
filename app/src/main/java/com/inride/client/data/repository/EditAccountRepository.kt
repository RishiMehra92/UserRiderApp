package com.inride.client.data.repository

import com.inride.client.domain.models.LogouResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiInterface
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

/**
 * Repository for edit-account API calls.
 * Mirrors old EditAccountActivity network logic.
 */
class EditAccountRepository @Inject constructor(
    private val apiServiceNew: ApiInterface
) : BaseRepository() {

    /** Updates user profile info (name, gender) via callSignUpApi */
    suspend fun updateUserInfo(params: HashMap<String, String>): BaseResult<VerifyOTPResponse> {
        return execute { apiServiceNew.callSignUpApi(params) }
    }

    /** Uploads user profile image via multipart upload (Old style - fixed endpoint) */
    suspend fun uploadProfileImageOld(
        params: HashMap<String, RequestBody>,
        imagePart: MultipartBody.Part
    ): BaseResult<LogouResponse> {
        return execute { apiServiceNew.uploadUserProfileImageOld(params, imagePart) }
    }

    /** Uploads user profile image via multipart upload */
    suspend fun uploadProfileImage(
        url: String,
        params: HashMap<String, RequestBody>,
        imagePart: MultipartBody.Part
    ): BaseResult<LogouResponse> {
        return execute { apiServiceNew.uploadUserProfileImage(url, params, imagePart) }
    }
}
