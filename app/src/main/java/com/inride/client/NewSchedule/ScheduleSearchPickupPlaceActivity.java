package com.inride.client.NewSchedule;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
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
import com.inride.client.Models.searchSelf.SelfServerSearchModel;
import com.inride.client.Models.verifyOTP.ReverseApiPriority;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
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
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ScheduleSearchPickupPlaceActivity extends BaseActivity {


    RecyclerView  recyclerRecentPlace,recyclerSavedPlace,recyclerAutoCompleteSearch;

    Context mContext = this;

    TextView tvConfirmSavedPlace,tvConfirmRecentAddresses,textScheduleTimeDate;
    RelativeLayout imgBack;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule_search_pickup);
        imgSetOnMapSourceConfirm =  findViewById(R.id.imgSetOnMapSourceConfirm);
        imgSetOnMapDestinationConfirm =  findViewById(R.id.imgSetOnMapDestinationConfirm);
        ll_recentAdd =  findViewById(R.id.ll_recentAdd);
        ll_saveAdd =  findViewById(R.id.ll_saveAdd);

        tvConfirmSavedPlace =  findViewById(R.id.textViewSavedPlaces);
        textScheduleTimeDate =  findViewById(R.id.textScheduleTimeDate);
        tvConfirmRecentAddresses =  findViewById(R.id.textViewRecentAddresses);
        imgBack =  findViewById(R.id.imgBack);

        appCompatActivity = this;
        Intent intent = getIntent();
        String ScheduleTime = intent.getStringExtra("ScheduleTime");
        textScheduleTimeDate.setText(ScheduleTime);

        imgBack.setOnClickListener(new OnClickListener() {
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
                setOnMapSourceClick();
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
        editTextSearchDestConfirm.requestFocus();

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

        //aman
        ll_recentAdd.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                setUpRecentListOnSearch();

                Typeface faceBold = Typeface.createFromAsset(getAssets(),
                        "fonts/ubermovetextbold.ttf");

                Typeface faceMedium = Typeface.createFromAsset(getAssets(),
                        "fonts/ubermovetextmedium.ttf");

                tvConfirmRecentAddresses.setTypeface(faceBold);
                tvConfirmSavedPlace.setTypeface(faceMedium);
                recyclerSavedPlace.setVisibility(View.GONE);
                recyclerRecentPlace.setVisibility(View.VISIBLE);

                ll_recentAdd.setBackgroundResource(R.drawable.bg_white_corner);
                ll_saveAdd.setBackgroundResource(R.drawable.bg_grey_corner);


                Utils.hideKeyboard(ScheduleSearchPickupPlaceActivity.this);
            }
        });


        ll_saveAdd.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                Typeface faceBold = Typeface.createFromAsset(getAssets(),
                        "fonts/ubermovetextbold.ttf");

                Typeface faceMedium = Typeface.createFromAsset(getAssets(),
                        "fonts/ubermovetextmedium.ttf");

                tvConfirmRecentAddresses.setTypeface(faceMedium);
                tvConfirmSavedPlace.setTypeface(faceBold);

                recyclerSavedPlace.setVisibility(View.VISIBLE);
                recyclerRecentPlace.setVisibility(View.GONE);
                Utils.hideKeyboard(ScheduleSearchPickupPlaceActivity.this);

                ll_recentAdd.setBackgroundResource(R.drawable.bg_grey_corner);
                ll_saveAdd.setBackgroundResource(R.drawable.bg_white_corner);

            }
        });


        editTextSearchDestConfirm.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                Log.e("SHUBh--AfterTex","onFocusChange editTextSearchDestConfirm");
                relSourceConfirm.setBackground(getDrawable(R.drawable.bg_white_corner));
                relDestinationConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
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

                relDestinationConfirm.setBackground(getDrawable(R.drawable.bg_white_corner));
                relSourceConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
                llConfirmCurrentLocation.setVisibility(View.VISIBLE);
                llConfirmSetOnMapSource.setVisibility(View.VISIBLE);
                imgConfirmLine.setVisibility(View.VISIBLE);
                imgConfirmLine2.setVisibility(View.VISIBLE);
                llConfirmSearchView.setVisibility(View.GONE);
                llConfirmRecent.setVisibility(View.VISIBLE);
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

        setUpRecentListOnSearch();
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
           // RecentPlaceAdapter recentPlaceAdapter = new RecentPlaceAdapter(mContext,mRecentArray,new ArrayList<>());
          //  recyclerRecentPlace.setAdapter(recentPlaceAdapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        callFetchAddress();

    }
    private void callFetchAddress( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));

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

                            GoogleMapScheduleAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapScheduleAutocompleteAdapter(mContext,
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
            Utils.hideKeyboard(ScheduleSearchPickupPlaceActivity.this);
        }
    }



    public void setOnMapSourceClick(){
        Utils.hideKeyboard(ScheduleSearchPickupPlaceActivity.this);
        Intent intent = new SchedulePlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(true)
                .setScheduleTime(textScheduleTimeDate.getText().toString())
                .setIsScheduleSoruce(true)
                .setMapType(MapType.NORMAL)
                .build(ScheduleSearchPickupPlaceActivity.this);
        startActivityForResult(intent,2022);

    }

    public void setOnMapDestinationClick(){
        Utils.hideKeyboard(ScheduleSearchPickupPlaceActivity.this);
        Intent intent = new SchedulePlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(false)
                .setScheduleTime(textScheduleTimeDate.getText().toString())
                .setIsScheduleSoruce(true)
                .setMapType(MapType.NORMAL)
                .build(ScheduleSearchPickupPlaceActivity.this);
        startActivityForResult(intent,2022);
        //finish();
    }


    public void estimateFire(PlaceDetailsResponse placeDetailsResponse){
      /*  Data.autoData.getPickupAddress(Data.autoData.getPickupLatLng());
        Data.autoData.getDropAddress();
        estimateFare(appCompatActivity,Data.autoData.getPickupLatLng(), Data.autoData.getPickupAddress(Data.autoData.getPickupLatLng()),
                autoCompleteSearchResult.getLatLng(), autoCompleteSearchResult.getAddress(), autoCompleteSearchResult.getName(),
                Data.autoData.getAssignedDriverInfo().getCurrency());*/

        if (editTextSearchConfirm.isFocused()){

            //editTextSearchConfirm.setText(autoCompleteSearchResult.getNameForText(this));
            //  Data.autoData.setPickupSearchResult(autoCompleteSearchResult);
            // recyclerAutoCompleteSearch.setVisibility(View.GONE);

          /*  Prefs.with(ScheduleSearchPickupPlaceActivity.this).save(Constants.S_Pickup_Lat, String.valueOf(autoCompleteSearchResult.getLatitude()));
            Prefs.with(ScheduleSearchPickupPlaceActivity.this).save(Constants.S_Pickup_Long,String.valueOf(autoCompleteSearchResult.getLongitude()));
            Prefs.with(ScheduleSearchPickupPlaceActivity.this).save(Constants.S_Pickup_Add, autoCompleteSearchResult.getAddress());
*/
            if (!editTextSearchDestConfirm.getText().toString().equalsIgnoreCase("")){
                Intent intent = new Intent(this, ScheduleConfirmRequestActivity.class);
                intent.putExtra("mScheduleTime",textScheduleTimeDate.getText().toString());
                startActivity(intent);
                finish();
            }

        } else if (editTextSearchDestConfirm.isFocused()) {

            //  editTextSearchDestConfirm.setText(autoCompleteSearchResult.getNameForText(this));
            //  Data.autoData.setdrop(autoCompleteSearchResult);
            //recyclerAutoCompleteSearch.setVisibility(View.GONE);

          /*  Prefs.with(ScheduleSearchPickupPlaceActivity.this).save(Constants.S_Drop_Lat, String.valueOf(autoCompleteSearchResult.getLatitude()));
            Prefs.with(ScheduleSearchPickupPlaceActivity.this).save(Constants.S_Drop_Long,String.valueOf(autoCompleteSearchResult.getLongitude()));
            Prefs.with(ScheduleSearchPickupPlaceActivity.this).save(Constants.S_Drop_Add, autoCompleteSearchResult.getAddress());
*/
            if (!editTextSearchConfirm.getText().toString().equalsIgnoreCase("")){
                Intent intent = new Intent(this, ScheduleConfirmRequestActivity.class);
                intent.putExtra("mScheduleTime",textScheduleTimeDate.getText().toString());
                startActivity(intent);
                finish();
            }
        }

        // setOnSeearchMapSourceClick(autoCompleteSearchResult);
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
                        android.util.Log.e("MainActivity", e.getMessage());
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
