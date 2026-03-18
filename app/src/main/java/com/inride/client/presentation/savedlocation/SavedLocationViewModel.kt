package com.inride.client.presentation.savedlocation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inride.client.domain.models.fetchaddress.FetchAddress
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.SavedLocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for SavedLocationActivityNew.
 * Manages fetch-user-address API state.
 */
@HiltViewModel
class SavedLocationViewModel @Inject constructor(
    private val repository: SavedLocationRepository
) : ViewModel() {

    private val _addressState = MutableLiveData<BaseResult<FetchAddress>>()
    val addressState: LiveData<BaseResult<FetchAddress>> = _addressState

    fun fetchUserAddress(params: Map<String, String>) {
        _addressState.value = BaseResult.Loading
        viewModelScope.launch {
            _addressState.value = repository.fetchUserAddress(params)
        }
    }
}
