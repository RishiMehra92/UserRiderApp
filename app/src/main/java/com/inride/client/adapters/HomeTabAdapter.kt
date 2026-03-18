package com.inride.client.adapters;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;

import java.util.ArrayList;

import com.inride.client.LocaleHelper;
import com.inride.client.Models.hometab.List;
import com.inride.client.NewSchedule.ScheduleSearchPickupPlaceActivity;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.presentation.addplace.AddPlaceActivityNew;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivityNew;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.requestModel.RequestDeleteAddress;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class HomeTabAdapter extends RecyclerView.Adapter<HomeTabAdapter.HomePlaceHolder>{

    private Context context;
    private String listType;
    private String tabName;
     private int typeId;
    private String selectedCursor = "DESTINATION";

    private ArrayList<com.inride.client.Models.hometab.List> searchResults;

    public HomeTabAdapter(Context context, ArrayList<com.inride.client.Models.hometab.List> searchResults,
                          String tabName,String listType,int typeId )
            throws IllegalStateException{
        if(context instanceof Activity) {
            this.tabName = tabName;
            this.listType = listType;
            this.context = context;
            this.searchResults = searchResults;
            this.typeId = typeId;
        }
        else{
            throw new IllegalStateException("context passed is not of Activity type");
        }
    }

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView textViewSearchName, textViewSearchAddress;
        ImageView imageViewType, imgSaveLocation,imgSaved,imgRecentIcon,imgCurrentLocation,imageViewSep;
        RelativeLayout relative;
        RelativeLayout llDeleteAdd;
        TextView tvDistance;

        int id;

        public HomePlaceHolder(View v) {
            super(v);
            tvDistance = v.findViewById(R.id.tvDistance);
            textViewSearchName = v.findViewById(R.id.textViewSearchName);
            textViewSearchAddress = v.findViewById(R.id.textViewSearchAddress);
            imageViewType = v.findViewById(R.id.imageViewType);
            imgCurrentLocation = v.findViewById(R.id.imgCurrentLocation);
            imgSaved = v.findViewById(R.id.imgSaved);
            imgRecentIcon = v.findViewById(R.id.imgRecentIcon);
            imgSaveLocation = v.findViewById(R.id.imgSaveLocation);
            relative = v.findViewById(R.id.relative);
            llDeleteAdd = v.findViewById(R.id.llDeleteAdd);
            imageViewSep = v.findViewById(R.id.imageViewSep);
        }
    }

    public void setList(ArrayList<com.inride.client.Models.hometab.List> searchResults){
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
    public void onBindViewHolder(@NonNull HomePlaceHolder holder, @SuppressLint("RecyclerView") int position) {

        List recentSearchModel = searchResults.get(position);


        if(recentSearchModel != null && recentSearchModel.getLatitude() == 0.0){
            holder.relative.setVisibility(View.GONE);
            holder.imageViewSep.setVisibility(View.GONE);
        }else{
            holder.tvDistance.setVisibility(View.GONE);
            holder.relative.setVisibility(View.VISIBLE);
            if(recentSearchModel.getAddressName().equals("Current Location") && listType.equals("1")){
                holder.relative.setVisibility(View.GONE);
                holder.imageViewSep.setVisibility(View.GONE);
            }else if(recentSearchModel.getAddressName().equals("Set On Map") && listType.equals("1")){
                holder.relative.setVisibility(View.GONE);
                holder.imageViewSep.setVisibility(View.GONE);
            }else{

                if( !((HomeActivityNew)context).getCurrentEditFocus() && recentSearchModel.getAddressName().equals("Current Location")){
                    holder.relative.setVisibility(View.GONE);
                    holder.imageViewSep.setVisibility(View.GONE);
                }else{
                    holder.relative.setVisibility(View.VISIBLE);
                    holder.imageViewSep.setVisibility(View.VISIBLE);
                }
            }
            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.grey_dark));
            if(recentSearchModel.getAddressDes() != null ){
                holder.textViewSearchAddress.setText(recentSearchModel.getAddressDes());
            }else{
                holder.textViewSearchAddress.setText("");
            }

            if(searchResults.get(position).getFavorite()){
                holder.imgSaveLocation.setImageResource(R.drawable.new_saved_selected_location);
            }else{
                holder.imgSaveLocation.setImageResource(R.drawable.new_saved_location);
            }

            if(recentSearchModel.getAddressName().equals("Current Location")){
                holder.llDeleteAdd.setVisibility(View.GONE);
                holder.imgRecentIcon.setVisibility(View.GONE);
                holder.imageViewType.setVisibility(View.GONE);
                holder.imgCurrentLocation.setVisibility(View.VISIBLE);
                holder.imgSaved.setVisibility(View.GONE);
            } else if(recentSearchModel.getAddressName().equals("Set On Map")){
                holder.llDeleteAdd.setVisibility(View.GONE);
                holder.imgRecentIcon.setVisibility(View.GONE);
                holder.imageViewType.setVisibility(View.VISIBLE);
                holder.imgCurrentLocation.setVisibility(View.GONE);
                holder.imgSaved.setVisibility(View.GONE);
            }else{
                if(tabName.equals("Recent")){
                    holder.imgRecentIcon.setVisibility(View.VISIBLE);
                    holder.imageViewType.setVisibility(View.GONE);
                    holder.llDeleteAdd.setVisibility(View.VISIBLE);
                    holder.imgCurrentLocation.setVisibility(View.GONE);
                    holder.imgSaved.setVisibility(View.GONE);
                }else if(tabName.equals("Saved")){
                    holder.imgRecentIcon.setVisibility(View.GONE);
                    holder.imgSaved.setVisibility(View.VISIBLE);
                    holder.imageViewType.setVisibility(View.GONE);
                    holder.llDeleteAdd.setVisibility(View.VISIBLE);
                    holder.imgCurrentLocation.setVisibility(View.GONE);
                }else {

                    // typeId = 13 or 22 for metro stations
                    if(typeId == 13 || typeId == 22){
                        holder.tvDistance.setVisibility(View.VISIBLE);
                        holder.tvDistance.setText(recentSearchModel.getDistanceBetween()+context.getString(R.string.km));
                        if(recentSearchModel.getBg_color() == 1){
                            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.metro_green));
                            holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.metro_green));
                        }else if(recentSearchModel.getBg_color() == 2){
                            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.metro_yellow));
                            holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.metro_yellow));
                        }else if(recentSearchModel.getBg_color() == 3){
                            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.metro_orange));
                            holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.metro_orange));
                        }else if(recentSearchModel.getBg_color() == 4){
                            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.metro_red));
                            holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.metro_red));
                        }else if(recentSearchModel.getBg_color() == 5){
                            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.metro_blue));
                            holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.metro_blue));
                        }else if(recentSearchModel.getBg_color() == 6){
                            holder.textViewSearchAddress.setTextColor(context.getColor(R.color.metro_purple));
                            holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.metro_purple));
                        }
                    }else{
                        holder.imageViewType.setImageDrawable(context.getDrawable(R.drawable.ic_search_place));
                    }



                    holder.imgRecentIcon.setVisibility(View.GONE);
                    holder.imageViewType.setVisibility(View.VISIBLE);
                    holder.llDeleteAdd.setVisibility(View.VISIBLE);
                    holder.imgCurrentLocation.setVisibility(View.GONE);
                    holder.imgSaved.setVisibility(View.GONE);
                }
            }

            holder.textViewSearchName.setText(recentSearchModel.getAddressName());
        }


        holder.llDeleteAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(searchResults.get(position).getFavorite()){
                    deletePlace(position);
                }else{
                    Intent i = new Intent(context, AddPlaceActivityNew.class);
                    i.putExtra("latitude",searchResults.get(position).getLatitude());
                    i.putExtra("longitude",searchResults.get(position).getLongitude());
                    i.putExtra("fulladdress",searchResults.get(position).getAddressName());
                    context.startActivity(i);
                }
            }
        });

        holder.relative.setOnClickListener(new View.OnClickListener() {
            @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
            @Override
            public void onClick(View view) {
                if(searchResults.get(position).getAddressName().equals("Current Location")){
                    ((HomeActivityNew)context).showLocation(true);
                }else if(searchResults.get(position).getAddressName().equals("Set On Map")){
                    ((HomeActivityNew)context).setOnMapDestinationClick();
                }else{
                    if(context instanceof HomeActivityNew){
                        Utils.hideKeyboard((HomeActivityNew)context);
                    }else if(context instanceof ScheduleSearchPickupPlaceActivity){
                        Utils.hideKeyboard((ScheduleSearchPickupPlaceActivity)context);
                    }else if(context instanceof EditLocationSearchPickupPlaceActivityNew){
                        Utils.hideKeyboard((EditLocationSearchPickupPlaceActivityNew)context);
                    }

                    if(selectedCursor.equals("DESTINATION")){
                        Preferences.save(context,Preferences.KEY_DESTINATION_LAT,recentSearchModel.getLatitude()+"");
                        Preferences.save(context,Preferences.KEY_DESTINATION_LONG,recentSearchModel.getLongitude()+"");
                        Preferences.save(context,Preferences.KEY_DESTINATION_NAME,recentSearchModel.getAddressName());
                        Preferences.save(context,Preferences.KEY_DESTINATION_NAME_DISPLAY,recentSearchModel.getAddressName());
                        ((HomeActivityNew)context).openFindADriverScreen("HOMEADAPTER");
                    }else{
                         Preferences.save(context, Preferences.KEY_SOURCE_LAT,recentSearchModel.getLatitude()+"");
                        Preferences.save(context, Preferences.KEY_SOURCE_LONG,recentSearchModel.getLongitude()+"");

                        Preferences.save(context, Preferences.SELECTED_PLACE,"PLACE_CLICK");
                        Preferences.saveInt(context,Preferences.SELECTED_PLACE_LENGTH,recentSearchModel.getAddressName().length());

                        ((HomeActivityNew)context).setSourceTextFromAdapter(recentSearchModel.getAddressName(),"source");
                    }
                }

            }
        });
    }

    @Override
    public int getItemCount() {
        return searchResults != null ? searchResults.size() : 0;
    }

    private void deletePlace(int pos) {
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_delete_address);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                try {
                    callDeleteAddress(searchResults.get(pos));
                } catch (Exception e) {
                    Log.i("excption logout",
                            e.toString());
                }
            }
        });

        dialog.show();
    }

    private void callDeleteAddress(com.inride.client.Models.hometab.List mRecentSearchModel) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                RequestDeleteAddress requestDeleteAddress = new RequestDeleteAddress();
                requestDeleteAddress.setAccess_token(Preferences.get(context,Preferences.ACCESS_TOKEN));
                requestDeleteAddress.setOperator_token(MyApplication.getInstance().getString(R.string.operator_token));
                requestDeleteAddress.setClient_id("EEBUOvQq7RRJBxJm");
                requestDeleteAddress.setAddress_id(mRecentSearchModel.getAddressID()+"");
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
                requestDeleteAddress.setLocale(local);
                Log.i("callAddAddress-Prams", "" + requestDeleteAddress);

                Call<JsonObject> resultCall = apiInterface.deleteAddress(requestDeleteAddress);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            if(response.code() == 200){

                                if(context instanceof HomeActivityNew){
                                    com.inride.client.Utils.Utils.deleteSavedAddres(context,mRecentSearchModel.getAddressID(),"Saved");
                                    ((HomeActivityNew)context).updateTabAddress();
                                }else if(context instanceof ScheduleSearchPickupPlaceActivity){
                                    com.inride.client.Utils.Utils.deleteSavedAddres(context,mRecentSearchModel.getAddressID(),"Saved");

                                    //   ((ScheduleSearchPickupPlaceActivity)context).setupRecentLocationOnHome((ArrayList<Address>) response.body().getAddresses());
                                }else if(context instanceof EditLocationSearchPickupPlaceActivityNew){
                                    com.inride.client.Utils.Utils.deleteSavedAddres(context,mRecentSearchModel.getAddressID(),"Saved");
                                    //  ((EditLocationSearchPickupPlaceActivity)context).setupRecentLocationOnHome((ArrayList<Address>) response.body().getAddresses());
                                }

                            }else if(response.code()==401  || response.code()==101){
                                if(context instanceof HomeActivityNew){
                                    ((HomeActivityNew)context).logoutUser();
                                }else if(context instanceof ScheduleSearchPickupPlaceActivity){
                                    ((ScheduleSearchPickupPlaceActivity)context).logoutUser();
                                }else if(context instanceof EditLocationSearchPickupPlaceActivityNew){
                                    ((EditLocationSearchPickupPlaceActivityNew)context).logoutUser();
                                }

                            }
                        }catch (Exception e){
                            e.printStackTrace();
                            Toast.makeText(context,   context.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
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

    public void setSelectedCursor(String cursorAt){
        this.selectedCursor = cursorAt;
    }


}
