package com.inride.client.adapters;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import com.inride.client.HomeUtil;
import com.inride.client.Models.hometab.List;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.AddSavedPlaceActivity;
import com.inride.client.presentation.addplace.AddPlaceActivityNew;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.responseModel.autocompleteResponse.Prediction;
import com.inride.client.responseModel.placeDetail.PlaceDetailsResponse;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class GoogleMapAutocompleteAdapter extends RecyclerView.Adapter<GoogleMapAutocompleteAdapter.GoggleAutoHolder>{

    private Context context;

    private ArrayList<Prediction> searchResults;
    String sourceType = "";

    public GoogleMapAutocompleteAdapter(Context context, ArrayList<Prediction> searchResults,String sourceType)
            throws IllegalStateException{
        if(context instanceof Activity) {
            this.context = context;
            this.searchResults = searchResults;
            this.sourceType = sourceType;
        }
        else{
            throw new IllegalStateException("context passed is not of Activity type");
        }
    }

    public static class GoggleAutoHolder extends RecyclerView.ViewHolder {

        TextView textViewSearchName, textViewSearchAddress;
        ImageView imageViewType, imgSaveLocation,imgSaved;
        RelativeLayout relative,llDeleteAdd;

        int id;

        public GoggleAutoHolder(View v) {
            super(v);
            textViewSearchName = v.findViewById(R.id.textViewSearchName);
            textViewSearchAddress = v.findViewById(R.id.textViewSearchAddress);
            imageViewType = v.findViewById(R.id.imageViewType);
            imgSaved = v.findViewById(R.id.imgSaved);
            imgSaveLocation = v.findViewById(R.id.imgSaveLocation);
            relative = v.findViewById(R.id.relative);
            llDeleteAdd = v.findViewById(R.id.llDeleteAdd);
        }

    }

    public void setList(ArrayList<Prediction> searchResults){
        this.searchResults = searchResults;
        notifyDataSetChanged();
    }


    @Override
    public GoggleAutoHolder onCreateViewHolder(ViewGroup parent,
                                              int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_item_google_search, parent, false);
        GoggleAutoHolder vh = new GoggleAutoHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull GoggleAutoHolder holder, @SuppressLint("RecyclerView") int position) {

        if(searchResults.get(position).getDescription().contains(",")){
            String[] splitAddress = searchResults.get(position).getDescription().split(",");
            holder.textViewSearchName.setText(splitAddress[0]);
        }else{
            holder.textViewSearchName.setText(searchResults.get(position).getDescription());
        }

        holder.textViewSearchAddress.setText(searchResults.get(position).getDescription());

        holder.llDeleteAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, AddPlaceActivityNew.class);
                i.putExtra("latitude",searchResults.get(position).getLat());
                i.putExtra("longitude",searchResults.get(position).getLng());
                i.putExtra("fulladdress",searchResults.get(position).getDescription());
                i.putExtra("googlePlaceId",searchResults.get(position).getPlaceId());
                context.startActivity(i);
            }
        });

        holder.relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("GoogleCLick","Click");
               if(sourceType.equals("source")){

                    Preferences.save(context, Preferences.SELECTED_PLACE,"PLACE_CLICK");
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT,searchResults.get(position).getLat()+"");
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG,searchResults.get(position).getLng()+"");

                    if(searchResults.get(position).getDescription().contains(",")){
                        String[] splitAddress = searchResults.get(position).getDescription().split(",");
                        Preferences.saveInt(context,Preferences.SELECTED_PLACE_LENGTH,splitAddress[0].length());
                        ((HomeActivityNew)context).setSourceTextFromAdapter(splitAddress[0],sourceType);
                    }else{
                        Preferences.saveInt(context,Preferences.SELECTED_PLACE_LENGTH,searchResults.get(position).getDescription().length());
                        ((HomeActivityNew)context).setSourceTextFromAdapter(searchResults.get(position).getDescription(),sourceType);
                    }
                }else if(sourceType.equals("destination")){
                   if(searchResults.get(position).getDescription().contains(",")){
                        String[] splitAddress = searchResults.get(position).getDescription().split(",");
                        ((HomeActivityNew)context).setSourceTextFromAdapter(splitAddress[0],sourceType);
                    }else{
                        ((HomeActivityNew)context).setSourceTextFromAdapter(searchResults.get(position).getDescription(),sourceType);
                    }
                }
                if(searchResults != null) {
                    callGoogleMapAutoCompleteApi(searchResults.get(position).getPlaceId(), searchResults.get(position));
                }
            }
        });

        if(sourceType.equals("savedLocation")){
            holder.llDeleteAdd.setVisibility(View.GONE);
        }else{
            holder.llDeleteAdd.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public int getItemCount() {
        return searchResults.size();
    }

    private void callGoogleMapAutoCompleteApi(String placeApi,Prediction prediction) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String googleMapKey =   Preferences.get(context, Preferences.KEY_GOOGLE_MAP_KEY);
                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);

                Call<JsonObject> resultCall = apiInterface.getGooglePlaceApi(placeApi,googleMapKey);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());

                            PlaceDetailsResponse placeDetailsResponse =
                                    new GsonBuilder().create().fromJson(mObj.toString(), PlaceDetailsResponse.class);

                            if(placeDetailsResponse.getStatus().equals("OK")){
                                if(placeDetailsResponse.getResult() != null){
                                    prediction.setLat(placeDetailsResponse.getResult().getGeometry().getLocation().getLat());
                                    prediction.setLng(placeDetailsResponse.getResult().getGeometry().getLocation().getLng());
                                    Utils.setRecentList(context,prediction);

                                    if(sourceType.equals("savedLocation")){
                                        Intent i = new Intent(context, AddPlaceActivityNew.class);
                                        i.putExtra("isSavedLocation", true);
                                        i.putExtra("latitude",placeDetailsResponse.getResult().getGeometry().getLocation().getLat());
                                        i.putExtra("longitude",placeDetailsResponse.getResult().getGeometry().getLocation().getLng());
                                        i.putExtra("fulladdress",prediction.getDescription());
                                        i.putExtra("address_id",((AddSavedPlaceActivity)context).getAddressID());
                                        i.putExtra("address_type",((AddSavedPlaceActivity)context).getAddressType());
                                        ((AddSavedPlaceActivity) context).startActivityForResult(i,102);

                                    }else if(sourceType.equals("source")){
                                        Preferences.save(context,Preferences.KEY_SOURCE_LAT,placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"");
                                        Preferences.save(context,Preferences.KEY_SOURCE_LONG,placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"");
                                        Preferences.save(context,Preferences.KEY_SOURCE_NAME,prediction.getDescription());
                                    }else{
                                        Log.e("sourceTypeShubham--",sourceType);
                                        Preferences.save(context,Preferences.KEY_DESTINATION_LAT,placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"");
                                        Preferences.save(context,Preferences.KEY_DESTINATION_LONG,placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"");
                                        Preferences.save(context,Preferences.KEY_DESTINATION_NAME,prediction.getDescription());
                                        /*Intent i = new Intent(context, FindADriverActivity.class);
                                        context.startActivity(i);*/
                                        ((HomeActivityNew)context).openFindADriverScreen("GOOGLEMAPADAPTER");


                                        HashMap<String, String> params = new HashMap<>();
                                        params.put("instructions", prediction.getDescription());
                                        params.put("address", prediction.getDescription());
                                        params.put("latitude", placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"");
                                        params.put("longitude", placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"");
                                        params.put("type", "RECENT");
                                        params.put("access_token", Preferences.get(context,Preferences.ACCESS_TOKEN));
                                        params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                                        params.put("google_place_id", placeApi);

                                        new HomeUtil().putDefaultParams(params);
                                        Log.i("callAddAddress-Prams", "" + new JSONObject(params));

                                        callAddAddress(params);
                                    }
                                }
                            }else{
                             //   Toast.makeText(context,  context.getString(R.string.some_error_occured_tap_to_retry), Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                          //  Toast.makeText(context,  context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        Toast.makeText(context,  context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void callAddAddress(HashMap<String, String> params) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<JsonObject> resultCall = apiInterface.addSavedLocation(params);
                Log.e("SaveAddressApi",new JSONObject(params)+"");
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            if(response.code() == 200){

                                List mList = new List();
                                mList.setFavorite(false);
                                mList.setLatitude(Double.parseDouble(params.get("latitude")));
                                mList.setLongitude(Double.parseDouble(params.get("longitude")));
                                mList.setAddressName( params.get("address"));
                                mList.setAddressDes( params.get("instructions"));
                                Utils.setSavedAddressOnLocalHomeTab(context,mList,"Recent");


                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(context,   context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}


