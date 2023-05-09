package com.inride.android;
import android.content.Context;
import android.text.TextUtils;
import android.widget.ImageView;

import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.util.Map;
import com.inride.android.Utils.MyApplication;
import com.inride.android.retrofit.Constants;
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
		params.put(Constants.KEY_LOCALE, LocaleHelper.getLanguage(MyApplication.getInstance()));
		params.put(Constants.KEY_LOCALE, LocaleHelper.getLanguage(MyApplication.getInstance()));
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
