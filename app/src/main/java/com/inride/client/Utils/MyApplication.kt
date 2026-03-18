package com.inride.client.Utils;

import android.app.Activity;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.facebook.FacebookSdk;
import com.facebook.appevents.AppEventsConstants;
import com.facebook.appevents.AppEventsLogger;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.google.android.gms.security.ProviderInstaller;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.JsonObject;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONObject;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.activity.CallActivity;
import com.inride.client.common.Preferences;
import com.inride.client.common.PushFlags;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.socketcode.SocketManager;
import com.inride.client.socketcode.SocketRequestManager;
import com.sip.app.EventManager;

import io.socket.client.Socket;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by socomo20 on 8/22/15.
 */
public class MyApplication extends MultiDexApplication  implements Application.ActivityLifecycleCallbacks {

    public static final String TAG = MyApplication.class
            .getSimpleName();

    private static MyApplication mInstance;
    public Activity mActivity;

    private Activity mCurrentActivity;

    public static SocketManager mSocketManager5009;
    public static Socket mSocket5009;
    public static MyApplication REF_SMART_APPLICATION;

    public static boolean appMinimized = false;
    public static String appActivity = "";

    public static SocketRequestManager mSocketManager5012;
    public static Socket mSocketRequest5012;

    public static EventManager eventManager;


    public Activity getmCurrentActivity() {
        return this.mCurrentActivity;
    }

    public void setmCurrentActivity(final Activity mCurrentActivity) {
        this.mCurrentActivity = mCurrentActivity;
    }

