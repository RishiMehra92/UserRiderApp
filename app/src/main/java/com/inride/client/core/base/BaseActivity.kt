package com.inride.client.core.base

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import com.inride.client.core.util.AppLogger
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.inride.client.presentation.compose.NoInternetBannerOnly
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.inride.client.core.network.NetworkMonitor
import kotlinx.coroutines.launch
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.location.IBaseLocationListener
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.presentation.adapters.ui.DialogSomethingWentWrongBridge
// import com.inride.client.presentation.adapters.ui.DialogUserAccountDeleteBridge
import com.inride.client.presentation.adapters.ui.DialogLowWalletBridge
import com.inride.client.core.util.LocaleHelper
import java.util.Locale

abstract class BaseActivity : AppCompatActivity(), IBaseLocationListener {
    open protected val logger: AppLogger<out Any> = AppLogger.create<BaseActivity>()
    @JvmField
    protected var context: Context = this

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(base))
    }
    
    @JvmField
    var fusedLocationClient: FusedLocationProviderClient? = null

    @JvmField
    var locationManager: LocationManager? = null
    
    private var isShow = false
    private var currentDialog: Dialog? = null

    @SuppressLint("InvalidWakeLockTag")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ChangeLang()
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)

        // White status bar with dark (black) icons across the entire app
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE

        // Observe network state and update status bar color
        observeNetworkForStatusBar()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager?

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager?
        if (pm != null) {
            val wl = pm.newWakeLock(
                PowerManager.LOCATION_MODE_ALL_DISABLED_WHEN_SCREEN_OFF or 
                PowerManager.FULL_WAKE_LOCK or 
                PowerManager.ACQUIRE_CAUSES_WAKEUP, 
                "TAG"
            )
            wl.acquire(20000)
        }

        // Restore BASE_URL early so subclass onCreate() can use ApiClient safely
        if (Constants.BASE_URL.isBlank()) {
            Constants.BASE_URL = Preferences.get(this, Preferences.REMOTE_BASE_URL)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        addNoInternetBanner()
    }

    private fun addNoInternetBanner() {
        val root = findViewById<ViewGroup>(android.R.id.content) ?: return
        
        // Remove existing one if any (prevents duplicates on configuration change if not handled by system)
        val existing = root.findViewWithTag<View>("NO_INTERNET_BANNER")
        if (existing != null) root.removeView(existing)

        val composeView = ComposeView(this).apply {
            tag = "NO_INTERNET_BANNER"
            setViewTreeLifecycleOwner(this@BaseActivity)
            setViewTreeSavedStateRegistryOwner(this@BaseActivity)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                NoInternetBannerOnly()
            }
        }
        
        // Add to the root FrameLayout. It will be on top.
        root.addView(composeView, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun observeNetworkForStatusBar() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                NetworkMonitor.networkState.collect { state ->
                    when (state) {
                        com.inride.client.core.network.NetworkState.DISCONNECTED -> {
                            window.statusBarColor = BANNER_RED
                            @Suppress("DEPRECATION")
                            window.decorView.systemUiVisibility =
                                window.decorView.systemUiVisibility and
                                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                        }
                        com.inride.client.core.network.NetworkState.BACK_ONLINE -> {
                            window.statusBarColor = BANNER_GREEN
                            @Suppress("DEPRECATION")
                            window.decorView.systemUiVisibility =
                                window.decorView.systemUiVisibility and
                                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                        }
                        com.inride.client.core.network.NetworkState.CONNECTED -> {
                            window.statusBarColor = Color.WHITE
                            @Suppress("DEPRECATION")
                            window.decorView.systemUiVisibility =
                                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                        }
                    }
                }
            }
        }
    }

    fun ChangeLang() {
        LocaleHelper.onAttach(this)
    }

    open fun somethingWentWrongDialog() {
        if (isFinishing || isDestroyed) return
        isShow = true
        currentDialog = DialogSomethingWentWrongBridge.showDialog(
            this,
            onCloseClick = {
                Constants.BASE_URL = Preferences.get(this@BaseActivity, Preferences.REMOTE_BASE_URL)
                currentDialog?.dismiss()
                currentDialog = null
                isShow = false
            }
        )
    }

    fun lowWalletDialog(msg: String?) {
        if (isFinishing || isDestroyed) return
        currentDialog = DialogLowWalletBridge.showDialog(
            this,
            onOkClick = {
                currentDialog?.dismiss()
                currentDialog = null
            }
        )
    }

    fun errorDialog(title: String?, desc: String?) {
        if (isFinishing || isDestroyed) return
        isShow = true
        currentDialog = DialogSomethingWentWrongBridge.showDialog(
            this,
            title = title ?: getString(R.string.something_went_wrong),
            description = desc,
            onCloseClick = {
                currentDialog?.dismiss()
                currentDialog = null
                isShow = false
            }
        )
//        currentDialog = DialogUserAccountDeleteBridge.showDialog(
//            this,
//            onDeleteClick = {
//                currentDialog?.dismiss()
//                currentDialog = null
//                isShow = false
//            },
//            onBackClick = {
//                currentDialog?.dismiss()
//                currentDialog = null
//                isShow = false
//            }
//        )
    }

    fun isDialodShow(): Boolean {
        return isShow
    }

    fun fetcurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && 
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        
        fusedLocationClient?.lastLocation?.addOnSuccessListener(this) { location: Location? ->
            if (location != null) {
                if (location.longitude != 0.0) {
                    Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
                    Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
                } else {
                    Toast.makeText(context, getString(R.string.unable_to_fetch_location), Toast.LENGTH_SHORT).show()
                }
            } else {
                locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager?
                if (locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
                    val criteria = Criteria()
                    criteria.accuracy = Criteria.ACCURACY_COARSE
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && 
                        ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        return@addOnSuccessListener
                    }
                    locationManager?.requestSingleUpdate(criteria, this, null)
                } else if (locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true) {
                    val criteria = Criteria()
                    criteria.accuracy = Criteria.ACCURACY_COARSE
                    locationManager?.requestSingleUpdate(criteria, this, null)
                } else {
                    Toast.makeText(this, getString(R.string.please_enable_gps), Toast.LENGTH_SHORT).show()
                    @Suppress("DEPRECATION")
                    startActivityForResult(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 155)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (Constants.BASE_URL.isNullOrEmpty()) {
            val cachedUrl = Preferences.get(context, Preferences.REMOTE_BASE_URL)
            Constants.BASE_URL = Constants.resolveBaseUrl(cachedUrl)
        } else {
            Constants.BASE_URL = Constants.resolveBaseUrl(Constants.BASE_URL)
        }
        println("Base URL" + Constants.BASE_URL)
    }

    override fun onDestroy() {
        // Dismiss current dialog to prevent WindowLeaked
        currentDialog?.let {
            if (it.isShowing) it.dismiss()
        }
        currentDialog = null
        isShow = false
        super.onDestroy()
    }

    override fun onLocationChanged(location: Location) {
        logger.e("CurrentLocationFromBase2: ${location.latitude}")
        Preferences.save(this, Preferences.KEY_LATITUDE, location.latitude.toString())
        Preferences.save(this, Preferences.KEY_LONGITUDE, location.longitude.toString())
    }

    override fun onProviderDisabled(provider: String) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {}
    override fun onGpsStatusChanged(event: Int) {}

    companion object {
        private const val BANNER_RED = 0xFFC91D2B.toInt()
        private const val BANNER_GREEN = 0xFF32BB78.toInt()
    }
}
