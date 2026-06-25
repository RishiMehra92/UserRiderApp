package com.inride.client.core.common

import android.content.Context
import android.content.SharedPreferences
import com.inride.client.core.util.AddressUtil

object Preferences {

    private const val APP_PREF = "iMobilityPreference"
    private var sp: SharedPreferences? = null

    @JvmField var KEY_USER_ID = "KEY_USER_ID"
    @JvmField var KEY_UNIQUE_ID = "KEY_UNIQUE_ID"
    @JvmField var KEY_LATITUDE = "KEY_LATITUDE"
    @JvmField var KEY_LONGITUDE = "KEY_LONGITUDE"
    @JvmField var KEY_GENDER = "KEY_GENDER"
    @JvmField var COUNTRY_FLAG = "COUNTRY_FLAG"
    @JvmField var COUNTRY_CODE = "COUNTRY_CODE"
    @JvmField var KEY_IP_ADDRESS = "KEY_IP_ADDRESS"
    @JvmField var KEY_EMERGENCY = "KEY_EMERGENCY"
    @JvmField var KEY_CALLBACK_REQUEST_TIME = "KEY_CALLBACK_REQUEST_TIME"
    @JvmField var KEY_UNIQUECODE = "KEY_UNIQUECODE"
    @JvmField var KEY_RECENT_SEARCH = "KEY_RECENT_SEARCH"
    @JvmField var KEY_HOME_TAB_LIST = "KEY_HOME_TAB_LIST"
    @JvmField var KEY_LAST_SYNC_DATE = "KEY_LAST_SYNC_DATE"
    @JvmField var KEY_LAST_SYNC_TIME = "KEY_LAST_SYNC_TIME"
    @JvmField var KEY_DISPLAY_POPUP_IMAGE = "KEY_DISPLAY_POPUP_IMAGE"
    @JvmField var CreditUserName = "CreditUserName"
    @JvmField var CreditUserNumber = "CreditUserNumber"
    @JvmField var KEY_PAYOUT_MIN_AMT = "KEY_PAYOUT_MIN_AMT"
    @JvmField var KEY_PAYOUT_ERROR_LOW_WALLET = "KEY_PAYOUT_ERROR_LOW_WALLET"
    @JvmField var KEY_PAYOUT_NOTE = "KEY_PAYOUT_NOTE"
    @JvmField var KEY_PAYOUT_ERROR = "KEY_PAYOUT_ERROR"
    @JvmField var KEY_CURRENT_LOCATION = "KEY_CURRENT_LOCATION"
    @JvmField var KEY_NAME = "KEY_NAME"
    @JvmField var KEY_GOOGLE_MAP_KEY = "KEY_GOOGLE_MAP_KEY"
    @JvmField var KEY_IS_HOURLY_RIDE = "KEY_IS_HOURLY_RIDE"
    @JvmField var KEY_IS_WALLET_ENABLE = "KEY_IS_WALLET_ENABLE"
    @JvmField var KEY_PAY_TAB = "KEY_PAY_TAB"
    @JvmField var KEY_LANGUAGE = "KEY_LANGUAGE"
    @JvmField var KEY_APP_LOCALE = "KEY_APP_LOCALE"
    @JvmField var KEY_IS_LANGUAGE_INITIALIZED = "KEY_IS_LANGUAGE_INITIALIZED"
    @JvmField var KEY_MAP_SEQUANCE = "KEY_MAP_SEQUANCE"
    @JvmField var KEY_Reverse_SEQUANCE = "KEY_Reverse_SEQUANCE"
    @JvmField var KEY_SEARCH_SEQUANCE = "KEY_SEARCH_SEQUANCE"
    @JvmField var KEY_DEVICE_LANGUAGE = "KEY_DEVICE_LANGUAGE"
    @JvmField var KEY_TOKEN = "KEY_TOKEN"
    @JvmField var KEY_DEVICE_TOKEN = "KEY_DEVICE_TOKEN"
    @JvmField var USER_IMAGE = "userImage"
    @JvmField var USER_NAME = "userName"
    @JvmField var USER_EMAIL = "userEmail"
    @JvmField var ACCESS_TOKEN = "accessToken"
    @JvmField var USER_PHONE = "userPhone"
    @JvmField var USER_RATING = "userRating"
    @JvmField var USER_MOBILE = "mobile"
    @JvmField var EmailVerify = "emailVrify"
    @JvmField var CusetomerSupportNumber = "supportNumber"
    @JvmField var Support_Email = "Support_Email"
    @JvmField var Support_Chat = "support_chat"
    @JvmField var CURRENCY = "CURRENCY"
    @JvmField var SharingUrl = "SharingUrl"
    @JvmField var BID_MESAGE = "BID_MESAGE"
    @JvmField var CANCELATION_REASON = "CANCELATION_REASON"
    @JvmField var CANCELATION_TIME = "CANCELATION_TIME"
    @JvmField var CANCELATION_AMOUNT = "CANCELATION_AMOUNT"
    @JvmField var LOGIN_RESPONSE = "LOGIN_RESPONSE"
    @JvmField var RIDE_DETAIL_RESPONSE = "RIDE_DETAIL_RESPONSE"
    @JvmField var DEFAULT_CITY = "DEFAULT_CITY"
    @JvmField var SESSION_TIMER = "SESSION_TIMER"
    @JvmField var POPUP_URL = "POPUP_URL"
    @JvmField var GOTO_URL = "GOTO_URL"
    @JvmField var IS_POPUP_DISPLAYED = "IS_POPUP_DISPLAYED"
    @JvmField var KEY_INAPP_POPUP_DATA = "KEY_INAPP_POPUP_DATA"
    /** JSON blob saved when an incoming WebRTC call arrives; cleared on accept/reject/destroy */
    @JvmField var KEY_PENDING_INCOMING_CALL = "KEY_PENDING_INCOMING_CALL"
    /** JSON blob saved when a WebRTC call becomes active; cleared on end/reject */
    @JvmField var KEY_ACTIVE_CALL_DATA = "KEY_ACTIVE_CALL_DATA"
    @JvmField var SELECTED_DATE = "SELECTED_DATE"
    @JvmField var SELECTED_PLACE = "SELECTED_PLACE"
    @JvmField var SELECTED_PLACE_LENGTH = "SELECTED_PLACE_LENGTH"
    @JvmField var KEY_SOURCE_LONG = "KEY_SOURCE_LONG"
    @JvmField var KEY_SOURCE_LAT = "KEY_SOURCE_LAT"
    @JvmField var KEY_SOURCE_NAME_SHORT = "KEY_SOURCE_NAME_SHORT"

