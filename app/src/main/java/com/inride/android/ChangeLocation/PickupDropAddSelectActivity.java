package com.inride.android.ChangeLocation;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.gson.Gson;
import com.inride.android.HomeUtil;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.HomeActivity;
import com.inride.android.activity.placepicker.CurrentModel.GetCurrenCityModel;
import com.inride.android.common.MapStateListener;
import com.inride.android.common.Preferences;
import com.inride.android.common.TouchableMapFragment;
import com.inride.android.common.Utils;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PickupDropAddSelectActivity extends AppCompatActivity implements OnMapReadyCallback, GoogleMap.OnMarkerClickListener{
    ConstraintLayout llPlacePickerMain;
    AutocompleteSupportFragment placeAutocomplete;
    private GoogleMap mMap;

    Double selectedLatSetOnMap = 0.0;
    Double selectedLongSetOnMap = 0.0;
    Context mContext = this;
    RelativeLayout llDataFounOnSetOnMap, llNoLocationOnSetOnMap;
    ImageView markerImage,markerSadowImageView,btnMyLocationOnSetOnMap;
    TextView tvPlaceNameOnSetOnMap,tvPlaceAddressOnSetOnMap;
    TextView tvNoPlaceFoundTitle, tvNoPlaceFoundSubTitle;
    String selectedPlaceSetOnMap = "";
    boolean isPickUp;
    TouchableMapFragment mapTouchFragment;
    double currentLatitude = 0.0;
    double currentLongitude = 0.0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_place_picker_second);

        Intent in = getIntent();
          isPickUp = in.getBooleanExtra("isPickUp",false);
        tvPlaceNameOnSetOnMap =findViewById(R.id.tvPlaceNameOnSetOnMap);
        btnMyLocationOnSetOnMap =findViewById(R.id.btnMyLocationOnSetOnMap);
        markerSadowImageView =findViewById(R.id.markerSadowImageView);
        tvPlaceAddressOnSetOnMap =findViewById(R.id.tvPlaceAddressOnSetOnMap);
        llDataFounOnSetOnMap =findViewById(R.id.llDataFounOnSetOnMap);
        llNoLocationOnSetOnMap =findViewById(R.id.llNoLocationOnSetOnMap);
        markerImage = findViewById(R.id.markerImage);
        tvNoPlaceFoundTitle = findViewById(R.id.tvNoPlaceFoundTitle);
        tvNoPlaceFoundSubTitle = findViewById(R.id.tvNoPlaceFoundSubTitle);

        llPlacePickerMain =findViewById(R.id.llPlacePickerMain);
        llPlacePickerMain.setVisibility(View.VISIBLE);

        mapTouchFragment = (TouchableMapFragment) getSupportFragmentManager().findFragmentById(R.id.googleMap);

        placeAutocomplete = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.place_autocomplete);
        placeAutocomplete.setPlaceFields(
                Arrays.asList(
                        Place.Field.ID,
                        Place.Field.NAME,
                        Place.Field.LAT_LNG,
                        Place.Field.ADDRESS,
                        Place.Field.ADDRESS_COMPONENTS
                )
        );
        placeAutocomplete.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onError(@NonNull Status status) {

            }

            @Override
            public void onPlaceSelected(@NonNull Place place) {
                double latitude = place.getLatLng().latitude;
                double longitude = place.getLatLng().longitude;
                mMap.clear();
                mMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
                    @Override
                    public void onMapLoaded() {

                        callGetCityApiOnSetOnMap(latitude, longitude);
                       /* if(isPickUp)
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 17));
                        else*/
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 15));
                    }
                });
            }
        });

        btnMyLocationOnSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
         mMap.setOnMarkerClickListener(this);

        // Add a marker in Sydney and move the camera
        mMap.getUiSettings().setMapToolbarEnabled(false);

        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
        }
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

      //  clearCurrentLocationMarker();
        //addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));

        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json));
        //mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 900, null);


        //mMap.setPadding(0, 0, 0, 900);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setCompassEnabled(false);
        Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,currentLatitude+"");
        Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,currentLongitude+"");
       // callApiFindDriverNearMe();
       // callGetSetting();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
               // updateTabAddress();
            }
        },500);


        new MapStateListener(mMap, mapTouchFragment, this) {
            @Override
            public void onMapTouched() {
                // Map touched
              /*  if(bottomDatePicker.getVisibility() == View.VISIBLE){
                    scheduleDateTime = "";
                    bottomDatePicker.setVisibility(View.GONE);
                    slidingLayoutInital.setVisibility(View.VISIBLE);
                    txt_newScheduleView.setVisibility(View.VISIBLE);
                    txt_scheduleTimeView.setVisibility(View.GONE);
                }*/
            }

            @Override
            public void onMapReleased() {
                // Map released
            }

            @Override
            public void onMapUnsettled() {
                // Map unsettled
            }

            @Override
            public void onMapSettled() {
                // Map settled

                float dis = Utils.distanceFrom_in_Km(currentLatitude,currentLongitude,mMap.getCameraPosition().target.latitude,mMap.getCameraPosition().target.longitude);
                Log.e("cameramoveeee","testset"+dis);
                if(dis > 200){
                    // imgCurrentLocation.setVisibility(View.VISIBLE);
                }else{
                    //  imgCurrentLocation.setVisibility(View.INVISIBLE);
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mMap.setMyLocationEnabled(true);

        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
            @Override
            public void onCameraMove() {
                if(llPlacePickerMain.getVisibility() == View.VISIBLE){
                    markerSadowImageView.setVisibility(View.VISIBLE);
                }
            }
        });
        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                if(llPlacePickerMain.getVisibility() == View.VISIBLE){
                    markerSadowImageView.setVisibility(View.GONE);
                    LatLng latLng = mMap.getCameraPosition().target;
                    callGetCityApiOnSetOnMap(latLng.latitude,latLng.longitude);
                    Utils.vibration(mContext);
                }
            }
        });
    }

    private void callGetCityApiOnSetOnMap(Double selectedLat,Double selectLong) {
        selectedLatSetOnMap = selectedLat;
        selectedLongSetOnMap = selectLong;
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                if(isPickUp){
                    params.put("to_lat", selectedLat + "");
                    params.put("to_long", selectLong+"");
                }else{
                    params.put("to_lat", Preferences.get(mContext,Preferences.KEY_SOURCE_LAT) + "");
                    params.put("to_long", Preferences.get(mContext,Preferences.KEY_SOURCE_LONG) +"");
                    params.put("from_lat", selectedLat + "");
                    params.put("from_long", selectLong + "");
                }

                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                if(isPickUp){
                    params.put("pickup_changed", "YES");
                    params.put("drop_changed", "NO");
                }else{
                    params.put("pickup_changed", "NO");
                    params.put("drop_changed", "YES");
                }

                new HomeUtil().putDefaultParams(params);
                Log.i("GetCity-Okhttp--Prams", "" + new JSONObject(params));

                Call<GetCurrenCityModel> resultCall = apiInterface.getCurrentCity(params);
                resultCall.enqueue(new Callback<GetCurrenCityModel>() {
                    @Override
                    public void onResponse(Call<GetCurrenCityModel> call, Response<GetCurrenCityModel> response) {

                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        if(response.body().getFlag() == 143){
                            selectedPlaceSetOnMap = response.body().getToAddressName();
                            llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
                            llNoLocationOnSetOnMap.setVisibility(View.GONE);
                            if(isPickUp){
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
                                String[] addressTitle = response.body().getToAddressName().split(",");
                                tvPlaceNameOnSetOnMap.setText(addressTitle[0]);
                                tvPlaceAddressOnSetOnMap.setText(response.body().getToAddressName());
                            }else{
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
                                tvPlaceNameOnSetOnMap.setText(response.body().getFromAddressName());
                                tvPlaceAddressOnSetOnMap.setText(response.body().getFromAddressName());
                            }
                        }else if(response.body().getFlag() == 151){
                            if(isPickUp) {
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_source_notavailable));
                            }
                            else{
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
                            }
                            llDataFounOnSetOnMap.setVisibility(View.GONE);
                            llNoLocationOnSetOnMap.setVisibility(View.VISIBLE);
                            tvNoPlaceFoundTitle.setText(getString(R.string.bee_not_available));
                            tvNoPlaceFoundSubTitle.setText(getString(R.string.bee_select_another_resion));
                        }else if(response.body().getFlag() == 152){
                            if(isPickUp) {
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_source_notavailable));
                            }else{
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_destination_notavailable));

                            }
                            llDataFounOnSetOnMap.setVisibility(View.GONE);
                            llNoLocationOnSetOnMap.setVisibility(View.VISIBLE);
                            tvNoPlaceFoundTitle.setText(response.body().getMsg());
                            tvNoPlaceFoundSubTitle.setText(getString(R.string.bee_select_another_resion));
                        }
                        else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.android.Utils.Utils.logoutUser(mContext, PickupDropAddSelectActivity.this);

                        }

                    }

                    @Override
                    public void onFailure(Call<GetCurrenCityModel> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        return false;
    }
}