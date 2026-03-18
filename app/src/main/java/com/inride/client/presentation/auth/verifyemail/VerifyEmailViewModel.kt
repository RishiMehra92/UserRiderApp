package com.inride.client.presentation.auth.verifyemail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.LogouResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.VerifyEmailRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for VerifyEmailActivityNew.
 * Handles email verification API calls via coroutines.
 */
@HiltViewModel
class VerifyEmailViewModel @Inject constructor(
    private val repository: VerifyEmailRepository
) : ViewModel() {

    private val _verifyEmailState = MutableLiveData<BaseResult<LogouResponse>>()
    val verifyEmailState: LiveData<BaseResult<LogouResponse>> = _verifyEmailState

    fun sendVerifyEmail(
        accessToken: String,
        email: String,
        locale: String,
        operatorToken: String
    ) {
        _verifyEmailState.value = BaseResult.Loading
        viewModelScope.launch {
            val result = repository.sendVerifyEmail(accessToken, email, locale, operatorToken)
            _verifyEmailState.value = result
        }
    }
}
