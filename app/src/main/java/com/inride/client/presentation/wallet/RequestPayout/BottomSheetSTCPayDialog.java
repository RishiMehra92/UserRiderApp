package com.inride.client.presentation.wallet.RequestPayout;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.gson.JsonObject;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.R;
import com.inride.client.presentation.wallet.PayoutHistory.PayoutHistoryActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.Constants;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class BottomSheetSTCPayDialog extends BottomSheetDialogFragment   {

    ApiInterface apiInterface;

    Context mContext;
    String amount;
    ProgressBar pdLoading;
    TextView btnSubmit;
    Activity activity;


    public BottomSheetSTCPayDialog(Activity activity, Context mContext, String amount) {
        this.mContext = mContext;
        this.amount = amount;
        this.activity = activity;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable
                                                      ViewGroup container, @Nullable Bundle savedInstanceState)
    {

        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }



        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(mContext,R.style.SheetDialog);

        bottomSheetDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        bottomSheetDialog.getBehavior().setDraggable(false);

        View v = inflater.inflate(R.layout.bottomsheet_stcpay,
                                  container, false);
        apiInterface= ApiClient.getClient().create(ApiInterface.class);
  
        EditText etStcnumber = v.findViewById(R.id.etStcnumber);
        etStcnumber.requestFocus();
        TextView tvNote = v.findViewById(R.id.tvNote);
        tvNote.setText(Preferences.get(mContext,Preferences.KEY_PAYOUT_NOTE));
        TextView btnBack = v.findViewById(R.id.btnBack);
        btnSubmit = v.findViewById(R.id.btnSubmit);
        pdLoading = v.findViewById(R.id.pdLoadingSendRequest);

        etStcnumber.addTextChangedListener(new PhoneNumberFormattingTextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // nothing to do here =D
                if(s.length() == 10){
                    btnSubmit.setClickable(true);
                    btnSubmit.setEnabled(true);
                    btnSubmit.setBackgroundResource(R.drawable.button_capsule);
                }else{
                    btnSubmit.setClickable(false);
                    btnSubmit.setEnabled(false);
                    btnSubmit.setBackgroundResource(R.drawable.button_light_capsule);
                }
            }
            @Override
            public void afterTextChanged(Editable s) {
                String string = s.toString();
            }
        });






        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(etStcnumber.getText().toString().equals("")){
                    etStcnumber.setError("Please enter mobile number");
                }else{
                    callPayoutApi(etStcnumber);
                }

            }
        });
        ChangeLang();
        return v;
    }

    public void ChangeLang(){

        String languageToLoad  = Preferences.get(mContext,Preferences.KEY_LANGUAGE);
        // your language
        Locale locale = new Locale(languageToLoad);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        mContext.getResources().updateConfiguration(config,
                mContext.getResources().getDisplayMetrics());
    }

    public void callPayoutApi(EditText etStcPayout){
        pdLoading.setVisibility(View.VISIBLE);
        btnSubmit.setVisibility(View.GONE);
        HashMap<String, String> params = new HashMap<String, String>();


        params.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext,Preferences.ACCESS_TOKEN));
        params.put(Constants.KEY_LATITUDE, Preferences.get(mContext,Preferences.KEY_LATITUDE));
        params.put(Constants.KEY_LONGITUDE, Preferences.get(mContext,Preferences.KEY_LONGITUDE));
        params.put("amount", amount);
        params.put("payoutFor", "2");
        params.put("stcpayNumber", etStcPayout.getText().toString().trim());

        HomeUtil.addDefaultParams(params);

        Call<JsonObject> call=apiInterface.requestPayout(params);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                Log.d("promoresponse",response.body().toString());
                try{
                    JSONObject jObj = new JSONObject(response.body().toString());
                    displyErrorDialog(jObj.getString("message"));
                }catch (Exception e){
                    Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
                pdLoading.setVisibility(View.GONE);
                btnSubmit.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
                Log.d("promoresponse",t.getMessage());
                pdLoading.setVisibility(View.GONE);
                btnSubmit.setVisibility(View.VISIBLE);
                dismiss();
            }
        });
    }

    private void setupFullHeight(BottomSheetDialog bottomSheetDialog) {
      /*  FrameLayout bottomSheet = (FrameLayout) bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        BottomSheetBehavior behavior = BottomSheetBehavior.from(bottomSheet);
        ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();

        int windowHeight = getWindowHeight();
        if (layoutParams != null) {
            layoutParams.height = windowHeight;
        }
        bottomSheet.setLayoutParams(layoutParams);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);

*/
        FrameLayout bottomSheet = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);
            ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT;
            bottomSheet.setLayoutParams(layoutParams);
            behavior.setPeekHeight(BottomSheetBehavior.PEEK_HEIGHT_AUTO);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }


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
                FrameLayout bottomSheet = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                bottomSheet.setBackgroundResource(android.R.color.transparent);
                setupFullHeight(bottomSheetDialog);
            }
        });
        return  dialog;

    }

    public void displyErrorDialog(String msg) {
        final Dialog dialog = new Dialog(mContext);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_issue);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView tvHeading = dialog.findViewById(R.id.txtHeading11);
        TextView tvMsg = dialog.findViewById(R.id.tvMsg11);
        TextView btnOk = dialog.findViewById(R.id.btnOk);
        TextView btnSendinvite = dialog.findViewById(R.id.btnSendinvite);
        tvMsg.setText(msg);
        btnSendinvite.setVisibility(View.GONE);

        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                dialog.dismiss();
                Intent in = new Intent(mContext, PayoutHistoryActivity.class);
                startActivity(in);
                activity.finish();
            }
        });

        // Adjust dialog window size
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        Window window = dialog.getWindow();
        layoutParams.copyFrom(window.getAttributes());
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        // Set height to wrap content (adjust this as needed)
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        window.setAttributes(layoutParams);
        dialog.show();
    }

}