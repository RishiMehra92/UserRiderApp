package com.inride.client.ChangeLocation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
 import com.inride.client.common.Preferences;
import com.inride.client.presentation.addplace.AddPlaceActivityNew;
import com.inride.client.presentation.changelocation.ChangeDropLocationActivityNew;
import com.inride.client.responseModel.autocompleteResponse.Prediction;
import com.inride.client.responseModel.placeDetail.PlaceDetailsResponse;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import org.json.JSONObject;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class GoogleMapEditLocationAutocompleteAdapter extends RecyclerView.Adapter<GoogleMapEditLocationAutocompleteAdapter.HomePlaceHolder>{

    private Context context;

    private ArrayList<Prediction> searchResults;
    String sourceType = "";

    public GoogleMapEditLocationAutocompleteAdapter(Context context, ArrayList<Prediction> searchResults, String sourceType)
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

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView textViewSearchName, textViewSearchAddress;
        ImageView imageViewType, imgSaveLocation,imgSaved;
        RelativeLayout relative;
        int id;

        public HomePlaceHolder(View v) {
            super(v);
            textViewSearchName = v.findViewById(R.id.textViewSearchName);
            textViewSearchAddress = v.findViewById(R.id.textViewSearchAddress);
            imageViewType = v.findViewById(R.id.imageViewType);
            imgSaved = v.findViewById(R.id.imgSaved);
            imgSaveLocation = v.findViewById(R.id.imgSaveLocation);
            relative = v.findViewById(R.id.relative);
        }

    }

    public void setList(ArrayList<Prediction> searchResults){
        this.searchResults = searchResults;
        notifyDataSetChanged();
    }


    @Override
    public HomePlaceHolder onCreateViewHolder(ViewGroup parent,
                                              int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_item_saved_place, parent, false);
        HomePlaceHolder vh = new HomePlaceHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull HomePlaceHolder holder, int position) {

        if(searchResults.get(position).getDescription().contains(",")){
            String[] splitAddress = searchResults.get(position).getDescription().split(",");
            holder.textViewSearchName.setText(splitAddress[0]);
        }else{
            holder.textViewSearchName.setText(searchResults.get(position).getDescription());
        }

        holder.textViewSearchAddress.setText(searchResults.get(position).getDescription());

        holder.imgSaveLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(context, AddPlaceActivityNew.class);
                i.putExtra("latitude",searchResults.get(position).getLat());
                i.putExtra("longitude",searchResults.get(position).getLng());
                i.putExtra("fulladdress",searchResults.get(position).getDescription());
                context.startActivity(i);
            }
        });

        holder.relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(sourceType.equals("source")){
                    if(searchResults.get(position).getDescription().contains(",")){
                        String[] splitAddress = searchResults.get(position).getDescription().split(",");
                        ((ChangeDropLocationActivityNew)context).setSourceTextFromAdapter(splitAddress[0],sourceType);
                    }else{
                        ((ChangeDropLocationActivityNew)context).setSourceTextFromAdapter(searchResults.get(position).getDescription(),sourceType);
                    }
                }else{
                    if(searchResults.get(position).getDescription().contains(",")){
                        String[] splitAddress = searchResults.get(position).getDescription().split(",");
                        ((ChangeDropLocationActivityNew)context).setSourceTextFromAdapter(splitAddress[0],sourceType);
                    }else{
                        ((ChangeDropLocationActivityNew)context).setSourceTextFromAdapter(searchResults.get(position).getDescription(),sourceType);
                    }
                }
                if(searchResults != null){
                    callGoogleMapAutoCompleteApi(searchResults.get(position).getPlaceId(),searchResults.get(position));
                }
            }
        });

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

                                    if(sourceType.equals("source")){
                                        Preferences.save(context,Preferences.KEY_SOURCE_LAT,placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"");
                                        Preferences.save(context,Preferences.KEY_SOURCE_LONG,placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"");
                                        Preferences.save(context,Preferences.KEY_SOURCE_NAME,prediction.getDescription());

                                        String drop_lat =  placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"";
                                        String drop_long =  placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"";

                                        ((ChangeDropLocationActivityNew)context).estimateFire(drop_lat,drop_long,prediction.getDescription());

                                    }else{
                                        Preferences.save(context,Preferences.KEY_DESTINATION_LAT,placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"");
                                        Preferences.save(context,Preferences.KEY_DESTINATION_LONG,placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"");
                                        Preferences.save(context,Preferences.KEY_DESTINATION_NAME,prediction.getDescription());

                                        String drop_lat =  placeDetailsResponse.getResult().getGeometry().getLocation().getLat()+"";
                                        String drop_long =  placeDetailsResponse.getResult().getGeometry().getLocation().getLng()+"";


                                        ((ChangeDropLocationActivityNew)context).estimateFire(drop_lat,drop_long,prediction.getDescription());

                                        //CnfSchedule
                                        /*Intent i = new Intent(context, FindADriverActivity.class);
                                        context.startActivity(i);*/
                                    }
                                }
                            }else{
                              //  Toast.makeText(context,  context.getString(R.string.some_error_occured_tap_to_retry), Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                           // Toast.makeText(context,  context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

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


}