    /** true when user explicitly selected a source (search, set on map, saved place, swap) */
    @JvmField var KEY_SOURCE_IS_CUSTOM = "KEY_SOURCE_IS_CUSTOM"
    @JvmField var KEY_SOURCE_SOURCE = "KEY_SOURCE_SOURCE"
    @JvmField var KEY_SELECTED_SOURCE_DISPLAY_NAME = "KEY_SELECTED_SOURCE_DISPLAY_NAME"
    @JvmField var KEY_SELECTED_SOURCE_FULL_ADDRESS = "KEY_SELECTED_SOURCE_FULL_ADDRESS"
    @JvmField var KEY_SOURCE_NAME = "KEY_SOURCE_NAME"
    @JvmField var KEY_DESTINATION_LAT = "KEY_DESTINATION_LAT"
    @JvmField var KEY_DESTINATION_LONG = "KEY_DESTINATION_LONG"
    @JvmField var KEY_DESTINATION_NAME = "KEY_DESTINATION_NAME"
    @JvmField var KEY_DESTINATION_NAME_DISPLAY = "KEY_DESTINATION_NAME_DISPLAY"
    @JvmField var KEY_DESTINATION_NAME_SHORT = "KEY_DESTINATION_NAME_SHORT"
    @JvmField var KEY_DESTINATION_SOURCE = "KEY_DESTINATION_SOURCE"
    @JvmField var KEY_SELECTED_DEST_DISPLAY_NAME = "KEY_SELECTED_DEST_DISPLAY_NAME"
    @JvmField var KEY_SELECTED_DEST_FULL_ADDRESS = "KEY_SELECTED_DEST_FULL_ADDRESS"
    @JvmField var KEY_SELECTED_DEST_LAT = "KEY_SELECTED_DEST_LAT"
    @JvmField var KEY_SELECTED_DEST_LNG = "KEY_SELECTED_DEST_LNG"
    @JvmField var PROMOTION_ID = "PROMOTION_ID"
    @JvmField var LAST_ENGAGEMENT_DATA = "LAST_ENGAGEMENT_DATA"
    @JvmField var LAST_RIDE_DATA = "LAST_RIDE_DATA"
    @JvmField var LAST_SESSION_DATA = "LAST_SESSION_ID"
    @JvmField var DRIVER_ETA = "DRIVER_ETA"
    @JvmField var RIDE_TIME = "RIDE_TIME"
    @JvmField var KEY_IS_SOURCE_LOCATION_EDIT = "KEY_IS_SOURCE_LOCATION_EDIT"
    @JvmField var KEY_IS_DEST_LOCATION_EDIT = "KEY_IS_DEST_LOCATION_EDIT"
    @JvmField var KEY_IS_SOCKET = "KEY_IS_SOCKET"
    @JvmField var KEY_INVITE_MESSAGE = "invite_msg"
    @JvmField var MIN_RECHARGE = "MIN_RECHARGE"

