package com.inride.client.core.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.telephony.TelephonyManager
import android.util.Base64
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.inride.client.domain.models.IPCountryCheckModel
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.activity.SelectCountryActivityNew
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import java.io.ByteArrayOutputStream

/**
 * Shared helper for country picker functionality.
 * Used by both LoginMobileActivityNew and ChooseLoginActivityNew.
 *
 * Usage:
 *   1. Call registerCountryPickerLauncher() in the activity (before onCreate super call or as property init)
 *   2. Call setupCountryFlag() after binding is ready
 *   3. Use the returned launcher to launch SelectCountryActivity on click
 */
object CountryPickerHelper {

    private const val TAG = "CountryPickerHelper"

    /**
     * Registers an ActivityResultLauncher for country picker.
     * Must be called during activity initialization (before STARTED state).
     *
     * @param activity The ComponentActivity registering the launcher
     * @param ivFlag The ImageView displaying the flag
     * @param tvCountryCode The TextView displaying the country dial code
     * @return ActivityResultLauncher to launch SelectCountryActivity
     */
    fun registerCountryPickerLauncher(
        activity: ComponentActivity,
        ivFlag: () -> ImageView,
        tvCountryCode: () -> TextView
    ): ActivityResultLauncher<Intent> {
        return activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.data != null) {
                val returnValue = result.data?.getStringExtra("countryCode")
                val flag = result.data?.getIntExtra("flag", 0) ?: 0
                if (flag != 0) ivFlag().setImageResource(flag)
                if (returnValue != null) tvCountryCode().text = returnValue
            }
        }
    }

    /**
     * Sets up the country flag and code from saved preferences or defaults.
     * If no saved data, sets Saudi Arabia (+966) as default and triggers IP detection.
     *
     * @param context Activity context
     * @param ivFlag ImageView for flag
     * @param tvCountryCode TextView for dial code
     * @param detectViaIp Whether to auto-detect country via IP if no saved data
     */
    fun setupCountryFlag(
        context: Context,
        ivFlag: ImageView,
        tvCountryCode: TextView,
        detectViaIp: Boolean = true
    ) {
        val savedFlag = Preferences.get(context, Preferences.COUNTRY_FLAG)
        if (!savedFlag.isNullOrEmpty()) {
            try {
                val imageBytes = Base64.decode(savedFlag.toByteArray(), Base64.DEFAULT)
                ivFlag.setImageBitmap(BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size))
            } catch (e: Exception) {
                ivFlag.setImageDrawable(
                    context.getDrawable(com.mukesh.countrypicker.R.drawable.flag_sa)
                )
            }
            tvCountryCode.text = Preferences.get(context, Preferences.COUNTRY_CODE)
        } else {
            // Default: Saudi Arabia
            ivFlag.setImageDrawable(
                context.getDrawable(com.mukesh.countrypicker.R.drawable.flag_sa)
            )
            tvCountryCode.text = "+966"

            // Save defaults
            try {
                val bm = (ivFlag.drawable as BitmapDrawable).bitmap
                val baos = ByteArrayOutputStream()
                bm.compress(Bitmap.CompressFormat.PNG, 100, baos)
                val imgFlag = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
                Preferences.save(context, Preferences.COUNTRY_FLAG, imgFlag)
                Preferences.save(context, Preferences.COUNTRY_CODE, "+966")
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (detectViaIp) {
                checkCountryViaIp(context, ivFlag, tvCountryCode)
            }
        }
    }

    /**
     * Launches the SelectCountryActivity using the provided launcher.
     */
    fun launchCountryPicker(context: Context, launcher: ActivityResultLauncher<Intent>) {
        val intent = Intent(context, SelectCountryActivityNew::class.java)
        launcher.launch(intent)
    }

    /**
     * Sets up the country flag based on the device's current region (SIM/network/locale).
     * Does NOT read from saved preferences — always detects fresh.
     * Used by ChooseLoginActivityNew where the country code is display-only
     * and should reflect the user's current mobile region.
     *
     * Detection priority:
     * 1. SIM card country ISO
     * 2. Network country ISO
     * 3. Device locale
     * 4. IP-based detection as fallback
     * 5. Saudi Arabia (+966) as final fallback
     */
    fun setupCountryFlagFromRegion(
        context: Context,
        ivFlag: ImageView,
        tvCountryCode: TextView
    ) {
        val regionIso = getDeviceRegionIso(context)
        if (!regionIso.isNullOrEmpty()) {
            val countries = com.mukesh.countrypicker.Country.getAllCountries()
            val matched = countries?.firstOrNull { it.code.equals(regionIso, ignoreCase = true) }
            if (matched != null) {
                ivFlag.setImageDrawable(context.getDrawable(matched.flag))
                tvCountryCode.text = matched.dialCode
                Log.d(TAG, "Region detected: ${matched.name} (${matched.dialCode}) via ISO=$regionIso")
                return
            }
        }

        // Fallback: set default Saudi Arabia, then try IP detection
        ivFlag.setImageDrawable(
            context.getDrawable(com.mukesh.countrypicker.R.drawable.flag_sa)
        )
        tvCountryCode.text = "+966"
        checkCountryViaIp(context, ivFlag, tvCountryCode)
    }

    /**
     * Gets the device's current region ISO code from SIM, network, or locale.
     * Returns a 2-letter ISO country code (e.g., "IN", "SA", "US") or null.
     */
    private fun getDeviceRegionIso(context: Context): String? {
        try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

            // Priority 1: SIM card country
            val simIso = tm?.simCountryIso
            if (!simIso.isNullOrEmpty()) {
                Log.d(TAG, "SIM country ISO: $simIso")
                return simIso.uppercase()
            }

            // Priority 2: Network country (works when connected to mobile network)
            val networkIso = tm?.networkCountryIso
            if (!networkIso.isNullOrEmpty()) {
                Log.d(TAG, "Network country ISO: $networkIso")
                return networkIso.uppercase()
            }
        } catch (e: Exception) {
            Log.e(TAG, "TelephonyManager error: ${e.message}")
        }

        // Priority 3: Device locale
        val localeIso = context.resources.configuration.locales[0].country
        if (!localeIso.isNullOrEmpty()) {
            Log.d(TAG, "Locale country ISO: $localeIso")
            return localeIso.uppercase()
        }

        return null
    }

    /**
     * IP-based country detection using ip-api.com.
     * Updates flag and country code if detection succeeds.
     */
    fun checkCountryViaIp(
        context: Context,
        ivFlag: ImageView,
        tvCountryCode: TextView
    ) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
            val resultCall = apiInterface.getCountry("http://ip-api.com/json")
            resultCall.enqueue(object : retrofit2.Callback<IPCountryCheckModel> {
                override fun onResponse(
                    call: retrofit2.Call<IPCountryCheckModel>,
                    response: retrofit2.Response<IPCountryCheckModel>
                ) {
                    if (response.body()?.status == "success") {
                        val countries = com.mukesh.countrypicker.Country.getAllCountries()
                        countries?.forEach { country ->
                            if (country.name.equals(response.body()!!.country, ignoreCase = true)) {
                                ivFlag.setImageDrawable(context.getDrawable(country.flag))
                                tvCountryCode.text = country.dialCode

                                try {
                                    val bm = (ivFlag.drawable as BitmapDrawable).bitmap
                                    val baos = ByteArrayOutputStream()
                                    bm.compress(Bitmap.CompressFormat.PNG, 100, baos)
                                    val imgFlag = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)
                                    Preferences.save(context, Preferences.COUNTRY_FLAG, imgFlag)
                                    Preferences.save(context, Preferences.COUNTRY_CODE, country.dialCode)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                                return
                            }
                        }
                    }
                }

                override fun onFailure(call: retrofit2.Call<IPCountryCheckModel>, t: Throwable) {
                    Log.d(TAG, "IP country detection failed: ${t.message}")
                }
            })
        } catch (_: Exception) { }
    }
}
