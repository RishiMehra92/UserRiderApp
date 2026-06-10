package com.inride.client.presentation.auth.login

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.telephony.TelephonyManager
import com.inride.client.core.util.AppLogger
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.splash.SplashScreenActivity
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.presentation.webview.TermaConditionActivity
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.auth.login.ui.ChooseLoginScreen
import com.inride.client.presentation.auth.login.ui.BannerState
 import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.presentation.components.CountryState
import org.json.JSONObject
import java.util.Locale


@AndroidEntryPoint
class ChooseLoginActivity : BaseComposeActivity() {

    private val viewModel: ChooseLoginViewModel by viewModels()
 
    private var baseUrls = mutableListOf<String>()
    private var defaultRetried = false

    // Google Sign-In
    private lateinit var googleSignInClient: GoogleSignInClient

    // Compose UI state
    private var operatorLabel by mutableStateOf("")
    private var operatorComment by mutableStateOf("")
    private var bannerState by mutableStateOf<BannerState>(BannerState.Loading)
    private var countryState by mutableStateOf(CountryState())
    private var isGoogleSignInLoading by mutableStateOf(false)
    private var dialogState by mutableStateOf<ChooseLoginDialogState>(ChooseLoginDialogState.None)
    private var isDialogShow = true
    private var suppressStartupRetryDialog = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        suppressStartupRetryDialog = intent.getBooleanExtra(EXTRA_SKIP_STARTUP_RETRY_DIALOG, false)

        MyApplication.getInstance().mActivity = this
        setupGoogleSignIn()
        setupCountryFlag()

        // ── Compose UI ──────────────────────────────────────────
        setThemedContent {
                ChooseLoginScreen(
                    operatorLabel = operatorLabel,
                    operatorComment = operatorComment,
                    bannerState = bannerState,
                    countryState = countryState,
                    isGoogleSignInLoading = isGoogleSignInLoading,
                    onPhoneClick = {
                        if (hasLocationPermission()) {
                            if (isLocationEnabled()) {
                                startActivity(Intent(this, LoginMobileActivity::class.java))
                            } else {
                                displayLocationSettingsRequest()
                            }
                        } else {
                            dialogState = ChooseLoginDialogState.LocationPermission
                        }
                    },
                    onGoogleSignIn = {
                        if (hasLocationPermission()) {
                            if (isLocationEnabled()) {
                                launchGoogleSignIn()
                            } else {
                                displayLocationSettingsRequest()
                            }
                        } else {
                            dialogState = ChooseLoginDialogState.LocationPermission
                        }
                    },
                    onTermsClick = {
                        val intent = Intent(this, TermaConditionActivity::class.java)
                        intent.putExtra("Heading", "Terms")
                        startActivity(intent)
                    },
                    onPolicyClick = {
                        val intent = Intent(this, TermaConditionActivity::class.java)
                        intent.putExtra("Heading", "Policy")
                        startActivity(intent)
                    }
                )

                // Dialog layer
                when (dialogState) {
                    is ChooseLoginDialogState.LocationPermission -> {
                        ChooseLoginLocationDialog(
                            onSettings = {
                                dialogState = ChooseLoginDialogState.None
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                intent.data = Uri.fromParts("package", packageName, null)
                                startActivity(intent)
                            },
                            onCancel = {
                                dialogState = ChooseLoginDialogState.None
                                finish()
                            }
                        )
                    }

                    is ChooseLoginDialogState.TryAgain -> {
                        ChooseLoginTryAgainDialog(
                            onTryAgain = {
                                dialogState = ChooseLoginDialogState.None
                                startActivity(Intent(this, SplashScreenActivity::class.java))
                                finish()
                            }
                        )
                    }

                    ChooseLoginDialogState.None -> { /* No dialog */ }

            }
        }