    @Override
    public void onCreate() {
        /**
         Edited by Parminder Singh on 1/30/17 at 3:47 PM
         **/
        //  Mint.initAndStartSession(this, "14115934");
        super.onCreate();
        Foreground.init(this);

        fbEvent();
//        if (getApplicationContext() != null) {
//            getTokenFromFCM(getApplicationContext());
//        }
        try {
            mInstance = this;
            registerActivityLifecycleCallbacks(this);
        } catch (Exception e) {
            e.printStackTrace();
        }



        // init socket
        REF_SMART_APPLICATION = this;
        if (mSocketManager5009 == null) {
            mSocketManager5009 = new SocketManager();
        }
        /*if (!mSocketManager5009.isSocketConnected()) {
            mSocket5009 = mSocketManager5009.connectSocket(this);
        }*/


        if (mSocketManager5012 == null) {
            mSocketManager5012 = new SocketRequestManager();
        }
        /*if (!mSocketManager5012.isSocketConnected()) {
            mSocketRequest5012 = mSocketManager5012.connectSocket(this);
        }*/


        try {
            ProviderInstaller.installIfNeeded (getApplicationContext());
        } catch (GooglePlayServicesRepairableException e) {
            e.printStackTrace();
        } catch (GooglePlayServicesNotAvailableException e) {
            e.printStackTrace();
        }


        if(MyApplication.getInstance().isOnline()){
            final String[] token = {""};
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
                @Override
                public void onComplete(@NonNull Task<String> task) {
                    if (task.isSuccessful()){
                        if (task.isComplete()) {
                            token[0] = task.getResult();
                            Log.e("AppConstants", "onComplete: new Token got: " + token[0]);
                            Preferences.save(mInstance, Preferences.KEY_DEVICE_TOKEN, token[0]);
                            if(!Preferences.get(mInstance,Preferences.ACCESS_TOKEN).equals("")){
                               // refreshDeviceToken();
                            }
                        }
                    }
                }
            });
        }
    }

    private void fbEvent() {
        FacebookSdk.setAutoInitEnabled(true);
        FacebookSdk.fullyInitialize();
        AppEventsLogger logger = AppEventsLogger.newLogger(this);
        logger.logEvent(AppEventsConstants.EVENT_NAME_AD_CLICK);


//        Bundle params = new Bundle();
//        params.putString(AppEventsConstants.EVENT_PARAM_CURRENCY, "USD");
//        params.putString(AppEventsConstants.EVENT_PARAM_CONTENT_TYPE, "product");
//        params.putString(AppEventsConstants.EVENT_PARAM_CONTENT, "[{\"id\": \"1234\", \"quantity\": 2}, {\"id\": \"5678\", \"quantity\": 1}]");
//
//        logger.logEvent(AppEventsConstants.EVENT_NAME_PURCHASE,
//                54.23,
//                params);
        Bundle params = new Bundle();
        params.putString(AppEventsConstants.EVENT_PARAM_CURRENCY, "USD");
        params.putString(AppEventsConstants.EVENT_PARAM_CONTENT_TYPE, "product");
        params.putString(AppEventsConstants.EVENT_PARAM_CONTENT_ID, "HDFU-8452");

        logger.logEvent(AppEventsConstants.EVENT_NAME_ADDED_TO_CART,
                54.23,
                params);
    }

    public void refreshDeviceToken() {
        try {
            if (MyApplication.getInstance().isOnline()) {
                try {
                    ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                    final HashMap<String, String> params = new HashMap<>();
                    params.put("access_token", Preferences.get(this,Preferences.ACCESS_TOKEN));
                    params.put("device_token", Preferences.get(this,Preferences.KEY_DEVICE_TOKEN));
                    new HomeUtil().putDefaultParams(params);
                    Log.i("callAddAddress-Prams", "" + new JSONObject(params));

                    Call<JsonObject> resultCall = apiInterface.refreshDeviceToken(params);
                    resultCall.enqueue(new Callback<JsonObject>() {
                        @Override
                        public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                        }
                        @Override
                        public void onFailure(Call<JsonObject> call, Throwable t) {
                            t.printStackTrace();
                            //  Toast.makeText(MyApplication.getInstance(),   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
                catch (Exception e) {
                    e.printStackTrace();
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
//        super.attachBaseContext(LocaleHelper.onAttach(base, "ar"));
        MultiDex.install(this);
    }



    public static synchronized MyApplication getInstance() {
        return mInstance;
    }



    public Activity getmActivity() {
        return mActivity;
    }

    public void setmActivity(Activity mActivity) {
        this.mActivity = mActivity;
    }

    public SocketManager getSocketManager() {
        Log.i(TAG, "getSocketManager5009_CONNECT: "+ mSocketManager5009.isSocketConnected());
        return mSocketManager5009;
    }


    public SocketRequestManager getSocketRequestManager() {
        Log.i(TAG, "getSocketManager5012_CONNECT: "+ mSocketManager5012.isSocketConnected());
        return mSocketManager5012;
    }

    public int appVersion() {
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public String osVersion() {
        return Build.VERSION.RELEASE;
    }

    public String country() {
        return getResources().getConfiguration().locale.getDisplayCountry(Locale.getDefault());
    }


    public String deviceName() {
        return Build.MANUFACTURER + Build.MODEL;
    }


    public String getIPAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress inetAddress = addresses.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress instanceof java.net.Inet4Address) {
                        return inetAddress.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    public String getNetworkType(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.net.Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return "No Connection";
            }
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            if (capabilities == null) {
                return "No Connection";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                return "Wi-Fi";
            } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                return "Mobile Data";
            } else {
                return "No Connection";
            }
        } else {
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            if (activeNetwork != null) {
                if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                    return "Wi-Fi";
                } else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
                    return "Mobile Data";
                }
            }
            return "No Connection";
        }
    }



    private Toast toast;

    public Toast getToast() {
        return toast;
    }

    public void setToast(Toast toast) {
        this.toast = toast;
    }


    public boolean isOnline() {
        try {
            ConnectivityManager connectManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetwork = connectManager.getActiveNetworkInfo();
            if (activeNetwork != null) { // connected to the internet
                if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                    return true;
                } else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
                    return true;
                }
            } else {
                return false;
            }
            return false;
        } catch (Exception e) {
            System.out.println("CheckConnectivity Exception: " + e.getMessage());
        }
        return false;
    }

    // private AppEventsLogger appEventsLogger;

   /* public AppEventsLogger getAppEventsLogger() {
        if (appEventsLogger == null) {
            appEventsLogger = AppEventsLogger.newLogger(this);
        }
        return appEventsLogger;
    }*/




    public Locale getCurrentLocale() {
        return getResources().getConfiguration().locale;
    }


    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle bundle) {

    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {

    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        Log.e("MyCurretnActvit onActivityResumed",activity.getComponentName().getClassName()+"++"+appMinimized);
        appMinimized= false;
        appActivity = activity.getComponentName().getClassName();
        //MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
        //MyApplication.REF_SMART_APPLICATION.getSocketManager().connectSocket(this);

    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        Log.e("MyCurretnActvit",""+appMinimized);
        Log.e("MyCurretnActvit onActivityPaused",activity.getComponentName().getClassName()+"++"+appMinimized);
        appMinimized = true;
        appActivity = activity.getComponentName().getClassName();

        //MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().disconnectSocket();
        //MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();

    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {

    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }

    public BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            mActivity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    int event = intent.getIntExtra(EventManager.BROADCAST_VALUE,-1);
                    if(event == EventManager.REG_FAILED)
                    {
                        // Toast.makeText(mActivity , "Unable to connect with sip",Toast.LENGTH_SHORT).show();
                    }
                    else if(event == EventManager.REGISTERED)
                    {
                        /* now inform the server to send push to receiver */
                        // Toast.makeText(mActivity , "Registered",Toast.LENGTH_SHORT).show();
                    }
                    else if(event == PushFlags.START_OUTGOING.getOrdinal()) {
                       // Toast.makeText(mActivity , "Outgoing",Toast.LENGTH_SHORT).show();
                    }
                    else if(event == EventManager.INCOMINGCALL) {
                        /*Toast.makeText(mActivity , "Incoming1",Toast.LENGTH_SHORT).show();
                        Intent i = new Intent(MyApplication.this, CallActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        i.putExtra("callStatus","Incoming");
                        startActivity(i);*/
                    }
                    else if(event == EventManager.RINGING) {
                        //Toast.makeText(mActivity , "Ringing",Toast.LENGTH_SHORT).show();
                    }
                    else if(event == EventManager.CALL_PICKEDUP) {
                        //Toast.makeText(mActivity , "Call Picked",Toast.LENGTH_SHORT).show();
                    }
                    else if(event == EventManager.REMOTE_HANGUP) {
                        // Toast.makeText(mActivity , "End",Toast.LENGTH_SHORT).show();
                    }
                }
            });

        }
    };




}
