package com.inride.android.activity;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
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

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;

import com.inride.android.LocaleHelper;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.placepicker.PlacePicker;
import com.inride.android.adapters.GoogleMapAutocompleteAdapter;
import com.inride.android.common.Preferences;
import com.inride.android.common.Utils;
import com.inride.android.home.placepicker.MapType;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.android.responseModel.autocompleteResponse.Prediction;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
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
                                callGoogleMapAutoCompleteApi(s.toString());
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

            Intent i = new Intent(mContext, AddPlaceActivity.class);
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


}