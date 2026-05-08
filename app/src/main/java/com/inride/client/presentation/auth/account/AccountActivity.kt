package com.inride.client.presentation.auth.account

import android.app.AlertDialog
import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.JsonObject
import com.inride.client.R
import android.util.Log
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.presentation.activity.SessionExpiredActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.auth.account.changelanguage.ChangeLanguageActivity
import com.inride.client.presentation.auth.account.editaccount.EditAccountActivity
import com.inride.client.presentation.auth.verifyemail.VerifyEmailActivity
import com.inride.client.presentation.savedlocation.SavedLocationActivity
import com.inride.client.presentation.auth.splash.SplashScreenActivity
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.domain.models.fetchaddress.SavedAddress
import com.google.gson.reflect.TypeToken
import com.google.gson.GsonBuilder
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.presentation.auth.account.ui.AccountScreen
import com.inride.client.presentation.auth.account.ui.AccountUiState
import com.inride.client.presentation.auth.account.ui.SavedLocationItem
import com.inride.client.presentation.savedplace.AddSavedPlaceActivity
import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.LocaleHelper
import com.inride.client.data.remote.request.RequestDeleteAddress
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.activity.result.contract.ActivityResultContracts

/**
 * MVVM + Hilt + Compose replacement for AccountActivity.
 * Old AccountActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class AccountActivity : BaseComposeActivity() {

    private val viewModel: AccountViewModel by viewModels()

    // ── Compose State ────────────────────────────────────────
    private var uiState by mutableStateOf(AccountUiState())

    private val savedLocationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Log.d("SAVED_DEBUG", "savedLocationLauncher: Data changed, refreshing UI")
            refreshUiState()
        }
    }


    companion object {
        private const val TAG = "AccountNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ChangeLang()
        observeLogoutState()
        observeDeleteAccountState()
        observeProfileState()

        setThemedContent {
                AccountScreen(
                    uiState = uiState,
                    onBackClick = { finish() },
                    onEditProfileClick = {
                        startActivity(Intent(this, EditAccountActivity::class.java))
                        @Suppress("DEPRECATION")
                        overridePendingTransition(R.anim.right_in, R.anim.right_out)
                    },
                    onEmailClick = {
                        startActivity(Intent(this, VerifyEmailActivity::class.java))
                        @Suppress("DEPRECATION")
                        overridePendingTransition(R.anim.right_in, R.anim.right_out)
                    },
                    onVerifyEmailClick = {
                        startActivity(Intent(this, VerifyEmailActivity::class.java))
                        @Suppress("DEPRECATION")
                        overridePendingTransition(R.anim.right_in, R.anim.right_out)
                    },
                    onAddFavLocationClick = {
                        val intent = Intent(this, AddSavedPlaceActivity::class.java)
                        savedLocationLauncher.launch(intent)
                    },
                    onManageSavedLocationClick = {
                        val intent = Intent(this, SavedLocationActivity::class.java)
                        savedLocationLauncher.launch(intent)
                    },
                    onChangeLanguageClick = {
                        startActivity(Intent(this, ChangeLanguageActivity::class.java))
                    },
                    onLogoutClick = {
                        uiState = uiState.copy(showLogoutDialog = true)
                    },
                    onDeleteAccountClick = {
                        uiState = uiState.copy(showDeleteAccountDialog = true)
                    },
                    onLogoutConfirm = {
                        uiState = uiState.copy(showLogoutDialog = false)
                        callLogout()
                    },
                    onLogoutDismiss = {
                        uiState = uiState.copy(showLogoutDialog = false)
                    },
                    onDeleteAccountConfirm = {
                        uiState = uiState.copy(showDeleteAccountDialog = false)
                        callDeleteAccount()
                    },
                    onDeleteAccountDismiss = {
                        uiState = uiState.copy(showDeleteAccountDialog = false)
                    },
                    onDeleteSavedLocation = { index ->
                        uiState = uiState.copy(
                            showDeleteSavedDialog = true,
                            deleteSavedTargetIndex = index
                        )
                    },
                    onDeleteSavedConfirm = {
                        val idx = uiState.deleteSavedTargetIndex
                        uiState = uiState.copy(showDeleteSavedDialog = false, deleteSavedTargetIndex = -1)
                        if (idx in uiState.savedLocations.indices) {
                            callDeleteSavedAddress(uiState.savedLocations[idx])
                        }
                    },
                    onDeleteSavedDismiss = {
                        uiState = uiState.copy(showDeleteSavedDialog = false, deleteSavedTargetIndex = -1)
                    }
                )
            }
    }

    override fun onResume() {
        super.onResume()
        reloadProfile()
        refreshUiState()
    }

    // ─────────────────────────────────────────────────────────────
    // UI STATE REFRESH
    // ─────────────────────────────────────────────────────────────

    /**
     * Called by AddedPlaceAdapter (Java) to refresh saved locations after changes.
     */
    fun setLocalList() {
        refreshUiState()
    }

    private fun refreshUiState() {
        val userName = Preferences.get(this, Preferences.USER_NAME) ?: ""
        val userPhone = Preferences.get(this, Preferences.USER_PHONE) ?: ""
        val userEmail = Preferences.get(this, Preferences.USER_EMAIL) ?: ""
        val userImage = Preferences.get(this, Preferences.USER_IMAGE) ?: ""
        val emailVerifyStr = Preferences.get(this, Preferences.EmailVerify) ?: ""
        val emailVerified = try {
            emailVerifyStr.toInt() == 1
        } catch (_: Exception) {
            false
        }

        // Saved locations from KEY_API_SAVED_ADDRESSES (Phase 1A source of truth)
        val savedJson = Preferences.get(this, "KEY_API_SAVED_ADDRESSES")
        Log.d("SAVED_DEBUG", "refreshUiState: KEY_API_SAVED_ADDRESSES raw length = ${savedJson.length}")
        
        val savedItems = if (savedJson.isNotEmpty()) {
            try {
                val gson = GsonBuilder().create()
                val listType = object : TypeToken<List<SavedAddress>>() {}.type
                val apiList: List<SavedAddress> = gson.fromJson(savedJson, listType) ?: emptyList()
                Log.d("SAVED_DEBUG", "refreshUiState: Deserialized KEY_API_SAVED_ADDRESSES count = ${apiList.size}")
                
                apiList.map { item ->
                    SavedLocationItem(
                        addressId = item.id ?: 0,
                        addressName = item.instr ?: "",
                        addressDescription = item.addr ?: ""
                    )
                }
            } catch (e: Exception) {
                Log.e("SAVED_DEBUG", "refreshUiState: Error parsing KEY_API_SAVED_ADDRESSES", e)
                emptyList()
            }
        } else {
            // Fallback to Utils (KEY_HOME_TAB_LIST) if API cache is empty
            val fallback = Utils.getSavedAddres(this) ?: emptyList()
            Log.d("SAVED_DEBUG", "refreshUiState: KEY_API_SAVED_ADDRESSES empty, fallback to Utils count = ${fallback.size}")
            fallback.map { item ->
                SavedLocationItem(
                    addressId = item.addressID,
                    addressName = item.addressName ?: "",
                    addressDescription = item.addressDes ?: ""
                )
            }
        }
        
        Log.d("SAVED_DEBUG", "refreshUiState: Final mapped savedLocations count = ${savedItems.size}")

        uiState = uiState.copy(
            userName = userName,
            userPhone = userPhone,
            userEmail = userEmail,
            userImageUrl = userImage,
            isEmailVerified = emailVerified,
            savedLocations = savedItems
        )
    }

    // ─────────────────────────────────────────────────────────────
    // LOGOUT (mirrors old dialoLogout + logoutAsync)
    // ─────────────────────────────────────────────────────────────

    private fun callLogout() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isLoading = true)
        Utils.hideKeyboard(this)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", accessToken)
            put("is_access_token_new", "1")
            put("latitude", Preferences.get(this@AccountActivity, Preferences.KEY_LATITUDE) ?: "")
            put("longitude", Preferences.get(this@AccountActivity, Preferences.KEY_LONGITUDE) ?: "")
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
        }
        HomeUtil().putDefaultParams(params)

        viewModel.logoutUser(params)
    }

    private fun observeLogoutState() {
        viewModel.logoutState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    logger.d("Logging out...")
                }

                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    val response = result.data

                    when {
                        response.flag == ApiResponseFlags.AUTH_LOGOUT_FAILURE.getOrdinal() -> {
                            Toast.makeText(this, "error", Toast.LENGTH_SHORT).show()
                            Utils.logoutUser(this, this)
                        }

                        response.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        response.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            Utils.logoutUser(this, this)
                        }

                        response.flag == ApiResponseFlags.AUTH_LOGOUT_SUCCESSFUL.getOrdinal() -> {
                            Utils.logoutUser(this, this)
                        }

                        response.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                            showSomethingWentWrongDialog()
                        }
                    }
                }

                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false)
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE ACCOUNT (mirrors old dialogDeleteAccount + DeleteUserAccount)
    // ─────────────────────────────────────────────────────────────

    private fun callDeleteAccount() {
        if (!MyApplication.getInstance().isOnline()) return

        uiState = uiState.copy(isLoading = true)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val params = HashMap<String, String>().apply {
            put("access_token", accessToken)
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("latitude", Preferences.get(this@AccountActivity, Preferences.KEY_LATITUDE) ?: "")
            put("longitude", Preferences.get(this@AccountActivity, Preferences.KEY_LONGITUDE) ?: "")
        }
        HomeUtil().putDefaultParams(params)

        viewModel.deleteAccount(params)
    }

    private fun observeDeleteAccountState() {
        viewModel.deleteAccountState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    logger.d("Deleting account...")
                }

                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false)
                    val response = result.data

                    when {
                        response.flag == ApiResponseFlags.ACTION_FAILED.getOrdinal() -> {
                            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
                        }

                        response.flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> {
                            Preferences.clearPreference(this)
                            startActivity(Intent(this, SplashScreenActivity::class.java))
                            finishAffinity()
                        }

                        else -> {
                            Toast.makeText(
                                this,
                                getString(R.string.we_are_unable_to_process_your_request),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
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
    // RELOAD PROFILE (mirrors old reloadProfileAPI)
    // ─────────────────────────────────────────────────────────────

    private fun reloadProfile() {
        if (!MyApplication.getInstance().isOnline()) return

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val params = HashMap<String, String>().apply {
            put(Constants.KEY_CLIENT_ID, "EEBUOvQq7RRJBxJm")
            put(Constants.KEY_ACCESS_TOKEN, accessToken)
            put("is_access_token_new", "1")
        }
        HomeUtil().putDefaultParams(params)

        viewModel.reloadProfile(params)
    }

    private fun observeProfileState() {
        viewModel.profileState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {} /* handled by isLoading state */

                is BaseResult.Success -> {
                    handleProfileResponse(result.data)
                }

                is BaseResult.Error -> {
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    private fun handleProfileResponse(profile: ProfileModel) {
        try {
            when {
                profile.flag == ApiResponseFlags.PROFILE_INFORMATION.getOrdinal() -> {
                    val userName = profile.userName ?: ""
                    val email = profile.userEmail ?: ""
                    val phoneNo = profile.phoneNo ?: ""
                    val emailVerificationStatus = profile.emailVerificationStatus ?: 0
                    val userImage = profile.userImage ?: ""

                    Preferences.save(this, Preferences.USER_IMAGE, userImage)
                    Preferences.save(this, Preferences.USER_NAME, userName)
                    Preferences.save(this, Preferences.USER_EMAIL, email)
                    Preferences.save(this, Preferences.USER_PHONE, phoneNo)
                    Preferences.save(this, Preferences.EmailVerify, emailVerificationStatus.toString())
                    Preferences.saveInt(this, Preferences.KEY_GENDER, profile.gender ?: 0)

                    // Refresh compose state from updated preferences
                    refreshUiState()
                }

                profile.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                profile.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    Utils.logoutUser(this, this)
                }

                profile.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    showSomethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            showSomethingWentWrongDialog()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SESSION EXPIRED LOGOUT (mirrors old logoutUser method)
    // ─────────────────────────────────────────────────────────────

    fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
                @Suppress("DEPRECATION")
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE SAVED ADDRESS
    // ─────────────────────────────────────────────────────────────

    private fun callDeleteSavedAddress(item: SavedLocationItem) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.client?.create(
                ApiInterface::class.java
            )
            val local = LocaleHelper.getLanguage(MyApplication.getInstance())

            val request = RequestDeleteAddress().apply {
                access_token = Preferences.get(this@AccountActivity, Preferences.ACCESS_TOKEN)
                address_id = item.addressId.toString()
                operator_token = getString(R.string.operator_token)
                client_id = "EEBUOvQq7RRJBxJm"
                locale = local
                app_version = MyApplication.getInstance().appVersion().toString()
                login_type = "0"
                device_type = "0"
                latitude = Preferences.get(this@AccountActivity, Preferences.KEY_LATITUDE)
                longitude = Preferences.get(this@AccountActivity, Preferences.KEY_LONGITUDE)
            }

            apiInterface?.deleteAddress(request)?.enqueue(object : Callback<JsonObject> {
                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {
                    try {
                        if (response.code() == 200) {
                            Utils.deleteSavedAddres(this@AccountActivity, item.addressId, "Saved")
                            
                            // Also update KEY_API_SAVED_ADDRESSES
                            val savedJson = Preferences.get(this@AccountActivity, "KEY_API_SAVED_ADDRESSES")
                            if (savedJson.isNotEmpty()) {
                                try {
                                    val gson = GsonBuilder().create()
                                    val listType = object : TypeToken<List<SavedAddress>>() {}.type
                                    val apiList: MutableList<SavedAddress> = gson.fromJson(savedJson, listType) ?: mutableListOf()
                                    
                                    val iterator = apiList.iterator()
                                    while (iterator.hasNext()) {
                                        if (iterator.next().id == item.addressId) {
                                            iterator.remove()
                                            break
                                        }
                                    }
                                    Preferences.save(this@AccountActivity, "KEY_API_SAVED_ADDRESSES", gson.toJson(apiList))
                                    Log.d("SAVED_DEBUG", "onResponse: Removed id ${item.addressId} from KEY_API_SAVED_ADDRESSES. New count = ${apiList.size}")
                                } catch (e: Exception) {
                                    Log.e("SAVED_DEBUG", "onResponse: Error updating KEY_API_SAVED_ADDRESSES after delete", e)
                                }
                            }
                            
                            refreshUiState()
                            org.greenrobot.eventbus.EventBus.getDefault().post(
                                com.inride.client.domain.models.hometab.AddressUpdateEvent("REFRESH")
                            )
                        } else if (response.code() == 401 || response.code() == 101) {
                            logoutUser()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    t.printStackTrace()
                    Toast.makeText(
                        this@AccountActivity,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS
    // ─────────────────────────────────────────────────────────────

    private fun showSomethingWentWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.something_went_wrong))
            .setMessage(getString(R.string.please_check_your_internet_connection_and_try_again))
            .setPositiveButton(R.string.close) { dialog, _which -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    // ─────────────────────────────────────────────────────────────
    // LANGUAGE (replaces BaseActivity.ChangeLang())
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val myLocale = Locale(lang)
        val res = resources
        val conf: Configuration = res.configuration
        conf.setLocale(myLocale)
        res.updateConfiguration(conf, res.displayMetrics)
    }
}
