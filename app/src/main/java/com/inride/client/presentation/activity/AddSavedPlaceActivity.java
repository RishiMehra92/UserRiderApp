package com.inride.client.presentation.activity;
import com.inride.client.core.base.BaseActivity;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;

import com.google.gson.reflect.TypeToken;
import com.inride.client.core.util.LocaleHelper;
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel;
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.presentation.adapters.GoogleMapAutocompleteAdapter;
import com.inride.client.presentation.adapters.SelfSearchAutocompleteAdapter;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.util.Utils;
import com.inride.client.presentation.addplace.AddPlaceActivityNew;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.client.data.remote.response.autocompleteResponse.Prediction;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddSavedPlaceActivity extends BaseActivity {

    EditText etAddress;
    Context mContext = this;
    ImageView imgClose,imgSetOnMap;
    RecyclerView recyclerAddress;
    RelativeLayout rr_backView;
    Integer addressID = 0;
    String addressType = "";
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_save_location);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.add_location));

        imgClose = findViewById(R.id.imgClose);
        imgSetOnMap = findViewById(R.id.imgSetOnMap);
        recyclerAddress = findViewById(R.id.recyclerAddress);
        rr_backView = findViewById(R.id.rr_backView);
        etAddress = findViewById(R.id.etAddress);

        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        recyclerAddress.setLayoutManager(mLayoutManager);

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

     /*   imgSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new PlacePicker.IntentBuilder()
                        .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                        .showLatLong(true)
                        .setIsSoruce(3)
                        .setMapType(MapType.NORMAL)
                        .build(AddSavedPlaceActivity.this);
                startActivityForResult(intent,2022);
            }
        });
*/

        if(getIntent().getStringExtra("address") != null && !getIntent().getStringExtra("address").equals("")){
            etAddress.setText(getIntent().getStringExtra("address"));
            imgClose.setVisibility(View.VISIBLE);
        }

        addressID = getIntent().getIntExtra("address_id",0);
        if(getIntent().getStringExtra("address_type") != null && !getIntent().getStringExtra("address_type").equals("")){
            addressType = getIntent().getStringExtra("address_type") ;
        }

        imgClose.setOnClickListener(view -> {
            etAddress.setText("");
        });



        etAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if(!s.toString().equals("")){
                    if(!s.toString().equals("")){
                        imgClose.setVisibility(View.VISIBLE);
                        if(s.toString().length()>3){
                            if(s.toString().length() %2 ==0){
                                //callGoogleMapAutoCompleteApi(s.toString());
                                filterSearchAutocompleteApi(s.toString(),"savedLocation");
                            }
                        }
                    }else{
                        imgClose.setVisibility(View.GONE);
                    }
                }else{
                    imgClose.setVisibility(View.GONE);
                }
            }
        });


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                etAddress.requestFocus();
                Utils.showKeyboard(AddSavedPlaceActivity.this,etAddress);
            }
        },500);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == 2022){
            Double latitude = data.getDoubleExtra("sourceLatitude",Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
            Double longitude = data.getDoubleExtra("sourceLongitude",Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
            String fullAddress = data.getStringExtra("fullAddress");

            Intent i = new Intent(mContext, AddPlaceActivityNew.class);
            i.putExtra("isSavedLocation", true);
            i.putExtra("latitude",latitude);
            i.putExtra("longitude",longitude);
            i.putExtra("fulladdress",fullAddress);
            i.putExtra("address_id",addressID);
            i.putExtra("address_type",addressType);
            startActivity(i);
        }
        else if ( requestCode == 102){
            finish();
        }
    }

    private void callGoogleMapAutoCompleteApi(String searchKey) {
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

                            GoogleMapAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapAutocompleteAdapter(mContext,
                                    (ArrayList<Prediction>) placesAutocompleteResponse.getPredictions(),"savedLocation");
                            recyclerAddress.setAdapter(googleMapAutocompleteAdapter);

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

    public Integer getAddressID(){
        return  addressID;
    }

    public String getAddressType(){
        return  addressType;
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

    @Override
    public void onBackPressed() {
        Utils.hideKeyboard(this);
        super.onBackPressed();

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
                            recyclerAddress.setAdapter(selfSearchAutocompleteAdapter);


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
                            recyclerAddress.setAdapter(selfSearchAutocompleteAdapter);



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
                            recyclerAddress.setAdapter(googleMapAutocompleteAdapter);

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