package com.inride.client.RideIssueSupport.RideCancelIssue;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;

import com.inride.client.R;
import com.inride.client.RideHistory.RideSummaryModel._4;
 import com.inride.client.activity.BaseActivity;
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivityNew;
import com.inride.client.receiver.MyReceiver;

public class RideCancelIssueActivity extends BaseActivity {
    TextView textViewTitle,tvToolbarTitle;
    RecyclerView recyclerViewSupportFaq;
    ImageView imageViewBack;
    private SupportRideCancelSubAdapter supportRideCancelFaqItemsAdapter;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_cancel_issue);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        imageViewBack = findViewById(R.id.imageViewBack);
        textViewTitle = findViewById(R.id.textViewTitle);
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        recyclerViewSupportFaq = findViewById(R.id.recyclerViewSupportFaq);
        tvToolbarTitle.setText(getResources().getString(R.string.support_main_title));



        imageViewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        Intent in = getIntent();
        String IssueHeading = in.getStringExtra("Issue");
        String phone = in.getStringExtra("phone");
        String engagementID = in.getStringExtra("engagementID");
        String rideCancel = in.getStringExtra("rideCancel");
        String supportID = in.getStringExtra("supportID");
        String date = in.getStringExtra("date");
        String successResponse = in.getStringExtra("successResponse");





        Gson gson = new Gson();
        ArrayList<_4> listFromGson = gson.fromJson(successResponse,
                new TypeToken<ArrayList<_4>>() {}.getType());

        textViewTitle.setText(IssueHeading);
        recyclerViewSupportFaq.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSupportFaq.setItemAnimator(new DefaultItemAnimator());
        recyclerViewSupportFaq.setHasFixedSize(false);

         supportRideCancelFaqItemsAdapter = new SupportRideCancelSubAdapter(listFromGson,
                RideCancelIssueActivity.this, R.layout.list_item_support_faq,
                new SupportRideCancelSubAdapter.Callback() {
                    @Override
                    public void onClick(int position, _4 item) {
                        View container = null;

                        Intent in = new Intent(RideCancelIssueActivity.this, RideSuccessIssueSupportActivityNew.class);
                        in.putExtra("Issue",item.getItems().get(0).getText());
                        in.putExtra("description",item.getItems().get(0).getItems().get(0).getText());
                        in.putExtra("engagementID",engagementID);
                        in.putExtra("date",date);
                        in.putExtra("supportID", String.valueOf(item.getItems().get(0).getItems().get(0).getSupportId()));

                        startActivity(in);

                    }
                });

        recyclerViewSupportFaq.setAdapter(supportRideCancelFaqItemsAdapter);
    }


}