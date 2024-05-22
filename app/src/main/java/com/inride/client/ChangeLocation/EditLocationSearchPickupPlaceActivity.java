package com.inride.client.ChangeLocation;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.inride.client.HomeUtil;
import com.inride.client.LocaleHelper;
import com.inride.client.Models.FetchAddressModel;
import com.inride.client.Models.LoginOtp.LastEngagementInfo;
import com.inride.client.Models.searchSelf.SelfServerSearchModel;
import com.inride.client.Models.verifyOTP.ReverseApiPriority;
import com.inride.client.NewSchedule.ScheduleConfirmRequestActivity;
import com.inride.client.NewSchedule.SchedulePlacePicker;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.ArrvingDriverActivity;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.SessionExpiredActivity;
import com.inride.client.adapters.GoogleMapAutocompleteAdapter;
import com.inride.client.adapters.SavedPlaceAdapter;
import com.inride.client.adapters.SelfSearchAutocompleteAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.home.placepicker.MapType;
import com.inride.client.responseModel.RecentSearchModel;
import com.inride.client.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.client.responseModel.autocompleteResponse.Prediction;
import com.inride.client.responseModel.placeDetail.PlaceDetailsResponse;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class EditLocationSearchPickupPlaceActivity extends BaseActivity {


    RecyclerView  recyclerRecentPlace,recyclerSavedPlace,recyclerAutoCompleteSearch;

    Context mContext = this;

    TextView tvConfirmSavedPlace,tvConfirmRecentAddresses,textScheduleTimeDate;
    EditText editTextSearchDestConfirm,editTextSearchConfirm;
    LinearLayout llConfirmCurrentLocation;
    RelativeLayout relDestinationConfirm;
    RelativeLayout relSourceConfirm;
    LinearLayout llConfirmSetOnMapSource;
    LinearLayout llConfirmSearchView;
    ImageView imgConfirmLine2;
    ImageView imgConfirmLine;
    LinearLayout llConfirmRecent,imgSetOnMapSourceConfirm,imgSetOnMapDestinationConfirm;
    LinearLayout ll_recentAdd,ll_saveAdd;
    private boolean refreshingAutoComplete = false;
    AppCompatActivity appCompatActivity ;
    LastEngagementInfo lastEngagementInfo;
    RelativeLayout rr_backView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_location_search_pickup);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        getWindow().setStatusBarColor(Color.WHITE);
        imgSetOnMapSourceConfirm =  findViewById(R.id.imgSetOnMapSourceConfirm);
        imgSetOnMapDestinationConfirm =  findViewById(R.id.imgSetOnMapDestinationConfirm);
        ll_recentAdd =  findViewById(R.id.ll_recentAdd);
        ll_saveAdd =  findViewById(R.id.ll_saveAdd);

        tvConfirmSavedPlace =  findViewById(R.id.textViewSavedPlaces);
        textScheduleTimeDate =  findViewById(R.id.tvToolbarTitle);
        tvConfirmRecentAddresses =  findViewById(R.id.textViewRecentAddresses);
        rr_backView = findViewById(R.id.rr_backView);



        appCompatActivity = this;
        Intent intent = getIntent();
        String ScheduleTime = intent.getStringExtra("ScheduleTime");

        if (ScheduleTime!=null){
            textScheduleTimeDate.setText(ScheduleTime);
        }else{
            textScheduleTimeDate.setText("Edit Destination");
        }


        rr_backView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        imgSetOnMapDestinationConfirm.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                setOnMapDestinationClick();


            }
        });

        imgSetOnMapSourceConfirm.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                // setOnMapSourceClick();
            }
        });

        relSourceConfirm = findViewById(R.id.relSourceConfirm);
        llConfirmRecent = findViewById(R.id.llConfirmRecent);
        imgConfirmLine = findViewById(R.id.imgConfirmLine);
        imgConfirmLine2 = findViewById(R.id.imgConfirmLine2);
        llConfirmSearchView = findViewById(R.id.llConfirmSearchView);
        llConfirmSetOnMapSource = findViewById(R.id.llConfirmSetOnMapSource);
        relDestinationConfirm = findViewById(R.id.relDestinationConfirm);
        llConfirmCurrentLocation = findViewById(R.id.llConfirmCurrentLocation);
        editTextSearchConfirm = findViewById(R.id.editTextSearchConfirm);
        editTextSearchDestConfirm = findViewById(R.id.editTextSearchDestConfirm);

        //if During ride edit
        editTextSearchDestConfirm.requestFocus();
        relDestinationConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
        Utils.showKeyboard(this, editTextSearchDestConfirm);

        recyclerAutoCompleteSearch = findViewById(R.id.recyclerAutoCompleteSearch);
        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager);
        recyclerSavedPlace = findViewById(R.id.recyclerSavedPlace);
        recyclerSavedPlace.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        recyclerRecentPlace = findViewById(R.id.recyclerRecentPlace);
        recyclerRecentPlace.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        List<Address> addresses;
        Geocoder geocoder;
        geocoder = new Geocoder(this, Locale.getDefault());
        double latitude = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_SOURCE_LAT));
        double longitude = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_SOURCE_LONG));
        try {
            addresses = geocoder.getFromLocation(latitude, longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
            String add = addresses.get(0).getAddressLine(0);
            editTextSearchConfirm.setText(add);
            Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,String.valueOf(latitude)+"");
            Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,String.valueOf(longitude)+"");
            Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,add);

        } catch (IOException e) {
            e.printStackTrace();
        }
        ll_recentAdd.setBackgroundResource(R.drawable.button_tab_bg);
        ll_saveAdd.setBackground(null);
        //aman
        tvConfirmRecentAddresses.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                setUpRecentListOnSearch();
                tvConfirmRecentAddresses.setTextColor(getResources().getColor(R.color.greennew));
                tvConfirmSavedPlace.setTextColor(getResources().getColor(R.color.mylocationcolor));
                recyclerSavedPlace.setVisibility(View.GONE);
                recyclerRecentPlace.setVisibility(View.VISIBLE);
                ll_recentAdd.setBackgroundResource(R.drawable.button_tab_bg);
                ll_saveAdd.setBackground(null);
                Utils.hideKeyboard(EditLocationSearchPickupPlaceActivity.this);
            }
        });




        editTextSearchDestConfirm.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                Log.e("SHUBh--AfterTex","onFocusChange editTextSearchDestConfirm");
                relDestinationConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
                relSourceConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_f7_r));
                llConfirmCurrentLocation.setVisibility(View.GONE);
                llConfirmSetOnMapSource.setVisibility(View.VISIBLE);
                imgConfirmLine2.setVisibility(View.VISIBLE);
                imgConfirmLine.setVisibility(View.GONE);
                llConfirmSearchView.setVisibility(View.GONE);
                llConfirmRecent.setVisibility(View.VISIBLE);
            }
        });

        editTextSearchDestConfirm.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {

                // Log.e("SHUBh--AfterTex","sdf"+isSetOnMapCall+"--"+isLocationSelectClick);
                recyclerAutoCompleteSearch.setVisibility(View.VISIBLE);
                //       if(!isSetOnMapCall && !isLocationSelectClick && !s.toString().equals("")){
                if(s.toString().length()>3){
                    llConfirmSearchView.setVisibility(View.VISIBLE);
                    llConfirmRecent.setVisibility(View.GONE);
                    if(s.toString().length() %2 ==0) {
                        //callGoogleMapAutoCompleteApi(s.toString(),"destination");
                        filterSearchAutocompleteApi(s.toString(),"destination");
                    }
                }else{
                    Log.e("SHUBh--AfterTex","sdf");
                    llConfirmSearchView.setVisibility(View.GONE);
                    llConfirmRecent.setVisibility(View.VISIBLE);
                    //  setvisibilityRecentList();
                }
                //   }
            }
        });


        editTextSearchConfirm.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                Log.e("SHUBh--AfterTex","onFocusChange editTextSearchConfirm");
                relDestinationConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_f7_r));
                relSourceConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
                llConfirmCurrentLocation.setVisibility(View.VISIBLE);
                llConfirmSetOnMapSource.setVisibility(View.VISIBLE);
                imgConfirmLine.setVisibility(View.VISIBLE);
                imgConfirmLine2.setVisibility(View.VISIBLE);
                llConfirmSearchView.setVisibility(View.GONE);
                llConfirmRecent.setVisibility(View.VISIBLE);
            }
        });

        tvConfirmSavedPlace.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                tvConfirmSavedPlace.setTextColor(getResources().getColor(R.color.greennew));
                tvConfirmRecentAddresses.setTextColor(getResources().getColor(R.color.mylocationcolor));
                recyclerSavedPlace.setVisibility(View.VISIBLE);
                recyclerRecentPlace.setVisibility(View.GONE);
                Utils.hideKeyboard(EditLocationSearchPickupPlaceActivity.this);
                ll_saveAdd.setBackgroundResource(R.drawable.button_tab_bg);
                ll_recentAdd.setBackground(null);
            }
        });



        editTextSearchConfirm.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                //   Log.e("editTextSearchInitial--",isSetOnMapCall+"--"+isLocationSelectClick+"--"+isPickUp);
                //   if(!isSetOnMapCall && !isLocationSelectClick && !s.toString().equals("")){
                recyclerAutoCompleteSearch.setVisibility(View.VISIBLE);
                if(!s.toString().equals("") && s.toString().length()>3){
                    llConfirmSearchView.setVisibility(View.VISIBLE);
                    llConfirmSearchView.setVisibility(View.VISIBLE);

                    llConfirmRecent.setVisibility(View.GONE);
                    if(s.toString().length()%2==0){
                        //callGoogleMapAutoCompleteApi(s.toString(),"source");
                        filterSearchAutocompleteApi(s.toString(),"source");

                    }
                }else{
                    llConfirmSearchView.setVisibility(View.GONE);
                    llConfirmRecent.setVisibility(View.VISIBLE);
                }
                // }
            }
        });
