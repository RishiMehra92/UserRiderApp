package com.inride.client.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.inride.client.core.util.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Possible network UI states. */
enum class NetworkState {
    /** Device is online (normal). */
    CONNECTED,
    /** Device has no internet. */
    DISCONNECTED,
    /** Internet just restored — show green "Back Online" for 3 seconds. */
    BACK_ONLINE
}

/**
 * Singleton that monitors network connectivity and exposes a [StateFlow]
 * that any Activity / Composable can collect.
 *
 * Call [init] once from Application.onCreate().
 */
object NetworkMonitor {

    private val logger = AppLogger.create<NetworkMonitor>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isConnected = MutableStateFlow(true)
    /** Raw connectivity boolean. */
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _networkState = MutableStateFlow(NetworkState.CONNECTED)
    /** UI-friendly state including the 3-second "Back Online" phase. */
    val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    private var initialized = false
    private var wasDisconnected = false
    private var backOnlineJob: Job? = null
    
    // Set of networks that currently have internet capability.
    private val validNetworks = mutableSetOf<Network>()

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val applicationContext = context.applicationContext
        val cm = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // Initial setup for existing networks
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                logger.d("onAvailable: $network")
                // Note: We don't add to validNetworks yet; we wait for capabilities to confirm internet.
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                
                logger.d("onCapabilitiesChanged: $network, hasInternet=$hasInternet, isValidated=$isValidated")
                
                if (hasInternet && isValidated) {
                    validNetworks.add(network)
                } else {
                    validNetworks.remove(network)
                }
                updateConnectivityState()
            }

            override fun onLost(network: Network) {
                logger.d("onLost: $network")
                validNetworks.remove(network)
                updateConnectivityState()
            }
        }

        cm.registerNetworkCallback(request, callback)
        
        // Immediate check of current active network to minimize initial flicker
        val activeNetwork = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(activeNetwork)
        if (caps != null && 
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && 
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
            activeNetwork?.let { validNetworks.add(it) }
        }
        updateConnectivityState()
    }

    private fun updateConnectivityState() {
        val isNowConnected = validNetworks.isNotEmpty()
        
        // Dispatch to main thread immediately
        scope.launch {
            if (_isConnected.value != isNowConnected) {
                _isConnected.value = isNowConnected
                handleNetworkStateTransition(isNowConnected)
            }
        }
    }

    private fun handleNetworkStateTransition(connected: Boolean) {
        if (!connected) {
            backOnlineJob?.cancel()
            wasDisconnected = true
            _networkState.value = NetworkState.DISCONNECTED
            logger.d("State -> DISCONNECTED")
        } else if (wasDisconnected) {
            wasDisconnected = false
            _networkState.value = NetworkState.BACK_ONLINE
            logger.d("State -> BACK_ONLINE")
            backOnlineJob?.cancel()
            backOnlineJob = scope.launch {
                delay(3000)
                _networkState.value = NetworkState.CONNECTED
                logger.d("State -> CONNECTED (after sync)")
            }
        } else {
            _networkState.value = NetworkState.CONNECTED
        }
    }
}
