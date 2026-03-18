package com.inride.client.presentation.promocode

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.PromocodeResponse
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.EnterPromocodeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnterPromocodeViewModel @Inject constructor(
    private val repository: EnterPromocodeRepository
) : ViewModel() {

    private val _promoCodeState = MutableLiveData<BaseResult<PromocodeResponse>>()
    val promoCodeState: LiveData<BaseResult<PromocodeResponse>> = _promoCodeState

    fun enterCode(params: Map<String, String>) {
        _promoCodeState.value = BaseResult.Loading
        viewModelScope.launch {
            _promoCodeState.value = repository.enterCode(params)
        }
    }
}
