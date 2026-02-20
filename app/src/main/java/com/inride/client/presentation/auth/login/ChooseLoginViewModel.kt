package com.inride.client.presentation.auth.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.ChooseLoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the new ChooseLogin screen.
 * Handles operator settings API call via coroutines.
 */
@HiltViewModel
class ChooseLoginViewModel @Inject constructor(
    private val chooseLoginRepository: ChooseLoginRepository
) : BaseViewModel() {

    private val _operatorSettingsState = MutableLiveData<BaseResult<JsonObject>>()
    val operatorSettingsState: LiveData<BaseResult<JsonObject>> = _operatorSettingsState

    /**
     * Fetches operator settings (dynamic labels/image).
     * Mirrors old ChooseLoginActivity.callDynamicImage() API call.
     */
    fun fetchOperatorSettings(locale: String, latitude: String, longitude: String) {
        _operatorSettingsState.value = BaseResult.Loading

        viewModelScope.launch(exceptionHandler) {
            val result = chooseLoginRepository.getOperatingSetting(locale, latitude, longitude)
            _operatorSettingsState.postValue(result)
        }
    }
}
