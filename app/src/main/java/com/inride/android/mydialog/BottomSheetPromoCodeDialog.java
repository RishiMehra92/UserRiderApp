package com.inride.android.mydialog;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.HashMap;

import com.inride.android.HomeUtil;
import com.inride.android.Models.PromocodeResponse;
import com.inride.android.R;
import com.inride.android.common.Preferences;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class BottomSheetPromoCodeDialog extends BottomSheetDialogFragment   {

    ApiInterface apiInterface;

    Context mContext;
    Activity activity;
    public BottomSheetPromoCodeDialog(Context mContext, Activity activity) {
        this.mContext = mContext;
        this.activity = activity;
    }




    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable
                                                      ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(mContext);
        bottomSheetDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);

        View v = inflater.inflate(R.layout.bottomsheet_promocode,
                                  container, false);
        apiInterface= ApiClient.getClient().create(ApiInterface.class);
  
        EditText etPromocode = v.findViewById(R.id.etPromocode);
        ImageView imgBack = v.findViewById(R.id.imgBack);
        ImageView imgCross = v.findViewById(R.id.imgCross);
        TextView btnSubmit = v.findViewById(R.id.btnSubmit);

        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                etPromocode.setText("");
            }
        });
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(etPromocode.getText().toString().equals("")){
                    etPromocode.setError("Please enter promo code");
                }else{
                    callEnterPromoCode(etPromocode);
                }

            }
        });

        return v;
    }

    public void callEnterPromoCode(EditText promoCodeEdtText){
        HashMap hashMap=new HashMap();
        hashMap.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext,Preferences.ACCESS_TOKEN));
        hashMap.put("code", promoCodeEdtText.getText().toString());
        new HomeUtil().putDefaultParams(hashMap);

        Call<PromocodeResponse> call=apiInterface.enterCode(hashMap);
        call.enqueue(new Callback<PromocodeResponse>() {
            @Override
            public void onResponse(Call<PromocodeResponse> call, Response<PromocodeResponse> response) {
                Log.d("promoresponse",response.message());
                Toast.makeText(mContext, ""+response.body().getMessage(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<PromocodeResponse> call, Throwable t) {
                Log.d("promoresponse",t.getMessage());
                dismiss();
            }
        });
    }

    private void setupFullHeight(BottomSheetDialog bottomSheetDialog) {
        FrameLayout bottomSheet = (FrameLayout) bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        BottomSheetBehavior behavior = BottomSheetBehavior.from(bottomSheet);
        ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();

        int windowHeight = getWindowHeight();
        if (layoutParams != null) {
            layoutParams.height = windowHeight;
        }
        bottomSheet.setLayoutParams(layoutParams);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    private int getWindowHeight() {
        // Calculate window height for fullscreen use
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((Activity) getContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        //return super.onCreateDialog(savedInstanceState);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) dialogInterface;


                setupFullHeight(bottomSheetDialog);
            }
        });
        return  dialog;

    }
}