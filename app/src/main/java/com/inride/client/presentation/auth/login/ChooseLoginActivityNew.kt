package com.inride.client.presentation.auth.login

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.splash.SplashScreenActivityNew
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.presentation.webview.TermaConditionActivityNew
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.auth.login.ui.ChooseLoginScreen
import com.inride.client.presentation.auth.login.ui.BannerState
import com.inride.client.presentation.auth.login.ui.CountryState
import com.inride.client.core.base.BaseComposeActivity

/**
 * NEW Kotlin version of ChooseLoginActivity (MVVM + Hilt + Compose).
 * Replaces the old ChooseLoginActivity for migrated flow.
 * Old ChooseLoginActivity is NOT modified or deleted.
 *
 * Flow: LocationPermissionActivityNew -> SplashScreenActivityNew -> ChooseLoginActivityNew
 */
@AndroidEntryPoint
class ChooseLoginActivityNew : BaseComposeActivity() {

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
    private var dialogState by mutableStateOf<ChooseLoginDialogState>(ChooseLoginDialogState.None)
    private var isDialogShow = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MyApplication.getInstance().mActivity = this
        setupGoogleSignIn()
        setupCountryFlag()

        // ── Compose UI ──────────────────────────────────────────
        setContent {
            InRideTheme {
                ChooseLoginScreen(
                    operatorLabel = operatorLabel,
                    operatorComment = operatorComment,
                    bannerState = bannerState,
                    countryState = countryState,
                    onPhoneClick = {
                        if (hasLocationPermission()) {
                            startActivity(Intent(this, LoginMobileActivityNew::class.java))
                        } else {
                            dialogState = ChooseLoginDialogState.LocationPermission
                        }
                    },
                    onGoogleSignIn = {
                        if (hasLocationPermission()) {
                            launchGoogleSignIn()
                        } else {
                            dialogState = ChooseLoginDialogState.LocationPermission
                        }
                    },
                    onTermsClick = {
                        val intent = Intent(this, TermaConditionActivityNew::class.java)
                        intent.putExtra("Heading", "Terms")
                        startActivity(intent)
                    },
                    onPolicyClick = {
                        val intent = Intent(this, TermaConditionActivityNew::class.java)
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
                                startActivity(Intent(this, SplashScreenActivityNew::class.java))
                                finish()
                            }
                        )
                    }

                    ChooseLoginDialogState.None -> { /* No dialog */ }
                }
            }
        }

        observeOperatorSettings()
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
                Log.d(TAG, "Region detected: ${matched.name} (${matched.dialCode})")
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
            Log.e(TAG, "TelephonyManager error: ${e.message}")
        }
        val localeIso = resources.configuration.locales[0].country
        if (!localeIso.isNullOrEmpty()) return localeIso.uppercase()
        return null
    }

    private fun checkCountryViaIp() {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val apiInterface = com.inride.client.core.network.retrofit.ApiClient.client
                .create(com.inride.client.core.network.retrofit.ApiInterface::class.java)
            val resultCall = apiInterface.getCountry("http://ip-api.com/json")
            resultCall.enqueue(object : retrofit2.Callback<com.inride.client.domain.models.IPCountryCheckModel> {
                override fun onResponse(
                    call: retrofit2.Call<com.inride.client.domain.models.IPCountryCheckModel>,
                    response: retrofit2.Response<com.inride.client.domain.models.IPCountryCheckModel>
                ) {
                    if (response.body()?.status == "success") {
                        val countries = com.mukesh.countrypicker.Country.getAllCountries()
                        countries?.forEach { country ->
                            if (country.name.equals(response.body()!!.country, ignoreCase = true)) {
                                countryState = CountryState(
                                    flagResId = country.flag,
                                    dialCode = country.dialCode
                                )
                                return
                            }
                        }
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<com.inride.client.domain.models.IPCountryCheckModel>,
                    t: Throwable
                ) {
                    Log.d(TAG, "IP country detection failed: ${t.message}")
                }
            })
        } catch (_: Exception) { }
    }

    // -----------------------------------------------------------
    // GOOGLE SIGN-IN
    // -----------------------------------------------------------

    private fun setupGoogleSignIn() {
        val webClientId = getString(R.string.default_web_client_id)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            val account = task.getResult(ApiException::class.java)
            Log.d(TAG, "Google sign-in success: ${account.email}")

            Preferences.save(this, PREF_GOOGLE_NAME, account.displayName ?: "")
            Preferences.save(this, PREF_GOOGLE_EMAIL, account.email ?: "")

            googleSignInClient.signOut().addOnCompleteListener {
                Log.d(TAG, "Google account signed out after capturing data")
            }

            val intent = Intent(this, LoginMobileActivityNew::class.java)
            intent.putExtra("google_email", account.email ?: "")
            intent.putExtra("google_name", account.displayName ?: "")
            intent.putExtra("google_id", account.id ?: "")
            intent.putExtra("login_via", "google")
            startActivity(intent)
        } catch (e: ApiException) {
            Log.e(TAG, "Google sign-in failed: ${e.statusCode}", e)
        }
    }

    private fun launchGoogleSignIn() {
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

    // -----------------------------------------------------------
    // OBSERVE VIEWMODEL
    // -----------------------------------------------------------

    private fun observeOperatorSettings() {
        viewModel.operatorSettingsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Fetching operator settings...")
                }

                is BaseResult.Success -> {
                    resetRetryState()
                    handleOperatorSettingsSuccess(result.data)
                }

                is BaseResult.Error -> {
                    Log.e(TAG, "Operator settings error: ${result.message}")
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

        if (!MyApplication.getInstance().isOnline()) {
            if (bannerState is BannerState.Loading) {
                bannerState = BannerState.Fallback
            }
            return
        }

        // Phase 2A: Skip API call if operator-settings cached within 24h
        val cachedSettings = com.inride.client.data.cache.ApiCacheManager.get(
            this,
            com.inride.client.data.cache.ApiCacheManager.KEY_OPERATOR_SETTINGS_CACHE,
            com.inride.client.data.cache.ApiCacheManager.KEY_OPERATOR_SETTINGS_TIMESTAMP,
            com.inride.client.data.cache.ApiCacheManager.TTL_24_HOURS
        )
        if (cachedSettings != null) {
            Log.d(TAG, "operator-settings: using 24h cached response, skipping API call")
            try {
                val cachedJson = com.google.gson.JsonParser.parseString(cachedSettings).asJsonObject
                handleOperatorSettingsSuccess(cachedJson)
            } catch (e: Exception) {
                Log.e(TAG, "Cache parse error, fetching fresh", e)
                fetchOperatorSettingsFromNetwork()
            }
            return
        }

        fetchOperatorSettingsFromNetwork()
    }

    private fun fetchOperatorSettingsFromNetwork() {
        try {
            val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: ""
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: ""
            val lng = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: ""
            viewModel.fetchOperatorSettings(lang, lat, lng)
        } catch (e: Exception) {
            if (bannerState is BannerState.Loading) {
                bannerState = BannerState.Fallback
            }
            e.printStackTrace()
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
                    Log.d(TAG, "Loaded ${cachedUrls.size} cached banners")
                }
            }

            // Also restore operator label/comment from cache
            val cachedLabel = Preferences.get(this, PREF_CACHED_OPERATOR_LABEL)
            val cachedComment = Preferences.get(this, PREF_CACHED_OPERATOR_COMMENT)
            if (!cachedLabel.isNullOrEmpty()) operatorLabel = cachedLabel
            if (!cachedComment.isNullOrEmpty()) operatorComment = cachedComment
        } catch (e: Exception) {
            Log.e(TAG, "loadCachedBanners error: ${e.message}")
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
            Log.d(TAG, "Saved ${urls.size} banners to cache")
        } catch (e: Exception) {
            Log.e(TAG, "saveBannersToCache error: ${e.message}")
        }
    }

    private fun handleOperatorSettingsSuccess(jsonObject: com.google.gson.JsonObject) {
        try {
            val flag = jsonObject.get("flag")?.asInt ?: return
            Log.d(TAG, "API response flag: $flag")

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
                    if (isDialogShow) {
                        somethingWentWrongDialog()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "handleOperatorSettingsSuccess error", e)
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
                Log.d(TAG, "Banners updated from server (${urls.size} banners)")
            } else {
                Log.d(TAG, "Banners unchanged, using cached version")
            }

            // Always save latest to cache
            saveBannersToCache(urls)
        } catch (e: Exception) {
            Log.e(TAG, "setupBanners error", e)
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
            Log.d(TAG, "API failed but cached banners are displayed, skipping error dialog")
            return
        }
        bannerState = BannerState.Fallback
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

        /** Preference keys for banner caching */
        private const val PREF_CACHED_BANNER_URLS = "cached_banner_urls"
        private const val PREF_CACHED_OPERATOR_LABEL = "cached_operator_label"
        private const val PREF_CACHED_OPERATOR_COMMENT = "cached_operator_comment"
    }
}
