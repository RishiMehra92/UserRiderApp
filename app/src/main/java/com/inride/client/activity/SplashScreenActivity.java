package com.inride.client.activity;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import static com.inride.client.fcm.NotificationConstant.KEY_FLAG;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.location.Criteria;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.common.reflect.TypeToken;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.java_websocket.WebSocket;
import org.java_websocket.WebSocketListener;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft;
import org.java_websocket.exceptions.InvalidDataException;
import org.java_websocket.framing.Framedata;
import org.java_websocket.framing.PingFrame;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.handshake.Handshakedata;
import org.java_websocket.handshake.ServerHandshake;
import org.java_websocket.handshake.ServerHandshakeBuilder;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import com.google.gson.JsonObject;
 import com.inride.client.HomeUtil;
import com.inride.client.LocaleHelper;
import com.inride.client.Models.EngagementStatus;
import com.inride.client.Models.IPCountryCheckModel;
import com.inride.client.Models.verifyOTP.Datum;
import com.inride.client.Models.verifyOTP.LastEngagementInfo;
import com.inride.client.Models.verifyOTP.LastRide;
import com.inride.client.Models.verifyOTP.MORE_OFFER;
import com.inride.client.Models.verifyOTP.MapPriority;
import com.inride.client.Models.verifyOTP.PromoSetting;
import com.inride.client.Models.verifyOTP.ReverseApiPriority;
import com.inride.client.Models.verifyOTP.SESSION_TEXT;
import com.inride.client.Models.verifyOTP.UserCurrentStatus;
import com.inride.client.Models.verifyOTP.VerifyOTPResponse;
import com.inride.client.R;
import com.inride.client.Utils.EncryptionUtils;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.NetworkUtils;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.Signup.SignupNameActivity;
import com.inride.client.common.Preferences;
import com.inride.client.fcm.GCMIntentService;
import com.inride.client.fcm.NotificationConstant;
import com.inride.client.location.IBaseLocationListener;
import com.inride.client.location.SingleShotLocationProvider;
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import com.inride.client.socketcode.CustomerRequestSocket;
import com.inride.client.socketcode.SocketConstant;
import com.inride.client.socketcode.WebSocketManager;
import com.mukesh.countrypicker.Country;
import com.sip.app.EventManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class SplashScreenActivity extends AppCompatActivity implements IBaseLocationListener {

    protected LocationManager locationManager;
    private ArrayList permissionsToRequest;
    private ArrayList permissionsRejected = new ArrayList();
    private ArrayList permissions = new ArrayList();
    private final static int ALL_PERMISSIONS_RESULT = 101;
    Context mContext = this;
    ConstraintLayout imgSplash;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int STORAGE_PERMISSION_CODE = 201;
    boolean isDialodShow = true;

    private FirebaseRemoteConfig mFirebaseRemoteConfig;
    int letsAttemptAgain = 0;
/*    String baseurl = "";
    String baseurl1 = "";
    String baseurl2 = "";
    String baseurl3 = "";*/
    FirebaseFirestore firebaseFirestore;
    private boolean defaultRetried = false;
    int urlCount = 0;
    List<String> baseUrls = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            //getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.WHITE);
        }


        setContentView(R.layout.activity_splash_screen);
        Preferences.saveBool(this, Preferences.IS_POPUP_DISPLAYED, false);
        Preferences.save(mContext, Preferences.POPUP_URL, "");
        FirebaseApp.initializeApp(this);

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (task.isSuccessful()){
                    if (task.isComplete()) {
                        Log.e("DeviceToken==", "onComplete: new Token got: " + task.getResult());
                        Preferences.save(mContext, Preferences.KEY_DEVICE_TOKEN, task.getResult());
                    }
                }
            }
        });
        Preferences.saveBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE,false);

        Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
        firebaseFirestore = FirebaseFirestore.getInstance();

        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();

        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0) // 1 min
                .build();
        mFirebaseRemoteConfig.setConfigSettingsAsync(configSettings);

        MyApplication.getInstance().setmActivity(SplashScreenActivity.this);

        // Fetch and apply the latest config values
        fetchRemoteConfig();

        /*fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        permissions.add(ACCESS_FINE_LOCATION);
        permissions.add(ACCESS_COARSE_LOCATION);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        permissionsToRequest = findUnAskedPermissions(permissions);
        //get the permissions we have asked for before but are not granted..
        //we will store this in a global list to access later.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (permissionsToRequest.size() > 0) {
                requestPermissions((String[]) permissionsToRequest.toArray(new String[permissionsToRequest.size()]), ALL_PERMISSIONS_RESULT);
            } else {
                showLocation();
            }
        } else {
            showLocation();
        }*/


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);


        imgSplash = findViewById(R.id.imgSplash);
        imgSplash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLocation();
            }
        });

        permissions.add(ACCESS_FINE_LOCATION);
        permissions.add(ACCESS_COARSE_LOCATION);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        permissionsToRequest = findUnAskedPermissions(permissions);
        //get the permissions we have asked for before but are not granted..
        //we will store this in a global list to access later.

        if (!MyApplication.getInstance().isOnline()) {
            new Handler().postDelayed(() -> {
                Intent i = new Intent(mContext, NoInternetActivity.class);
                startActivity(i);
            }, 1500);
            return;
        }
    }



    private void fetchRemoteConfig() {
        // Fetch config data
        mFirebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Config fetch was successful
                        boolean updated = task.getResult();
                        //Toast.makeText(SplashActivity.this, "Config params updated: " + updated, Toast.LENGTH_SHORT).show();
                        applyConfig();
                    } else {
                        tryAgainDialog();
                    }
                });
    }

    private void applyConfig() {
        // Get the remote config value and use it in the app
        String jsonString = mFirebaseRemoteConfig.getString("url_config");
        Log.e("url_config_test",jsonString);
        Log.e("url_config","live");
        try {
            // Parse the JSON string
            JSONObject jsonConfig = new JSONObject(jsonString);
            urlCount = Integer.parseInt(jsonConfig.getString("url_iterator-value"));

            // Access values inside the JSON object
            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,jsonConfig.getString("prod_url_client"));
            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
            for (int i = 0; i < urlCount; i++) {

                String key = (i == 0)
                        ? "prod_url_client"
                        : "prod_url_client" + i;

                if (jsonConfig.has(key)) {
                    baseUrls.add(jsonConfig.getString(key));
                }
            }
            if (baseUrls != null && !baseUrls.isEmpty()) {
                String baseUrlsJson = new Gson().toJson(baseUrls);
                Preferences.save(mContext, Preferences.BASE_URL_LIST, baseUrlsJson);
            }

            /*baseurl = jsonConfig.getString("prod_url_client");
            baseurl1 = jsonConfig.getString("prod_url_client1");
            baseurl2 = jsonConfig.getString("prod_url_client2");
            baseurl3 = jsonConfig.getString("prod_url_client3");*/
            String wssPUD = jsonConfig.getString("prod_url_driver3");
            Preferences.save(mContext,Preferences.WEBSOCKET_URL,wssPUD);

            JSONArray jsonArray = jsonConfig.getJSONArray("encryptURLCustomer");
            Log.e("ENCRYPTION_URLS",jsonArray.toString());
            Preferences.save(mContext,Preferences.ENCRYPTION_URLS,jsonArray.toString());


            /*Constants.BASE_URL_DEFAULT = baseurl;
            Constants.BASE_URL1 = baseurl1;
            Constants.BASE_URL2 = baseurl2;
            Constants.BASE_URL3 = baseurl3;*/

            String DRIVER_URL = jsonConfig.getString("dev_url");
            SocketConstant.SERVER_URL = jsonConfig.getString("socket_url");

            SocketConstant.SERVER_URL_REQUEST = jsonConfig.getString("socket_5013");
            Preferences.save(mContext,Preferences.PAYOUT_BASE_URL,jsonConfig.getString("payout_url"));


            MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
            getIpAddress(false);

            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

            permissions.add(ACCESS_FINE_LOCATION);
            permissions.add(ACCESS_COARSE_LOCATION);
            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            permissionsToRequest = findUnAskedPermissions(permissions);
            //get the permissions we have asked for before but are not granted..
            //we will store this in a global list to access later.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (permissionsToRequest.size() > 0) {
                    requestPermissions((String[]) permissionsToRequest.toArray(new String[permissionsToRequest.size()]), ALL_PERMISSIONS_RESULT);
                } else {
                    showLocation();
                }
            } else {
                showLocation();
            }

        } catch (JSONException e) {
            if(letsAttemptAgain == 0){
                letsAttemptAgain = 1;
                fetchRemoteConfig();
            }else{
                tryAgainDialog();
                e.printStackTrace();
            }
         }
    }





    @Override
    protected void onResume() {
        super.onResume();

    }

    private void ChangeLang(){
        String languageToLoad  = Preferences.get(mContext,Preferences.KEY_LANGUAGE);
        Locale locale = new Locale(languageToLoad);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        getBaseContext().getResources().updateConfiguration(config,
                getBaseContext().getResources().getDisplayMetrics());
    }

    private ArrayList findUnAskedPermissions(ArrayList wanted) {
        ArrayList result = new ArrayList();

        for (Object perm : wanted) {
            if (!hasPermission((String) perm)) {
                result.add(perm);
            }
        }

        return result;
    }

    private boolean hasPermission(String permission) {
        if (canMakeSmores()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED);
            }
        }
        return true;
    }

    private boolean canMakeSmores() {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case ALL_PERMISSIONS_RESULT:
                for (Object perms : permissionsToRequest) {
                    if (!hasPermission((String) perms)) {
                        permissionsRejected.add(perms);
                    }
                }

                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    requiredPermission();

                    /*if (permissionsRejected.size() > 0) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (shouldShowRequestPermissionRationale((String) permissionsRejected.get(0))) {
                                requiredPermission();
                            *//*showMessageOKCancel("These permissions are mandatory for the application. Please allow access.",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                requestPermissions((String[]) permissionsRejected.toArray(new String[permissionsRejected.size()]), ALL_PERMISSIONS_RESULT);
                                            }
                                        }
                                    });
                            return;*//*
                            }
                        }
                    } else {

                        showLocation();
                        //fetchCurrentLatLong();
                    }*/

                }else {
                    showLocation();
                }
                break;

        }
    }


    private void requiredPermission() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_logout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        lblCancelRequest.setText(R.string.use_your_location);
        tvCancelRequestMessage.setText(R.string.location_desc);

        btnBack.setText(getString(R.string.cancel));
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                startActivity(i);
                finish();
                overridePendingTransition(R.anim.left_in, R.anim.left_out);
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setText(getString(R.string.settings));
        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
               /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestPermissions((String[]) permissionsRejected.toArray(new String[permissionsRejected.size()]), ALL_PERMISSIONS_RESULT);
                }*/
            }
        });

        dialog.show();
    }

    private void showMessageOKCancel(String message, DialogInterface.OnClickListener okListener) {
        new AlertDialog.Builder(mContext,R.style.AlertDialog)
                .setMessage(message)
                .setPositiveButton("OK", okListener)
                .setNegativeButton("Cancel", null)
                .create()
                .show();
    }
    public void checkPermission(String permission, int requestCode)
    {
        // Checking if permission is not granted
        if (ContextCompat.checkSelfPermission(SplashScreenActivity.this, permission) == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(SplashScreenActivity.this, new String[] { permission }, requestCode);
        }
        else {
            Toast.makeText(SplashScreenActivity.this, "Permission already granted", Toast.LENGTH_SHORT).show();
        }
    }

    public void fetchCurrentLatLong() {

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            displayLocationSettingsRequest(this);
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

                SingleShotLocationProvider.requestSingleUpdate(mContext,
                        new SingleShotLocationProvider.LocationCallback() {
                            @Override
                            public void onNewLocationAvailable(SingleShotLocationProvider.GPSCoordinates location) {
                                Log.d("Location", "my location is " + location.toString());
                                handleLocation(location);
                            }
                        });
            }
            // execute when Gps_provider is enable
            else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {

                SingleShotLocationProvider.requestSingleUpdate(mContext,
                        new SingleShotLocationProvider.LocationCallback() {
                            @Override
                            public void onNewLocationAvailable(SingleShotLocationProvider.GPSCoordinates location) {
                                Log.d("Location", "my location is " + location.toString());
                                handleLocation(location);
                            }
                        });

            } else {
                Toast.makeText(this, "Please enable GPS for better result", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void displayLocationSettingsRequest(Context context) {
        GoogleApiClient googleApiClient = new GoogleApiClient.Builder(context)
                .addApi(LocationServices.API).build();
        googleApiClient.connect();
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(10000 / 2);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);
        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(LocationSettingsResult result) {
                final Status status = result.getStatus();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        Log.i("SHUBHAM", "All location settings are satisfied.");
                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        Log.i("SHUBHAM", "Location settings are not satisfied. Show the user a dialog to upgrade location settings ");
                        try {
                            // Show the dialog by calling startResolutionForResult(), and check the result
                            // in onActivityResult().
                            status.startResolutionForResult(SplashScreenActivity.this, 101);
                        } catch (IntentSender.SendIntentException e) {
                            Log.i("SHUBHAM", "PendingIntent unable to execute request.");
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        Log.i("SHUBHAM", "Location settings are inadequate, and cannot be fixed here. Dialog not created.");
                        break;
                }
            }
        });
    }

    private void handleLocation(SingleShotLocationProvider.GPSCoordinates location) {
        Log.e("--", "lll" + location.latitude);
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.latitude));
            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.longitude));

            if (Preferences.get(mContext, Preferences.ACCESS_TOKEN).equals("")) {
                if (location.longitude != 0.0) {
                    new Handler().postDelayed(() -> {
                        Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                        startActivity(i);
                        finish();
                        overridePendingTransition(R.anim.left_in, R.anim.left_out);
                    }, 2000);

                } else {
                    Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
                }
            } else {
                callApiLoginAccessToken();
            }

        } else {
            fetchCurrentLatLong();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101) {
            showLocation();
            //fetchCurrentLatLong();
        }
        if (requestCode == 155) {
            fetchCurrentLatLong();
        }
    }

    private void callApiLoginAccessToken() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                Utils.hideKeyboard(this);
                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();
                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("device_name", MyApplication.getInstance().deviceName());
                params.put("os_version", MyApplication.getInstance().osVersion());
                params.put("country", MyApplication.getInstance().country());
                params.put("latitude", "" + lat);
                params.put("longitude", "" + longt);
                // params.put("client_id", Config.getAutosClientId());
                params.put("login_type", "0");
                params.put("initial_login_after_restart", "1");
                params.put("device_token", Preferences.get(mContext,Preferences.KEY_DEVICE_TOKEN));
                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));


                new HomeUtil().putDefaultParams(params);
                Log.i("OTPparams", "" + new JSONObject(params));
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                Call<VerifyOTPResponse> resultCall = apiInterface.loginUsingAccessToken(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {
                        resetRetryState();
                        if (response.code() == 401 || response.code() == 101) {
                            logoutUser();
                        }else if (response.code() == 502) {
                            somethingWentWrongDialog();
                        } else {
                            if((response.body() != null ? response.body().getFlag() : null) != null) {
                                if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {
                                    Gson gson = new Gson();
                                    String successResponse = gson.toJson(response.body());
                                    Log.i("ResponseLogin - ", successResponse);
                                    Utils.hideKeyboard(SplashScreenActivity.this);

                                    //aman language
                                    if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("login_using_access_token")){
                                        String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptedData());
                                        Datum mDataResponse = gson.fromJson(decryptedData, Datum.class);
                                        response.body().setData(mDataResponse);
                                    }


                                    if(response.body().getData().getLocale() != null && !response.body().getData().getLocale().equals("")){
                                        Preferences.save(mContext, Preferences.KEY_LANGUAGE, response.body().getData().getLocale());
                                    }else{
                                        String current_deviceLanguage  = "";
                                        if(Preferences.get(mContext, Preferences.KEY_LANGUAGE).equals("")){
                                            current_deviceLanguage = LocaleHelper.getLanguage(MyApplication.getInstance());
                                        }else{
                                            current_deviceLanguage = Preferences.get(mContext, Preferences.KEY_LANGUAGE);
                                        }
                                        Preferences.save(mContext, Preferences.KEY_LANGUAGE, current_deviceLanguage);
                                    }

                                    ChangeLang();

                                    if (response.body().getData().getMapPriority() != null) {
                                        ArrayList<MapPriority> mapPriorities = new ArrayList<>();
                                        mapPriorities = (ArrayList<MapPriority>) response.body().getData().getMapPriority();
                                        Gson gsonMap = new Gson();
                                        String mapPrioritiesJson = gsonMap.toJson(mapPriorities);
                                        Log.i("mapPrioritiesJson-", mapPrioritiesJson);
                                        Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, mapPrioritiesJson);
                                    } else {
                                        Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, "");
                                    }


                                    if (response.body().getData().getAPP_TEXT() != null) {
                                        SESSION_TEXT session_text = response.body().getData().getAPP_TEXT().getSession_text();
                                        String mSessionText = gson.toJson(session_text);
                                        Log.i("mSessionText-", mSessionText);
                                        Preferences.save(mContext, Preferences.KEY_SESSION_TEXT, mSessionText);

                                        MORE_OFFER more_offer = response.body().getData().getAPP_TEXT().getMore_offer();
                                        String mMoreOffer = gson.toJson(more_offer);
                                        Log.i("mMoreOffer-", mMoreOffer);
                                        Preferences.save(mContext, Preferences.KEY_MORE_OFFER, mMoreOffer);


                                    } else {
                                        Preferences.save(mContext, Preferences.KEY_MORE_OFFER, "");
                                    }

                                    if (response.body().getData().getPromo_code_setting() != null) {
                                        PromoSetting promoSetting = response.body().getData().getPromo_code_setting();
                                        String mPromoSetting = gson.toJson(promoSetting);
                                        Log.i("mPromoSetting-", mPromoSetting);
                                        Preferences.save(mContext, Preferences.KEY_PROMO_SETTING, mPromoSetting);
                                    } else {
                                        Preferences.save(mContext, Preferences.KEY_PROMO_SETTING, "");
                                    }


                                    if (response.body().getData().getReverseApiPriority() != null) {
                                        ArrayList<ReverseApiPriority> reversePriorities = new ArrayList<>();
                                        reversePriorities = (ArrayList<ReverseApiPriority>) response.body().getData().getReverseApiPriority();
                                        Gson gsonMap = new Gson();
                                        String reverse = gsonMap.toJson(reversePriorities);
                                        Log.i("reversePrioritiesJson-", reverse);
                                        Preferences.save(mContext, Preferences.KEY_Reverse_SEQUANCE, reverse);
                                    } else {
                                        Preferences.save(mContext, Preferences.KEY_Reverse_SEQUANCE, "");
                                    }


                                    if (response.body().getData().getSearchPriority() != null) {
                                        ArrayList<ReverseApiPriority> searchPriority = new ArrayList<>();
                                        searchPriority = (ArrayList<ReverseApiPriority>) response.body().getData().getSearchPriority();
                                        Gson gsonMap = new Gson();
                                        String searchPrority = gsonMap.toJson(searchPriority);
                                        Log.i("searchPriority-", searchPrority);
                                        Preferences.save(mContext, Preferences.KEY_SEARCH_SEQUANCE, searchPrority);
                                    } else {
                                        Preferences.save(mContext, Preferences.KEY_SEARCH_SEQUANCE, "");
                                    }


                                    if (response.body().getData().getMin_recharge_amount() != 0) {
                                        Preferences.saveInt(mContext, Preferences.MIN_RECHARGE, response.body().getData().getMin_recharge_amount());
                                    } else {
                                        Preferences.saveInt(mContext, Preferences.MIN_RECHARGE, 0);
                                    }


                                    if (response.body().getData().getIs_new_user() != null && response.body().getData().getIs_new_user()) {
                                        Intent intent = new Intent(mContext, SignupNameActivity.class);
                                        intent.putExtra("phoneNumber", response.body().getData().getPhoneNo());
                                        mContext.startActivity(intent);
                                        finish();
                                    } else {
                                        String emailVerify = String.valueOf(response.body().getData().getEmailVerificationStatus());
                                        String userImage = "";
                                        if (response.body().getData().getUserImage() != null) {
                                            userImage = response.body().getData().getUserImage();
                                        }
                                        String usreName = response.body().getData().getUserName();
                                        String usreEmail = response.body().getData().getUserEmail();

                                        String accessToken = response.body().getData().getAccessToken();

                                        String userPhone = response.body().getData().getPhoneNo();
                                        Preferences.saveBool(mContext, Preferences.KEY_IS_SOCKET, response.body().getData().getIs_socket());
                                        Preferences.save(mContext, Preferences.KEY_INVITE_MESSAGE, response.body().getData().getInvite_message());

                                        String google_key = response.body().getData().getGoogleKey();
                                        Preferences.save(mContext, Preferences.KEY_GOOGLE_MAP_KEY, google_key);

                                        int is_houry_ride_enabled = response.body().getData().getIs_houry_ride_enabled();
                                        Preferences.saveInt(mContext, Preferences.KEY_IS_HOURLY_RIDE, is_houry_ride_enabled);

                                        int is_wallet_enabled = response.body().getData().getIs_wallet_enabled();
                                        Preferences.saveInt(mContext, Preferences.KEY_IS_WALLET_ENABLE, is_wallet_enabled);

                                        if(is_wallet_enabled == 0){
                                            Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,"1");
                                        }

                                        String pay_tab = response.body().getData().getPay_tab();
                                        Preferences.save(mContext, Preferences.KEY_PAY_TAB, pay_tab);

                                        Preferences.save(mContext, Preferences.KEY_PAYOUT_NOTE, response.body().getData().getPayout_note());
                                        Preferences.save(mContext, Preferences.KEY_PAYOUT_ERROR, response.body().getData().getPayout_error_message());
                                        Preferences.saveInt(mContext, Preferences.KEY_PAYOUT_MIN_AMT, response.body().getData().getMin_payout_amount());
                                        Preferences.save(mContext, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, response.body().getData().getPayout_error_message_low_wallet());


                                        String update_customer_ride_location_timer = response.body().getData().getUpdate_customer_ride_location_timer();
                                        Preferences.save(mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER,update_customer_ride_location_timer);
                                        Preferences.save(mContext, Preferences.KEY_SIP_SERVER,response.body().getData().getSip_server());
                                        Preferences.save(mContext, Preferences.KEY_USER_ID, response.body().getData().getUserId());
                                        Preferences.saveInt(mContext, Preferences.IS_NEW_PROMO, response.body().getData().getIs_new_promo());

                                        String userid = Preferences.get(mContext,Preferences.KEY_USER_ID);
                                        String domain = Preferences.get(mContext,Preferences.KEY_SIP_SERVER);

                                        LocalBroadcastManager.getInstance(mContext).registerReceiver(MyApplication.getInstance().mMessageReceiver,new IntentFilter(EventManager.BROADCAST_EVENT));
                                        try {
                                            MyApplication.eventManager    = new EventManager(mContext , userid , userid , domain);
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }

                                        String blackListString = "";
                                        for (String s : response.body().getData().getBlackListAPI()) {
                                            blackListString += s + ",";
                                        }

                                        Preferences.save(mContext, Preferences.KEY_BLACKLIST_API,blackListString);

                                        //Preferences.save(mContext, Constants.cityID, String.valueOf(cityID));
                                        Preferences.save(mContext, Constants.Is_login, "1");
                                        //Preferences.saveInt(mContext, Preferences.KEY_GENDER,response.body().getAutos().getGender());
                                        Preferences.save(mContext, Preferences.USER_IMAGE, userImage);
                                        Preferences.save(mContext, Preferences.USER_NAME, usreName);
                                        Preferences.save(mContext, Preferences.USER_EMAIL, usreEmail);
                                        Preferences.save(mContext, Preferences.ACCESS_TOKEN, accessToken);
                                        Preferences.save(mContext, Preferences.USER_PHONE, userPhone);
                                        Preferences.save(mContext, Preferences.EmailVerify, emailVerify);
                                        // Preferences.save(mContext, Preferences.CusetomerSupportNumber,supportNumber);
                                        Preferences.save(SplashScreenActivity.this, Preferences.USER_IMAGE, userImage);

                                        Gson gzson = new Gson();
                                        String json = gzson.toJson(response.body());
                                        Preferences.save(SplashScreenActivity.this, Preferences.LOGIN_RESPONSE, json);

                                        if (response.body().getData().getSession_timer() != null) {

                                            Preferences.save(mContext, Preferences.SESSION_TIMER, "" + response.body().getData().getSession_timer());
                                        }

                                        if (response.body().getData().getPopupData() != null) {
                                            Preferences.save(mContext, Preferences.POPUP_URL, response.body().getData().getPopupData().getPopupUrl());
                                            if (response.body().getData().getPopupData().getGotoUrl() != null) {
                                                Preferences.save(mContext, Preferences.GOTO_URL, response.body().getData().getPopupData().getGotoUrl());
                                            } else {
                                                Preferences.save(mContext, Preferences.GOTO_URL, "");
                                            }
                                        } else {
                                            Preferences.save(mContext, Preferences.GOTO_URL, "");
                                            Preferences.save(mContext, Preferences.POPUP_URL, "");
                                        }



                                        Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "");
                                        Preferences.save(mContext, Preferences.LAST_SESSION_DATA, "");

                                        if (response.body().getData().getUserCurrentStatus() != null &&
                                                response.body().getData().getUserCurrentStatus().getFlag() == 132) {
                                            LastEngagementInfo lastEngagementInfo = response.body().getData().getUserCurrentStatus().getLastEngagementInfo().get(0);
                                            String mLastEngagmentData = gson.toJson(lastEngagementInfo);

                                            if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
                                                    EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
                                                    EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
                                                    EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
                                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData);
                                                Intent i = new Intent(mContext, ArrvingDriverActivity.class);
                                                startActivity(i);
                                                finishAffinity();
                                            } else {
                                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
                                                new Handler().postDelayed(() -> {

                                                    if (response.body().getData().getForceUpdate() != null) {
                                                        if (response.body().getData().getForceUpdate().getCur_version() != null) {
                                                            if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
                                                                RedirectToHome("1");
                                                            } else {
                                                                if (response.body().getData().getForceUpdate().getIs_force() == 1) {
                                                                    UpdateDialog("1", response, "1");
                                                                } else {
                                                                    UpdateDialog("0", response, "1");
                                                                }
                                                            }
                                                        } else {
                                                            RedirectToHome("1");
                                                        }
                                                    } else {
                                                        RedirectToHome("1");
                                                    }

                                                }, 1000);
                                            }
                                        } else if (response.body().getData().getUserCurrentStatus() != null &&
                                                (response.body().getData().getUserCurrentStatus().getFlag() == 402 ||
                                                        response.body().getData().getUserCurrentStatus().getFlag() == 105)) {

                                            UserCurrentStatus userCurrentStatus = response.body().getData().getUserCurrentStatus();
                                            String mUserSessionData = gson.toJson(userCurrentStatus);
                                            Preferences.save(mContext, Preferences.LAST_SESSION_DATA, mUserSessionData);

                                            if(response.body().getData().getUserCurrentStatus().getRebooked_after_cancel() == 1){
                                                Intent i = new Intent(mContext, ArrvingDriverActivity.class);
                                                startActivity(i);
                                                finishAffinity();

                                             }else{
                                                if (response.body().getData().getForceUpdate() != null) {
                                                    if (response.body().getData().getForceUpdate().getCur_version() != null) {
                                                        if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
                                                            RedirectToHome("1");
                                                        } else {
                                                            if (response.body().getData().getForceUpdate().getIs_force() == 1) {
                                                                UpdateDialog("1", response, "1");
                                                            } else {
                                                                UpdateDialog("0", response, "1");
                                                            }
                                                        }
                                                    } else {
                                                        RedirectToHome("1");
                                                    }
                                                }
                                                else {
                                                    RedirectToHome("1");
                                                }
                                            }
                                        } else if (response.body().getData().getUserCurrentStatus() != null &&
                                                response.body().getData().getUserCurrentStatus().getFlag() == 134) {

                                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
                                            LastRide lastRide = response.body().getData().getUserCurrentStatus().getLastRide();
                                            String mLastRideData = gson.toJson(lastRide);
                                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData);
                                            ArrvingDriverActivity.cancelETATime();
                                            Intent intent = new Intent(mContext, RatingScreenActivity.class);
                                            startActivity(intent);
                                            finishAffinity();

                                        } else {
                                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
                                            new Handler().postDelayed(() -> {
                                                if (response.body().getData().getForceUpdate() != null) {
                                                    if (response.body().getData().getForceUpdate().getCur_version() != null) {
                                                        if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
                                                            RedirectToHome("1");
                                                        } else {
                                                            if (response.body().getData().getForceUpdate().getIs_force() == 1) {
                                                                UpdateDialog("1", response, "1");
                                                            } else {
                                                                UpdateDialog("0", response, "1");
                                                            }
                                                        }
                                                    } else {
                                                        RedirectToHome("1");
                                                    }
                                                } else {
                                                    RedirectToHome("1");
                                                }
                                            }, 1000);
                                        }
                                    }


                                }
                                else if (response.body().getFlag() == 401) {
                                    logoutUser();
                                }
                                else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {

                                    if (isDialodShow) {
                                        tryAgainDialog();
                                    }
                                }
                                else {

                                    if (response.body().getData().getForceUpdate() != null) {
                                        if (response.body().getData().getForceUpdate().getCur_version() != null) {
                                            if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
                                                RedirectToHome("2");
                                            } else {
                                                if (response.body().getData().getForceUpdate().getIs_force() == 1) {
                                                    UpdateDialog("1", response, "2");
                                                } else {
                                                    UpdateDialog("0", response, "2");
                                                }
                                            }
                                        } else {
                                            RedirectToHome("2");
                                        }
                                    } else {
                                        RedirectToHome("2");
                                    }

                                }
                            }else{
                                if (isDialodShow) {
                                    tryAgainDialog();
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        t.printStackTrace();
                       /* Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
                        intent.putExtra("no_anim", "yes");
                        mContext.startActivity(intent);
                        finish();*/
                        Log.e("Okhttp","Change URL=="+Constants.BASE_URL);
                        Log.e("NetworkUtils","ip=="+ Preferences.get(mContext,Preferences.KEY_IP_ADDRESS));

                       /* HashMap<String, String> params = new HashMap<String, String>();
                        params.put("deviceModel",MyApplication.getInstance().deviceName());
                        params.put("connectionType",  MyApplication.getInstance().getNetworkType(mContext));
                        if(MyApplication.getInstance().getNetworkType(mContext).equalsIgnoreCase("Wi-Fi")){
                            params.put("isWifi", "true" );
                            params.put("isMobileData", "false");
                        }else{
                            params.put("isWifi", "false" );
                            params.put("isMobileData", "true" );
                        }

                        params.put("systemVersion", MyApplication.getInstance().osVersion());
                        params.put("region", Constants.BASE_URL+"v8/customer/login_using_access_token");
                        params.put("city", "");
                        params.put("isp", Preferences.get(mContext,Preferences.KEY_IP_ADDRESS));
                        params.put("ssid", "");
                        params.put("uniqueId", System.currentTimeMillis()+"");
                        params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                        params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                        Log.i("Akter--", "NetworkInformation param=" + new JSONObject(params)+"");
                        Log.i("Shubham--", "NetworkInformation param=" +MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().isSocketConnected()    );

                        //

                        if(!Constants.BASE_URL.equalsIgnoreCase("https://launch.move-ksa.com/")){
                            firebaseFirestore.collection("deviceData") // Replace with your collection name
                                    .add(params) // This will create a new document with an auto-generated ID
                                    .addOnSuccessListener(documentReference -> {
                                        // Handle success
                                        Log.d("Firestore", "DocumentSnapshot added with ID: " + documentReference.getId());
                                    })
                                    .addOnFailureListener(e -> {
                                        // Handle failure
                                        Log.w("Firestore", "Error adding document", e);
                                    });
                        }
*/
                       // MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_NetworkInfo("sendDeviceInfo",new JSONObject(params));
                        fetchCurrentUrl();
                    /*    if(Constants.BASE_URL.equalsIgnoreCase(baseurl)){
                            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,baseurl1);
                            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
                            callApiLoginAccessToken();
                        }else if(Constants.BASE_URL.equalsIgnoreCase(baseurl1)){
                            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,baseurl2);
                            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
                            callApiLoginAccessToken();
                        }else if(Constants.BASE_URL.equalsIgnoreCase(baseurl2)){
                            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,baseurl3);
                            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
                            callApiLoginAccessToken();
                        }else if(Constants.BASE_URL.equalsIgnoreCase(baseurl3)){
                            if (isDialodShow){
                                tryAgainDialog();
                            }
                        }*/
                    }
                });
            } catch (Exception e) {
                Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
                intent.putExtra("no_anim", "yes");
                mContext.startActivity(intent);
                finish();
                e.printStackTrace();
            }
        }
    }
    private void fetchCurrentUrl() {

        //CASE 1: No dynamic URLs at all
        if (baseUrls.isEmpty()) {

            if (!defaultRetried) {
                defaultRetried = true;
                switchBaseUrl(Constants.BASE_URL_LAST);
                callApiLoginAccessToken();
                return;
            }
            // Default also failed
            resetRetryState();
            if (isDialodShow) tryAgainDialog();
            return;
        }else {

            // CASE 2: Dynamic URLs are available
            if (!defaultRetried) {
                String currentUrl = Constants.BASE_URL;
                int currentIndex = baseUrls.indexOf(currentUrl);

                // If current URL not found, start from first
                int nextIndex;

                boolean isFreshRetry =
                        currentIndex == -1
                                || currentUrl.equals(Constants.BASE_URL_LAST);

                if (isFreshRetry) {
                    nextIndex = 0;
                } else {
                    nextIndex = currentIndex + 1;
                }

                //  Try next dynamic URL
                if (nextIndex < baseUrls.size()) {

                    switchBaseUrl(baseUrls.get(nextIndex));

                    System.out.println("sahil " +nextIndex + baseUrls.get(nextIndex));

                   callApiLoginAccessToken();
                    return;
                }
            }
        }
        //CASE 3: All dynamic URLs failed
        if (!defaultRetried) {
            defaultRetried = true;
            switchBaseUrl(Constants.BASE_URL_LAST);

            System.out.println("sahil "  );
            callApiLoginAccessToken();
            return;
        }
        //CASE 4: Everything failed
        resetRetryState();
        if (isDialodShow) tryAgainDialog();
    }

    private void switchBaseUrl(String url) {
        Preferences.save(mContext, Preferences.REMOTE_BASE_URL, url);
        Constants.BASE_URL = url;
    }
    private void resetRetryState() {

        defaultRetried = false;
    }
    private void RedirectToHome(String from){
        if (from.equalsIgnoreCase("1")){
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent intent = new Intent(mContext, HomeActivity.class);
                    startActivity(intent);
                    finishAffinity();
                    overridePendingTransition(R.anim.left_in, R.anim.left_out);
                }
            },2000);


        }else if(from.equalsIgnoreCase("2")){
            Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
            intent.putExtra("no_anim", "yes");
            mContext.startActivity(intent);
            finish();
        }

    }
    private void UpdateDialog(String isForce, Response<VerifyOTPResponse> response,String from) {
        final Dialog dialog = new Dialog(SplashScreenActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.update_popup);



        TextView textMessage = dialog.findViewById(R.id.textMessage);
        TextView textHead = dialog.findViewById(R.id.textHead);
        textMessage.setText(response.body().getData().getForceUpdate().getText());
        textHead.setText(response.body().getData().getForceUpdate().getTitle());

        TextView btnUpdate = dialog.findViewById(R.id.btnUpdate);
        TextView btnCancel = dialog.findViewById(R.id.btnCancel);
        if (isForce.equals("1")){
            btnCancel.setVisibility(View.GONE);
            btnCancel.setText(getString(R.string.cancel));
        }else{
            btnCancel.setVisibility(View.VISIBLE);
            btnCancel.setText(getString(R.string.cancel));
        }

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent   intent = new Intent(Intent.ACTION_VIEW,Uri.parse(response.body().getData().getForceUpdate().getLink()));
                startActivity(intent);
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                RedirectToHome(from);
                dialog.dismiss();

            }
        });
        dialog.show();

    }


    public void somethingWentWrongDialog() {
        isDialodShow =false;
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        btnBack.setText("Close");
        lblCancelRequest.setText(R.string.something_went_wrong);
        tvCancelRequestMessage.setText(R.string.please_check_your_internet_connection_and_try_again);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

                isDialodShow =true;
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setVisibility(View.GONE);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }


    public void tryAgainDialog() {
        isDialodShow =false;
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        btnBack.setVisibility(View.GONE);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        btnBack.setText("Close");
        lblCancelRequest.setText(R.string.something_went_wrong);
        tvCancelRequestMessage.setText(R.string.unable_to_connect_server);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                isDialodShow =true;
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setText(getString(R.string.try_again));
        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isDialodShow = true;
                fetchRemoteConfig();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void logoutUser() {
        try {
            Preferences.clearPreference(mContext);

            runOnUiThread(new Runnable() {

                @Override
                public void run() {

                    Intent intent = new Intent(mContext, SessionExpiredActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    mContext.startActivity(intent);
                    finish();
                    overridePendingTransition(
                            R.anim.left_in,
                            R.anim.left_out);


                    /*AlertDialog.Builder builder = new AlertDialog.Builder(mContext, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
                    builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
                    builder.setCancelable(false);
                    builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            try {
                                dialog.dismiss();
                                Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
                                intent.putExtra("no_anim", "yes");
                                mContext.startActivity(intent);
                                finish();
                                overridePendingTransition(
                                        R.anim.left_in,
                                        R.anim.left_out);
                            } catch (Exception e) {
                                Log.i("excption logout",
                                        e.toString());
                            }
                        }
                    });

                    AlertDialog alertDialog = builder.create();
                    alertDialog.show();*/
                }
            });

            //TODO commented branch.io
//            Branch.getInstance(cont).logout();

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void showLocation() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                    startActivity(i);
                    finish();
                    overridePendingTransition(R.anim.left_in, R.anim.left_out);
                }
            },3000);

            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {

                Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
                Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));

                if (Preferences.get(mContext, Preferences.ACCESS_TOKEN).equals("")) {
                    if (location.getLongitude() != 0.0) {
                        new Handler().postDelayed(() -> {
                            if(Preferences.get(mContext,Preferences.KEY_IP_ADDRESS).equalsIgnoreCase("")){
                                getIpAddress(true);
                            }else{
                                Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                                startActivity(i);
                                finish();
                                overridePendingTransition(R.anim.left_in, R.anim.left_out);
                            }
                        }, 3000);

                    } else {
                        Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    callApiLoginAccessToken();
                }

            } else {
                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    locationManager.requestSingleUpdate(criteria, this, null);
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                    locationManager.requestSingleUpdate(criteria, this, null);
                } else {
                    Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show();
                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 155);
                }
            }
        });


    }



    @Override
    public void onProviderDisabled() {
        Log.e("shubhamjain","onProviderDisabled");

    }

    @Override
    public void onProviderEnabled() {
        Log.e("shubhamjain","onProviderEnabled");
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        Log.e("shubhamjain","onStatusChanged");
    }

    @Override
    public void onGpsStatusChanged(int event) {
        Log.e("shubhamjain","onGpsStatusChanged");
    }

    @Override
    public void onLocationChanged(@NonNull android.location.Location location) {

        Log.e("--","shubhamjain"+location.getLatitude());
        if (location != null) {

            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));

            if(Preferences.get(mContext,Preferences.ACCESS_TOKEN).equals("")){
                if (location.getLongitude() != 0.0) {
                    new Handler().postDelayed(() -> {
                        Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                        startActivity(i);
                        finish();
                        overridePendingTransition(R.anim.left_in, R.anim.left_out);
                    },3000);

                } else {
                    Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
                }
            }else{
                callApiLoginAccessToken();
            }


        }else{
//            try {
//                Thread.sleep(2000);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
//            fetchCurrentLatLong();
        }


        //Toast.makeText(mContext, ""+location.getLatitude(), Toast.LENGTH_SHORT).show();

    }

    private void getIpAddress(boolean isMoveToNextScreen) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<IPCountryCheckModel> resultCall = apiInterface.getCountry("http://ip-api.com/json");
                resultCall.enqueue(new Callback<IPCountryCheckModel>() {
                    @Override
                    public void onResponse(Call<IPCountryCheckModel> call, Response<IPCountryCheckModel> response) {
                        if(response.body().getStatus().equals("success")){
                            Log.e("ip_address",response.body().getQuery());
                            Preferences.save(mContext, Preferences.KEY_IP_ADDRESS,response.body().getQuery());
                            if(isMoveToNextScreen){
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                                        startActivity(i);
                                        finish();
                                        overridePendingTransition(R.anim.left_in, R.anim.left_out);
                                    }
                                },3000);

                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<IPCountryCheckModel> call, Throwable t) {
                        if(isMoveToNextScreen){
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                                    startActivity(i);
                                    finish();
                                    overridePendingTransition(R.anim.left_in, R.anim.left_out);
                                }
                            },3000);
                        }
                        t.printStackTrace();
                    }
                });
            } catch (Exception e) {
                if(isMoveToNextScreen){
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent i = new Intent(mContext, ChooseLoginActivityNew.class);
                            startActivity(i);
                            finish();
                            overridePendingTransition(R.anim.left_in, R.anim.left_out);
                        }
                    },3000);
                }
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(CustomerRequestSocket data) {
        android.util.Log.e("DheerajJi-SplashSocket",""+data.getMessage());
        try {
            JSONObject jObj = new JSONObject(data.getMessage());
            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 21) {
                String title = jObj.optString("title", getResources().getString(R.string.app_name));
                String message1 = jObj.optString("message", "");
                displayNotification(mContext,title,message1);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void displayNotification(Context context, String title, String message) {
        Log.v("SHUBHAMmessage111","Inn"+MyApplication.appMinimized);

        try {
            long when = System.currentTimeMillis();

            NotificationManager notificationManager = GCMIntentService.getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

            Intent notificationIntent;
            if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
                notificationIntent = new Intent();
            } else{
                notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
            }
            notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
            builder.setAutoCancel(true);
            builder.setContentTitle(title);
            builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
            builder.setContentText(message);
            builder.setTicker(message);
            builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);
            builder.setWhen(when);
            builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
            builder.setSmallIcon(R.mipmap.new_notification_ic);
            builder.setContentIntent(intent);
            if(Build.VERSION.SDK_INT >= 16){
                builder.setPriority(Notification.COLOR_DEFAULT);
            }
            Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
            Notification notification = builder.build();
            //hideSmallIcon(notification);

            Log.v("SHUBHAMmessage111","Inn"+MyApplication.appMinimized);
            if(MyApplication.appMinimized){
                if (notificationManager != null) {
                    Log.v("SHUBHAMmessage111","20902090");
                    notificationManager.notify(2090, notification);
                }
            }else{
                Log.v("SHUBHAMmessage1110","Inn"+MyApplication.appActivity);

                if(MyApplication.appActivity.equals("com.inride.client.activity.ArrvingDriverActivity")){

                }else{
                    Log.v("SHUBHAMmessage2222","Inn");
                    if (notificationManager != null) {
                        notificationManager.notify(101, notification);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}