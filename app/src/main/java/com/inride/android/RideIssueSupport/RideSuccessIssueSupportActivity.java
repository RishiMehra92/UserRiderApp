package com.inride.android.RideIssueSupport;

import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

import com.inride.android.Account.AccountActivity;
import com.inride.android.HomeUtil;
import com.inride.android.Models.SettleUserDebt;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.BaseActivity;
import com.inride.android.activity.RatingScreenActivity;
import com.inride.android.common.Preferences;
import com.inride.android.common.Utils;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RideSuccessIssueSupportActivity extends BaseActivity {
    TextView  textViewSubtitle;
    TextView  textViewDescription;
    TextView  textViewRSOtherError;
    TextView  buttonSubmit;
    EditText editTextMessage;
    RelativeLayout relativeLayoutCallDriver;
    Context mContext = this;
    private ApiInterface apiInterface;
    LottieAnimationView pdLoading;
    RelativeLayout rr_backView;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;

    //NEwView
    TextView text_selectOlderRide;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.issue_resion_submit_view);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        textViewSubtitle = findViewById(R.id.textViewSubtitle);
        textViewDescription = findViewById(R.id.textViewDescription);
        textViewRSOtherError = findViewById(R.id.textViewRSOtherError);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        relativeLayoutCallDriver = findViewById(R.id.relativeLayoutCallDriver);
        rr_backView = findViewById(R.id.rr_backView);
        editTextMessage = findViewById(R.id.editTextMessage);
        textViewRSOtherError.setVisibility(View.GONE);

        //new view
        text_selectOlderRide = findViewById(R.id.text_selectOlderRide);

        Intent in = getIntent();
        String IssueHeading = in.getStringExtra("Issue");
        String subHeading = in.getStringExtra("description");
        String phone = in.getStringExtra("phone");
        String engagementID = in.getStringExtra("engagementID");
        String rideCancel = in.getStringExtra("rideCancel");
        String supportID = in.getStringExtra("supportID");
        String date = in.getStringExtra("date");
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        pdLoading = (LottieAnimationView)  findViewById(R.id.pdLoading);



        if ("Forgot an item".equalsIgnoreCase(IssueHeading)){
            editTextMessage.setVisibility(View.GONE);
            textViewRSOtherError.setVisibility(View.GONE);
            buttonSubmit.setVisibility(View.GONE);
            relativeLayoutCallDriver.setVisibility(View.VISIBLE);
        }
        else{
            editTextMessage.setVisibility(View.VISIBLE);
            textViewRSOtherError.setVisibility(View.VISIBLE);
            buttonSubmit.setVisibility(View.VISIBLE);
            relativeLayoutCallDriver.setVisibility(View.GONE);

        }
        tvToolbarTitle.setText(getString(R.string.how_can_help));
        textViewSubtitle.setText(IssueHeading);
        textViewDescription.setText(subHeading);
        relativeLayoutCallDriver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Utils.openCallIntent(RideSuccessIssueSupportActivity.this, phone);
            }
        });

        editTextMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) {
                    textViewRSOtherError.setVisibility(View.GONE);
                }
            }
        });

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String feedbackText = editTextMessage.getText().toString().trim();
                if (feedbackText.length() <= 0) {
                    textViewRSOtherError.setVisibility(View.VISIBLE);
                    textViewRSOtherError.setText(mContext.getResources().getString(R.string.star_please_fill_required_information));
                } else if (feedbackText.length() > 1000) {
                    textViewRSOtherError.setVisibility(View.VISIBLE);
                    textViewRSOtherError.setText(String.format(mContext.getResources()
                            .getString(R.string.support_feedback_lengthy_error_format), "1000"));
                } else {
                    textViewRSOtherError.setVisibility(View.GONE);
                    submitFeedback(feedbackText,IssueHeading,supportID,engagementID,date);
                }

            }
        });

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }

    private void submitFeedback(String feedbackText,String parentName,String supportId,String engagementId,String rideDate) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
                pdLoading.setVisibility(View.VISIBLE);
                HashMap<String,String> params = new HashMap<>();
                params.put("access_token", access_token);

                params.put("support_feedback_text", feedbackText);
                params.put("issue_title", parentName);
                params.put("support_id", ""+supportId);
                params.put("engagement_id", ""+engagementId);
                params.put("ride_date", rideDate);


                new HomeUtil().putDefaultParams(params);
                Log.i("ScheduledRide","getAllUpcomingRide : params : "+params);


                Call<SettleUserDebt> resultCall = apiInterface.generateSupportTicket(params);
                resultCall.enqueue(new Callback<SettleUserDebt>() {
                    @Override
                    public void onResponse(Call<SettleUserDebt> call, Response<SettleUserDebt> response) {
                        pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("OTPparams", "" + new JSONObject(params));
                        JSONObject jObj = null;
                        try {
                            jObj = new JSONObject(successResponse);
                            int flag = jObj.getInt("flag");

                            if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                editTextMessage.setText("");
                                dialoLogout();


                            } else  if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, RideSuccessIssueSupportActivity.this);
                            }
                            else if(flag== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                            else {
                                finish();
                                Toast.makeText(mContext, "Something went wrong", Toast.LENGTH_SHORT).show();
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                    @Override
                    public void onFailure(Call<SettleUserDebt> call, Throwable t) {
                        // pdLoading.setVisibility(View.GONE);
                      somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void dialoLogout() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_submit_issue);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));


        TextView btn_ok = dialog.findViewById(R.id.btn_ok);

        btn_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                finish();
                overridePendingTransition(R.anim.left_in, R.anim.left_out);
            }
        });

        dialog.show();
    }

}