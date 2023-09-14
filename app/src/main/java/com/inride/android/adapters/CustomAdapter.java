package com.inride.android.adapters;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.inride.android.R;
import com.inride.android.activity.SelectCountryActivity;
import com.inride.android.common.Preferences;
import com.mukesh.countrypicker.Country;
//import com.inride.android.picker.Country;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.ViewHolder> {

    List <Country>    listArrayList;
    SelectCountryActivity selectCountryActivity;

    public CustomAdapter(   List <Country>    listArrayList, SelectCountryActivity selectCountryActivity) {
        this.listArrayList = listArrayList;
        this.selectCountryActivity = selectCountryActivity;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_country_layout, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
       holder.editTextCountry.setText(listArrayList.get(position).getName());
       holder.iv_countryCode.setText(listArrayList.get(position).getDialCode());
        holder.iv_flag.setImageResource(listArrayList.get(position).getFlag());
        holder.rlCountry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Bitmap bm = BitmapFactory.decodeResource(getResources(), ivFlag.);
                Bitmap bm=((BitmapDrawable)holder.iv_flag.getDrawable()).getBitmap();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                byte[] b = baos.toByteArray();
                String img_flag = Base64.encodeToString(b, Base64.DEFAULT);
                Preferences.save(view.getContext(), Preferences.COUNTRY_FLAG,img_flag);
                Preferences.save(view.getContext(), Preferences.COUNTRY_CODE,listArrayList.get(position).getDialCode());
                Intent resultIntent = new Intent();
                resultIntent.putExtra("countryCode", listArrayList.get(position).getDialCode().toString());
                resultIntent.putExtra("flag", listArrayList.get(position).getFlag());
                selectCountryActivity.setResult(100, resultIntent);
                selectCountryActivity.finish();

            }
        });
    }

    @Override
    public int getItemCount() {
        return listArrayList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView editTextCountry;
        ImageView iv_flag;
        TextView iv_countryCode;
        RelativeLayout rlCountry;

        ViewHolder(View itemView) {
            super(itemView);

            editTextCountry = (TextView) itemView.findViewById(R.id.editTextCountry);
            iv_flag = (ImageView) itemView.findViewById(R.id.iv_flag);
            iv_countryCode = (TextView) itemView.findViewById(R.id.iv_countryCode);
            rlCountry = (RelativeLayout) itemView.findViewById(R.id.rlCountry);


        }
    }

    public void filterList(List <Country> listArrayList) {
         this.listArrayList = listArrayList;
        notifyDataSetChanged();
    }
}
