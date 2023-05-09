package com.inride.android.Utils;

import static android.content.Context.TELEPHONY_SERVICE;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

public class UniqueIMEIID {
	public static String getUniqueIMEIId(Context context) {

		String imei = null,meid= null,serial = null,androidSecureId = null;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			androidSecureId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
		} else {
			TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(TELEPHONY_SERVICE);
			if(telephonyManager!=null)imei = telephonyManager.getDeviceId();
			serial = Build.SERIAL;
		}

		//String suffix = BuildConfig.DEBUG ? BuildConfig.FLAVOR:"";
		if(!TextUtils.isEmpty(imei))return imei;
		if(!TextUtils.isEmpty(serial))return serial;
		return androidSecureId;
	}

}
