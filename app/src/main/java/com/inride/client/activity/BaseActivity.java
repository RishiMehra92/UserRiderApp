package com.inride.client.activity;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.inride.client.R;
import com.inride.client.common.Preferences;
import com.inride.client.location.IBaseLocationListener;
import com.inride.client.retrofit.Constants;

import java.util.Locale;


public class BaseActivity extends AppCompatActivity implements IBaseLocationListener {
    Context context = this;
    protected FusedLocationProviderClient fusedLocationClient;
    protected LocationManager locationManager;
    boolean isShow= false;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ChangeLang();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        //getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.WHITE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl;
        if (pm != null) {
            wl = pm.newWakeLock(PowerManager.LOCATION_MODE_ALL_DISABLED_WHEN_SCREEN_OFF | PowerManager.FULL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, "TAG");
            wl.acquire(20000);
        }


    }

    public void ChangeLang(){

        String languageToLoad  = Preferences.get(context,Preferences.KEY_LANGUAGE);
        // your language
        Locale locale = new Locale(languageToLoad);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        getBaseContext().getResources().updateConfiguration(config,
                getBaseContext().getResources().getDisplayMetrics());
    }


    public void somethingWentWrongDialog() {
        isShow = true;
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        btnBack.setText("Close");
        lblCancelRequest.setText(R.string.something_went_wrong);
        tvCancelRequestMessage.setText(R.string.please_check_your_internet_connection_and_try_again);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constants.BASE_URL = Preferences.get(BaseActivity.this,Preferences.REMOTE_BASE_URL);
                dialog.dismiss();
                isShow= false;
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setVisibility(View.GONE);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                isShow= false;
                isDialodShow();
            }
        });
        dialog.show();
    }


    public void lowWalletDialog(String msg) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_low_wallet);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView tvMsg = dialog.findViewById(R.id.tvMsg);
        TextView btnOk = dialog.findViewById(R.id.btnOk);
        tvMsg.setText(msg);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }



    public void errorDialog(String title, String desc) {
        isShow = true;
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        btnBack.setText("Close");
        lblCancelRequest.setText(title);
        tvCancelRequestMessage.setText(desc);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                isShow= false;
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setVisibility(View.GONE);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                isShow= false;
                isDialodShow();
            }
        });
        dialog.show();
    }

    public boolean isDialodShow(){
        return isShow;
    }


    public void fetcurrentLocation() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                if (location.getLongitude() != 0.0) {
                    Log.e("CurrentLocationFromBase1",location.getLatitude()+"");
                    Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
                    Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
                } else {
                    Toast.makeText(context, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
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
    protected void onResume() {
        super.onResume();
        Constants.BASE_URL = Preferences.get(context,Preferences.REMOTE_BASE_URL);
        System.out.println("Base URL"+Constants.BASE_URL);
       /* TextView textView = new TextView(this);
        textView.setText("Hello");
        textView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 300));
        textView.setBackgroundColor(getResources().getColor(R.color.red_status));

        final  WindowManager.LayoutParams params = new WindowManager.LayoutParams();
        params.format =  PixelFormat.TRANSLUCENT;
        params.gravity = Gravity.START | Gravity.TOP;
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = 300;
        params.packageName = getPackageName();

        WindowManager manager = getWindowManager();
        manager.addView(textView, params);*/

    }

    @Override
    public void onLocationChanged(Location location) {
        Log.e("--","CurrentLocationFromBase2"+location.getLatitude());
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
        }
    }

    @Override
    public void onProviderDisabled() {

    }

    @Override
    public void onProviderEnabled() {

    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onGpsStatusChanged(int event) {

    }


}