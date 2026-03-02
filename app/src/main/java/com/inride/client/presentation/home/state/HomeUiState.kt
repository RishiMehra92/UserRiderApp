package com.inride.client.presentation.home.state

import com.inride.client.Models.fetchaddress.FetchAddress
import com.inride.client.Models.hometab.HomeTabListModel
import com.inride.client.Models.settingModel.SettingResponse

/**
 * Immutable UI state for core HomeActivity data.
 * Supports future Compose migration without changing ViewModels.
 */
data class HomeUiState(
    val userAddress: FetchAddress? = null,
    val homeTabList: HomeTabListModel? = null,
    val setting: SettingResponse? = null,
    val walletBalance: Double = 0.0,
    val isInRide: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)
