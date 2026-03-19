package com.inride.client.presentation.activity;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;

import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.core.util.LocaleHelper;
import com.inride.client.domain.models.FeedCommonResponse;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.util.Utils;
import com.inride.client.core.common.Preferences;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class  LookingForDriverActivity extends BaseActivity implements OnMapReadyCallback {

    Context mContext = this;
    private GoogleMap mMap;
    TextView tvDropAssigning;
    double sourceLatitude = 0.0;
    double destinationLatitude = 0.0;
    double sourceLongitude = 0.0;
    double destinationLongitude = 0.0;
    PolylineOptions pathToDropLocationPolylineOptions;
    Polyline pathToDropLocationPolyline;
    LinearLayout llCancelRequest;
    String sessionId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        setContentView(R.layout.activity_looking_driver);
        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.googleMap);
        mapFragment.getMapAsync(this);
        tvDropAssigning = findViewById(R.id.tvDropAssigning);
        llCancelRequest = findViewById(R.id.llCancelRequest);
        tvDropAssigning.setText(Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME));
        sourceLatitude = Double.parseDouble(Preferences.get(this,Preferences.KEY_SOURCE_LAT));
        sourceLongitude = Double.parseDouble(Preferences.get(this,Preferences.KEY_SOURCE_LONG));
        destinationLatitude = Double.parseDouble(Preferences.get(this,Preferences.KEY_DESTINATION_LAT));
        destinationLongitude = Double.parseDouble(Preferences.get(this,Preferences.KEY_DESTINATION_LONG));
        sessionId = getIntent().getStringExtra("session_id");

        llCancelRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogCancelRide();
            }
        });
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));

        double currentLatitude = 0.0;
        double currentLongitude = 0.0;

        currentLatitude = Double.parseDouble(Preferences.get(this,Preferences.KEY_SOURCE_LAT));
        currentLongitude = Double.parseDouble(Preferences.get(this,Preferences.KEY_SOURCE_LONG));
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation,9));
        callApiOpenStreetPolyline();
    }


    @Override
    protected void onResume() {
        super.onResume();
        //callApiFindDriver();
    }

    private void callApiOpenStreetPolyline( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());

                Call<JsonObject> resultCall = apiInterface.createPolyLine(sourceLongitude+"", sourceLatitude+"",
                        destinationLongitude+"",destinationLatitude+"",
                        "false", "polyline", "true");
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            if(response.code() == 400){
                                JSONObject mObj = new JSONObject(response.errorBody().string());
                                if(mObj.getString("code").equals("NoRoute")){
                                    Toast.makeText(mContext, mObj.getString("code"), Toast.LENGTH_SHORT).show();
                                }else{
                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                JSONObject mObj = new JSONObject(response.body().toString());
                                JSONArray mArray = mObj.getJSONArray("routes");
                                JSONObject routes = mArray.getJSONObject(0);

                                List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());
                                if (mLatLongListForPolyline.size() > 0) {
                                    runOnUiThread(new Runnable() {

                                        @Override
                                        public void run() {
                                            try {

                                                pathToDropLocationPolylineOptions = new PolylineOptions();
                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.google_path_polyline_color))
                                                        .geodesic(true).zIndex(0);
                                                pathToDropLocationPolylineOptions.width(10);

                                                LatLngBounds.Builder latLngBoundsBuilderPool = new LatLngBounds.Builder();

                                                for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
                                                    pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
                                                    latLngBoundsBuilderPool.include(mLatLongListForPolyline.get(z));
                                                }

                                                if (pathToDropLocationPolyline != null) {
                                                    pathToDropLocationPolyline.remove();
                                                }
                                                pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);


                                                /**initialize the padding for map boundary*/
                                                int padding = 300;
                                                /**create the bounds from latlngBuilder to set into map camera*/
                                                LatLngBounds bounds = latLngBoundsBuilderPool.build();
                                                /**create the camera with bounds and padding to set into map*/
                                                mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }
                                    });
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        if(t.getMessage().contains("Failed to connect")){
                            Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
                        }else{
                            Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                        }
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private void dialogCancelRide() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.dialog_cancel_ride);

        TextView btnBack = dialog.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    callCancelRideApi();
                    dialog.dismiss();
                } catch (Exception e) {
                    dialog.dismiss();
                    e.printStackTrace();
                }
            }
        });

        dialog.show();

    }

    private void callCancelRideApi( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("session_id", sessionId);
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<FeedCommonResponse> resultCall = apiInterface.cancelRide(params);
                resultCall.enqueue(new Callback<FeedCommonResponse>() {
                    @Override
                    public void onResponse(Call<FeedCommonResponse> call, Response<FeedCommonResponse> response) {
                        try{
                            if(response.body().getFlag() == 112){
                                Intent i = new Intent(mContext, HomeActivityNew.class);
                                startActivity(i);
                                finishAffinity();
                            }else if(response.body().getFlag()==101 || response.body().getFlag()==401){
                                logoutUser();
                            }else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }
                    @Override
                    public void onFailure(Call<FeedCommonResponse> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public  void logoutUser() {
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

                   /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
                    builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
                    builder.setCancelable(false);
                    builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            try {
                                dialog.dismiss();
                                Intent intent = new Intent(mContext, SplashScreenActivity.class);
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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent i = new Intent(mContext, HomeActivityNew.class);
        startActivity(i);
        finishAffinity();
    }
}