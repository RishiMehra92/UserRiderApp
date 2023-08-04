package com.inride.android.activity;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.HashMap;

import com.inride.android.HomeUtil;
import com.inride.android.Models.hometab.List;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Utils.Utils;
import com.inride.android.common.Preferences;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddPlaceActivity extends BaseActivity implements OnMapReadyCallback {

    RelativeLayout rr_backView;
    SupportMapFragment mapLite;
    EditText editTextLabel;
    TextView bConfirm;
    TextView textViewName,textViewAddress;
    Double latitude, longgitude;
    String fullAddress = "";
    Integer address_id = 0;
    String address_type = "";
    private GoogleMap mMap;
    Context mContext = this;
    Boolean isSavedLocation = false;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_place);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        mapLite = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapLite);

        tvToolbarTitle =  findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.saved_places));

        bConfirm = findViewById(R.id.bConfirm);
        editTextLabel = findViewById(R.id.editTextLabel);
        editTextLabel.requestFocus();
        textViewName = findViewById(R.id.textViewName);
        textViewAddress = findViewById(R.id.textViewAddress);
        rr_backView = findViewById(R.id.rr_backView);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.hideKeyboard(AddPlaceActivity.this);
                finish();
            }
        });

        isSavedLocation = getIntent().getBooleanExtra("isSavedLocation",false);
        latitude  = getIntent().getDoubleExtra("latitude",0.0);
        longgitude  = getIntent().getDoubleExtra("longitude",0.0);
        fullAddress  = getIntent().getStringExtra("fulladdress");
        address_id  = getIntent().getIntExtra("address_id",0);

        if(getIntent().getStringExtra("address_type") != null && !getIntent().getStringExtra("address_type").equals("")){
           address_type =  getIntent().getStringExtra("address_type");
            editTextLabel.setText(address_type);
            editTextLabel.setSelection(editTextLabel.length());
        }


        if(fullAddress != null && fullAddress.contains(",")){
            String[] splitAddress = fullAddress.split(",");
            textViewName.setText(splitAddress[0]);
        }else{
            textViewName.setText(fullAddress);
        }
        textViewAddress.setText(fullAddress);

        mapLite.getMapAsync(this);

        bConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(editTextLabel.getText().equals("")){
                    editTextLabel.setText(getString(R.string.please_enter_something));
                    editTextLabel.requestFocus();
                }else{
                    Utils.hideKeyboard(AddPlaceActivity.this);
                    callAddAddress();
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        Utils.hideKeyboard(AddPlaceActivity.this);
        super.onBackPressed();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json));

        mMap.getUiSettings().setAllGesturesEnabled(false);
        mMap.getUiSettings().setZoomControlsEnabled(false);
        mMap.getUiSettings().setTiltGesturesEnabled(false);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

        LatLng currentLocation = new LatLng(latitude, longgitude);
        mMap.addMarker(new MarkerOptions().position(currentLocation).title(fullAddress));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation,16.0f));
    }

    private void callAddAddress( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();

                if(address_id != 0 ){
                    params.put("address_id", address_id+"");
                }
                params.put("google_place_id", "google_place_id");
                params.put("address", editTextLabel.getText().toString());
                params.put("instructions", fullAddress);
                params.put("latitude", latitude+"");
                params.put("longitude", longgitude+"");
                params.put("type", "SAVED");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));

                new HomeUtil().putDefaultParams(params);
                Log.i("callAddAddress-Prams", "" + new JSONObject(params));

                Call<JsonObject> resultCall = apiInterface.addSavedLocation(params);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            if(response.code() == 200){
                                JSONObject mobj = new JSONObject(response.body().toString());
                                JSONObject mObjData = mobj.getJSONObject("data");

                                List mList = new List();
                                mList.setFavorite(true);
                                mList.setLatitude(latitude);
                                mList.setLongitude(longgitude);
                                mList.setAddressName(editTextLabel.getText().toString());
                                mList.setAddressDes(fullAddress);
                                mList.setAddressID(mObjData.getInt("insertedId"));
                                Utils.setSavedAddressOnLocalHomeTab(mContext,mList,"Saved");
                                if(isSavedLocation){
                                    finish();
                                }else{
                                    Intent i = new Intent(mContext,HomeActivity.class);
                                    startActivity(i);
                                    finish();
                                }

                            }else if(response.code()==401){
                                logoutUser();
                            }else if(response.code()==101){
                                logoutUser();
                            }else if(response.code()==408){
                                somethingWentWrongDialog();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        somethingWentWrongDialog();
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


}