    @JvmField var KEY_SESSION_TEXT = "KEY_SESSION_TEXT"
    @JvmField var KEY_PROMO_SETTING = "KEY_PROMO_SETTING"
    @JvmField var KEY_BIDDING_TEXT_SETTING = "KEY_BIDDING_TEXT_SETTING"
    @JvmField var KEY_NEW_USER_PROMO_ELIGIBLE = "KEY_NEW_USER_PROMO_ELIGIBLE"
    @JvmField var KEY_CHASING_PROMOTION = "KEY_CHASING_PROMOTION"
    @JvmField var KEY_MORE_OFFER = "KEY_MORE_OFFER"
    
    // Book Again restoration keys
    @JvmField var KEY_BOOK_AGAIN_PICKUP_ADDRESS = "KEY_BOOK_AGAIN_PICKUP_ADDRESS"
    @JvmField var KEY_BOOK_AGAIN_PICKUP_LAT = "KEY_BOOK_AGAIN_PICKUP_LAT"
    @JvmField var KEY_BOOK_AGAIN_PICKUP_LNG = "KEY_BOOK_AGAIN_PICKUP_LNG"
    @JvmField var KEY_BOOK_AGAIN_DROP_ADDRESS = "KEY_BOOK_AGAIN_DROP_ADDRESS"
    @JvmField var KEY_BOOK_AGAIN_DROP_LAT = "KEY_BOOK_AGAIN_DROP_LAT"
    @JvmField var KEY_BOOK_AGAIN_DROP_LNG = "KEY_BOOK_AGAIN_DROP_LNG"
    @JvmField var KEY_IS_BOOK_AGAIN_ACTIVE = "KEY_IS_BOOK_AGAIN_ACTIVE"
    @JvmField var KEY_CUSTOMER_LOCATION_TIMER = "KEY_CUSTOMER_LOCATION_TIMER"
    @JvmField var KEY_BLACKLIST_API = "KEY_BLACKLIST_API"
    @JvmField var KEY_PAYMENT_PREFERENCE = "KEY_PAYMENT_PREFERENCE"
    @JvmField var KEY_SIP_SERVER = "KEY_SIP_SERVER"
    @JvmField var RIDE_START_TIME = "RIDE_START_TIME"
    @JvmField var RIDE_HOURLY_AFTER_COMPLETED = "RIDE_HOURLY_AFTER_COMPLETED"
    @JvmField var RIDE_ARRIVED_TIME = "RIDE_ARRIVED_TIME"
    @JvmField var RIDE_ARRIVED_5_MINTIME = "RIDE_ARRIVED_5_MINTIME"
    @JvmField var ENCRYPTION_URLS = "ENCRYPTION_URLS"
    @JvmField var WEBSOCKET_URL = "WEBSOCKET_URL"
    @JvmField var REMOTE_BASE_URL = "REMOTE_BASE_URL"
    @JvmField var PAYOUT_BASE_URL = "PAYOUT_BASE_URL"
    @JvmField var WALLET_BALANCE = "WALLET_BALANCE"
    @JvmField var HOURLY_LIST = "HOURLY_LIST"
    @JvmField var LAST_MESSAGE = "LAST_MESSAGE"
    @JvmField var IS_NEW_PROMO = "IS_NEW_PROMO"
    @JvmField var BASE_URL_LIST = "BASE_URL_LIST"
    @JvmField var REMOTE_POLYLINE_URL = "REMOTE_POLYLINE_URL"
    @JvmField var REMOTE_REVERSE_GEOCODE_URL = "REMOTE_REVERSE_GEOCODE_URL"
    @JvmField var KEY_CURRENT_STATE = "KEY_CURRENT_STATE"
    @JvmField var SP_LAST_PUSH_RECEIVED_TIME = "last_push_received_time"
    @JvmField var KEY_VERSION_CODE = "KEY_VERSION_CODE"
    @JvmField var KEY_ACTIVE_ENGAGEMENT_ID = "KEY_ACTIVE_ENGAGEMENT_ID"
    @JvmField var REMOTE_SOCKET_URL = "REMOTE_SOCKET_URL"
    @JvmField var REMOTE_SOCKET_REQUEST_URL = "REMOTE_SOCKET_REQUEST_URL"
    @JvmField var REMOTE_CHAT_SOCKET_PATH = "REMOTE_CHAT_SOCKET_PATH"
    @JvmField var REMOTE_RIDES_SOCKET_PATH = "REMOTE_RIDES_SOCKET_PATH"
    
