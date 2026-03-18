package com.inride.client.adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;

import java.util.ArrayList;

import com.inride.client.LocaleHelper;
import com.inride.client.Models.fetchaddress.SavedAddress;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.requestModel.RequestDeleteAddress;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class SavedPlaceAdapter extends RecyclerView.Adapter<SavedPlaceAdapter.HomePlaceHolder>{

    private Context context;

    private ArrayList<SavedAddress> searchResults;

    public SavedPlaceAdapter(Context context, ArrayList<SavedAddress> searchResults)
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

    public void setList(ArrayList<SavedAddress> searchResults){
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

        SavedAddress address = searchResults.get(position);
        if(address.getAddr() != null && !address.getAddr().equals("")){
            holder.textViewSearchName.setText(address.getAddr());
        }else{
            holder.textViewSearchName.setText(address.getInstr());
        }

        holder.textViewSearchAddress.setText(address.getInstr());

        holder.imgSaveLocation.setImageResource(R.drawable.ic_new_saved_selected_location);
        holder.imageViewType.setImageResource(R.drawable.ic_saved_location_black);

        holder.imgSaveLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                deletePlace(position);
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

    private void callDeleteAddress(SavedAddress mRecentSearchModel) {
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
                            if(response.code() == 200){
                                ((HomeActivityNew)context).callFetchAddress("9");
                            }else if(response.code()==401||response.code()==101){
                                ((HomeActivityNew)context).logoutUser();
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
