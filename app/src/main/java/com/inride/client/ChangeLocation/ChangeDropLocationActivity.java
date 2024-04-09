package com.inride.client.ChangeLocation;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.inride.client.HomeUtil;
import com.inride.client.LocaleHelper;
import com.inride.client.Models.LoginOtp.LastEngagementInfo;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.client.responseModel.autocompleteResponse.Prediction;
import com.inride.client.responseModel.placeDetail.PlaceDetailsResponse;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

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
    RelativeLayout llConfirmSearchView;
    ImageView imgConfirmLine2;
    ImageView imgConfirmLine;
    LinearLayout llConfirmRecent,imgSetOnMapSourceConfirm,imgSetOnMapDestinationConfirm;
    LinearLayout ll_recentAdd,ll_saveAdd;
    private boolean refreshingAutoComplete = false;
    AppCompatActivity appCompatActivity ;
    LastEngagementInfo lastEngagementInfo;
    RelativeLayout rr_backView;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    RelativeLayout llNoRegionFound;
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
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        tvConfirmSavedPlace =  findViewById(R.id.textViewSavedPlaces);
        textScheduleTimeDate =  findViewById(R.id.tvToolbarTitle);
        tvConfirmRecentAddresses =  findViewById(R.id.textViewRecentAddresses);
        rr_backView = findViewById(R.id.rr_backView);
        llConfirmSearchView = findViewById(R.id.llConfirmSearchView);
        llNoRegionFound = findViewById(R.id.llNoRegionFound);


        appCompatActivity = this;
        recyclerAutoCompleteSearch = findViewById(R.id.recyclerAutoCompleteSearch);
        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager);
        textScheduleTimeDate.setText(getString(R.string.edit_destination));
        relDestinationConfirm = findViewById(R.id.relDestinationConfirm);
        editTextSearchConfirm = findViewById(R.id.editTextSearchConfirm);
        editTextSearchDestConfirm = findViewById(R.id.editTextSearchDestConfirm);
        pdLoading = findViewById(R.id.pdLoading);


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

                if (llNoRegionFound.getVisibility()!=View.VISIBLE){
                    llNoRegionFound.setVisibility(View.VISIBLE);
                    llNoRegionFound.postDelayed(new Runnable() {
                        public void run() {
                            llNoRegionFound.setVisibility(View.GONE);
                        }
                    }, 3000);

                }

               /* final Snackbar snackbar = Snackbar.make(view, "", Snackbar.LENGTH_LONG);
                View customSnackView = getLayoutInflater().inflate(R.layout.snackbar_cant_change_add, null);
                snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
                Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
                snackbarLayout.setPadding(0, 0, 0, 700);
                RelativeLayout sendRecet = customSnackView.findViewById(R.id.buttonSnackBar);
               *//* sendRecet.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        snackbar.dismiss();
                    }
                });*//*

                // add the custom snack bar layout to snackbar layout
                snackbarLayout.addView(customSnackView, 0);

                snackbar.show();*/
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
        startActivityForResult(in, 101);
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

    private void updateLocation(String drop_lat, String drop_long, String description) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_changelocation);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

            }
        });

        TextView brnOK = dialog.findViewById(R.id.brnOK);

        brnOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                updatelocAPI(drop_lat,drop_long,description);
            }
        });

        dialog.show();

    }

    public void updatelocAPI(String drop_lat, String drop_long, String description) {
        if(MyApplication.getInstance().isOnline()) {
            String access_token =    Preferences.get(ChangeDropLocationActivity.this, Preferences.ACCESS_TOKEN);
            HashMap<String, String> params = new HashMap<>();
            params.put("access_token", access_token);
            params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
            params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
            params.put("new_location_latitude", drop_lat);
            params.put("new_location_longitude", drop_long);
            params.put("update_location_name", description);
            params.put("engagement_id",""+lastEngagementInfo.getEngagementId());
            new HomeUtil().putDefaultParams(params);
            Log.i("Updatelocation-Prams", "" + new JSONObject(params));
            pdLoading.setVisibility(View.VISIBLE);
            Call<JsonObject> resultCall = apiInterface.UpdateLocationAPI(params);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    try {
                        pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        JSONObject jObj = new JSONObject(successResponse);
                        int   flag = jObj.getInt("flag");
                        if (flag==200){
                            fareUpdatedDialog(jObj.getString("message"),description,drop_lat,drop_long);
                        }
                        else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.client.Utils.Utils.logoutUser(mContext, ChangeDropLocationActivity.this);
                        }

                        else if(flag==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }


                    } catch (Exception exception) {
                        exception.printStackTrace();
                        somethingWentWrongDialog();
                    }
                }
                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    somethingWentWrongDialog();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Utils.hideKeyboard(ChangeDropLocationActivity.this);


    }

    public void fareUpdatedDialog(String msg,String description,String  drop_lat,String drop_long) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_change_location);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        tvCancelRequestMessage.setText(msg);


        TextView brnOK = dialog.findViewById(R.id.brnOK);
        brnOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                Intent in = new Intent();
                in.putExtra("loc",description);
                in.putExtra("drop_lat",drop_lat);
                in.putExtra("drop_long",drop_long);
                setResult(101,in);
                finish();
            }
        });
        dialog.show();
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
        updateLocation(drop_lat,drop_long,description);
    }


}