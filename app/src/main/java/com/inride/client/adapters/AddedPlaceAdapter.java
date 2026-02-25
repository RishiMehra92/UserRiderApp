package com.inride.client.adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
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
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

 import com.inride.client.LocaleHelper;
import com.inride.client.Models.hometab.List;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.common.Preferences;
import com.inride.client.presentation.account.AccountActivityNew;
import com.inride.client.requestModel.RequestDeleteAddress;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AddedPlaceAdapter extends RecyclerView.Adapter<AddedPlaceAdapter.HomePlaceHolder>{

    private Context context;

    private java.util.List<List> searchResults;

    public AddedPlaceAdapter(Context context, java.util.List<List> searchResults)
            throws IllegalStateException{
        if(context instanceof Activity) {
            this.context = context;
            this.searchResults = searchResults;

        }
        else{
            throw new IllegalStateException("context passed is not of Activity type");
        }
    }

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView textViewSearchName, textViewSearchAddress;
        ImageView imageViewType,imgSaved,imageViewSep;
        RelativeLayout relative,llDeleteAdd;
        int id;

        public HomePlaceHolder(View v) {
            super(v);
            textViewSearchName = v.findViewById(R.id.textViewSearchName);
            textViewSearchAddress = v.findViewById(R.id.textViewSearchAddress);
            imageViewType = v.findViewById(R.id.imageViewType);
            imgSaved = v.findViewById(R.id.imgSaved);
            relative = v.findViewById(R.id.relative);
            llDeleteAdd = v.findViewById(R.id.llDeleteAdd);
            imageViewSep = v.findViewById(R.id.imageViewSep);

        }

    }

    public void setList(java.util.List<List> searchResults){
        this.searchResults = searchResults;
        notifyDataSetChanged();
    }


    @Override
    public HomePlaceHolder onCreateViewHolder(ViewGroup parent,
                                                                     int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_item_add_place, parent, false);
        HomePlaceHolder vh = new HomePlaceHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull HomePlaceHolder holder, @SuppressLint("RecyclerView") int position) {

        List address = searchResults.get(position);
        if(address.getAddressName() != null && !address.getAddressName().equals("")){
            holder.textViewSearchName.setText(address.getAddressName());
        }else{
            holder.textViewSearchName.setText(address.getAddressDes());
        }

        holder.textViewSearchAddress.setText(address.getAddressDes());
        holder.llDeleteAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                    deletePlace(position);
            }
        });

       /* if(searchResults.size() == 1){
             holder.imageViewSep.setVisibility(View.GONE);
        }*//*else{
            // holder.imageViewSep.setVisibility(View.VISIBLE);
        }*/


        if (searchResults.size()==1){
            holder.imageViewSep.setVisibility(View.GONE);
        }

        if(searchResults.size() == 2){
            if (position==0){
                holder.imageViewSep.setVisibility(View.VISIBLE);
            }else {
                holder.imageViewSep.setVisibility(View.GONE);
            }
        }

        if(searchResults.size()>2){

                holder.imageViewSep.setVisibility(View.VISIBLE);

        }

    }

    @Override
    public int getItemCount() {
        return searchResults.size() > 2 ? 2 : searchResults.size() ;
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


    private void callDeleteAddress(List mRecentSearchModel) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
                String   currentLatitude =  Preferences.get(context,Preferences.KEY_LATITUDE) ;
                String   currentLongitude=  Preferences.get(context,Preferences.KEY_LONGITUDE) ;

                RequestDeleteAddress requestDeleteAddress = new RequestDeleteAddress();
                requestDeleteAddress.setAccess_token(Preferences.get(context,Preferences.ACCESS_TOKEN));
                requestDeleteAddress.setAddress_id( mRecentSearchModel.getAddressID()+"");
                requestDeleteAddress.setOperator_token(MyApplication.getInstance().getString(R.string.operator_token));
                requestDeleteAddress.setClient_id("EEBUOvQq7RRJBxJm");
                requestDeleteAddress.setLocale(local);
                requestDeleteAddress.setApp_version(String.valueOf(MyApplication.getInstance().appVersion()));
                requestDeleteAddress.setLogin_type(String.valueOf(0));
                requestDeleteAddress.setDevice_type(String.valueOf(0));
                requestDeleteAddress.setLatitude(currentLatitude);
                requestDeleteAddress.setLongitude(currentLongitude);

                Log.i("callAddAddress-Prams", "" + requestDeleteAddress);

                Call<JsonObject> resultCall = apiInterface.deleteAddress(requestDeleteAddress);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            Gson gson = new Gson();
                            String successResponse = gson.toJson(response.body());
                            if(response.code() == 200){
                                com.inride.client.Utils.Utils.deleteSavedAddres(context,mRecentSearchModel.getAddressID(),"Saved");
                                ((AccountActivityNew)context).setLocalList();
                            }else if(response.code()==401||response.code()==101){
                                ((AccountActivityNew)context).logoutUser();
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
