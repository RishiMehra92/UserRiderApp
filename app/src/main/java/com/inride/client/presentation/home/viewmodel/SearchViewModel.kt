package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.inride.client.core.base.BaseResult
import com.inride.client.core.base.BaseViewModel
import com.inride.client.data.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for search/autocomplete — Google Places autocomplete,
 * self-server search, and on-premises search.
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: HomeRepository
) : BaseViewModel() {

    // ── Google Places Autocomplete ──
    private val _autoCompleteState = MutableLiveData<BaseResult<JsonObject>>()
    val autoCompleteState: LiveData<BaseResult<JsonObject>> = _autoCompleteState

    fun getAutoCompleteApi(
        input: String, location: String, radius: String,
        language: String, key: String
    ) {
        _autoCompleteState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _autoCompleteState.value = repository.getAutoCompleteApi(
                input, location, radius, language, key
            )
        }
    }

    // ── Self-Server Search Autocomplete ──
    private val _searchState = MutableLiveData<BaseResult<JsonObject>>()
    val searchState: LiveData<BaseResult<JsonObject>> = _searchState

    fun searchAutoComplete(url: String) {
        _searchState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _searchState.value = repository.searchAutoComplete(url)
        }
    }

    // ── On-Premises Search Autocomplete ──
    private val _searchOpenPremisesState = MutableLiveData<BaseResult<JsonArray>>()
    val searchOpenPremisesState: LiveData<BaseResult<JsonArray>> = _searchOpenPremisesState

    fun searchAutoCompleteOpenPremises(url: String) {
        _searchOpenPremisesState.value = BaseResult.Loading
        viewModelScope.launch(exceptionHandler) {
            _searchOpenPremisesState.value = repository.searchAutoCompleteOpenPremises(url)
        }
    }
}
