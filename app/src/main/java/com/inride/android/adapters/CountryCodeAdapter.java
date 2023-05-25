package com.inride.android.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.inride.android.R;
import com.inride.android.activity.SplashScreenActivity;
import com.inride.android.common.Preferences;
import com.inride.android.picker.Country;
import com.inride.android.responseModel.changelangugage.LocaleSet;

import java.util.ArrayList;


public class CountryCodeAdapter extends RecyclerView.Adapter<CountryCodeAdapter.MyViewHolder>{

	private Context context;
    private LayoutInflater layoutInflater;
    private Country[]  locales;

    public CountryCodeAdapter(Context context, Country[] locales ) {
    	this.context = context;
        layoutInflater = LayoutInflater.from(context);
        this.locales = locales;
    }



    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View convertView = layoutInflater.inflate(R.layout.adapter_country,parent,false);
        return new MyViewHolder(convertView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        holder.textView.setText(locales[position].getName());
        holder.tvCountryCode.setText(locales[position].getDialCode());
        holder.imgFlag.setBackground(context.getDrawable(locales[position].getFlag()));


        holder.llMaster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

    }

    @Override
    public int getItemCount() {
        return locales ==null?0: locales.length;
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {

        private TextView textView;
        private TextView tvCountryCode;
        ImageView imgFlag;
        LinearLayout llMaster;

        public MyViewHolder(final View itemView) {
            super(itemView);
			textView = (TextView) itemView.findViewById(R.id.textView);
            tvCountryCode = (TextView) itemView.findViewById(R.id.tvCountryCode);
            imgFlag = itemView.findViewById(R.id.imgFlag);
            llMaster = itemView.findViewById(R.id.llMaster);
        }
    }



}
