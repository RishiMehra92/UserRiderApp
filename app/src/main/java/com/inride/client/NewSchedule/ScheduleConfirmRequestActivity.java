package com.inride.client.NewSchedule;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import com.inride.client.HomeUtil;
import com.inride.client.LocaleHelper;
import com.inride.client.R;
 import com.inride.client.Utils.DateOperations;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;

import com.inride.client.activity.BaseActivity;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.mydialog.BottomSheetNoRegionDialog;
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew;
import com.inride.client.responseModel.finddriver.FareStructure;
import com.inride.client.responseModel.finddriver.FindADriverResponse;
import com.inride.client.responseModel.finddriver.Region;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScheduleConfirmRequestActivity extends BaseActivity implements OnMapReadyCallback {
    Context mContext = this;
    private GoogleMap mMap;
    double sourceLatitude = 0.0;
    double destinationLatitude = 0.0;
    double sourceLongitude = 0.0;
    double destinationLongitude = 0.0;
    int screenHeight = 0;
    String destinationName = "";
    String sourceName = "";
    PolylineOptions pathToDropLocationPolylineOptions;
    Polyline pathToDropLocationPolyline;
    String distanceValue = "";
    String timeValue = "";
    String selected_date;
    TextView selectedDateTxtv;
    RecyclerView recyclerViewVehicle;
    TextView buttonConfirmRequest, tvBeePayment, textViewOffersConfirm;
    RelativeLayout llNoRegionFound, relBottomConfirm, relativeLayoutSearchContainerNew;
    TextView tvNoRegionTitle, tvNoRegionSubTitle;
    VehiclesScheduleRegionAdapter homePlaceAdapter;
    ConstraintLayout slidingLayoutConfirm;
    BottomSheetBehavior behaviorConfirm, paymentBSbehaviour;
    TextView textViewDestSearchNew;
    ImageView imgDestinationBack;
    ApiInterface apiInterface;
    LinearLayout llPaymentDialog;
    LinearLayout llamount;
    ShimmerFrameLayout llShimmer;
    String mScheduleTime = "";
    ProgressBar pdLoading;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        screenHeight = displayMetrics.heightPixels;
        setContentView(R.layout.activity_schedule_confirm_request);

        llShimmer = findViewById(R.id.llShimmer);
        imgDestinationBack = findViewById(R.id.imgDestinationBack);
        slidingLayoutConfirm = findViewById(R.id.slidingLayoutConfirm);
        llNoRegionFound = findViewById(R.id.llNoRegionFound);
        tvNoRegionTitle = findViewById(R.id.tvNoRegionTitle);
        relBottomConfirm = findViewById(R.id.relBottomConfirm);
        buttonConfirmRequest = findViewById(R.id.buttonConfirmRequest);
        relativeLayoutSearchContainerNew = findViewById(R.id.relativeLayoutSearchContainerNew);
        tvNoRegionSubTitle = findViewById(R.id.tvNoRegionSubTitle);
        textViewDestSearchNew = findViewById(R.id.textViewDestSearchNew);
        recyclerViewVehicle = findViewById(R.id.recyclerViewVehicle);
        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        recyclerViewVehicle.setLayoutManager(mLayoutManager);
        behaviorConfirm = BottomSheetBehavior.from(slidingLayoutConfirm);
        tvBeePayment = findViewById(R.id.tvBeePayment);
        textViewOffersConfirm = findViewById(R.id.textViewOffersConfirm);
        llPaymentDialog = findViewById(R.id.llPaymentDialog);
        llamount = findViewById(R.id.llamount);
        pdLoading = findViewById(R.id.pdLoading);
        selectedDateTxtv=findViewById(R.id.selected_date);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.googleMap);
        mapFragment.getMapAsync(this);
        if(getIntent().getStringExtra("mScheduleTime") != null){
            mScheduleTime = getIntent().getStringExtra("mScheduleTime");
        }


        sourceLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT));
        sourceLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG));
        destinationLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LAT));
        destinationLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LONG));
        destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME);
        sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME);

        textViewDestSearchNew.setText(destinationName);
        imgDestinationBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

              //  Region selectedRegion = homePlaceAdapter.getSelectedRegion();

                callScheduleRide();

            }
        });

        behaviorConfirm.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    slidingAnimation();
                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    slidingUpAnimation(relBottomConfirm);
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                Log.e("SHUBHAM slideOffset--", slideOffset + "");
                if (slideOffset > 0.5) {
                    relativeLayoutSearchContainerNew.setVisibility(View.GONE);
                } else {
                    relativeLayoutSearchContainerNew.setVisibility(View.VISIBLE);
                }
            }
        });


    }
    public void slidingUpAnimation(RelativeLayout rel) {
        rel.setVisibility(View.VISIBLE);
        TranslateAnimation animate = new TranslateAnimation(
                0,                 // fromXDelta
                0,                 // toXDelta
                rel.getHeight(),  // fromYDelta
                0);                // toYDelta
        animate.setDuration(500);
        animate.setFillAfter(true);
        rel.startAnimation(animate);
    }

    public void slidingAnimation() {

        TranslateAnimation animate = new TranslateAnimation(
                0,                 // fromXDelta
                0,                 // toXDelta
                0,                 // fromYDelta
                relBottomConfirm.getHeight()); // toYDelta
        animate.setDuration(500);
        animate.setFillAfter(true);
        relBottomConfirm.startAnimation(animate);

    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json));

        double currentLatitude = 0.0;
        double currentLongitude = 0.0;
        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
        callApiOpenStreetPolyline();
        callApiFindDriver();
    }


    private void callApiOpenStreetPolyline() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());

                Call<JsonObject> resultCall = apiInterface.createPolyLine(sourceLongitude + "", sourceLatitude + "",
                        destinationLongitude + "", destinationLatitude + "",
                        "false", "polyline", "true");
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try {
                            if(response.code() == 400){
                                JSONObject mObj = new JSONObject(response.errorBody().string());
                                if(mObj.getString("code").equals("NoRoute")){
                                    BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext, ScheduleConfirmRequestActivity.this);
                                    bottomSheetNoRegionDialog.setCancelable(false);
                                    bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
                                }else{
                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                JSONObject mObj = new JSONObject(response.body().toString());
                                if(mObj.getString("code").equals("NoRoute")){
                                    Toast.makeText(mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show();
                                }else{
                                    JSONArray mArray = mObj.getJSONArray("routes");
                                    JSONObject routes = mArray.getJSONObject(0);

                                    List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());

                                    distanceValue = routes.getDouble("distance") + "";
                                    timeValue = routes.getDouble("duration") + "";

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


                                                    new Handler().postDelayed(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            try {
                                                                /**initialize the padding for map boundary*/
                                                                int padding = 220;
                                                                /**create the bounds from latlngBuilder to set into map camera*/
                                                                LatLngBounds bounds = latLngBoundsBuilderPool.build();
                                                                /**create the camera with bounds and padding to set into map*/
                                                                mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));
                                                            } catch (Exception e) {
                                                                e.printStackTrace();
                                                            }
                                                        }
                                                    }, 500);

                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                        });
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        if(t.getMessage().toLowerCase().contains("failed to connect")){
                            Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
                        }else{
                            Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void callApiFindDriver() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("drop_location_address", destinationName + "");
                params.put("ride_distance", distanceValue);
                params.put("latitude", sourceLatitude + "");
                params.put("op_drop_latitude", destinationLatitude + "");
                params.put("pickup_location_address", sourceName);
                params.put("promo_to_apply", "-1");
                params.put("ride_time", timeValue);
                params.put("op_drop_longitude", destinationLongitude + "");
                params.put("longitude", sourceLongitude + "");

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<FindADriverResponse> resultCall = apiInterface.getFindADriver(params);
                resultCall.enqueue(new Callback<FindADriverResponse>() {
                    @Override
                    public void onResponse(Call<FindADriverResponse> call, Response<FindADriverResponse> response) {
                        try {


                            if (response.body().getFlag() == 175) {
                                llShimmer.setVisibility(View.GONE);
                                recyclerViewVehicle.setVisibility(View.VISIBLE);
                                Preferences.save(mContext, Preferences.CURRENCY, response.body().getCurrency());
                                homePlaceAdapter = new VehiclesScheduleRegionAdapter(mContext,
                                        (ArrayList<Region>) response.body().getRegions(), (ArrayList<FareStructure>) response.body().getFareStructure());
                                recyclerViewVehicle.setAdapter(homePlaceAdapter);

                                if (response.body().getDrivers() != null && response.body().getDrivers().size() > 0) {
                                    //LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                                    //mMap.addMarker(new MarkerOptions().position(currentLocation).title("Current Location"));

                                }
                            } else if (response.body().getFlag() == 101) {
                               // logoutUser();
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<FindADriverResponse> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void callScheduleRide() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
                if (homePlaceAdapter.getSelectedRegion() != null) {
                    pdLoading.setVisibility(View.VISIBLE);
                    HashMap<String, String> params = new HashMap<>();
                    params.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                    params.put(Constants.KEY_REGION_ID, homePlaceAdapter.getSelectedRegion().getRegionId().toString() + "");
                    params.put("vehicle_type", homePlaceAdapter.getSelectedRegion().getVehicleType() + "");
                    params.put(Constants.KEY_PICKUP_TIME, DateOperations.localToUTC(getFormattedDateTime()) + "");
                    params.put(Constants.KEY_CUSTOMER_NOTE, "");

                    params.put(Constants.KEY_LATITUDE, sourceLatitude + "");
                    params.put(Constants.KEY_LONGITUDE, sourceLongitude + "");
                    params.put(Constants.KEY_PICKUP_LOCATION_ADDRESS, sourceName + "");
                    params.put(Constants.KEY_PREFERRED_PAYMENT_MODE, "1" + "");
                    params.put(Constants.KEY_DROP_LOCATION_ADDRESS, destinationName + "");

                    params.put("op_drop_latitude", destinationLatitude + "");
                    params.put("op_drop_longitude", destinationLongitude + "");
                    params.put("op_drop_longitude", destinationLongitude + "");
                    params.put("locale", local);

                    Log.i("ScheduleRide-Prams", "" + new JSONObject(params));


                Call<ScheduleNewModel> resultCall = apiInterface.scheduleRide(params);
                resultCall.enqueue(new Callback<ScheduleNewModel>() {
                    @Override
                    public void onResponse(Call<ScheduleNewModel> call, Response<ScheduleNewModel> response) {
                        try {

                            pdLoading.setVisibility(View.GONE);
                            if (response.body().getFlag() == 143) {
                                slidingLayoutConfirm.setVisibility(View.GONE);
                                relBottomConfirm.setVisibility(View.GONE);
                                dialogCnfmRide(mScheduleTime);

                            } else  {
                                // logoutUser();
                                Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<ScheduleNewModel> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        pdLoading.setVisibility(View.GONE);
                    }
                });

            }
            } catch (Exception e) {
                e.printStackTrace();
                pdLoading.setVisibility(View.GONE);
            }
        }
    }

    private void dialogCnfmRide(String mScheduleTime) {
        final Dialog dialog = new Dialog(this,R.style.DialogTheme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setGravity(Gravity.BOTTOM);

        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_conf_schedule_ride);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView textViewPickupTIme = dialog.findViewById(R.id.textViewPickupTIme);
        textViewPickupTIme.setText(mScheduleTime);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent in = new Intent(ScheduleConfirmRequestActivity.this, RideTransactionsActivityNew.class);
                in.putExtra("Type", "2");
                startActivity(in);
                finish();
               // dialog.dismiss();
            }
        });

        Button btnOk = dialog.findViewById(R.id.btnOk);

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //dialog.dismiss();
                Intent in = new Intent(ScheduleConfirmRequestActivity.this, HomeActivityNew.class);
                startActivity(in);
                finish();

            }
        });

        dialog.show();

    }

    public void changeConfirmButtonName(String name) {
        buttonConfirmRequest.setText(getResources().getString(R.string.select) + " " + name);
    }

    public void checkRegionAndShowMessage(String name, Boolean isVisible) {
        if (isVisible) {
            llNoRegionFound.setVisibility(View.VISIBLE);
            String title = name + " "+getString(R.string.cars_busy);
            String subtitle = "Lets try to select another options.";
            tvNoRegionTitle.setText(title);
            tvNoRegionSubTitle.setText(subtitle);
            llNoRegionFound.postDelayed(new Runnable() {
                public void run() {
                    llNoRegionFound.setVisibility(View.GONE);
                }
            }, 5000);
        } else {
            llNoRegionFound.setVisibility(View.GONE);
        }
    }
    private String getFormattedDateTime() {
        String date = DateOperations.parseDateChange(mScheduleTime);
        return  DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
    }




}