    @JvmField var KEY_ORIGINAL_MIN_FARE = "KEY_ORIGINAL_MIN_FARE"
    @JvmField var KEY_ORIGINAL_MAX_FARE = "KEY_ORIGINAL_MAX_FARE"
    @JvmField var KEY_ORIGINAL_ENTERED_AMOUNT = "KEY_ORIGINAL_ENTERED_AMOUNT"
    @JvmField var RATING_SUBMITTED_ID = "RATING_SUBMITTED_ID"
    @JvmField var KEY_PENDING_DRIVER_CANCEL = "KEY_PENDING_DRIVER_CANCEL"
    @JvmField var KEY_PENDING_DRIVER_CANCEL_MSG = "KEY_PENDING_DRIVER_CANCEL_MSG"

    // Reallocation timer persistence — survives app kill / background.
    // KEY_REALLOCATION_EXPIRY_MS : absolute epoch-ms when the countdown expires.
    // KEY_REALLOCATION_DURATION_SEC : original timer length in seconds (for progress bar).
    // remaining = ((KEY_REALLOCATION_EXPIRY_MS - System.currentTimeMillis()) / 1000).toInt()
    @JvmField var KEY_REALLOCATION_EXPIRY_MS = "KEY_REALLOCATION_EXPIRY_MS"
    @JvmField var KEY_REALLOCATION_DURATION_SEC = "KEY_REALLOCATION_DURATION_SEC"

    // Looking-for-driver timer persistence (WAITING_SESSION state) — survives app kill.
    // KEY_LOOKING_EXPIRY_MS : absolute epoch-ms when the sessionRequestTime countdown expires.
    // KEY_LOOKING_DURATION_SEC : sessionRequestTime value in seconds (for progress bar fraction).
    @JvmField var KEY_LOOKING_EXPIRY_MS = "KEY_LOOKING_EXPIRY_MS"
    @JvmField var KEY_LOOKING_DURATION_SEC = "KEY_LOOKING_DURATION_SEC"

    @JvmStatic
    fun save(context: Context, key: String, value: String) {
        if (key == KEY_LANGUAGE) {
            android.util.Log.d("KEY_LANGUAGE_WRITE", "Preferences.save called for KEY_LANGUAGE with value '$value'")
        }
        try {
            if (AddressUtil.shouldFilterSave(key, value)) return
        } catch (e: Exception) {
            e.printStackTrace()
        }
        sp = context.getSharedPreferences(APP_PREF, 0)
        sp!!.edit().putString(key, value).apply()
    }

    @JvmStatic
    fun get(context: Context, key: String): String {
        sp = context.getSharedPreferences(APP_PREF, 0)
        return sp!!.getString(key, "") ?: ""
    }

    /**
     * Safe getter that handles ClassCastException if the underlying value was stored as Int, Long, Float, or Boolean.
     */
    @JvmStatic
    fun getAsString(context: Context, key: String): String {
        sp = context.getSharedPreferences(APP_PREF, 0)
        val prefs = sp!!
        android.util.Log.d("UPDATED_FARE_API", "preference_key_type: checking key=$key")
        try {
            val strVal = prefs.getString(key, null)
            if (strVal != null) {
                android.util.Log.d("UPDATED_FARE_API", "preference_safe_cast_success (String)")
                return strVal
            }
        } catch (e: ClassCastException) {
            try { 
                val v = prefs.getInt(key, 0).toString()
                android.util.Log.d("UPDATED_FARE_API", "preference_safe_cast_success (Int)")
                return v
            } catch (e2: ClassCastException) {}
            try { 
                val v = prefs.getLong(key, 0L).toString()
                android.util.Log.d("UPDATED_FARE_API", "preference_safe_cast_success (Long)")
                return v
            } catch (e3: ClassCastException) {}
            try { 
                val v = prefs.getFloat(key, 0f).toString()
                android.util.Log.d("UPDATED_FARE_API", "preference_safe_cast_success (Float)")
                return v
            } catch (e4: ClassCastException) {}
            try { 
                val v = prefs.getBoolean(key, false).toString()
                android.util.Log.d("UPDATED_FARE_API", "preference_safe_cast_success (Boolean)")
                return v
            } catch (e5: ClassCastException) {}
            android.util.Log.d("UPDATED_FARE_API", "preference_safe_cast_failed")
        }
        return ""
    }

