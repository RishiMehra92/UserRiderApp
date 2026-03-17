package com.inride.client.adapters;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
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
import com.inride.client.LocaleHelper;
import com.inride.client.presentation.addplace.AddPlaceActivityNew;
import com.inride.client.presentation.changelocation.EditLocationSearchPickupPlaceActivityNew;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import com.inride.client.Models.fetchaddress.Recent;
import com.inride.client.Models.settingModel.DefaultCity;
import com.inride.client.NewSchedule.ScheduleSearchPickupPlaceActivity;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
  import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.requestModel.RequestDeleteAddress;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RecentPlaceAdapter extends RecyclerView.Adapter<RecentPlaceAdapter.HomePlaceHolder>{

    private Context context;

    private ArrayList<Recent> searchResults;
    private List<DefaultCity> mDefaultCity;

    public RecentPlaceAdapter(Context context, ArrayList<Recent> searchResults,List<DefaultCity> mDefaultCity)
            throws IllegalStateException{
        if(context instanceof Activity) {
            this.context = context;
            this.searchResults = searchResults;
            this.mDefaultCity = mDefaultCity;
        }
        else{
            throw new IllegalStateException("context passed is not of Activity type");
        }
    }

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView textViewSearchName, textViewSearchAddress;
        ImageView imageViewType, imgSaveLocation,imgSaved,imgRecentIcon;
        RelativeLayout relative;
        RelativeLayout llDeleteAdd;

        int id;

        public HomePlaceHolder(View v) {
            super(v);
            textViewSearchName = v.findViewById(R.id.textViewSearchName);
            textViewSearchAddress = v.findViewById(R.id.textViewSearchAddress);
            imageViewType = v.findViewById(R.id.imageViewType);
            imgSaved = v.findViewById(R.id.imgSaved);
            imgRecentIcon = v.findViewById(R.id.imgRecentIcon);
            imgSaveLocation = v.findViewById(R.id.imgSaveLocation);
            relative = v.findViewById(R.id.relative);
            llDeleteAdd = v.findViewById(R.id.llDeleteAdd);
        }
    }

    public void setList(ArrayList<Recent> searchResults){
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
        Recent recentSearchModel = searchResults.get(position);
        holder.textViewSearchAddress.setText(recentSearchModel.getAddr());

        if(recentSearchModel.getAddr() != null && !recentSearchModel.getAddr().equals("")){
            holder.textViewSearchName.setText(searchResults.get(position).getAddr());
        }else{
            if(recentSearchModel.getInstr() != null && !recentSearchModel.getInstr().contains(",")){
                String[] splitAddress = searchResults.get(position).getInstr().split(",");
                holder.textViewSearchName.setText(splitAddress[0]);
            }else{
                holder.textViewSearchName.setText(searchResults.get(position).getInstr());
            }
        }

        if(searchResults.get(position).getType().equals("default")){
            holder.imgRecentIcon.setVisibility(View.GONE);
            holder.imageViewType.setVisibility(View.VISIBLE);

            Picasso.get()
                    .load(mDefaultCity.get(0).getANDROIDIcon())
                    .into(holder.imageViewType);

        }else if(searchResults.get(position).getType().equals("SAVED")){
            holder.imgRecentIcon.setVisibility(View.GONE);
            holder.imageViewType.setVisibility(View.VISIBLE);
            holder.imageViewType.setImageResource(R.drawable.ic_saved_home);
        }else if(searchResults.get(position).getType().equals("RECENT")){
            holder.imgRecentIcon.setVisibility(View.VISIBLE);
            holder.imageViewType.setVisibility(View.GONE);
            holder.imageViewType.setImageResource(R.drawable.ic_recent_home);
        }else{
            holder.imgRecentIcon.setVisibility(View.GONE);
            holder.imageViewType.setVisibility(View.VISIBLE);
            holder.imageViewType.setImageResource(R.drawable.ic_recent_home);
        }


        holder.textViewSearchAddress.setText(searchResults.get(position).getAddr());

        if(searchResults.get(position).getFavorite()){
            holder.imgSaveLocation.setImageResource(R.drawable.ic_new_saved_selected_location);
        }else{
            holder.imgSaveLocation.setImageResource(R.drawable.new_saved_location);
        }

        holder.llDeleteAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(searchResults.get(position).getFavorite()){
                    deletePlace(position);
                }else{
                    Intent i = new Intent(context, AddPlaceActivityNew.class);
                    i.putExtra("latitude",searchResults.get(position).getLat());
                    i.putExtra("longitude",searchResults.get(position).getLng());
                    i.putExtra("fulladdress",searchResults.get(position).getAddr());
                    context.startActivity(i);
                }
            }
        });


        holder.relative.setOnClickListener(new View.OnClickListener() {
            @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
            @Override
            public void onClick(View view) {
                if(context instanceof HomeActivityNew){
                    Utils.hideKeyboard((HomeActivityNew)context);
                }else if(context instanceof ScheduleSearchPickupPlaceActivity){
                    Utils.hideKeyboard((ScheduleSearchPickupPlaceActivity)context);
                }else if(context instanceof EditLocationSearchPickupPlaceActivityNew){
                    Utils.hideKeyboard((EditLocationSearchPickupPlaceActivityNew)context);
                }


                Preferences.save(context,Preferences.KEY_SOURCE_LAT,Preferences.get(context,Preferences.KEY_LATITUDE)+"");
                Preferences.save(context,Preferences.KEY_SOURCE_LONG,Preferences.get(context,Preferences.KEY_LONGITUDE)+"");


                Preferences.save(context,Preferences.KEY_DESTINATION_LAT,recentSearchModel.getLat()+"");
                Preferences.save(context,Preferences.KEY_DESTINATION_LONG,recentSearchModel.getLng()+"");
                Preferences.save(context,Preferences.KEY_DESTINATION_NAME,recentSearchModel.getAddr());
                ((HomeActivityNew)context).openFindADriverScreen("RECENTADAPTER");
            }
        });

    }

    @Override
    public int getItemCount() {
        return searchResults.size();
    }

    public  void deletePlace(int pos) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(context,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
            builder.setMessage(context.getResources().getString(R.string.address_delete_confirm_message)).setTitle(context.getResources().getString(R.string.delete));
            builder.setCancelable(false);
            builder.setPositiveButton(context.getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        callDeleteAddress(searchResults.get(pos));
                    } catch (Exception e) {
                        Log.i("excption logout",
                                e.toString());
                    }
                }
            });
            builder.setNegativeButton(context.getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.dismiss();
                }
            });

            AlertDialog alertDialog = builder.create();
            alertDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void callDeleteAddress(Recent mRecentSearchModel) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                RequestDeleteAddress requestDeleteAddress = new RequestDeleteAddress();
                requestDeleteAddress.setAccess_token(Preferences.get(context,Preferences.ACCESS_TOKEN));
                requestDeleteAddress.setAddress_id( mRecentSearchModel.getId()+"");
                requestDeleteAddress.setOperator_token(MyApplication.getInstance().getString(R.string.operator_token));
                requestDeleteAddress.setClient_id("EEBUOvQq7RRJBxJm");
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
                requestDeleteAddress.setLocale(local);
                Log.i("callAddAddress-Prams", "" + requestDeleteAddress);

                Call<JsonObject> resultCall = apiInterface.deleteAddress(requestDeleteAddress);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            if(response.code() == 200) {

                                if (context instanceof HomeActivityNew) {
                                    ((HomeActivityNew) context).callFetchAddress("7");
                                } else if (context instanceof ScheduleSearchPickupPlaceActivity) {
                                    //   ((ScheduleSearchPickupPlaceActivity)context).setupRecentLocationOnHome((ArrayList<Address>) response.body().getAddresses());
                                } else if (context instanceof EditLocationSearchPickupPlaceActivityNew) {
                                    //  ((EditLocationSearchPickupPlaceActivityNew)context).setupRecentLocationOnHome((ArrayList<Address>) response.body().getAddresses());
                                }

                            } else if(response.code()==401||response.code()==101){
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




}
