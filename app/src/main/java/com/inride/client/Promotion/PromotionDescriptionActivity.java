package com.inride.client.Promotion;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.inride.client.Promotion.Pmodel.Cashbackey;
import com.squareup.picasso.Picasso;

import com.inride.client.R;
import com.inride.client.activity.BaseActivity;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PromotionDescriptionActivity extends BaseActivity {
    ImageView imgCoupon;
    TextView tvTitle;
    TextView tvDescription;
    TextView tvterms_cond;
    private Context mContext = this;
    RelativeLayout rr_backView;
    RelativeLayout relMaster;
    TextView  btnOk;

    ArrayList<Cashbackey> cashbackeyArrayList = new ArrayList<>();
    PromotionCashbackAdapter adapter;
    RecyclerView promotionRecycler;
    LinearLayout ll_promocashback;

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
        String cashbackList = in.getStringExtra("cashBackList");
        String terms_n_conds = in.getStringExtra("terms_n_conds");
        int perUserLimit = in.getIntExtra("perUserLimit",0);



        init() ;

        if (!cashbackList.equalsIgnoreCase("")) {
            ll_promocashback.setVisibility(View.VISIBLE);
            Gson gson = new Gson();
            Type type = new TypeToken<List<Cashbackey>>() {
            }.getType();
            cashbackeyArrayList = gson.fromJson(cashbackList, type);
            promotionRecycler.setHasFixedSize(true);
            promotionRecycler.setLayoutManager(new LinearLayoutManager(mContext));
            adapter = new PromotionCashbackAdapter(cashbackeyArrayList,mContext,font_color);
            promotionRecycler.setAdapter(adapter);
            promotionRecycler.setNestedScrollingEnabled(false);
            promotionRecycler.setNestedScrollingEnabled(false);


        }else{
            ll_promocashback.setVisibility(View.GONE);
        }



        if (!promoImage.equalsIgnoreCase("")){
            Picasso.get()
                    .load(promoImage)
                    .error(R.drawable.ic_driver)
                    .placeholder(R.drawable.ic_driver)
                    .into(imgCoupon);
        }
        tvTitle.setText(title);
        tvDescription.setText(description);
        tvterms_cond.setText(getString(R.string.t_c)+terms_n_conds);
        relMaster.setBackgroundColor(Color.parseColor(bg_color));
        ll_promocashback.setBackgroundColor(Color.parseColor(bg_color));
        tvTitle.setTextColor(Color.parseColor(font_color));
        tvDescription.setTextColor(Color.parseColor(font_color));
        tvterms_cond.setTextColor(Color.parseColor(font_color));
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

        promotionRecycler = findViewById(R.id.promotionRecycler);
        ll_promocashback = findViewById(R.id.ll_promocashback);
        relMaster = findViewById(R.id.relMaster);
        imgCoupon = findViewById(R.id.imgCoupon);
        tvterms_cond = findViewById(R.id.tvterms_cond);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        rr_backView = findViewById(R.id.rr_backView);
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