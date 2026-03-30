package com.inride.client.presentation.account.changelanguage

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.presentation.account.changelanguage.ui.ChangeLanguageScreen
import com.inride.client.presentation.account.changelanguage.ui.ChangeLanguageUiState
import com.inride.client.presentation.account.changelanguage.ui.LanguageItem
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of ChangeLanguageActivity (MVVM + Hilt + Compose).
 * Old ChangeLanguageActivity.java remains UNTOUCHED.
 */
@AndroidEntryPoint
class ChangeLanguageActivityNew : BaseComposeActivity() {

    private val viewModel: ChangeLanguageViewModel by viewModels()

    private var uiState by mutableStateOf(ChangeLanguageUiState())

    private var mReceiver: BroadcastReceiver? = null
    private var selectedLanguage: String = ""

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        // Read current language
        val currentLang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        uiState = uiState.copy(selectedLocale = currentLang)

        observeViewModel()

        setContent {
            InRideTheme {
                ChangeLanguageScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onLanguageSelected = { locale -> callChangeLanguage(locale) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchActiveLanguages()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        // Fetch languages response
        viewModel.languagesState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    handleFetchLanguagesResponse(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Change language response
        viewModel.changeLanguageState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    handleChangeLanguageResponse(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FETCH ACTIVE LANGUAGES
    // ─────────────────────────────────────────────────────────────

    private fun fetchActiveLanguages() {
        if (!MyApplication.getInstance().isOnline()) return

        val params = HashMap<String, String>().apply {
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("access_token", Preferences.get(this@ChangeLanguageActivityNew, Preferences.ACCESS_TOKEN))
            HomeUtil().putDefaultParams(this)
        }
        viewModel.fetchActiveLanguages(params)
    }

    private fun handleFetchLanguagesResponse(data: com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel?) {
        try {
            if (data == null) return

            when {
                data.flag == 143 -> {
                    val localeList = data.localeSet
                    if (!localeList.isNullOrEmpty()) {
                        val items = localeList.map { localeSet ->
                            LanguageItem(
                                locale = localeSet.locale ?: "",
                                name = localeSet.name ?: ""
                            )
                        }
                        uiState = uiState.copy(languages = items)
                    } else {
                        Toast.makeText(this, getString(R.string.no_data_available), Toast.LENGTH_SHORT).show()
                    }
                }
                data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    com.inride.client.core.util.Utils.logoutUser(this, this)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CHANGE LANGUAGE
    // ─────────────────────────────────────────────────────────────

    fun callChangeLanguage(selectLanguage: String) {
        if (!MyApplication.getInstance().isOnline()) return

        selectedLanguage = selectLanguage
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("updated_locale", selectLanguage)
            put("access_token", Preferences.get(this@ChangeLanguageActivityNew, Preferences.ACCESS_TOKEN))
            put(Constants.KEY_APP_VERSION, MyApplication.getInstance().appVersion().toString())
            put(Constants.KEY_DEVICE_TYPE, "0")
            put(Constants.KEY_LOGIN_TYPE, "0")
            put(Constants.KEY_OPERATOR_TOKEN, MyApplication.getInstance().getString(R.string.operator_token))
            put(Constants.KEY_CUSTOMER_PACKAGE_NAME, MyApplication.getInstance().packageName)
        }
        viewModel.changeLanguage(params)
    }

    private fun handleChangeLanguageResponse(data: com.inride.client.domain.models.verifyOTP.VerifyOTPResponse?) {
        if (data == null) return

        when {
            data.flag == 200 -> {
                Preferences.save(this, Preferences.KEY_LANGUAGE, selectedLanguage)
                changeLang()
                val intent = Intent(this, com.inride.client.presentation.auth.splash.SplashScreenActivityNew::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intent)
            }
            data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                com.inride.client.core.util.Utils.logoutUser(this, this)
            }
            data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                somethingWentWrongDialog()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS
    // ─────────────────────────────────────────────────────────────

    private fun somethingWentWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.app_name))
            .setMessage(getString(R.string.we_are_unable_to_process_your_request))
            .setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    // ─────────────────────────────────────────────────────────────
    // LOCALE HELPERS
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE)
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
