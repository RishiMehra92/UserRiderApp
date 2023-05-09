package com.inride.android.Promotion;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.squareup.picasso.Picasso;

import com.inride.android.R;
import com.inride.android.Utils.DateOperations;
import com.inride.android.activity.BaseActivity;

public class PromotionDescriptionActivity extends BaseActivity {
    ImageView imgCoupon;
    TextView tvTitle;
    TextView tvDescription;
    TextView tvMaxPromo,tvOfferExpireDate,tvRideLeft,tvRideArea;
    private Context mContext = this;
    RelativeLayout rr_backView;
    RelativeLayout relMaster;
    TextView lblRideArea,lblRideLeft,lblExpiryDate,lblMaxPromo,btnOk;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_promo_click_detail);

        Intent in = getIntent();
        String title = in.getStringExtra("title");
        String description = in.getStringExtra("description");
        String promoImage = in.getStringExtra("promoImage");
        String expiryDate = in.getStringExtra("expiryDate");
        int discountMax = in.getIntExtra("discountMax",0);
        String usedPromo = in.getStringExtra("usedPromo");
        String rideArea = in.getStringExtra("rideArea");
        String bg_color = in.getStringExtra("bg_color");
        String font_color = in.getStringExtra("font_color");
        int perUserLimit = in.getIntExtra("perUserLimit",0);
        init() ;

        if (!promoImage.equalsIgnoreCase("")){
            Picasso.get()
                    .load(promoImage)
                    .error(R.drawable.ic_driver)
                    .placeholder(R.drawable.ic_driver)
                    .into(imgCoupon);
        }
        tvTitle.setText(title);
        tvDescription.setText(description);
        tvOfferExpireDate.setText(DateOperations.parseExpiryDateChange(expiryDate));
        tvMaxPromo.setText(""+discountMax);
        tvRideArea.setText(""+rideArea);
        tvRideLeft.setText(usedPromo+"/"+perUserLimit);

        relMaster.setBackgroundColor(Color.parseColor(bg_color));
        tvTitle.setTextColor(Color.parseColor(font_color));
        tvDescription.setTextColor(Color.parseColor(font_color));
        tvOfferExpireDate.setTextColor(Color.parseColor(font_color));
        tvMaxPromo.setTextColor(Color.parseColor(font_color));
        tvRideArea.setTextColor(Color.parseColor(font_color));
        tvRideLeft.setTextColor(Color.parseColor(font_color));
        lblMaxPromo.setTextColor(Color.parseColor(font_color));
        lblExpiryDate.setTextColor(Color.parseColor(font_color));
        lblRideLeft.setTextColor(Color.parseColor(font_color));
        lblRideArea.setTextColor(Color.parseColor(font_color));
        lblRideArea.setTextColor(Color.parseColor(font_color));
        setGradientColors(Color.parseColor(font_color));

    }

    public void setGradientColors(int bottomColor) {
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]
                {bottomColor, bottomColor});
        gradient.setShape(GradientDrawable.RECTANGLE);
        gradient.setCornerRadius(80.f);
        btnOk.setBackgroundDrawable(gradient);
    }


    private void init(){

        relMaster = findViewById(R.id.relMaster);
        imgCoupon = findViewById(R.id.imgCoupon);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvMaxPromo = findViewById(R.id.tvMaxPromo);
        tvOfferExpireDate = findViewById(R.id.tvOfferExpireDate);
        tvRideLeft = findViewById(R.id.tvRideLeft);
        tvRideArea = findViewById(R.id.tvRideArea);
        rr_backView = findViewById(R.id.rr_backView);
        lblRideArea = findViewById(R.id.lblRideArea);
        lblRideLeft = findViewById(R.id.lblRideLeft);
        lblExpiryDate = findViewById(R.id.lblExpiryDate);
        lblMaxPromo = findViewById(R.id.lblMaxPromo);
        btnOk = findViewById(R.id.btnOk);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });



        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }
}