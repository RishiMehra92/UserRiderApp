package com.inride.client.presentation.auth.location

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.inride.client.core.base.BaseComposeActivity
// installSplashScreen removed — not needed, using Lottie splash directly
import com.inride.client.core.util.AppKillService
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.auth.splash.SplashScreenActivity
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.presentation.auth.location.ui.LocationPermissionScreen

@AndroidEntryPoint
class LocationPermissionActivity : BaseComposeActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationManager: LocationManager

    private val permissionsRejected = mutableListOf<String>()
    private val requiredPermissions = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    /**
     * Modern permission launcher using ActivityResultContracts.
     * Replaces the deprecated onRequestPermissionsResult callback.
     */
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            logger.d("All location permissions granted")
            requestNotificationPermissionIfNeeded()
        } else {
            permissions.entries.forEach { (permission, granted) ->
                if (!granted) {
                    logger.d("Permission denied for: $permission")
                    permissionsRejected.add(permission)
                }
            }
            // Permission denied — go to home screen (matches old behavior)
            goToHomeScreen()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Continue regardless of allow/deny; permission is optional for app entry.
        navigateToSplash()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: REMOVE THIS TEST LINE AFTER VERIFYING CUSTOM CRASH LOGGING
        //throw RuntimeException("TEST CRASH FOR CUSTOM CRASH LOGGER")

        setupLanguage()
        startService(Intent(this, AppKillService::class.java))

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Check if permissions already granted
        val permissionsToRequest = findUnGrantedPermissions()
        if (permissionsToRequest.isEmpty()) {
            // All permissions already granted — go directly to splash
            requestNotificationPermissionIfNeeded()
            return
        }

        setThemedContent {
                LocationPermissionScreen(
                    onAllowClick = {
                        val permsToRequest = findUnGrantedPermissions()
                        if (permsToRequest.isNotEmpty()) {
                            permissionLauncher.launch(permsToRequest.toTypedArray())
                        }
                    },
                    onCancelClick = {
                        goToHomeScreen()
                    }
                )
            }
    }

    /**
     * Language setup logic — mirrors old LocationPermissionActivity exactly.
     */
    private fun setupLanguage() {
        var myLanguage = Preferences.get(this, Preferences.KEY_APP_LOCALE)
        if (myLanguage.isEmpty()) {
            myLanguage = Preferences.get(this, Preferences.KEY_LANGUAGE)
        }
        val pastLanguage = Preferences.get(this, Preferences.KEY_DEVICE_LANGUAGE)

        val currentDeviceLanguage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Resources.getSystem().configuration.locales[0].language
        } else {
            "ar"
        }

        logger.e("current_deviceLanguage- $currentDeviceLanguage")

        if (pastLanguage.isEmpty()) {
            // First launch or after preference reset (like logout). Save KEY_DEVICE_LANGUAGE,
            // but preserve any existing user-selected language preference (myLanguage).
            Preferences.save(this, Preferences.KEY_DEVICE_LANGUAGE, currentDeviceLanguage)
            if (myLanguage.isEmpty()) {
                Preferences.save(this, Preferences.KEY_APP_LOCALE, currentDeviceLanguage)
                Preferences.save(this, Preferences.KEY_LANGUAGE, currentDeviceLanguage)
            } else {
                Preferences.save(this, Preferences.KEY_APP_LOCALE, myLanguage)
                Preferences.save(this, Preferences.KEY_LANGUAGE, myLanguage)
            }
        } else if (currentDeviceLanguage == pastLanguage) {
            val resolvedLang = myLanguage.ifEmpty { currentDeviceLanguage }
            Preferences.save(this, Preferences.KEY_APP_LOCALE, resolvedLang)
            Preferences.save(this, Preferences.KEY_LANGUAGE, resolvedLang)
        } else {
            // System language actually changed — update app to match new system language
            Preferences.save(this, Preferences.KEY_APP_LOCALE, currentDeviceLanguage)
            Preferences.save(this, Preferences.KEY_LANGUAGE, currentDeviceLanguage)
            Preferences.save(this, Preferences.KEY_DEVICE_LANGUAGE, currentDeviceLanguage)
        }
        ChangeLang()
    }

    /**
     * Returns list of permissions not yet granted.
     */
    private fun findUnGrantedPermissions(): List<String> {
        return requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Navigate to the new MVVM + Hilt splash screen.
     */
    private fun navigateToSplash() {
        startActivity(Intent(this, SplashScreenActivity::class.java))
        finish()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        navigateToSplash()
    }

    /**
     * Navigate to device home screen (matches old cancel/deny behavior).
     */
    private fun goToHomeScreen() {
        val startMain = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(startMain)
    }

    /**
     * Language change — matches BaseActivity.ChangeLang() behavior.
     */
    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_APP_LOCALE).ifEmpty {
            Preferences.get(this, Preferences.KEY_LANGUAGE)
        }.ifEmpty { "en" }
        val myLocale = Locale(lang)
        val res = resources
        val conf: Configuration = res.configuration
        conf.setLocale(myLocale)
        res.updateConfiguration(conf, res.displayMetrics)
    }

    companion object {
        private const val TAG = "LocationPermNew"
    }
}
