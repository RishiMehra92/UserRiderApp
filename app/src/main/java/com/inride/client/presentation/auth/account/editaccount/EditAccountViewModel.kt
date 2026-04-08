package com.inride.client.presentation.auth.account.editaccount

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.LogouResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.EditAccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

/**
 * ViewModel for EditAccountActivity.
 * Manages update-user-info and upload-profile-image API states.
 */
@HiltViewModel
class EditAccountViewModel @Inject constructor(
    private val repository: EditAccountRepository
) : ViewModel() {

    // ── Update user info (name, gender) ─────────────────────────
    private val _updateInfoState = MutableLiveData<BaseResult<VerifyOTPResponse>>()
    val updateInfoState: LiveData<BaseResult<VerifyOTPResponse>> = _updateInfoState

    fun updateUserInfo(params: HashMap<String, String>) {
        _updateInfoState.value = BaseResult.Loading
        viewModelScope.launch {
            _updateInfoState.value = repository.updateUserInfo(params)
        }
    }

    // ── Upload profile image ────────────────────────────────────
    private val _uploadImageState = MutableLiveData<BaseResult<LogouResponse>>()
    val uploadImageState: LiveData<BaseResult<LogouResponse>> = _uploadImageState

    fun uploadProfileImageOld(
        params: HashMap<String, RequestBody>,
        imagePart: MultipartBody.Part
    ) {
        _uploadImageState.value = BaseResult.Loading
        viewModelScope.launch {
            _uploadImageState.value = repository.uploadProfileImageOld(params, imagePart)
        }
    }

    fun uploadProfileImage(
        url: String,
        params: HashMap<String, RequestBody>,
        imagePart: MultipartBody.Part
    ) {
        _uploadImageState.value = BaseResult.Loading
        viewModelScope.launch {
            _uploadImageState.value = repository.uploadProfileImage(url, params, imagePart)
        }
    }
}
