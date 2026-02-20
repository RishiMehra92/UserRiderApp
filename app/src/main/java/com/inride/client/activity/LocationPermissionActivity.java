package com.inride.client.activity;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.inride.client.R;
import com.inride.client.Utils.AppKillService;
import com.inride.client.common.Preferences;

import java.util.ArrayList;


public class LocationPermissionActivity extends BaseActivity {

    private FusedLocationProviderClient fusedLocationClient;
    protected LocationManager locationManager;
    private ArrayList permissionsToRequest;
    private ArrayList permissionsRejected = new ArrayList();
    private ArrayList permissions = new ArrayList();
    private final static int ALL_PERMISSIONS_RESULT = 101;
    Context mContext = this;
    TextView button_allow,btn_cancel;


    String s = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_permission);

        String myLangguage  = Preferences.get(mContext,Preferences.KEY_LANGUAGE); // your language
        String past_Language_of  = Preferences.get(mContext,Preferences.KEY_DEVICE_LANGUAGE); // Device language
        String current_deviceLanguage  = null;
        // String current_deviceLanguage  = "ar";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            current_deviceLanguage = String.valueOf(Resources.getSystem().getConfiguration().getLocales().get(0).getLanguage());
        }else{
            current_deviceLanguage = "ar";
        }
        startService(new Intent(this, AppKillService.class));
        Log.e("current_deviceLanguage-",current_deviceLanguage);
        if (current_deviceLanguage.equals(past_Language_of)){
            Preferences.save(this, Preferences.KEY_LANGUAGE, myLangguage);
        }else {
            Preferences.save(this, Preferences.KEY_LANGUAGE, current_deviceLanguage);
            Preferences.save(this, Preferences.KEY_DEVICE_LANGUAGE, current_deviceLanguage);
        }
        ChangeLang();



        button_allow = findViewById(R.id.button_allow);
        btn_cancel = findViewById(R.id.btn_cancel);
        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent startMain = new Intent(Intent.ACTION_MAIN);
                startMain.addCategory(Intent.CATEGORY_HOME);
                startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(startMain);
            }
        });

        button_allow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (permissionsToRequest.size() > 0) {
                        requestPermissions((String[]) permissionsToRequest.toArray(new String[permissionsToRequest.size()]), ALL_PERMISSIONS_RESULT);
                    }
                }
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        permissions.add(ACCESS_FINE_LOCATION);
        permissions.add(ACCESS_COARSE_LOCATION);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        permissionsToRequest = findUnAskedPermissions(permissions);
        //get the permissions we have asked for before but are not granted..
        //we will store this in a global list to access later.
        if(permissionsToRequest.size()==0){
            Intent i0 = new Intent(mContext, SplashScreenActivity.class);
            startActivity(i0);
            finish();
        }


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
                for (int i = 0; i < permissions.length; i++) {
                String permission = permissions[i];
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    // Permission was granted, do what you need for granted permission
                    Log.d("Permissions", "Permission granted for: " + permission);
                    Intent i0 = new Intent(mContext, SplashScreenActivity.class);
                    startActivity(i0);
                    finish();
                    // You can take action here, e.g., proceed with a task that requires the granted permission.
                } else {
                    // Permission was denied, handle appropriately
                    Log.d("Permissions", "Permission denied for: " + permission);
                    permissionsRejected.add(permission);

                    // Optionally, direct the user to home screen if permission is critical
                    Intent startMain = new Intent(Intent.ACTION_MAIN);
                    startMain.addCategory(Intent.CATEGORY_HOME);
                    startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(startMain);
                }
            }
            break;
        }
    }




}
