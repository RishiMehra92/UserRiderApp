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

import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.Models.hometab.List;
import com.inride.client.Models.searchSelf.SelfServerSearchModel;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
 import com.inride.client.activity.AddSavedPlaceActivity;
import com.inride.client.presentation.addplace.AddPlaceActivityNew;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class SelfSearchAutocompleteAdapter extends RecyclerView.Adapter<SelfSearchAutocompleteAdapter.GoggleAutoHolder>{

    private Context context;

    private ArrayList<SelfServerSearchModel> searchResults;
    String sourceType = "";

    public SelfSearchAutocompleteAdapter(Context context, ArrayList<SelfServerSearchModel> searchResults, String sourceType)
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

    public void setList(ArrayList<SelfServerSearchModel> searchResults){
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

        if(searchResults.get(position).getAddress_name().contains(",")){
            String[] splitAddress = searchResults.get(position).getAddress_name().split(",");
            holder.textViewSearchName.setText(splitAddress[0]);
        }else{
            holder.textViewSearchName.setText(searchResults.get(position).getAddress_name());
        }

        holder.textViewSearchAddress.setText(searchResults.get(position).getAddress_name());

        holder.llDeleteAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, AddPlaceActivityNew.class);
                i.putExtra("latitude",searchResults.get(position).getLat());
                i.putExtra("longitude",searchResults.get(position).getLat());
                i.putExtra("fulladdress",searchResults.get(position).getAddress_name());
                i.putExtra("googlePlaceId","");
                context.startActivity(i);
            }
        });

        holder.relative.setOnClickListener(new View.OnClickListener() {
            @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
            @Override
            public void onClick(View view) {
                Log.e("GoogleCLick","Click");
               if(sourceType.equals("source")){

                    Preferences.save(context, Preferences.SELECTED_PLACE,"PLACE_CLICK");
                    Preferences.save(context, Preferences.KEY_SOURCE_LAT,searchResults.get(position).getLat()+"");
                    Preferences.save(context, Preferences.KEY_SOURCE_LONG,searchResults.get(position).getLon()+"");

                    if(searchResults.get(position).getAddress_name().contains(",")){
                        String[] splitAddress = searchResults.get(position).getAddress_name().split(",");
                        Preferences.saveInt(context,Preferences.SELECTED_PLACE_LENGTH,splitAddress[0].length());
                        ((HomeActivityNew)context).setSourceTextFromAdapter(splitAddress[0],sourceType);
                    }else{
                        Preferences.saveInt(context,Preferences.SELECTED_PLACE_LENGTH,searchResults.get(position).getAddress_name().length());
                        ((HomeActivityNew)context).setSourceTextFromAdapter(searchResults.get(position).getAddress_name(),sourceType);
                    }
                }else if(sourceType.equals("destination")){
                   if(searchResults.get(position).getAddress_name().contains(",")){
                        String[] splitAddress = searchResults.get(position).getAddress_name().split(",");
                        ((HomeActivityNew)context).setSourceTextFromAdapter(splitAddress[0],sourceType);
                    }else{
                        ((HomeActivityNew)context).setSourceTextFromAdapter(searchResults.get(position).getAddress_name(),sourceType);
                    }
                }
                if(searchResults != null) {
                    callGoogleMapAutoCompleteApi(searchResults.get(position));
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

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void callGoogleMapAutoCompleteApi(SelfServerSearchModel prediction) {

                        try{

                                    Utils.setRecentListFromSelfServer(context,prediction);

                                    if(sourceType.equals("savedLocation")){
                                        Intent i = new Intent(context,AddPlaceActivityNew.class);
                                        i.putExtra("isSavedLocation", true);
                                        i.putExtra("latitude",prediction.getLat());
                                        i.putExtra("longitude",prediction.getLon());
                                        i.putExtra("fulladdress",prediction.getAddress_name());
                                        i.putExtra("address_id",((AddSavedPlaceActivity)context).getAddressID());
                                        i.putExtra("address_type",((AddSavedPlaceActivity)context).getAddressType());
                                        ((AddSavedPlaceActivity) context).startActivityForResult(i,102);

                                    }else if(sourceType.equals("source")){
                                        Preferences.save(context,Preferences.KEY_SOURCE_LAT,prediction.getLat()+"");
                                        Preferences.save(context,Preferences.KEY_SOURCE_LONG,prediction.getLon()+"");
                                        Preferences.save(context,Preferences.KEY_SOURCE_NAME,prediction.getAddress_name());
                                    }else{
                                        Log.e("sourceTypeShubham--",sourceType);
                                        Preferences.save(context,Preferences.KEY_DESTINATION_LAT,prediction.getLat()+"");
                                        Preferences.save(context,Preferences.KEY_DESTINATION_LONG,prediction.getLon()+"");
                                        Preferences.save(context,Preferences.KEY_DESTINATION_NAME,prediction.getAddress_name());
                                        /*Intent i = new Intent(context, FindADriverActivity.class);
                                        context.startActivity(i);*/
                                        ((HomeActivityNew)context).openFindADriverScreen("SELFSEARCH");


                                        HashMap<String, String> params = new HashMap<>();
                                        params.put("instructions", prediction.getAddress_name());
                                        params.put("address", prediction.getAddress_name());
                                        params.put("latitude", prediction.getLat()+"");
                                        params.put("longitude", prediction.getLon()+"");
                                        params.put("type", "RECENT");
                                        params.put("access_token", Preferences.get(context,Preferences.ACCESS_TOKEN));
                                        params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                                        params.put("google_place_id", "");

                                        new HomeUtil().putDefaultParams(params);
                                        Log.i("callAddAddress-Prams", "" + new JSONObject(params));

                                        callAddAddress(params);
                                    }


                        }catch (Exception e) {
                            e.printStackTrace();
                            //  Toast.makeText(context,  context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        }
    }

    private void callAddAddress(HashMap<String, String> params) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<JsonObject> resultCall = apiInterface.addSavedLocation(params);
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


