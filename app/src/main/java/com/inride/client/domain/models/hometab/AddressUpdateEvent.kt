package com.inride.client.domain.models.hometab

import com.inride.client.domain.models.fetchaddress.Recent
import com.inride.client.domain.models.fetchaddress.SavedAddress

/**
 * Event published when an address (Saved or Recent) is updated or added,
 * allowing the Home screen to refresh its search tabs without a full API reload.
 */
data class AddressUpdateEvent(
    val type: String, // "SAVED", "RECENT", or "REFRESH"
    val savedAddress: SavedAddress? = null,
    val recent: Recent? = null
)
