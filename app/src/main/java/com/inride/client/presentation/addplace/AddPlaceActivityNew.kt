package com.inride.client.presentation.addplace

import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.domain.models.hometab.List
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.receiver.MyReceiver
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import java.util.Locale
import com.inride.client.presentation.addplace.ui.AddPlaceScreen
import com.inride.client.presentation.addplace.ui.AddPlaceUiState
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class AddPlaceActivityNew : BaseComposeActivity() {

    private val viewModel: AddPlaceViewModel by viewModels()
    private var mReceiver: BroadcastReceiver? = null

    private var uiState by mutableStateOf(AddPlaceUiState())

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        parseIntentExtras()
        observeViewModel()

        setContent {
            InRideTheme {
                AddPlaceScreen(
                    uiState = uiState,
                    onBackClick = {
                        Utils.hideKeyboard(this@AddPlaceActivityNew)
                        finish()
                    },
                    onLabelChanged = { text ->
                        uiState = uiState.copy(labelText = text)
                    },
                    onSaveClick = {
                        handleSaveClick()
                    }
                )
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        Utils.hideKeyboard(this)
        super.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) unregisterReceiver(mReceiver)
        } catch (_: Exception) {}
    }

    // ─────────────────────────────────────────────────────────────
    // INTENT PARSING
    // ─────────────────────────────────────────────────────────────

    private fun parseIntentExtras() {
        val lat = intent.getDoubleExtra("latitude", 0.0)
        val lng = intent.getDoubleExtra("longitude", 0.0)
        val fullAddress = intent.getStringExtra("fulladdress") ?: ""
        val addressId = intent.getIntExtra("address_id", 0)
        val addressType = intent.getStringExtra("address_type") ?: ""
        val isSavedLoc = intent.getBooleanExtra("isSavedLocation", false)

        // Derive short address name (before first comma)
        val addressName = if (fullAddress.contains(",")) {
            fullAddress.split(",")[0]
        } else {
            fullAddress
        }

        uiState = uiState.copy(
            latitude = lat,
            longitude = lng,
            fullAddress = fullAddress,
            addressName = addressName,
            addressId = addressId,
            isSavedLocation = isSavedLoc,
            labelText = addressType
        )
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.saveState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isSaving = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isSaving = false)
                    handleSaveSuccess(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isSaving = false)
                    showSomethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SAVE ADDRESS
    // ─────────────────────────────────────────────────────────────

    private fun handleSaveClick() {
        val label = uiState.labelText.trim()
        if (label.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_enter_something), Toast.LENGTH_SHORT).show()
            return
        }

        Utils.hideKeyboard(this)

        if (!MyApplication.getInstance().isOnline()) {
            showSomethingWentWrongDialog()
            return
        }

        val params = HashMap<String, String>().apply {
            if (uiState.addressId != 0) {
                put("address_id", uiState.addressId.toString())
            }
            put("google_place_id", "google_place_id")
            put("address", label)
            put("instructions", uiState.fullAddress)
            put("latitude", uiState.latitude.toString())
            put("longitude", uiState.longitude.toString())
            put("type", "SAVED")
            put("access_token", Preferences.get(this@AddPlaceActivityNew, Preferences.ACCESS_TOKEN))
            HomeUtil().putDefaultParams(this)
        }

        Log.i("callAddAddress-Params", JSONObject(params as Map<*, *>).toString())
        viewModel.saveAddress(params)
    }

    private fun handleSaveSuccess(response: JsonObject?) {
        try {
            if (response == null) return

            val jsonObj = JSONObject(response.toString())
            val dataObj = jsonObj.getJSONObject("data")

            // Update local home-tab cache
            val mList = List().apply {
                isFavorite = true
                latitude = uiState.latitude
                longitude = uiState.longitude
                addressName = uiState.labelText.trim()
                addressDes = uiState.fullAddress
                addressID = dataObj.getInt("insertedId")
            }
            Utils.setSavedAddressOnLocalHomeTab(this, mList, "Saved")

            if (uiState.isSavedLocation) {
                setResult(RESULT_OK)
                finish()
            } else {
                val intent = Intent(this, HomeActivityNew::class.java)
                startActivity(intent)
                finish()
            }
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
            .setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    // ─────────────────────────────────────────────────────────────
    // LANGUAGE
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
