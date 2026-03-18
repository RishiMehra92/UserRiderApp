package com.inride.client.common;

import android.content.Context;
import android.content.SharedPreferences;

public class Preferences {

    private static final String APP_PREF = "iMobilityPreference";
    private static SharedPreferences sp;
    public static String KEY_USER_ID = "KEY_USER_ID";
    public static String KEY_UNIQUE_ID = "KEY_UNIQUE_ID";
    public static String KEY_LATITUDE = "KEY_LATITUDE";
    public static String KEY_LONGITUDE = "KEY_LONGITUDE";
    public static String KEY_GENDER = "KEY_GENDER";
    public static String COUNTRY_FLAG = "COUNTRY_FLAG";
    public static String COUNTRY_CODE = "COUNTRY_CODE";
    public static String KEY_IP_ADDRESS = "KEY_IP_ADDRESS";
    public static String KEY_EMERGENCY = "KEY_EMERGENCY";
    public static String KEY_UNIQUECODE = "KEY_UNIQUECODE";
    public static String KEY_RECENT_SEARCH = "KEY_RECENT_SEARCH";
    public static String KEY_HOME_TAB_LIST = "KEY_HOME_TAB_LIST";
    public static String KEY_LAST_SYNC_DATE = "KEY_LAST_SYNC_DATE";
    public static String KEY_LAST_SYNC_TIME = "KEY_LAST_SYNC_TIME";
    public static String KEY_DISPLAY_POPUP_IMAGE = "KEY_DISPLAY_POPUP_IMAGE";
    public static String CreditUserName = "CreditUserName";
    public static String CreditUserNumber = "CreditUserNumber";
    public static String KEY_PAYOUT_MIN_AMT = "KEY_PAYOUT_MIN_AMT";

    public static String KEY_PAYOUT_ERROR_LOW_WALLET = "KEY_PAYOUT_ERROR_LOW_WALLET";

    public static String KEY_PAYOUT_NOTE = "KEY_PAYOUT_NOTE";
    public static String KEY_PAYOUT_ERROR = "KEY_PAYOUT_ERROR";
    public static String KEY_CURRENT_LOCATION = "KEY_CURRENT_LOCATION";
    public static String KEY_NAME = "KEY_NAME";
    public static String KEY_GOOGLE_MAP_KEY = "KEY_GOOGLE_MAP_KEY";
    public static String KEY_IS_HOURLY_RIDE = "KEY_IS_HOURLY_RIDE";
    public static String KEY_IS_WALLET_ENABLE = "KEY_IS_WALLET_ENABLE";
    public static String KEY_PAY_TAB = "KEY_PAY_TAB";
    public static String KEY_LANGUAGE = "KEY_LANGUAGE";
    public static String KEY_MAP_SEQUANCE = "KEY_MAP_SEQUANCE";
    public static String KEY_Reverse_SEQUANCE = "KEY_Reverse_SEQUANCE";
    public static String KEY_SEARCH_SEQUANCE = "KEY_SEARCH_SEQUANCE";
    public static String KEY_DEVICE_LANGUAGE = "KEY_DEVICE_LANGUAGE";
    public static String KEY_TOKEN = "KEY_TOKEN";
    public static String KEY_DEVICE_TOKEN = "KEY_DEVICE_TOKEN";
    public static String USER_IMAGE = "userImage";
    public static String USER_NAME = "userName";
    public static String USER_EMAIL = "userEmail";
    public static String ACCESS_TOKEN = "accessToken";
    public static String USER_PHONE = "userPhone";
    public static String USER_RATING = "userRating";
    public static String USER_MOBILE = "mobile";
    public static String EmailVerify = "emailVrify";
    public static String CusetomerSupportNumber = "supportNumber";
    public static String Support_Email = "Support_Email";
    public static String Support_Chat = "support_chat";
    public static String CURRENCY = "CURRENCY";
    public static String SharingUrl = "SharingUrl";
    public static String BID_MESAGE = "BID_MESAGE";
    public static String CANCELATION_REASON = "CANCELATION_REASON";
    public static String CANCELATION_TIME = "CANCELATION_TIME";
    public static String CANCELATION_AMOUNT = "CANCELATION_AMOUNT";
    public static String LOGIN_RESPONSE = "LOGIN_RESPONSE";
    public static String RIDE_DETAIL_RESPONSE = "RIDE_DETAIL_RESPONSE";
    public static String DEFAULT_CITY = "DEFAULT_CITY";
    public static String SESSION_TIMER = "SESSION_TIMER";
    public static String POPUP_URL = "POPUP_URL";
    public static String GOTO_URL = "GOTO_URL";
    public static String IS_POPUP_DISPLAYED = "IS_POPUP_DISPLAYED";
    public static String KEY_INAPP_POPUP_DATA = "KEY_INAPP_POPUP_DATA";
    public static String SELECTED_DATE = "SELECTED_DATE";
    public static String SELECTED_PLACE = "SELECTED_PLACE";
    public static String SELECTED_PLACE_LENGTH = "SELECTED_PLACE_LENGTH";

