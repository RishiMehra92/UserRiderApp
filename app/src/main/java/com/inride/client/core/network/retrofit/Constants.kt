package com.inride.client.core.network.retrofit

object Constants {
    //public static   String BASE_URL = "https://engagement.inridenow.com/";
    // public static   String BASE_URL = "http://40.172.15.150/";
    @JvmField
    var BASE_URL: String = ""

    // public static String BASE_URL = "https://engagement-test.inrideapp.com/";
    var BASE_URL_LAST: String = "" //http://40.172.238.170:5013/


    /*    public static String BASE_URL_DEFAULT = "http://40.172.238.170:5013/";
    public static String BASE_URL1 = "http://40.172.238.170:5013/";
    public static String BASE_URL2 = "http://40.172.238.170:5013/";
    public static String BASE_URL3 = "http://40.172.238.170:5013/";*/
    // public static final  String BASE_URL = "https://dev-engagement.qbglobal.co/";
    //public static final  String BASE_URL = "https://engagement.in-ride.com/";
    //public static final  String BASE_URL = "https://dev-engagement.in-ride.com/";
    const val DEVSMP_URL: String = "https://devsmp.bee-ride.com/"
    const val OPEN_STREET_URL: String = "https://nominatim.openstreetmap.org/"
    const val OPEN_STREET_POLYLINE_URL: String = "https://routing.openstreetmap.de/"

     @JvmField
    var REVERSE_GEOCODE_URL: String = "http://157.175.112.169/nominatim/reverse.php"

     @JvmField
    var POLYLINE_URL: String = OPEN_STREET_POLYLINE_URL
    const val GOOGLE_MAP_URL: String = "https://maps.googleapis.com/"
    const val LIVE_BASE_URL: String = "https://engagement.nextgrow.pro/"
    const val GENERAL_NOTIFICATION_ID: String = "general"
    const val GENERAL_NOTIFICATION_NAME: String = "General"
    const val CLIENT_SHARED_SECRET: String = "gJJi0mlw2iVU5Syu58ImglbNYm0tJKyB"


    //Veriable
    const val KEY_COUNTRY_CODE: String = "country_code"
    const val KEY_APP_VERSION: String = "app_version"
    const val KEY_DEVICE_TYPE: String = "device_type"
    const val KEY_UNIQUE_DEVICE_ID: String = "unique_device_id"
    const val KEY_DEVICE_ROOTED: String = "device_rooted"
    const val KEY_UPDATED_CLIENT_ID: String = "updated_client_id"
    const val KEY_DEFAULT_CLIENT_ID: String = "default_client_id"
    const val KEY_AUTOS_ENABLED: String = "autos_enabled"
    const val KEY_LOGIN_TYPE: String = "login_type"

    const val KEY_OPERATOR_TOKEN: String = "operator_token"
    const val KEY_ACCESS_TOKEN: String = "access_token"
    const val KEY_REGION_ID: String = "region_id"
    const val KEY_PICKUP_TIME: String = "pickup_time"
    const val KEY_CUSTOMER_NOTE: String = "customer_note"
    const val KEY_LATITUDE: String = "latitude"
    const val KEY_OP_DROP_LATITUDE: String = "op_drop_latitude"
    const val KEY_OP_DROP_LONGITUDE: String = "op_drop_longitude"
    const val KEY_ENGAGEMENT_ID: String = "engagement_id"
    const val KEY_LONGITUDE: String = "longitude"
    const val KEY_CUSTOMER_PACKAGE_NAME: String = "customer_package_name"
    const val KEY_LOCALE: String = "locale"
    const val KEY_PICKUP_LOCATION_ADDRESS: String = "pickup_location_address"
    const val KEY_DROP_LOCATION_ADDRESS: String = "drop_location_address"
    const val KEY_PREFERRED_PAYMENT_MODE: String = "preferred_payment_mode"
    const val KEY_OTP: String = "otp"
    const val Map_Key: String = "MapKey"
    const val cityID: String = "cityID"
    const val Is_login: String = "Is_login"

    const val AUTOS_CLIENT_ID: String = "EEBUOvQq7RRJBxJm"
    const val KEY_UPDATED_USER_IMAGE: String = "updated_user_image"
    const val KEY_CLIENT_ID: String = "client_id"
    const val KEY_CURRENCY: String = "currency"
    const val KEY_PAYTM: String = "paytm"
    const val KEY_MOBIKWIK: String = "mobikwik"
    const val KEY_MPESA: String = "mpesa"
    const val KEY_FREECHARGE: String = "freecharge"
    const val KEY_JUGNOO_PAY: String = "pay"

    // Paytab
    var profileId: String = "111200"
    var serverKey: String = "S6JNJDGB2D-JJH9WJ9RG2-BL2N9RZR2N"
    var clientKey: String = "CHKMRQ-BTPV66-HPV6PR-HPPBB9"

    //follow us on
    const val instagram: String =
        "https://www.instagram.com/inrideksa?igsh=ZGtpcDNkY2VlbXk%3D&utm_source=qr"
    const val twitter: String = "https://x.com/InRideksa"
    const val facebook_link: String =
        "https://www.facebook.com/share/MX6zr4ptuguPjCrH/?mibextid=LQQJ4d"

    /**
     * Normalizes and updates the global BASE_URL in memory and preferences.
     * Ensures consistent trailing slashes and synchronization across the app.
     */
    @JvmStatic
    fun updateBaseUrl(context: android.content.Context, newUrl: String) {
        if (newUrl.isBlank()) return
        
        val normalizedUrl = ensureTrailingSlash(newUrl)
        
        // Detect domain change to prevent session mismatch (401 loops)
        val oldUrl = com.inride.client.core.common.Preferences.get(context, com.inride.client.core.common.Preferences.REMOTE_BASE_URL)
        if (!oldUrl.isNullOrEmpty() && oldUrl != normalizedUrl) {
            android.util.Log.w("Constants", "Domain mismatch detected! Clearing session to prevent 401 redirect loop. Old: $oldUrl, New: $normalizedUrl")
            com.inride.client.core.common.Preferences.save(context, com.inride.client.core.common.Preferences.ACCESS_TOKEN, "")
            com.inride.client.core.common.Preferences.save(context, Is_login, "0")
        }

        BASE_URL = normalizedUrl
        
        // Persist synchronously to ensure immediate consistency across activity transitions
        com.inride.client.core.common.Preferences.saveSync(context, com.inride.client.core.common.Preferences.REMOTE_BASE_URL, normalizedUrl)
    }


    @JvmStatic
    fun ensureTrailingSlash(url: String): String =
        if (url.endsWith("/")) url else "$url/"
}
