package com.inride.client.presentation.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.inride.client.presentation.home.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    private val _searchResults = MutableLiveData<List<Any>?>()
    val searchResults: LiveData<List<Any>?> = _searchResults

    private val _isSearching = MutableLiveData<Boolean>()
    val isSearching: LiveData<Boolean> = _isSearching

    var currentSearchQuery: String = ""
    var currentSourceType: String? = null

    fun setSearchResults(results: List<Any>?) {
        _searchResults.value = results
    }

    fun setSearching(searching: Boolean) {
        _isSearching.value = searching
    }

    fun clearSearch() {
        currentSearchQuery = ""
        _searchResults.value = null
        _isSearching.value = false
    }
}