     public static String KEY_SOURCE_LONG = "KEY_SOURCE_LONG";
    public static String KEY_SOURCE_LAT = "KEY_SOURCE_LAT";
    public static String KEY_SOURCE_NAME = "KEY_SOURCE_NAME";
    public static String KEY_DESTINATION_LAT = "KEY_DESTINATION_LAT";
    public static String KEY_DESTINATION_LONG = "KEY_DESTINATION_LONG";
    public static String KEY_DESTINATION_NAME = "KEY_DESTINATION_NAME";
    public static String KEY_DESTINATION_NAME_DISPLAY = "KEY_DESTINATION_NAME_DISPLAY";
    public static String PROMOTION_ID = "PROMOTION_ID";
    public static String LAST_ENGAGEMENT_DATA = "LAST_ENGAGEMENT_DATA";
    public static String LAST_RIDE_DATA = "LAST_RIDE_DATA";
    public static String LAST_SESSION_DATA = "LAST_SESSION_ID";
    public static String DRIVER_ETA = "DRIVER_ETA";
    public static String RIDE_TIME = "RIDE_TIME";
    public static String KEY_IS_SOURCE_LOCATION_EDIT = "KEY_IS_SOURCE_LOCATION_EDIT";
    public static String KEY_IS_DEST_LOCATION_EDIT = "KEY_IS_DEST_LOCATION_EDIT";
    public static String KEY_IS_SOCKET = "KEY_IS_SOCKET";
    public static String KEY_INVITE_MESSAGE = "invite_msg";
    public static String MIN_RECHARGE = "MIN_RECHARGE";

    public static String KEY_DESTINATION_NAME_SHORT = "KEY_DESTINATION_NAME_SHORT";
    public static String KEY_SOURCE_NAME_SHORT = "KEY_SOURCE_NAME_SHORT";


    public static String KEY_SESSION_TEXT = "KEY_SESSION_TEXT";
    public static String KEY_PROMO_SETTING = "KEY_PROMO_SETTING";
    public static String KEY_MORE_OFFER = "KEY_MORE_OFFER";
    public static String KEY_CUSTOMER_LOCATION_TIMER = "KEY_CUSTOMER_LOCATION_TIMER";
    public static String KEY_BLACKLIST_API = "KEY_BLACKLIST_API";
    public static String KEY_PAYMENT_PREFERENCE = "KEY_PAYMENT_PREFERENCE";
    public static String KEY_SIP_SERVER = "KEY_SIP_SERVER";

    public static String RIDE_START_TIME = "RIDE_START_TIME";
    public static String RIDE_HOURLY_AFTER_COMPLETED = "RIDE_HOURLY_AFTER_COMPLETED";
    public static String RIDE_ARRIVED_TIME = "RIDE_ARRIVED_TIME";
    public static String RIDE_ARRIVED_5_MINTIME = "RIDE_ARRIVED_5_MINTIME";

    public static String ENCRYPTION_URLS = "ENCRYPTION_URLS";
    public static String WEBSOCKET_URL = "WEBSOCKET_URL";
    public static String REMOTE_BASE_URL = "REMOTE_BASE_URL";
    public static String PAYOUT_BASE_URL = "PAYOUT_BASE_URL";
    public static String WALLET_BALANCE = "WALLET_BALANCE";

    public static String HOURLY_LIST = "HOURLY_LIST";
    public static String LAST_MESSAGE = "LAST_MESSAGE";
    public static String IS_NEW_PROMO = "IS_NEW_PROMO";



    public static String BASE_URL_LIST = "BASE_URL_LIST";

    public static String KEY_CURRENT_STATE = "KEY_CURRENT_STATE";



    public static  String SP_LAST_PUSH_RECEIVED_TIME = "last_push_received_time";

    public static void save(Context context, String key, String value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putString(key, value);
        edit.apply();
    }

    public static String get(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getString(key, "");
    }

    public static void saveInt(Context context, String key, int value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putInt(key, value);
        edit.apply();
    }

    public static int getInt(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getInt(key, 0);
    }

    public static void saveFloat(Context context, String key, float value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putFloat(key, value);
        edit.apply();
    }

    public static float getDouble(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getFloat(key, 0);
    }


    public static void saveBool(Context context, String key, Boolean value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putBoolean(key, value);
        edit.apply();
    }

    public static Boolean getBool(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getBoolean(key, false);
    }

    /**
     * Batch write multiple key-value pairs in a single SharedPreferences edit.
     * Much faster than individual save() calls for bulk writes (e.g. splash login).
     */
    public static void saveBatch(Context context, java.util.Map<String, Object> values) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        for (java.util.Map.Entry<String, Object> entry : values.entrySet()) {
            Object val_ = entry.getValue();
            if (val_ instanceof String) {
                edit.putString(entry.getKey(), (String) val_);
            } else if (val_ instanceof Integer) {
                edit.putInt(entry.getKey(), (Integer) val_);
            } else if (val_ instanceof Boolean) {
                edit.putBoolean(entry.getKey(), (Boolean) val_);
            } else if (val_ instanceof Float) {
                edit.putFloat(entry.getKey(), (Float) val_);
            }
        }
        edit.apply();
    }

    public static void clearPreference(Context mContext) {

        String COUNTRY_FLAG =  Preferences.get(mContext,Preferences.COUNTRY_FLAG);
        String COUNTRY_CODE = Preferences.get(mContext,Preferences.COUNTRY_CODE);
        String MOBILE_NUMBER = Preferences.get(mContext,Preferences.USER_MOBILE);
        String REMOTE_BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);

        sp = mContext.getSharedPreferences(APP_PREF, Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        edit.clear();
        edit.apply();

        Preferences.save(mContext,Preferences.COUNTRY_FLAG,COUNTRY_FLAG);
        Preferences.save(mContext,Preferences.COUNTRY_CODE,COUNTRY_CODE);
        Preferences.save(mContext,Preferences.USER_MOBILE,MOBILE_NUMBER);
        Preferences.save(mContext,Preferences.REMOTE_BASE_URL,REMOTE_BASE_URL);

    }








}
