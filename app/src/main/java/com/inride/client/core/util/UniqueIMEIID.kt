package com.inride.client.core.util

import android.content.Context
import android.content.Context.TELEPHONY_SERVICE
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import android.text.TextUtils

object UniqueIMEIID {
    fun getUniqueIMEIId(context: Context): String? {
        var imei: String? = null
        var serial: String? = null
        var androidSecureId: String? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            androidSecureId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        } else {
            val telephonyManager = context.getSystemService(TELEPHONY_SERVICE) as? TelephonyManager
            imei = telephonyManager?.deviceId
            @Suppress("DEPRECATION")
            serial = Build.SERIAL
        }

        return when {
            !TextUtils.isEmpty(imei) -> imei
            !TextUtils.isEmpty(serial) -> serial
            else -> androidSecureId
        }
    }
}
