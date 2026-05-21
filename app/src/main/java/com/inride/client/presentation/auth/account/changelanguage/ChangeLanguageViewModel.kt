package com.inride.client.presentation.auth.account.changelanguage

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.settingModel.SettingResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.ChangeLanguageRepository
import com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for ChangeLanguageActivity.
 * Manages fetch-languages and change-language API states.
 */
@HiltViewModel
class ChangeLanguageViewModel @Inject constructor(
    private val repository: ChangeLanguageRepository
) : ViewModel() {

    // ── Fetch active languages ──────────────────────────────────
    private val _languagesState = MutableLiveData<BaseResult<ChangeLanguageModel>>()
    val languagesState: LiveData<BaseResult<ChangeLanguageModel>> = _languagesState

    fun fetchActiveLanguages(params: Map<String, String>) {
        _languagesState.value = BaseResult.Loading
        viewModelScope.launch {
            _languagesState.value = repository.fetchActiveLanguages(params)
        }
    }

    // ── Change language ─────────────────────────────────────────
    private val _changeLanguageState = MutableLiveData<BaseResult<VerifyOTPResponse>>()
    val changeLanguageState: LiveData<BaseResult<VerifyOTPResponse>> = _changeLanguageState

    fun changeLanguage(params: HashMap<String, String>) {
        _changeLanguageState.value = BaseResult.Loading
        viewModelScope.launch {
            _changeLanguageState.value = repository.changeLanguage(params)
        }
    }

    private val _settingsState = MutableLiveData<BaseResult<SettingResponse>>()
    val settingsState: LiveData<BaseResult<SettingResponse>> = _settingsState

    fun getSettings(params: Map<String, String>) {
        _settingsState.value = BaseResult.Loading
        viewModelScope.launch {
            _settingsState.value = repository.getSettings(params)
        }
    }
}
