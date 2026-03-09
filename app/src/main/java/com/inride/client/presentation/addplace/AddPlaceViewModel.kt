package com.inride.client.presentation.addplace

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.AddPlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for AddPlaceActivityNew.
 * Manages save-address API state.
 */
@HiltViewModel
class AddPlaceViewModel @Inject constructor(
    private val repository: AddPlaceRepository
) : ViewModel() {

    private val _saveState = MutableLiveData<BaseResult<JsonObject>>()
    val saveState: LiveData<BaseResult<JsonObject>> = _saveState

    fun saveAddress(params: Map<String, String>) {
        _saveState.value = BaseResult.Loading
        viewModelScope.launch {
            _saveState.value = repository.addSavedLocation(params)
        }
    }
}