        callDynamicImage()
    }

    // -----------------------------------------------------------
    // COUNTRY FLAG (using device region detection)
    // -----------------------------------------------------------

    private fun setupCountryFlag() {
        val regionIso = getDeviceRegionIso()
        if (!regionIso.isNullOrEmpty()) {
            val countries = com.mukesh.countrypicker.Country.getAllCountries()
            val matched = countries?.firstOrNull { it.code.equals(regionIso, ignoreCase = true) }
            if (matched != null) {
                countryState = CountryState(
                    flagResId = matched.flag,
                    dialCode = matched.dialCode
                )
                logger.d("Region detected: ${matched.name} (${matched.dialCode})")
                return
            }
        }

        // Fallback: Saudi Arabia
        countryState = CountryState(
            flagResId = R.drawable.flag_arabic,
            dialCode = "+966"
        )

        // Phase 2D: ip-api.com call removed — country detected from SIM/locale.
        // Fallback default (Saudi Arabia) is sufficient when SIM not available.
    }

    private fun getDeviceRegionIso(): String? {
        try {
            val tm = getSystemService(TELEPHONY_SERVICE) as? TelephonyManager
            val simIso = tm?.simCountryIso
            if (!simIso.isNullOrEmpty()) return simIso.uppercase()
            val networkIso = tm?.networkCountryIso
            if (!networkIso.isNullOrEmpty()) return networkIso.uppercase()
        } catch (e: Exception) {
            logger.e("TelephonyManager error: ${e.message}")
        }
        val localeIso = resources.configuration.locales[0].country
        if (!localeIso.isNullOrEmpty()) return localeIso.uppercase()
        return null
    }



    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            // We only need basic profile/email for pre-fill in this flow.
            // Requesting ID token adds extra overhead and can delay sign-in UI.
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isGoogleSignInLoading = false
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            logger.d("Google sign-in success: ${account.email}")

            Preferences.save(this, PREF_GOOGLE_NAME, account.displayName ?: "")
            Preferences.save(this, PREF_GOOGLE_EMAIL, account.email ?: "")

            googleSignInClient.signOut().addOnCompleteListener {
                logger.d("Google account signed out after capturing data")
            }

            val intent = Intent(this, LoginMobileActivity::class.java)
            intent.putExtra("google_email", account.email ?: "")
            intent.putExtra("google_name", account.displayName ?: "")
            intent.putExtra("google_id", account.id ?: "")
            intent.putExtra("login_via", "google")
            startActivity(intent)
        } catch (e: ApiException) {
            logger.e("Google sign-in failed: ${e.statusCode}", e)
        }
    }

    private fun launchGoogleSignIn() {
        isGoogleSignInLoading = true
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    // -----------------------------------------------------------
    // LOCATION PERMISSION CHECK
    // -----------------------------------------------------------

    private fun hasLocationPermission(): Boolean {
        val fine = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun isLocationEnabled(): Boolean {
        val locationManager = getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
               locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
    }

    @Suppress("DEPRECATION")
    private fun displayLocationSettingsRequest() {
        val googleApiClient = com.google.android.gms.common.api.GoogleApiClient.Builder(this)
            .addApi(com.google.android.gms.location.LocationServices.API).build()
        googleApiClient.connect()

        val locationRequest = com.google.android.gms.location.LocationRequest.create().apply {
            priority = com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = 10000
            fastestInterval = 5000
        }

        val builder = com.google.android.gms.location.LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
            .setAlwaysShow(true)

        val result = com.google.android.gms.location.LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build())
        result.setResultCallback { settingsResult ->
            val status = settingsResult.status
            when (status.statusCode) {
                com.google.android.gms.location.LocationSettingsStatusCodes.SUCCESS -> {
                    logger.i("All location settings satisfied.")
                }
                com.google.android.gms.location.LocationSettingsStatusCodes.RESOLUTION_REQUIRED -> {
                    try {
                        status.startResolutionForResult(this@ChooseLoginActivity, 101)
                    } catch (e: android.content.IntentSender.SendIntentException) {
                        logger.i("PendingIntent unable to execute request.")
                    }
                }
                com.google.android.gms.location.LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE -> {
                    logger.i("Location settings inadequate, cannot be fixed here.")
                }
            }
        }
    }

    // -----------------------------------------------------------
    // OBSERVE VIEWMODEL
    // -----------------------------------------------------------

    private fun observeOperatorSettings() {
        viewModel.operatorSettingsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    logger.d("Fetching operator settings...")
                }

                is BaseResult.Success -> {
                    resetRetryState()
                    handleOperatorSettingsSuccess(result.data)
                }

                is BaseResult.Error -> {
                    logger.e("Operator settings error: ${result.message}")
                    onImageApiFailure()
                }
            }
        }
    }

    // -----------------------------------------------------------
    // API CALL
    // -----------------------------------------------------------

    private fun callDynamicImage() {
        // ── Load cached banners instantly ──────────────────────────
        loadCachedBanners()
        loadLoginContentFromRemoteConfig()
    }

    private fun loadLoginContentFromRemoteConfig() {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        val configKey = if (Constants.IS_DEV_MODE) "customer_config_url_dev" else "customer_config_url_live"

        // First apply already-activated values (instant, no network wait)
        applyLoginContentFromRemoteConfigString(remoteConfig.getString(configKey))

        // Then refresh in background and re-apply if new data arrives
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                applyLoginContentFromRemoteConfigString(remoteConfig.getString(configKey))
            } else if (bannerState is BannerState.Loading) {
                bannerState = BannerState.Fallback
            }
        }
    }

    private fun applyLoginContentFromRemoteConfigString(configString: String?) {
        if (configString.isNullOrBlank()) return
        try {
            val json = JSONObject(configString)

            // flash_data_ar.label/desc for Arabic, otherwise flash_data.
            // Fallback chain keeps old behavior if Arabic block is absent.
            val prefLang = Preferences.get(this, Preferences.KEY_LANGUAGE).orEmpty()
            val effectiveLang = if (prefLang.isNotBlank()) prefLang else Locale.getDefault().language
            val isArabic = effectiveLang.equals("ar", ignoreCase = true) ||
                effectiveLang.startsWith("ar-", ignoreCase = true) ||
                effectiveLang.startsWith("ar_", ignoreCase = true)
            val flashData = if (isArabic) {
                json.optJSONObject("flash_data_ar") ?: json.optJSONObject("flash_data")
            } else {
                json.optJSONObject("flash_data") ?: json.optJSONObject("flash_data_ar")
            }
            val label = flashData?.optString("label", "") ?: ""
            val desc = flashData?.optString("desc", "") ?: ""
            if (label.isNotBlank()) operatorLabel = label
            if (desc.isNotBlank()) operatorComment = desc

            // customer_flash_banners.android[0].bannerLink (plus full list for carousel)
            val flashBanners = json.optJSONObject("customer_flash_banners")
            val androidBanners = flashBanners?.optJSONArray("android")
            val iosBanners = flashBanners?.optJSONArray("ios")
            val bannerArray = androidBanners ?: iosBanners

            if (bannerArray != null && bannerArray.length() > 0) {
                val gsonArray = JsonParser.parseString(bannerArray.toString()).asJsonArray
                setupBanners(gsonArray)
            } else if (bannerState !is BannerState.Banners) {
                bannerState = BannerState.Fallback
            }

            if (operatorLabel.isNotBlank()) {
                Preferences.save(this, PREF_CACHED_OPERATOR_LABEL, operatorLabel)
            }
            if (operatorComment.isNotBlank()) {
                Preferences.save(this, PREF_CACHED_OPERATOR_COMMENT, operatorComment)
            }
        } catch (e: Exception) {
            logger.e("Remote config login parse error", e)
            if (bannerState is BannerState.Loading) {
                bannerState = BannerState.Fallback
            }
        }
    }

    /**
     * Loads cached banner URLs from SharedPreferences and displays them
     * immediately so the user doesn't wait for the server response.
     */
    private fun loadCachedBanners() {
        try {
            val cachedJson = Preferences.get(this, PREF_CACHED_BANNER_URLS)
            if (!cachedJson.isNullOrEmpty()) {
                val type = object : TypeToken<List<String>>() {}.type
                val cachedUrls: List<String> = Gson().fromJson(cachedJson, type)
                if (cachedUrls.isNotEmpty()) {
                    bannerState = BannerState.Banners(cachedUrls)
                    logger.d("Loaded ${cachedUrls.size} cached banners")
                }
            }

            // Also restore operator label/comment from cache
            val cachedLabel = Preferences.get(this, PREF_CACHED_OPERATOR_LABEL)
            val cachedComment = Preferences.get(this, PREF_CACHED_OPERATOR_COMMENT)
            if (!cachedLabel.isNullOrEmpty()) operatorLabel = cachedLabel
            if (!cachedComment.isNullOrEmpty()) operatorComment = cachedComment
        } catch (e: Exception) {
            logger.e("loadCachedBanners error: ${e.message}")
        }
    }

    /**
     * Saves banner URLs and operator data to SharedPreferences for instant
     * loading on next app launch.
     */
    private fun saveBannersToCache(urls: List<String>) {
        try {
            val json = Gson().toJson(urls)
            Preferences.save(this, PREF_CACHED_BANNER_URLS, json)
            Preferences.save(this, PREF_CACHED_OPERATOR_LABEL, operatorLabel)
            Preferences.save(this, PREF_CACHED_OPERATOR_COMMENT, operatorComment)
            logger.d("Saved ${urls.size} banners to cache")
        } catch (e: Exception) {
            logger.e("saveBannersToCache error: ${e.message}")
        }
    }

    private fun handleOperatorSettingsSuccess(jsonObject: com.google.gson.JsonObject) {
        try {
            val flag = jsonObject.get("flag")?.asInt ?: return
            logger.d("API response flag: $flag")

            when {
                flag == 143 -> {
                    // Phase 2A: Cache operator-settings response (24h TTL)
                    com.inride.client.data.cache.ApiCacheManager.put(
                        this,
                        com.inride.client.data.cache.ApiCacheManager.KEY_OPERATOR_SETTINGS_CACHE,
                        com.inride.client.data.cache.ApiCacheManager.KEY_OPERATOR_SETTINGS_TIMESTAMP,
                        jsonObject.toString()
                    )

                    val data = jsonObject.getAsJsonObject("data") ?: return

                    if (data.has("operatorParam")) {
                        val operatorParam = data.getAsJsonObject("operatorParam")
                        operatorComment = operatorParam.get("comments")?.asString ?: ""
                        operatorLabel = operatorParam.get("label")?.asString ?: ""
                    }

                    val bannersArray = when {
                        data.has("home_banners") -> data.getAsJsonArray("home_banners")
                        data.has("operatorParam") && data.getAsJsonObject("operatorParam").has("home_banners") ->
                            data.getAsJsonObject("operatorParam").getAsJsonArray("home_banners")
                        data.has("banners") -> data.getAsJsonArray("banners")
                        else -> null
                    }

                    if (bannersArray != null && bannersArray.size() > 0) {
                        setupBanners(bannersArray)
                    } else {
                        bannerState = BannerState.Fallback
                    }
                }

                flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    com.inride.client.core.util.Utils.logoutUser(this, this)
                }

                flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    if (isDialogShow && !suppressStartupRetryDialog) {
                        somethingWentWrongDialog()
                    }
                }
            }
        } catch (e: Exception) {
            logger.e("handleOperatorSettingsSuccess error", e)
            bannerState = BannerState.Fallback
        }
    }

    // -----------------------------------------------------------
    // BANNER SETUP
    // -----------------------------------------------------------

    private fun setupBanners(bannersArray: JsonArray) {
        try {
            val urls = mutableListOf<String>()
            for (i in 0 until bannersArray.size()) {
                val bannerObj = bannersArray[i]
                val url = when {
                    bannerObj.isJsonObject -> {
                        val obj = bannerObj.asJsonObject
                        obj.get("bannerLink")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("banner_link")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("image")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("url")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("banner_url")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("image_url")?.takeIf { !it.isJsonNull }?.asString
                            ?: obj.get("banner_image")?.takeIf { !it.isJsonNull }?.asString
                            ?: ""
                    }
                    bannerObj.isJsonPrimitive -> bannerObj.asString
                    else -> ""
                }
                if (url.isNotEmpty()) urls.add(url)
            }

            if (urls.isEmpty()) {
                bannerState = BannerState.Fallback
                return
            }

            // Only update UI if server data differs from cached data
            val currentBanners = (bannerState as? BannerState.Banners)?.urls.orEmpty()
            if (urls != currentBanners) {
                bannerState = BannerState.Banners(urls)
                logger.d("Banners updated from server (${urls.size} banners)")
            } else {
                logger.d("Banners unchanged, using cached version")
            }

            // Always save latest to cache
            saveBannersToCache(urls)
        } catch (e: Exception) {
            logger.e("setupBanners error", e)
            bannerState = BannerState.Fallback
        }
    }

    // -----------------------------------------------------------
    // URL FALLBACK
    // -----------------------------------------------------------

    private fun onImageApiFailure() {
        val json = Preferences.get(this, Preferences.BASE_URL_LIST)
        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<String>>() {}.type
            baseUrls = Gson().fromJson(json, type)
        }

        if (baseUrls.isEmpty()) {
            if (!defaultRetried) {
                defaultRetried = true
                switchBaseUrl(Constants.BASE_URL_LAST)
                callDynamicImage()
                return
            }
            showDefaultImageWithRetry()
            return
        }

        if (!defaultRetried) {
            val currentUrl = Constants.BASE_URL
            val currentIndex = baseUrls.indexOf(currentUrl)
            val isFreshRetry = currentIndex == -1 || currentUrl == Constants.BASE_URL_LAST
            val nextIndex = if (isFreshRetry) 0 else currentIndex + 1

            if (nextIndex < baseUrls.size) {
                switchBaseUrl(baseUrls[nextIndex])
                callDynamicImage()
                return
            }
        }

        if (!defaultRetried) {
            defaultRetried = true
            switchBaseUrl(Constants.BASE_URL_LAST)
            callDynamicImage()
            return
        }

        resetRetryState()
        showDefaultImageWithRetry()
    }

    private fun switchBaseUrl(url: String) {
        Preferences.save(this, Preferences.REMOTE_BASE_URL, url)
        Constants.BASE_URL = url
    }

    private fun resetRetryState() {
        defaultRetried = false
    }

    private fun showDefaultImageWithRetry() {
        // If cached banners are already showing, skip the error dialog
        if (bannerState is BannerState.Banners) {
            logger.d("API failed but cached banners are displayed, skipping error dialog")
            return
        }
        bannerState = BannerState.Fallback
        if (suppressStartupRetryDialog) {
            logger.d("Suppressing startup retry dialog (launched from logout/session flow)")
            return
        }
        somethingWentWrongDialog()
    }


    private fun somethingWentWrongDialog() {
        isDialogShow = false
        dialogState = ChooseLoginDialogState.TryAgain
    }

    companion object {
        private const val TAG = "ChooseLoginNew"

        /** Preference keys for Google sign-in data (used by SignupName/SignupEmail to pre-fill) */
        const val PREF_GOOGLE_NAME = "google_signup_name"
        const val PREF_GOOGLE_EMAIL = "google_signup_email"
        const val EXTRA_SKIP_STARTUP_RETRY_DIALOG = "extra_skip_startup_retry_dialog"

        /** Preference keys for banner caching */
        private const val PREF_CACHED_BANNER_URLS = "cached_banner_urls"
        private const val PREF_CACHED_OPERATOR_LABEL = "cached_operator_label"
        private const val PREF_CACHED_OPERATOR_COMMENT = "cached_operator_comment"
    }
}
