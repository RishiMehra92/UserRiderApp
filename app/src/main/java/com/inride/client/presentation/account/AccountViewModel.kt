package com.inride.client.presentation.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.presentation.account.ProfileModel
import com.inride.client.domain.models.LogouResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.AccountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for AccountActivityNew.
 * Handles logout, delete account, and profile reload via coroutines.
 */
@HiltViewModel
class AccountViewModel @Inject constructor(
    private val repository: AccountRepository
) : ViewModel() {

    private val _logoutState = MutableLiveData<BaseResult<LogouResponse>>()
    val logoutState: LiveData<BaseResult<LogouResponse>> = _logoutState

    private val _deleteAccountState = MutableLiveData<BaseResult<LogouResponse>>()
    val deleteAccountState: LiveData<BaseResult<LogouResponse>> = _deleteAccountState

    private val _profileState = MutableLiveData<BaseResult<ProfileModel>>()
    val profileState: LiveData<BaseResult<ProfileModel>> = _profileState

    fun logoutUser(params: Map<String, String>) {
        _logoutState.value = BaseResult.Loading
        viewModelScope.launch {
            _logoutState.value = repository.logoutUser(params)
        }
    }

    fun deleteAccount(params: Map<String, String>) {
        _deleteAccountState.value = BaseResult.Loading
        viewModelScope.launch {
            _deleteAccountState.value = repository.deleteAccount(params)
        }
    }

    fun reloadProfile(params: Map<String, String>) {
        viewModelScope.launch {
            _profileState.value = repository.reloadMyProfile(params)
        }
    }
}
