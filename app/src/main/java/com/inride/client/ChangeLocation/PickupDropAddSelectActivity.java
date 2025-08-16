package com.inride.client.ChangeLocation;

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
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.inride.client.HomeUtil;
import com.inride.client.Models.LoginOtp.LastEngagementInfo;
import com.inride.client.Models.verifyOTP.ReverseApiPriority;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.placepicker.CurrentModel.GetCurrenCityModel;
import com.inride.client.common.MapStateListener;
import com.inride.client.common.Preferences;
import com.inride.client.common.TouchableMapFragment;
import com.inride.client.common.Utils;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PickupDropAddSelectActivity extends BaseActivity implements OnMapReadyCallback, GoogleMap.OnMarkerClickListener{
    ConstraintLayout llPlacePickerMain;
    AutocompleteSupportFragment placeAutocomplete;
    private GoogleMap mMap;
    ConstraintLayout shimmer_view_dialog;
    TextView btnConfirmDestinationOnSetOnMap;

    Double selectedLatSetOnMap = 0.0;
    Double selectedLongSetOnMap = 0.0;
    Context mContext = this;
    RelativeLayout llDataFounOnSetOnMap, llNoLocationOnSetOnMap;
    ImageView markerImage,markerSadowImageView,btnMyLocationOnSetOnMap;
    TextView tvPlaceAddressOnSetOnMap;
    TextView tvNoPlaceFoundTitle, tvNoPlaceFoundSubTitle;
    String selectedPlaceSetOnMap = "";
    boolean isPickUp;
    SupportMapFragment mapFragment;
    TouchableMapFragment mapTouchFragment;
    double currentLatitude = 0.0;
    double currentLongitude = 0.0;
    ImageView btnBackSetOnMap;
    LastEngagementInfo lastEngagementInfo;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_place_picker_second);

        Intent in = getIntent();
          isPickUp = in.getBooleanExtra("isPickUp",false);
        btnMyLocationOnSetOnMap =findViewById(R.id.btnMyLocationOnSetOnMap);
        btnBackSetOnMap =findViewById(R.id.btnBackSetOnMap);
        markerSadowImageView =findViewById(R.id.markerSadowImageView);
        tvPlaceAddressOnSetOnMap =findViewById(R.id.tvPlaceAddressOnSetOnMap);
        llDataFounOnSetOnMap =findViewById(R.id.llDataFounOnSetOnMap);
        shimmer_view_dialog =findViewById(R.id.shimmer_view_dialog);
        btnConfirmDestinationOnSetOnMap =findViewById(R.id.btnConfirmDestinationOnSetOnMap);
        llNoLocationOnSetOnMap =findViewById(R.id.llNoLocationOnSetOnMap);
        markerImage = findViewById(R.id.markerImage);
        tvNoPlaceFoundTitle = findViewById(R.id.tvNoPlaceFoundTitle);
        tvNoPlaceFoundSubTitle = findViewById(R.id.tvNoPlaceFoundSubTitle);

        llPlacePickerMain =findViewById(R.id.llPlacePickerMain);
        llPlacePickerMain.setVisibility(View.VISIBLE);

        if (!Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA).equals("")) {
            Gson gson = new GsonBuilder().create();
            lastEngagementInfo = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
            }.getType());
        }

        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.googleMap);
        mapFragment.getMapAsync(this);

        btnBackSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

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



        btnConfirmDestinationOnSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent in = new Intent();
                in.putExtra("loc",tvPlaceAddressOnSetOnMap.getText().toString());
                in.putExtra("drop_lat",selectedLatSetOnMap+"");
                in.putExtra("drop_long",selectedLongSetOnMap+"");
                setResult(106,in);
                finish();
            }
        });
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
                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);

            }
        });

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Utils.hideKeyboard(PickupDropAddSelectActivity.this);
            }
        },1000);

    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
         mMap.setOnMarkerClickListener(this);

        // Add a marker in Sydney and move the camera
        mMap.getUiSettings().setMapToolbarEnabled(false);

        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
            currentLatitude = lastEngagementInfo.getOpDropLatitude();
            currentLongitude = lastEngagementInfo.getOpDropLongitude();
            selectedLatSetOnMap = currentLatitude;
            selectedLongSetOnMap = currentLongitude;
        }
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

      //  clearCurrentLocationMarker();
        //addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));

        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json));
        //mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14.0f), 1000, null);


        //mMap.setPadding(0, 0, 0, 900);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setCompassEnabled(false);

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
        filterReverseGeoCodeData(false,true);
        /*if (MyApplication.getInstance().isOnline()) {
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

                            com.inride.client.Utils.Utils.logoutUser(mContext, PickupDropAddSelectActivity.this);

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
        }*/
    }

    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {
        return false;
    }



    private void filterReverseGeoCodeData(boolean fromOnResume,boolean isFromSetOnMap){
        if(isFromSetOnMap){
            shimmer_view_dialog.setVisibility(View.VISIBLE);
        }
        Gson gson = new Gson();
        String geoCodeSequenceData =  Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE);
        if (!geoCodeSequenceData.equalsIgnoreCase("")){
            Type reversePriorityListType = new TypeToken<ArrayList<ReverseApiPriority>>(){}.getType();
            // ArrayList<ReverseApiPriority> mapPolylineList = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
            ArrayList<ReverseApiPriority> modify = gson.fromJson(geoCodeSequenceData, reversePriorityListType);

            int linePosition = 0;
            if (modify.size()>0){
                String mapName = modify.get(0).getMapName();
                if(mapName.equalsIgnoreCase("OPENSTREET")){
                    Log.e("GeoCodeAPI","OPENSTREET");
                    callApiOpenStreetGeoCode(linePosition,fromOnResume,modify,isFromSetOnMap);
                }else if(mapName.equalsIgnoreCase("GOOGLE")){
                    Log.e("GeoCodeAPI","GoogleAPI");
                    callGoogleGeoCodeApi(linePosition,fromOnResume,modify,isFromSetOnMap);
                } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
                    callApiOpenStreetGeoCodeSelfServer(linePosition,fromOnResume,modify,isFromSetOnMap);
                    Log.e("GeoCodeAPI","SELFAPI");
                }
            }
        }
    }

    private void callGoogleGeoCodeApi(int position ,boolean isFromResume,ArrayList<ReverseApiPriority> modify,boolean isFromSetOnMap) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat = "";
                String longt = "";
                if(isFromSetOnMap){
                    lat =  selectedLatSetOnMap.toString();
                    longt =   selectedLongSetOnMap.toString();
                }else{
                    lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                    longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                }

                String googleMapKey =   Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);

                String location = lat+","+longt;

                Call<JsonObject> resultCall = apiInterface.GeoCodeApi(location,googleMapKey);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());
                            JSONArray jsonArrayResult = mObj.getJSONArray("results");
                            if(jsonArrayResult.length()>0){
                                JSONObject jsonObject = jsonArrayResult.getJSONObject(0);

                                if (isFromResume){
                                    String splitName = jsonObject.getString("formatted_address");
                                    Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName);
                                    Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,jsonObject.getString("formatted_address"));
                                }else {
                                    if(isFromSetOnMap){
                                        String splitName = jsonObject.getString("formatted_address");

                                        shimmer_view_dialog.setVisibility(View.GONE);
                                        llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
                                        llNoLocationOnSetOnMap.setVisibility(View.GONE);

                                            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
                                            tvPlaceAddressOnSetOnMap.setText(splitName);
                                            selectedPlaceSetOnMap = splitName;
                                            Preferences.save(mContext,Preferences.KEY_DESTINATION_NAME,splitName);

                                    }else{
                                        String splitName = jsonObject.getString("formatted_address");
                                        Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName);
                                    }
                                }
                            }


                        }catch (Exception e){
                            e.printStackTrace();
                            callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
            }
        }
    }

    private void callApiOpenStreetGeoCode(int position ,boolean isFromResume,ArrayList<ReverseApiPriority> modify,boolean isFromSetOnMap) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat = "";
                String longt = "";
                if(isFromSetOnMap){
                    lat =  selectedLatSetOnMap.toString();
                    longt =   selectedLongSetOnMap.toString();
                }else{
                    lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                    longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                }
                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);
                String local = Preferences.get(mContext,Preferences.KEY_LANGUAGE);


                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json",lat,longt,local);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());

                            if(mObj.has("error")){
                                callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                            }else{
                                if (isFromResume){
                                    String splitName = mObj.getString("display_name");
                                    Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName);
                                    Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,mObj.getString("display_name"));
                                }else {
                                    if(isFromSetOnMap){
                                        String splitName = mObj.getString("display_name");

                                        shimmer_view_dialog.setVisibility(View.GONE);
                                        llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
                                        llNoLocationOnSetOnMap.setVisibility(View.GONE);

                                        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));

                                        tvPlaceAddressOnSetOnMap.setText(splitName);
                                        selectedPlaceSetOnMap = splitName;

                                        Preferences.save(mContext,Preferences.KEY_DESTINATION_NAME,splitName);

                                    }else{
                                        String splitName = mObj.getString("display_name");
                                        Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName);
                                    }
                                }
                            }
                            // callApiFindDriver();
                        }catch (Exception e){
                            e.printStackTrace();
                            callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                });
            }
            catch (Exception e) {
                callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                e.printStackTrace();
            }
        }
    }

    private void callGeoCodeAterFail(int linePosition,boolean isFromResume,ArrayList<ReverseApiPriority> modify,boolean isFromSetOnMap ){
        int updatePosition = linePosition+1;
        if (updatePosition >=  modify.size()) {
            System.out.println("Position is greater than the list size.");
        } else {
            String mapName = modify.get(updatePosition).getMapName();
            if(mapName.equalsIgnoreCase("OPENSTREET")){
                Log.e("GeoCodeAPI","OPENSTREET");
                callApiOpenStreetGeoCode(updatePosition,isFromResume,modify,isFromSetOnMap);
            } else if(mapName.equalsIgnoreCase("GOOGLE")){
                Log.e("GeoCodeAPI","GoogleAPI");
                callGoogleGeoCodeApi(linePosition,isFromResume,modify,isFromSetOnMap);
            }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
                callApiOpenStreetGeoCodeSelfServer(updatePosition,isFromResume,modify,isFromSetOnMap);
                Log.e("GeoCodeAPI","SELFAPI");
            }
        }
    }

    private void callApiOpenStreetGeoCodeSelfServer(int position,boolean isFromResume,ArrayList<ReverseApiPriority> modify,boolean isFromSetOnMap) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                String local = Preferences.get(mContext,Preferences.KEY_LANGUAGE);
                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);

                String urlForSelf = "http://157.175.112.169/nominatim/reverse.php?lat="+lat+"&lon="+longt+"&zoom=18&format=jsonv2&accept-language="+local;
                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlForSelf);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{


                            JSONObject mObj = new JSONObject(response.body().toString());
                            if(mObj.has("error")){
                                callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                            }else{
                                if (isFromResume){
                                    String splitName = mObj.getString("display_name");
                                    Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName);
                                    Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,mObj.getString("display_name"));
                                }else {
                                    if(isFromSetOnMap){
                                        String splitName = mObj.getString("display_name");

                                        shimmer_view_dialog.setVisibility(View.GONE);
                                        llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
                                        llNoLocationOnSetOnMap.setVisibility(View.GONE);

                                            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));

                                            tvPlaceAddressOnSetOnMap.setText(splitName);
                                            selectedPlaceSetOnMap = splitName;
                                            Preferences.save(mContext,Preferences.KEY_DESTINATION_NAME,splitName);


                                    }else{
                                        String splitName = mObj.getString("display_name");
                                        Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName);
                                    }
                                }
                            }

                        }catch (Exception e){
                            e.printStackTrace();
                            callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                callGeoCodeAterFail(position,isFromResume,modify,isFromSetOnMap);
                e.printStackTrace();
            }
        }
    }



}