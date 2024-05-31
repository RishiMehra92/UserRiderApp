package com.inride.client;
import android.content.Context;
import android.text.TextUtils;
import android.widget.ImageView;

import com.inride.client.common.Preferences;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.util.Map;
import com.inride.client.Utils.MyApplication;
import com.inride.client.retrofit.Constants;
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

}
