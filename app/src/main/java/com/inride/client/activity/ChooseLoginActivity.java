package com.inride.client.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.TextView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.retrofit.ApiResponseFlags;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.Login.LoginMobileActivity;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ChooseLoginActivity extends BaseActivity {

    private TextView btnMobileNumber;
    TextView termsofUse;
    String url = "http://www.bee-ride.com/";
    Context mContext = this;
    CircleImageView image_setup;
    ShimmerFrameLayout shimmerImage;
    TextView tvComfort,tvSTerms;
    TextView tvSetUpProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_choose_login);
        MyApplication.getInstance().setmActivity(ChooseLoginActivity.this);

        tvComfort = findViewById(R.id.tvComfort);
        tvSTerms = findViewById(R.id.tvSTerms);
        tvSetUpProfile = findViewById(R.id.tvSetUpProfile);
        btnMobileNumber = findViewById(R.id.btnMobileNumber);
        shimmerImage =   findViewById(R.id.shimmerImage);
        shimmerImage.startShimmer();
        termsofUse=findViewById(R.id.terms_of_use);
        image_setup=findViewById(R.id.image_setup);
        termsofUse.setPaintFlags(termsofUse.getPaintFlags() |   Paint.UNDERLINE_TEXT_FLAG);
        btnMobileNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ChooseLoginActivity.this, LoginMobileActivity.class);
                startActivity(i);
            }
        });


        String tt = "If you are creating a new account, accept Terms & Conditions and  Privacy Policy will apply.";
        tvSTerms.setText(addClickablePartTextViewResizable(tt,"Terms & Conditions"));

        tvSTerms.setClickable(true);
        tvSTerms.setMovementMethod(LinkMovementMethod.getInstance());


        Picasso.get()
                .load(R.color.grey_light_text)
                .error(R.color.grey_light_text)
                .into(image_setup);

        callDynamicImage();

        //    tvSTerms.setText(Html.fromHtml(getString(R.string.msg)));



    }

    private SpannableStringBuilder addClickablePartTextViewResizable(final String str, final String spanableText) {
        SpannableStringBuilder ssb = new SpannableStringBuilder(str);
        if (str.contains(spanableText)) {
            ssb.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent i = new Intent(ChooseLoginActivity.this, TermaConditionActivity.class);
                    startActivity(i);
                }
            }, 42, 60, 0);

            ssb.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent i = new Intent(ChooseLoginActivity.this, TermaConditionActivity.class);
                    startActivity(i);
                }
            }, 66, 80, 0);


            ssb.setSpan(new ForegroundColorSpan(context.getResources().getColor(R.color.colorAccent)),
                    str.indexOf(spanableText), str.indexOf(spanableText) + spanableText.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ssb;
    }



    private int getWindowHeight() {
        // Calculate window height for fullscreen use
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((Activity) getApplicationContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;
    }



    public void callDynamicImage( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lang =Preferences.get(mContext, Preferences.KEY_LANGUAGE);

                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<JsonObject> resultCall = apiInterface.getOperatingSetting(lang);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        shimmerImage.setVisibility(View.GONE);
                        try{
                            JSONObject jObj = new JSONObject(response.body().toString());
                            Gson gson = new Gson();
                            String successResponse = gson.toJson(response.body());


                            if(jObj.getInt("flag") == 143){
                                JSONObject mData = jObj.getJSONObject("data");
                                if(mData.has("operatorData")) {
                                    JSONObject mDataoperatorData = mData.getJSONObject("operatorData");
                                }
                                if(mData.has("operatorParam")) {
                                    JSONObject mDataOperatorParam = mData.getJSONObject("operatorParam");
                                    Picasso.get()
                                            .load(mDataOperatorParam.getString("param_value"))
                                            .error(R.color.grey_light_text)
                                            .placeholder(R.color.grey_light_text)
                                            .into(image_setup);
                                    tvComfort.setText(mDataOperatorParam.getString("comments"));
                                    tvSetUpProfile.setText(mDataOperatorParam.getString("label"));
                                }else{
                                    Picasso.get()
                                            .load(R.color.grey_light_text)
                                            .error(R.color.grey_light_text)
                                            .into(image_setup);
                                }
                            }else  if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.Utils.Utils.logoutUser(mContext, ChooseLoginActivity.this);
                            }
                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        shimmerImage.setVisibility(View.GONE);
                        Picasso.get()
                                .load(R.color.grey_light_text)
                                .error(R.color.grey_light_text)
                                .into(image_setup);
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }
                    }
                });
            }
            catch (Exception e) {
                Picasso.get()
                        .load(R.color.grey_light_text)
                        .error(R.color.grey_light_text)
                        .into(image_setup);
                shimmerImage.setVisibility(View.GONE);
                e.printStackTrace();
            }
        } else
        {
            Picasso.get()
                    .load(R.color.grey_light_text)
                    .error(R.color.grey_light_text)
                    .into(image_setup);
            shimmerImage.setVisibility(View.GONE);
        }
    }





}