/*
        setupRecentListOnPlace();
        showSavedDataList();*/

    }
    /*public void setvisibilityRecentList(){
        linearRecentView.setAlpha(1);
        llSearchView.setAlpha(1);
        cl_pickup_drop.setAlpha(1);
        CoordinatorLayout.LayoutParams layoutParams = (CoordinatorLayout.LayoutParams) linearRecentView.getLayoutParams();
        layoutParams.topMargin = (int) cl_pickup_drop.getHeight();
        linearRecentView.setLayoutParams(layoutParams);
        llSearchView.setLayoutParams(layoutParams);

    }*/

    private String getUUID(){
        return UUID.randomUUID().toString();
    }

    public void setUpRecentListOnSearch(){
        Gson gson = new GsonBuilder().create();
        ArrayList<RecentSearchModel> mRecentArray = gson.fromJson(Preferences.get(mContext, Preferences.KEY_RECENT_SEARCH), new TypeToken<List<RecentSearchModel>>() {
        }.getType());
        if(mRecentArray != null && mRecentArray.size()>0){
            //RecentPlaceAdapter recentPlaceAdapter = new RecentPlaceAdapter(mContext,mRecentArray,new ArrayList<>());
            //recyclerRecentPlace.setAdapter(recentPlaceAdapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA).equals("")) {
            Gson gson = new GsonBuilder().create();
            lastEngagementInfo = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
            }.getType());

        }

        callFetchAddress();

    }
    private void callFetchAddress( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<FetchAddressModel> resultCall = apiInterface.fetchUserAddress(params);
                resultCall.enqueue(new Callback<FetchAddressModel>() {
                    @Override
                    public void onResponse(Call<FetchAddressModel> call, Response<FetchAddressModel> response) {
                        try{
                            if(response.body().getFlag() == 143){
                                setupRecentLocationOnHome((ArrayList<com.inride.client.Models.Address>) response.body().getAddresses());
                            }/*else if(response.body().getFlag()==101){
                                logoutUser();
                            }*/
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<FetchAddressModel> call, Throwable t) {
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
    public void setupRecentLocationOnHome(ArrayList<com.inride.client.Models.Address> mSavedAddress){
        //recyclerSavedPlace.setAdapter();
        if(mSavedAddress.size()>0){
            //SavedPlaceAdapter savedPlaceAdapter = new SavedPlaceAdapter(mContext,mSavedAddress);
            //recyclerSavedPlace.setAdapter(savedPlaceAdapter);
        }else{
            SavedPlaceAdapter savedPlaceAdapter = new SavedPlaceAdapter(mContext,new ArrayList<>());
            recyclerSavedPlace.setAdapter(savedPlaceAdapter);
        }
    }

    private void callGoogleMapAutoCompleteApi(String searchKey,String sourceType) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                String langugage =   Preferences.get(this, Preferences.KEY_LANGUAGE);
                String googleMapKey =   Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);

                String location = lat+","+longt;
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
                Call<JsonObject> resultCall = apiInterface.getAutoCompleteApi(searchKey,location,"100",langugage,googleMapKey,local);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());

                            PlacesAutocompleteResponse placesAutocompleteResponse =
                                    new GsonBuilder().create().fromJson(mObj.toString(), PlacesAutocompleteResponse.class);

                            GoogleMapChangeLocationAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapChangeLocationAutocompleteAdapter(mContext,
                                    (ArrayList<Prediction>) placesAutocompleteResponse.getPredictions(),sourceType);
                            recyclerAutoCompleteSearch.setAdapter(googleMapAutocompleteAdapter);

                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void setSourceTextFromAdapter(String source,String sourceType){
        if(sourceType.equals("source")){
            editTextSearchConfirm.setText(source);
            editTextSearchDestConfirm.requestFocus();
        }else{
            editTextSearchDestConfirm.setText(source);
            Utils.hideKeyboard(EditLocationSearchPickupPlaceActivity.this);
        }
    }



    public void setOnMapSourceClick(){
        Utils.hideKeyboard(EditLocationSearchPickupPlaceActivity.this);
        Intent intent = new SchedulePlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(true)
                .setScheduleTime(textScheduleTimeDate.getText().toString())
                .setIsScheduleSoruce(true)
                .setMapType(MapType.NORMAL)
                .build(EditLocationSearchPickupPlaceActivity.this);
        startActivityForResult(intent,2022);

    }

    public void setOnMapDestinationClick(){
        Utils.hideKeyboard(EditLocationSearchPickupPlaceActivity.this);
        Intent intent = new SchedulePlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(false)
                .setScheduleTime(textScheduleTimeDate.getText().toString())
                .setIsScheduleSoruce(true)
                .setMapType(MapType.NORMAL)
                .build(EditLocationSearchPickupPlaceActivity.this);
        startActivityForResult(intent,2022);
        //finish();
    }


    public void estimateFire(PlaceDetailsResponse placeDetailsResponse, String description){
        String drop_lat =  placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"";
        String drop_long =  placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"";
        callFairEstimateAPI(drop_lat,drop_long,description);
    }

    private void callFairEstimateAPI(String dropLat,String dropLang,String dropAddName) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                String  engagementID = lastEngagementInfo.getEngagementId()+"";
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);

                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", access_token);
                params.put(Constants.KEY_ENGAGEMENT_ID,  engagementID);
                params.put( Constants.KEY_LATITUDE, dropLat);
                params.put(Constants.KEY_LONGITUDE, dropLang);

                new HomeUtil().putDefaultParams(params);
                Log.i("FairEstimate-Prams", "" + new JSONObject(params));

                Call<EstimateFairModel> resultCall = apiInterface.fareEstimateWithNewDrop(params);
                resultCall.enqueue(new Callback<EstimateFairModel>() {
                    @Override
                    public void onResponse(Call<EstimateFairModel> call, Response<EstimateFairModel> response) {
                        try{
                            String message = response.body().getMessage();
                            if(response.body().getFlag() == 143){
                                String oldFare = String.valueOf(response.body().getOldFare());
                                String newFare = String.valueOf(response.body().getNewFare());
                                abcd(oldFare,newFare,dropLat,dropLang,dropAddName);

                            }  else if(response.body().getFlag()==101){
                                Toast.makeText(mContext, ""+message, Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<EstimateFairModel> call, Throwable t) {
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


    public void abcd(String oldFare,String newFare,String dropLat,String dropLang,String dropAddName){
        final Dialog dialog = new Dialog(appCompatActivity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_edit_drop);

        AppCompatTextView tvPickup = (AppCompatTextView) dialog.findViewById(R.id.tvPickup);
        AppCompatTextView tvDrop = (AppCompatTextView) dialog.findViewById(R.id.tvDrop);
        AppCompatTextView tvOldFareValue = (AppCompatTextView) dialog.findViewById(R.id.tvOldFareValue);
        AppCompatTextView tvNewFareValue = (AppCompatTextView) dialog.findViewById(R.id.tvNewFareValue);
        AppCompatButton btnOk = (AppCompatButton) dialog.findViewById(R.id.btnOk);
        AppCompatButton btnCancel = (AppCompatButton) dialog.findViewById(R.id.btnCancel);

        tvPickup.setText(lastEngagementInfo.getDropLocationAddress());
        tvDrop.setText(dropAddName);
        tvOldFareValue.setText(oldFare);
        tvNewFareValue.setText(newFare);




        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendDropLocationAPI(dropLat,dialog,dropLang,dropAddName);
            }
        }); btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();

    }

    private void sendDropLocationAPI(String dropLat,Dialog dialog,String dropLang,String dropAddName) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
                String  engagementID = lastEngagementInfo.getEngagementId()+"";
                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", access_token);
                params.put("session_id", lastEngagementInfo.getSessionId()+"");
                params.put(Constants.KEY_OP_DROP_LATITUDE, dropLat);
                params.put(Constants.KEY_OP_DROP_LONGITUDE,dropLang);
                params.put("engagement_id",engagementID);
                params.put("locale",Preferences.get(mContext, Preferences.KEY_LANGUAGE));

                Log.i("DropAPI-Prams", "" + new JSONObject(params));

                Call<LocChangeModel> resultCall = apiInterface.addDropLocation(params);
                resultCall.enqueue(new Callback<LocChangeModel>() {
                    @Override
                    public void onResponse(Call<LocChangeModel> call, Response<LocChangeModel> response) {
                        try{
                            String message = response.body().getMessage();
                            if(response.body().getFlag() == 143){

                                Intent intent =new  Intent(mContext, ArrvingDriverActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(intent);
                                dialog.dismiss();

                            }  else if(response.body().getFlag()==101){
                                Toast.makeText(mContext, ""+message, Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<LocChangeModel> call, Throwable t) {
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


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if (resultCode == RESULT_OK) {
                if (requestCode == 2022 ) {
                    try {
                        String isSource = data.getStringExtra("isSource");
                        if(isSource.equalsIgnoreCase("true")){
                            double latitude_ = 0, longitude_ = 0;
                            Double latitude = data.getDoubleExtra("latitude",latitude_);
                            Double longitude = data.getDoubleExtra("longitude",longitude_);
                            String fullAddress = data.getStringExtra("fullAddress");
                            String shortAddress = data.getStringExtra("shortAddress");
                            editTextSearchConfirm.setText(shortAddress);
                            Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,latitude+"");
                            Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,longitude+"");
                            Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,shortAddress);

                            if (!editTextSearchDestConfirm.getText().toString().equals("")){
                                Intent intent = new Intent(this, ScheduleConfirmRequestActivity.class);
                                intent.putExtra("mScheduleTime",textScheduleTimeDate.getText().toString());
                                startActivity(intent);
                                finish();
                            }
                        }
                        else{

                            double latitude_ = 0, longitude_ = 0;
                            Double latitude = data.getDoubleExtra("latitude",latitude_);
                            Double longitude = data.getDoubleExtra("longitude",longitude_);
                            String fullAddress = data.getStringExtra("fullAddress");
                            String shortAddress = data.getStringExtra("shortAddress");

                            editTextSearchDestConfirm.setText(shortAddress);
                            Preferences.save(mContext,Preferences.KEY_DESTINATION_LAT,latitude+"");
                            Preferences.save(mContext,Preferences.KEY_DESTINATION_LONG,longitude+"");
                            Preferences.save(mContext,Preferences.KEY_DESTINATION_NAME,shortAddress);


                            if (!editTextSearchConfirm.getText().toString().equals("")){
                                Intent intent = new Intent(this, ScheduleConfirmRequestActivity.class);
                                intent.putExtra("mScheduleTime",textScheduleTimeDate.getText().toString());
                                startActivity(intent);
                                finish();

                            }

                        }


                        // if(isEditClickOnConfirm){
                        //    if(isPickUpCOnfirm){

                          /*  }else{
                                editTextSearchDestConfirm.setText(shortAddress);
                            }*/

                        //  clickConfirmMapLocation();
                        // }
                         /*else{
                            if(isPickUp){
                                SearchResult mSearchResult = new SearchResult(shortAddress,shortAddress,null,latitude,longitude);
                                Data.autoData.setPickupSearchResult(mSearchResult);
                                Log.d("editTextSearchInitial---","6");
                                editTextSearchInitial.setText(shortAddress);
                            }else{
                                editTextSearchDestInitial.setText(shortAddress);
                            }
                            Data.autoData.setDropAddress(fullAddress);
                            Data.autoData.setDropLatLng(new LatLng(latitude,longitude));
                            clickConfirmMapLocation();
                        }*/

                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.e("MainActivity", e.getMessage());
                    }

                }/*else if (requestCode == 2023 ) {
                    try {
                        Double latitude = data.getDoubleExtra("latitude",Data.latitude);
                        Double longitude = data.getDoubleExtra("longitude",Data.longitude);
                        String fullAddress = data.getStringExtra("fullAddress");
                        String shortAddress = data.getStringExtra("shortAddress");
                        SearchResult mSearchResult = new SearchResult(shortAddress,shortAddress,null,latitude,longitude);
                        Data.autoData.setPickupSearchResult(mSearchResult);
                        // confirmButtonPickupClick();
                    } catch (Exception e) {
                        e.printStackTrace();
                        android.util.Log.e("MainActivity", e.getMessage());
                    }

                }*/

            }

        } catch (Exception e) {
            e.printStackTrace();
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



                    /*AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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


    // Search Autocomplete
    private void filterSearchAutocompleteApi(String searchKey,String sourceType){
        Gson gson = new Gson();
        String geoCodeSequenceData =  Preferences.get(mContext, Preferences.KEY_SEARCH_SEQUANCE);
        if (!geoCodeSequenceData.equalsIgnoreCase("")){
            Type reversePriorityListType = new TypeToken<ArrayList<ReverseApiPriority>>(){}.getType();
            // ArrayList<ReverseApiPriority> mapPolylineList = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
            ArrayList<ReverseApiPriority> modify = gson.fromJson(geoCodeSequenceData, reversePriorityListType);

            int linePosition = 0;
            if (modify.size()>0){
                String mapName = modify.get(0).getMapName();
                String urlToCall = modify.get(0).getInfo().getUrl();
                if(mapName.equalsIgnoreCase("ONPREMISES")){
                    Log.e("filterSearch","GOOGLE");
                    urlToCall = urlToCall+""+searchKey;
                    callSearchOpenPremises(linePosition,modify,urlToCall,sourceType);
                }else if(mapName.equalsIgnoreCase("GOOGLE")){
                    Log.e("filterSearch","GoogleAPI");
                    String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                    String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                    String langugage =   Preferences.get(this, Preferences.KEY_LANGUAGE);
                    String googleMapKey =   Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
                    String location = lat+","+longt;

                    urlToCall = urlToCall+"input="+searchKey+"&location="+location+"&radius=100&language="+langugage+"&key="+googleMapKey;
                    callGoogleMapAutoComplete(linePosition,modify,urlToCall,sourceType);
                } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
                    urlToCall = urlToCall+""+searchKey;
                    callSearchSelfServer(linePosition,modify,urlToCall,sourceType);
                    Log.e("filterSearch","SELFAPI");
                }
            }
        }
    }

    private void callSearchOpenPremises(int position ,ArrayList<ReverseApiPriority> modify,
                                        String urlToCall,String sourceType) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<JsonArray> resultCall = apiInterface.searchAutoCompleteOpenPremises(urlToCall);

                resultCall.enqueue(new Callback<JsonArray>() {
                    @Override
                    public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                        try{
                            JSONArray jsonArray = new JSONArray(response.body().toString());
                            ArrayList<SelfServerSearchModel> selfServerSearchList = new ArrayList<>();
                            if(jsonArray.length()==0){

                            }else{
                                for (int i=0;i<jsonArray.length();i++){
                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                                    SelfServerSearchModel selfServerSearchModel = new SelfServerSearchModel();
                                    selfServerSearchModel.setAddress_name(jsonObject.getString("display_name"));
                                    selfServerSearchModel.setLat(jsonObject.getString("lat"));
                                    selfServerSearchModel.setLon(jsonObject.getString("lon"));
                                    selfServerSearchList.add(selfServerSearchModel);
                                }
                            }
                            SelfSearchAutocompleteAdapter selfSearchAutocompleteAdapter = new SelfSearchAutocompleteAdapter(mContext,selfServerSearchList,sourceType);
                            recyclerAutoCompleteSearch.setAdapter(selfSearchAutocompleteAdapter);


                        }catch (Exception e){
                            e.printStackTrace();
                            callSearchAfterFail(position,modify,urlToCall,sourceType);
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonArray> call, Throwable t) {
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        callSearchAfterFail(position,modify,urlToCall,sourceType);
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                callSearchAfterFail(position,modify,urlToCall,sourceType);
            }
        }
    }

    private void callSearchSelfServer(int position ,ArrayList<ReverseApiPriority> modify,
                                      String urlToCall,String sourceType) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<JsonObject> resultCall = apiInterface.searchAutoComplete(urlToCall);

                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{


                            ArrayList<SelfServerSearchModel> selfServerSearchList = new ArrayList<>();
                            JSONObject mObj = new JSONObject(response.body().toString());
                            JSONArray jsonArray = mObj.getJSONArray("data");
                            if(jsonArray.length()==0){

                            }else{
                                for (int i=0;i<jsonArray.length();i++){
                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                                    SelfServerSearchModel selfServerSearchModel = new SelfServerSearchModel();
                                    selfServerSearchModel.setAddress_name(jsonObject.getString("display_name"));
                                    selfServerSearchModel.setLat(jsonObject.getString("lat"));
                                    selfServerSearchModel.setLon(jsonObject.getString("lon"));
                                    selfServerSearchList.add(selfServerSearchModel);
                                }
                            }
                            SelfSearchAutocompleteAdapter selfSearchAutocompleteAdapter = new SelfSearchAutocompleteAdapter(mContext,selfServerSearchList,sourceType);
                            recyclerAutoCompleteSearch.setAdapter(selfSearchAutocompleteAdapter);



                        }catch (Exception e){
                            e.printStackTrace();
                            callSearchAfterFail(position,modify,urlToCall,sourceType);
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        callSearchAfterFail(position,modify,urlToCall,sourceType);
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                callSearchAfterFail(position,modify,urlToCall,sourceType);
            }
        }
    }

    private void callSearchAfterFail(int linePosition,ArrayList<ReverseApiPriority> modify,String urlToCall,String sourceType ){
        int updatePosition = linePosition+1;
        if (updatePosition >=  modify.size()) {
            System.out.println("Position is greater than the list size.");
        } else {
            String mapName = modify.get(updatePosition).getMapName();
            if(mapName.equalsIgnoreCase("ONPREMISES")){
                Log.e("filterSearch","ONPREMISES");
                callSearchOpenPremises(updatePosition,modify,urlToCall,sourceType);
            } else if(mapName.equalsIgnoreCase("GOOGLE")){
                Log.e("filterSearch","GoogleAPI");
                callGoogleMapAutoComplete(linePosition,modify,urlToCall,sourceType);
            }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
                callSearchSelfServer(updatePosition,modify,urlToCall,sourceType);
                Log.e("filterSearch","SELFAPI");
            }
        }
    }

    private void callGoogleMapAutoComplete(int linePosition,ArrayList<ReverseApiPriority> modify,String urlToCall,String sourceType) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);
                Call<JsonObject> resultCall = apiInterface.searchAutoComplete(urlToCall);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());
                            Gson g_son = new GsonBuilder().create();
                            String myJson = g_son.toJson(mObj.toString());
                            Log.i("SearchResponse", ""+myJson);
                            PlacesAutocompleteResponse placesAutocompleteResponse =
                                    new GsonBuilder().create().fromJson(mObj.toString(), PlacesAutocompleteResponse.class);

                            GoogleMapAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapAutocompleteAdapter(mContext,
                                    (ArrayList<Prediction>) placesAutocompleteResponse.getPredictions(),sourceType);
                            recyclerAutoCompleteSearch.setAdapter(googleMapAutocompleteAdapter);

                        }catch (Exception e){
                            callSearchAfterFail(linePosition,modify,urlToCall,sourceType);
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        callSearchAfterFail(linePosition,modify,urlToCall,sourceType);

                    }
                });
            }
            catch (Exception e) {
                callSearchAfterFail(linePosition,modify,urlToCall,sourceType);
                e.printStackTrace();
            }
        }
    }
}
