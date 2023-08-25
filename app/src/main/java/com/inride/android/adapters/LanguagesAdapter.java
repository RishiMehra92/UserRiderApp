package com.inride.android.adapters;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;

import com.inride.android.Account.ChangeLanguageActivity;
import com.inride.android.Account.EditAccountActivity;
import com.inride.android.HomeUtil;
import com.inride.android.LocaleHelper;
import com.inride.android.Models.verifyOTP.VerifyOTPResponse;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.HomeActivity;
import com.inride.android.activity.Signup.Gender;
import com.inride.android.activity.Signup.SignupActivity;
import com.inride.android.activity.SplashScreenActivity;
import com.inride.android.common.Preferences;
import com.inride.android.responseModel.changelangugage.LocaleSet;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;
import com.inride.android.retrofit.Constants;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LanguagesAdapter extends RecyclerView.Adapter<LanguagesAdapter.MyViewHolder>{

	private Context context;
    private LayoutInflater layoutInflater;
    private ArrayList<LocaleSet> locales;

    public LanguagesAdapter(Context context,ArrayList<LocaleSet> locales ) {
    	this.context = context;
        layoutInflater = LayoutInflater.from(context);
        this.locales = locales;
    }



    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View convertView = layoutInflater.inflate(R.layout.adapter_language,parent,false);
        return new MyViewHolder(convertView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.textView.setText(locales.get(position).getName());
        if(Preferences.get(context,Preferences.KEY_LANGUAGE).equals(locales.get(position).getLocale())){
            holder.imgTick.setVisibility(View.VISIBLE);
        }else{
            holder.imgTick.setVisibility(View.GONE);
        }

        if(locales.get(position).getLocale().equals("en")){
            holder.imgFlag.setBackground(context.getResources().getDrawable(R.drawable.flag_english));
        }else{
            holder.imgFlag.setBackground(context.getResources().getDrawable(R.drawable.saudi_arabia));
        }


        holder.llMaster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((ChangeLanguageActivity)context).callChangeLanguage(locales.get(position).getLocale());

            }
        });

    }

    @Override
    public int getItemCount() {
        return locales ==null?0: locales.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {

        private TextView textView;
        ImageView imgTick,imgFlag;
        RelativeLayout llMaster;

        public MyViewHolder(final View itemView) {
            super(itemView);
			textView = (TextView) itemView.findViewById(R.id.textView);
            imgTick = itemView.findViewById(R.id.imgTick);
            imgFlag = itemView.findViewById(R.id.imgFlag);
            llMaster = itemView.findViewById(R.id.llMaster);
        }
    }






}
