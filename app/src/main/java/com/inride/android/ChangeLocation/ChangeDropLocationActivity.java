package com.inride.android.ChangeLocation;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.inride.android.LocaleHelper;
import com.inride.android.Models.LoginOtp.LastEngagementInfo;
import com.inride.android.NewSchedule.SchedulePlacePicker;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.BaseActivity;
import com.inride.android.common.Preferences;
import com.inride.android.common.Utils;
import com.inride.android.home.placepicker.MapType;
import com.inride.android.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.android.responseModel.autocompleteResponse.Prediction;
import com.inride.android.responseModel.placeDetail.PlaceDetailsResponse;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;

import org.json.JSONObject;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangeDropLocationActivity extends BaseActivity {
    RecyclerView recyclerAutoCompleteSearch;
    Context mContext = this;

    TextView tvConfirmSavedPlace,tvConfirmRecentAddresses,textScheduleTimeDate;
    EditText editTextSearchDestConfirm;
    TextView editTextSearchConfirm;
    LinearLayout llConfirmCurrentLocation;
    RelativeLayout relDestinationConfirm;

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
    protected void onResume() {
        super.onResume();

        if (!Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA).equals("")) {
            Gson gson = new GsonBuilder().create();
            lastEngagementInfo = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
            }.getType());

            editTextSearchConfirm.setText(lastEngagementInfo.getPickupLocationAddress());
        }

        // callFetchAddress();

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_drop_location);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        getWindow().setStatusBarColor(Color.WHITE);
        imgSetOnMapSourceConfirm =  findViewById(R.id.imgSetOnMapSourceConfirm);
        imgSetOnMapDestinationConfirm =  findViewById(R.id.imgSetOnMapDestinationConfirm);
        ll_recentAdd =  findViewById(R.id.ll_recentAdd);
        ll_saveAdd =  findViewById(R.id.ll_saveAdd);
        llConfirmRecent =  findViewById(R.id.llConfirmRecent);

        tvConfirmSavedPlace =  findViewById(R.id.textViewSavedPlaces);
        textScheduleTimeDate =  findViewById(R.id.tvToolbarTitle);
        tvConfirmRecentAddresses =  findViewById(R.id.textViewRecentAddresses);
        rr_backView = findViewById(R.id.rr_backView);
        llConfirmSearchView = findViewById(R.id.llConfirmSearchView);


        appCompatActivity = this;
        recyclerAutoCompleteSearch = findViewById(R.id.recyclerAutoCompleteSearch);
        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager);
        textScheduleTimeDate.setText(getString(R.string.edit_destination));
        relDestinationConfirm = findViewById(R.id.relDestinationConfirm);
        editTextSearchConfirm = findViewById(R.id.editTextSearchConfirm);
        editTextSearchDestConfirm = findViewById(R.id.editTextSearchDestConfirm);


        //if During ride edit
        editTextSearchDestConfirm.requestFocus();
        relDestinationConfirm.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
      //  Utils.showKeyboard(this, editTextSearchDestConfirm);

         ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).
                toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);



        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.hideKeyboard(ChangeDropLocationActivity.this);

                finish();
            }
        });

        editTextSearchConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Snackbar snackbar = Snackbar.make(view, "", Snackbar.LENGTH_LONG);
                View customSnackView = getLayoutInflater().inflate(R.layout.snackbar_cant_change_add, null);
                snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
                Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
                snackbarLayout.setPadding(0, 0, 0, 10);
                RelativeLayout sendRecet = customSnackView.findViewById(R.id.buttonSnackBar);
               /* sendRecet.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        snackbar.dismiss();
                    }
                });*/

                // add the custom snack bar layout to snackbar layout
                snackbarLayout.addView(customSnackView, 0);

                snackbar.show();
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
                    //  llConfirmRecent.setVisibility(View.GONE);
                    if(s.toString().length() %2 ==0) {
                        callGoogleMapAutoCompleteApi(s.toString(),"destination");
                    }
                }else{
                    Log.e("SHUBh--AfterTex","sdf");
                    llConfirmSearchView.setVisibility(View.GONE);
                    //  llConfirmRecent.setVisibility(View.VISIBLE);
                    //  setvisibilityRecentList();
                }
                //   }
            }
        });
        imgSetOnMapDestinationConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              //  setOnMapDestinationClick();
            }
        });

    }

    public void setOnMapDestinationClick(){
        Intent in = new Intent(ChangeDropLocationActivity.this,PickupDropAddSelectActivity.class);
        in.putExtra("isPickUp",false);
        startActivity(in);
        //finish();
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

                            GoogleMapEditLocationAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapEditLocationAutocompleteAdapter(mContext,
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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Utils.hideKeyboard(ChangeDropLocationActivity.this);


    }

    public void setSourceTextFromAdapter(String source, String sourceType){
        if(sourceType.equals("source")){
            editTextSearchConfirm.setText(source);
        //    editTextSearchDestConfirm.requestFocus();
        }else{
            editTextSearchDestConfirm.setText(source);
            Utils.hideKeyboard(ChangeDropLocationActivity.this);
        }
    }
    public void estimateFire(PlaceDetailsResponse placeDetailsResponse, String description){
        String drop_lat =  placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"";
        String drop_long =  placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"";
        callFairEstimateAPI(drop_lat,drop_long,description);
    }
    private void callFairEstimateAPI(String drop_lat,String drop_long,String description){

    }


}