    @JvmStatic
    fun saveInt(context: Context, key: String, value: Int) {
        sp = context.getSharedPreferences(APP_PREF, 0)
        sp!!.edit().putInt(key, value).apply()
    }

    /**
     * Synchronous version of save() using commit() instead of apply().
     * Use for critical data that must be written before immediate navigation (e.g. login tokens).
     */
    @JvmStatic
    fun saveSync(context: Context, key: String, value: String) {
        if (key == KEY_LANGUAGE) {
            android.util.Log.d("KEY_LANGUAGE_WRITE", "Preferences.saveSync called for KEY_LANGUAGE with value '$value'")
        }
        try {
            if (AddressUtil.shouldFilterSave(key, value)) return
        } catch (e: Exception) {
            e.printStackTrace()
        }
        sp = context.getSharedPreferences(APP_PREF, 0)
        sp!!.edit().putString(key, value).commit()
    }



    @JvmStatic
    fun getInt(context: Context, key: String): Int {
        sp = context.getSharedPreferences(APP_PREF, 0)
        return sp!!.getInt(key, 0)
    }

    /**
     * Synchronous version of saveInt() using commit() instead of apply().
     */
    @JvmStatic
    fun saveIntSync(context: Context, key: String, value: Int) {
        sp = context.getSharedPreferences(APP_PREF, 0)
        sp!!.edit().putInt(key, value).commit()
    }

    @JvmStatic
    fun saveFloat(context: Context, key: String, value: Float) {
        sp = context.getSharedPreferences(APP_PREF, 0)
        sp!!.edit().putFloat(key, value).apply()
    }

    @JvmStatic
    fun getDouble(context: Context, key: String): Float {
        sp = context.getSharedPreferences(APP_PREF, 0)
        // WALLET_BALANCE and other double-valued keys are stored as Strings via save().
        // Calling sp.getFloat() on a String-backed key throws ClassCastException at runtime.
        // Read as String first; fall back to native getFloat() only if the key was stored
        // as a Float (legacy path or saveFloat() callers).
        return try {
            val raw = sp!!.getString(key, null)
            raw?.toFloatOrNull() ?: sp!!.getFloat(key, 0f)
        } catch (e: ClassCastException) {
            // Key exists as a Float — use getFloat() directly
            sp!!.getFloat(key, 0f)
        } catch (e: Exception) {
            0f
        }
    }

    @JvmStatic
    fun saveBool(context: Context, key: String, value: Boolean) {
        sp = context.getSharedPreferences(APP_PREF, 0)
        sp!!.edit().putBoolean(key, value).apply()
    }

    @JvmStatic
    fun getBool(context: Context, key: String): Boolean {
        sp = context.getSharedPreferences(APP_PREF, 0)
        return sp!!.getBoolean(key, false)
    }

    /**
     * Batch write multiple key-value pairs in a single SharedPreferences edit.
     * Much faster than individual save() calls for bulk writes (e.g. splash login).
     */
    @JvmStatic
    fun saveBatch(context: Context, values: Map<String, Any>) {
        if (values.containsKey(KEY_LANGUAGE)) {
            android.util.Log.d("KEY_LANGUAGE_WRITE", "Preferences.saveBatch called with KEY_LANGUAGE = '${values[KEY_LANGUAGE]}'")
        }
        sp = context.getSharedPreferences(APP_PREF, 0)
        val edit = sp!!.edit()
        for ((key, value) in values) {
            when (value) {
                is String -> edit.putString(key, value)
                is Int -> edit.putInt(key, value)
                is Boolean -> edit.putBoolean(key, value)
                is Float -> edit.putFloat(key, value)
            }
        }
        edit.apply()
    }

