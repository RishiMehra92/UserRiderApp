package com.inride.client.presentation.auth.account.changelanguage

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.presentation.auth.account.changelanguage.ui.ChangeLanguageScreen
import com.inride.client.presentation.auth.account.changelanguage.ui.ChangeLanguageUiState
import com.inride.client.presentation.auth.account.changelanguage.ui.LanguageItem
import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.core.util.LocaleHelper
import com.inride.client.core.util.Utils
import com.inride.client.core.util.BiddingTextHelper
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel
import com.inride.client.domain.models.settingModel.SettingResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.presentation.auth.splash.SplashScreenActivity
import com.inride.client.data.cache.ApiCacheManager


@AndroidEntryPoint
class ChangeLanguageActivity : BaseComposeActivity() {

    private val viewModel: ChangeLanguageViewModel by viewModels()

    private var uiState by mutableStateOf(ChangeLanguageUiState())

    private var mReceiver: BroadcastReceiver? = null
    private var selectedLanguage: String = ""
    private var pendingLocalizedSettingsRefresh = false

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val currentLocale = LocaleHelper.getLanguage(this) ?: "en"
        uiState = uiState.copy(selectedLocale = currentLocale)

        setThemedContent {
            ChangeLanguageScreen(
                uiState = uiState,
                onBackClick = { finish() },
                onLanguageSelected = { locale -> 
                    uiState = uiState.copy(selectedLocale = locale)
                    callChangeLanguage(locale) 
                }
            )
        }
        observeViewModel()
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

        viewModel.settingsState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    handleSettingsResponse(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    navigateToSplashAfterLanguageChange()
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
            put("access_token", Preferences.get(this@ChangeLanguageActivity, Preferences.ACCESS_TOKEN))
            HomeUtil().putDefaultParams(this)
        }
        viewModel.fetchActiveLanguages(params)
    }

    private fun handleFetchLanguagesResponse(data: ChangeLanguageModel?) {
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
                    Utils.logoutUser(this, this)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun callChangeLanguage(selectLanguage: String) {
        if (!MyApplication.getInstance().isOnline()) return

        selectedLanguage = selectLanguage
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("updated_locale", selectLanguage)
            put("access_token", Preferences.get(this@ChangeLanguageActivity, Preferences.ACCESS_TOKEN))
            put(Constants.KEY_APP_VERSION, MyApplication.getInstance().appVersion().toString())
            put(Constants.KEY_DEVICE_TYPE, "0")
            put(Constants.KEY_LOGIN_TYPE, "0")
            put(Constants.KEY_OPERATOR_TOKEN, MyApplication.getInstance().getString(R.string.operator_token))
            put(Constants.KEY_CUSTOMER_PACKAGE_NAME, MyApplication.getInstance().packageName)
        }
        viewModel.changeLanguage(params)
    }

    private fun handleChangeLanguageResponse(data: VerifyOTPResponse?) {
        if (data == null) return

        when {
            data.flag == 200 -> {
                ApiCacheManager.invalidateAll(this)
                LocaleHelper.setLocale(this, selectedLanguage)
                pendingLocalizedSettingsRefresh = true
                val settingsParams = HashMap<String, String>().apply {
                    put("access_token", Preferences.get(this@ChangeLanguageActivity, Preferences.ACCESS_TOKEN))
                    HomeUtil().putDefaultParams(this)
                }
                viewModel.getSettings(settingsParams)
            }
            data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                Utils.logoutUser(this, this)
            }
            data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                somethingWentWrongDialog()
            }
        }
    }

    private fun handleSettingsResponse(data: SettingResponse?) {
        if (!pendingLocalizedSettingsRefresh || data == null || data.flag != 200) {
            navigateToSplashAfterLanguageChange()
            return
        }

        val resolvedData = if (data.data != null) {
            data.data
        } else {
            try {
                val decrypted = EncryptionUtils.decrypt(data.encryptData ?: "")
                if (decrypted.isNullOrEmpty()) null
                else Gson().fromJson(
                    decrypted,
                    com.inride.client.domain.models.settingModel.Data::class.java
                )
            } catch (_: Exception) {
                null
            }
        }

        val locale = Preferences.get(this, Preferences.KEY_LANGUAGE).ifEmpty { selectedLanguage }
        val saved = BiddingTextHelper.saveBiddingText(
            context = this,
            biddingText = resolvedData?.biddingText,
            source = "get_settings",
            locale = locale
        )
        android.util.Log.d(
            "BIDDING_TEXT_FLOW",
            "source=language_change\n" +
                "locale=$locale\n" +
                "get_settings_called=true\n" +
                "saved_to_preferences=$saved"
        )
        navigateToSplashAfterLanguageChange()
    }

    private fun navigateToSplashAfterLanguageChange() {
        pendingLocalizedSettingsRefresh = false
        val intent = Intent(this, SplashScreenActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finishAffinity()
    }


    private fun somethingWentWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.app_name))
            .setMessage(getString(R.string.we_are_unable_to_process_your_request))
            .setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }
}
