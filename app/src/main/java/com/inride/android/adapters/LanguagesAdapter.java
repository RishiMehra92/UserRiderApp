package com.inride.android.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import com.inride.android.R;
import com.inride.android.activity.SplashScreenActivity;
import com.inride.android.common.Preferences;
import com.inride.android.responseModel.changelangugage.LocaleSet;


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
                if (locales.get(position).getLocale().equals("ar")){
                    Preferences.save(context, Preferences.KEY_LANGUAGE, "ar");
                    Intent intent = new Intent(context, SplashScreenActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    context.startActivity(intent);
                }
                else if (locales.get(position).getLocale().equals("en")){
                    Preferences.save(context, Preferences.KEY_LANGUAGE, "en");
                    Intent intent = new Intent(context, SplashScreenActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    context.startActivity(intent);
                }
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