    @JvmStatic
    fun clearPreference(context: Context) {
        try {
            com.inride.client.core.util.MyApplication.getInstance().getSocketManager()?.disconnectSocket()
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.disconnectSocket()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Capture critical session data to preserve across "clear" calls
        val countryFlag = get(context, COUNTRY_FLAG)
        val countryCode = get(context, COUNTRY_CODE)
        val mobileNumber = get(context, USER_MOBILE)
        val remoteBaseUrl = get(context, REMOTE_BASE_URL)
        val accessToken = get(context, ACCESS_TOKEN)
        val userId = get(context, KEY_USER_ID)
        val isLogin = get(context, com.inride.client.core.network.retrofit.Constants.Is_login)
        val language = get(context, KEY_LANGUAGE)
        val appLocale = get(context, KEY_APP_LOCALE)
        val deviceLanguage = get(context, KEY_DEVICE_LANGUAGE)
        val isLangInitialized = getBool(context, KEY_IS_LANGUAGE_INITIALIZED)

        val resolvedAppLocale = appLocale.ifEmpty { language }.ifEmpty { "en" }
        android.util.Log.d(
            "LOCALE_FLOW",
            "event=logout_started\n" +
            "current_app_locale=$resolvedAppLocale\n" +
            "locale_preserved=true"
        )

        sp = context.getSharedPreferences(APP_PREF, Context.MODE_PRIVATE)
        val edit = sp!!.edit()
        edit.clear()

        // Restore basic config and session in the SAME batch
        edit.putString(COUNTRY_FLAG, countryFlag)
        edit.putString(COUNTRY_CODE, countryCode)
        edit.putString(USER_MOBILE, mobileNumber)
        edit.putString(REMOTE_BASE_URL, remoteBaseUrl)
        
        if (accessToken.isNotEmpty()) edit.putString(ACCESS_TOKEN, accessToken)
        if (userId.isNotEmpty()) edit.putString(KEY_USER_ID, userId)
        if (isLogin.isNotEmpty()) edit.putString(com.inride.client.core.network.retrofit.Constants.Is_login, isLogin)
        if (language.isNotEmpty()) edit.putString(KEY_LANGUAGE, language)
        if (resolvedAppLocale.isNotEmpty()) edit.putString(KEY_APP_LOCALE, resolvedAppLocale)
        if (deviceLanguage.isNotEmpty()) edit.putString(KEY_DEVICE_LANGUAGE, deviceLanguage)
        edit.putBoolean(KEY_IS_LANGUAGE_INITIALIZED, isLangInitialized)
        
        edit.commit()

        android.util.Log.d(
            "LOCALE_FLOW",
            "event=preferences_cleared\n" +
            "locale_restored=$resolvedAppLocale"
        )
    }

    @JvmStatic
    fun clearAllPreferences(context: Context) {
        try {
            com.inride.client.core.util.MyApplication.getInstance().getSocketManager()?.disconnectSocket()
            com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.disconnectSocket()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val language = get(context, KEY_LANGUAGE)
        val appLocale = get(context, KEY_APP_LOCALE)
        val deviceLanguage = get(context, KEY_DEVICE_LANGUAGE)
        val isLangInitialized = getBool(context, KEY_IS_LANGUAGE_INITIALIZED)

        val resolvedAppLocale = appLocale.ifEmpty { language }.ifEmpty { "en" }
        android.util.Log.d(
            "LOCALE_FLOW",
            "event=logout_started\n" +
            "current_app_locale=$resolvedAppLocale\n" +
            "locale_preserved=true"
        )

        sp = context.getSharedPreferences(APP_PREF, Context.MODE_PRIVATE)
        val edit = sp!!.edit()
        edit.clear()

        if (language.isNotEmpty()) edit.putString(KEY_LANGUAGE, language)
        if (resolvedAppLocale.isNotEmpty()) edit.putString(KEY_APP_LOCALE, resolvedAppLocale)
        if (deviceLanguage.isNotEmpty()) edit.putString(KEY_DEVICE_LANGUAGE, deviceLanguage)
        edit.putBoolean(KEY_IS_LANGUAGE_INITIALIZED, isLangInitialized)
        edit.commit() // Use commit for synchronous disk write

        android.util.Log.d(
            "LOCALE_FLOW",
            "event=preferences_cleared\n" +
            "locale_restored=$resolvedAppLocale"
        )
    }
}
