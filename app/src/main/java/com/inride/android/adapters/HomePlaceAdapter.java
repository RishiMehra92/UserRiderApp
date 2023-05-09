package com.inride.android.adapters;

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
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import com.inride.android.Models.settingModel.DefaultCity;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.AddPlaceActivity;
import com.inride.android.activity.HomeActivity;
import com.inride.android.common.Preferences;
import com.inride.android.requestModel.RequestDeleteAddress;
import com.inride.android.responseModel.RecentSearchModel;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class HomePlaceAdapter extends RecyclerView.Adapter<HomePlaceAdapter.HomePlaceHolder>{

    private Context context;

    private ArrayList<DefaultCity> mDefaultCityList;
    ArrayList<RecentSearchModel> mHomeRecentArray;

    public HomePlaceAdapter(Context context, ArrayList<RecentSearchModel> mHomeRecentArray, ArrayList<com.inride.android.Models.settingModel.DefaultCity> searchResults)
            throws IllegalStateException{
        if(context instanceof Activity) {
            this.context = context;
            this.mDefaultCityList = searchResults;
            this.mHomeRecentArray = mHomeRecentArray;
        }
        else{
            throw new IllegalStateException("context passed is not of Activity type");
        }
    }

    public static class HomePlaceHolder extends RecyclerView.ViewHolder {

        TextView textViewSearchName, textViewSearchAddress;
        ImageView imageViewType, imgSaveLocation,imgSaved,imgRecentIcon,imageViewSep,imageServer;
        RelativeLayout relative;
        RelativeLayout llDeleteAdd;
        int id;

        public HomePlaceHolder(View v) {
            super(v);
            textViewSearchName = v.findViewById(R.id.textViewSearchName);
            textViewSearchAddress = v.findViewById(R.id.textViewSearchAddress);
            imageViewType = v.findViewById(R.id.imageViewType);
            imgSaved = v.findViewById(R.id.imgSaved);
            imgSaveLocation = v.findViewById(R.id.imgSaveLocation);
            relative = v.findViewById(R.id.relative);
            imgRecentIcon = v.findViewById(R.id.imgRecentIcon);
            imageViewSep = v.findViewById(R.id.imageViewSep);
            llDeleteAdd = v.findViewById(R.id.llDeleteAdd);
            imageServer = v.findViewById(R.id.imageServer);
        }

    }

    public void setList(ArrayList<RecentSearchModel> searchResults){
        this.mHomeRecentArray = searchResults;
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

        if(position == mHomeRecentArray.size()-1){
            holder.imageViewSep.setVisibility(View.GONE);
        }else{
            holder.imageViewSep.setVisibility(View.VISIBLE);
        }

        if(mHomeRecentArray.get(position).getName() != null && !mHomeRecentArray.get(position).getName().equals("")){
            holder.textViewSearchName.setText(mHomeRecentArray.get(position).getName());
        }else{
            if(mHomeRecentArray.get(position).getAddress() != null && mHomeRecentArray.get(position).getAddress().contains(",")){
                String[] splitAddress = mHomeRecentArray.get(position).getAddress().split(",");
                holder.textViewSearchName.setText(splitAddress[0]);
            }else{
                holder.textViewSearchName.setText(mHomeRecentArray.get(position).getName());
            }
        }




        if(mHomeRecentArray.get(position).getType().equals("default")){

            holder.imgRecentIcon.setVisibility(View.GONE);
            holder.imageViewType.setVisibility(View.GONE);
            holder.imageServer.setVisibility(View.VISIBLE);

            Picasso.get()
                    .load(mDefaultCityList.get(position).getANDROIDIcon())
                    .into(holder.imageServer);
        }else if(mHomeRecentArray.get(position).getType().equals("recent")){
            holder.imgRecentIcon.setVisibility(View.VISIBLE);
            holder.imageViewType.setVisibility(View.GONE);
            holder.imageServer.setVisibility(View.GONE);
        }else if(mHomeRecentArray.get(position).getType().equals("saved")){
            holder.imgRecentIcon.setVisibility(View.GONE);
            holder.imageViewType.setVisibility(View.VISIBLE);
            holder.imageServer.setVisibility(View.GONE);
        }


        holder.textViewSearchAddress.setText(mHomeRecentArray.get(position).getAddress());
        if(mHomeRecentArray.get(position).getType().equals("saved")){
            holder.imgSaveLocation.setImageResource(R.drawable.ic_new_saved_selected_location);
        }else{
            holder.imgSaveLocation.setImageResource(R.drawable.new_saved_location);
        }


        holder.llDeleteAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(mDefaultCityList.get(position).getFavorite()){
                    deletePlace(position);
                }else {
                    Intent i = new Intent(context, AddPlaceActivity.class);
                    i.putExtra("latitude", mDefaultCityList.get(position).getLatitude());
                    i.putExtra("longitude", mDefaultCityList.get(position).getLongitude());
                    i.putExtra("fulladdress", mDefaultCityList.get(position).getDescription());
                    context.startActivity(i);
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return 3;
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
                        callDeleteAddress(mDefaultCityList.get(pos));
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

    private void callDeleteAddress(DefaultCity mRecentSearchModel) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                RequestDeleteAddress requestDeleteAddress = new RequestDeleteAddress();
                requestDeleteAddress.setAccess_token(Preferences.get(context,Preferences.ACCESS_TOKEN));
               // requestDeleteAddress.setAddress_id( mRecentSearchModel.getId()+"");
                requestDeleteAddress.setOperator_token(MyApplication.getInstance().getString(R.string.operator_token));
                requestDeleteAddress.setClient_id("EEBUOvQq7RRJBxJm");

                Log.i("callAddAddress-Prams", "" + requestDeleteAddress);

                Call<JsonObject> resultCall = apiInterface.deleteAddress(requestDeleteAddress);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            if(response.code() == 200){
                               // ((HomeActivity)context).setupRecentLocationOnHome((ArrayList<Address>) response.body().getAddresses());
                            }else if(response.code()==401){
                                ((HomeActivity)context).logoutUser();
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
