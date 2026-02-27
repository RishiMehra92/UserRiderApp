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
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.inride.client.Utils.AppKillService
import com.inride.client.common.Preferences
import com.inride.client.presentation.auth.splash.SplashScreenActivityNew
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * New Kotlin version of LocationPermissionActivity (MVVM + Hilt migration).
 * Replaces the old LocationPermissionActivity as LAUNCHER.
 * Old LocationPermissionActivity is NOT modified or deleted.
 *
 * Flow: LocationPermissionActivityNew → SplashScreenActivityNew
 */
@AndroidEntryPoint
class LocationPermissionActivityNew : ComponentActivity() {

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
            Log.d(TAG, "All location permissions granted")
            navigateToSplash()
        } else {
            permissions.entries.forEach { (permission, granted) ->
                if (!granted) {
                    Log.d(TAG, "Permission denied for: $permission")
                    permissionsRejected.add(permission)
                }
            }
            // Permission denied — go to home screen (matches old behavior)
            goToHomeScreen()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Dismiss the Android 12+ system splash screen immediately
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setupLanguage()
        startService(Intent(this, AppKillService::class.java))

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Check if permissions already granted
        val permissionsToRequest = findUnGrantedPermissions()
        if (permissionsToRequest.isEmpty()) {
            // All permissions already granted — go directly to splash
            navigateToSplash()
            return
        }

        setContent {
            InRideTheme {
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
    }

    /**
     * Language setup logic — mirrors old LocationPermissionActivity exactly.
     */
    private fun setupLanguage() {
        val myLanguage = Preferences.get(this, Preferences.KEY_LANGUAGE)
        val pastLanguage = Preferences.get(this, Preferences.KEY_DEVICE_LANGUAGE)

        val currentDeviceLanguage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Resources.getSystem().configuration.locales[0].language
        } else {
            "ar"
        }

        Log.e("current_deviceLanguage-", currentDeviceLanguage)

        if (currentDeviceLanguage == pastLanguage) {
            Preferences.save(this, Preferences.KEY_LANGUAGE, myLanguage)
        } else {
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
        startActivity(Intent(this, SplashScreenActivityNew::class.java))
        finish()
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
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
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
