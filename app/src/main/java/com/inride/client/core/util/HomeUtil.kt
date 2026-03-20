package com.inride.client.core.util;
import android.content.Context;
import android.location.Location;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageView;

import com.inride.client.R;
import com.inride.client.core.common.Preferences;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.network.retrofit.Constants;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Created by shankar on 4/3/16.
 */
public class HomeUtil {

	public void putDefaultParams(Map<String, String> params){
		addDefaultParams(params);
	}

	public static void addDefaultParams(Map<String, String> params){
		params.put(Constants.KEY_APP_VERSION, String.valueOf(MyApplication.getInstance().appVersion()));
		params.put(Constants.KEY_DEVICE_TYPE,String.valueOf(0));
		params.put(Constants.KEY_LOGIN_TYPE, String.valueOf(0));
		params.put(Constants.KEY_OPERATOR_TOKEN, MyApplication.getInstance().getString(R.string.operator_token));
		params.put(Constants.KEY_CUSTOMER_PACKAGE_NAME, MyApplication.getInstance().getPackageName());
		if(Preferences.get(MyApplication.getInstance().getApplicationContext(), Preferences.KEY_LANGUAGE).equals("")){
			params.put(Constants.KEY_LOCALE, LocaleHelper.getLanguage(MyApplication.getInstance()));
		}else{
			params.put(Constants.KEY_LOCALE, Preferences.get(MyApplication.getInstance().getApplicationContext(), Preferences.KEY_LANGUAGE));
		}

 	}
	public static void setVehicleIcon(Context context, ImageView imageView, String imageUrl, int resId, boolean loadingPlaceholder, Callback callback){
		if(!TextUtils.isEmpty(imageUrl)) {

			Picasso.get()
					.load(imageUrl)
					.error(R.drawable.ic_driver)
					.placeholder(loadingPlaceholder ? R.drawable.ic_vehicle_loader : resId)
					.into(imageView);
		} else {
			imageView.setImageResource(resId);
		}
	}

	public static String loadMetroStation(Context mContext) {
		String json = null;
		try {
			InputStream inputStream = mContext.getAssets().open("metro.json"); // Open the file
			int size = inputStream.available(); // Get the file size
			byte[] buffer = new byte[size]; // Create a buffer
			inputStream.read(buffer); // Read the file into the buffer
			inputStream.close(); // Close the stream
			json = new String(buffer, StandardCharsets.UTF_8); // Convert to a string

			//Log.e("Currentt",json);
			return json;

		} catch (Exception e) {
 			e.printStackTrace();
		}
		return "";
	}

	public static float calculateDistance(double currentLat, double currentLon, double destLat, double destLon) {
		Location currentLocation = new Location("");
		currentLocation.setLatitude(currentLat);
		currentLocation.setLongitude(currentLon);

		Location destinationLocation = new Location("");
		destinationLocation.setLatitude(destLat);
		destinationLocation.setLongitude(destLon);
		float distanceInMeter = currentLocation.distanceTo(destinationLocation);
		float distanceInKm = distanceInMeter / 1000;

		return distanceInKm;
	}


}
