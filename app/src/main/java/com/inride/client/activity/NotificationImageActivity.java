package com.inride.client.activity;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;

import com.inride.client.R;
import com.squareup.picasso.Picasso;

public class NotificationImageActivity extends BaseActivity   {

    Context mContext = this;
     ImageView imgImage;
    String imageUrl = "";
    String title = "";
    String desc = "";
    TextView tvTitle;
    TextView tvDesc;

    private RelativeLayout rr_backView;
    TextView tvToolbarTitle;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_image);
        imageUrl = getIntent().getStringExtra("imageUrl");

        title = getIntent().getStringExtra("title");
        desc = getIntent().getStringExtra("desc");

        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.notifications));
        imgImage = findViewById(R.id.imgImage);
        tvTitle = findViewById(R.id.tvTitle);
        tvDesc = findViewById(R.id.tvDesc);
        tvTitle.setText(title);
        tvDesc.setText(desc);
        rr_backView = findViewById(R.id.rr_backView);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        if(imageUrl != null && !imageUrl.equalsIgnoreCase("")){
            imgImage.setVisibility(View.VISIBLE);
            Picasso.get()
                    .load(imageUrl)
                    .into(imgImage);
        }else{
            imgImage.setVisibility(View.GONE);
        }
    }

}
