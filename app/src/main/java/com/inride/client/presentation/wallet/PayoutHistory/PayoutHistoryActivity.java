package com.inride.client.presentation.wallet.PayoutHistory;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.util.Utils;
 import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.interfaces.Internetchange;
import com.inride.client.presentation.wallet.WalletTransactionActivityNew;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PayoutHistoryActivity extends BaseActivity implements Internetchange {

    private static final String TAG = WalletTransactionActivityNew.class.getSimpleName();
    Context mContext = this;
    RecyclerView recyclerView;
    LinearLayout textViewNoItems;
    TextView txt_heading  ;
    RelativeLayout rr_back,relSearching;
    View toolbar_shedow;
    ArrayList<PayloutListResponse.Datum> payoutListing = new ArrayList<>();
    int totalRides = 0;
    PayoutHistoryAdapter payoutHistoryAdapter;
    public int   pageSize = 1;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        mReciever = new MyReceiver(this);
        broadcastIntent();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_wallet_transaction);
      /*  ActionBar actionBar = getSupportActionBar();
        actionBar.hide();*/

        textViewNoItems = findViewById(R.id.textViewNoItems);
        recyclerView = findViewById(R.id.recyclerView);

        txt_heading = findViewById(R.id.tvToolbarTitle);
        rr_back = findViewById(R.id.rr_backView);
        relSearching = findViewById(R.id.relSearching);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setLayoutManager(layoutManager);
/*
        transAadapter = new WalletTransAadapter(this, this);
        recyclerView.setAdapter(transAadapter);
*/
        txt_heading.setText(getString(R.string.withdrawl_history));
        rr_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        if(payoutListing == null){
            payoutListing = new ArrayList<>();
        }
        payoutListing.clear();
        totalRides = 0;
        payoutHistoryAdapter = new PayoutHistoryAdapter(mContext, payoutListing,
                new PayoutHistoryAdapter.Callback() {
                    @Override
                    public void onShowMoreClick() {
                        pageSize = pageSize + 1;
                        getPayoutList();
                    }
                },totalRides);
        recyclerView.setAdapter(payoutHistoryAdapter);
        getPayoutList();
    }
    @Override
    public void onInternetStateChange(Boolean status) {
        if (status){
            getPayoutList();
        }
        else {
            relSearching.setVisibility(View.VISIBLE);
        }
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
    public void updateListData() {
        if(pageSize == 1 && payoutListing.size() == 0){
            textViewNoItems.setVisibility(View.VISIBLE);
        } else{
            textViewNoItems.setVisibility(View.GONE);
        }
    }
    private void getPayoutList() {
        try {
            if (MyApplication.getInstance().isOnline()) {
                relSearching.setVisibility(View.VISIBLE);
                HashMap<String, String> params = new HashMap<String, String>();
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                params.put("par_page_limit",""+10);
                params.put("page",""+pageSize);
                params.put("payoutFor", "2");
                new HomeUtil().putDefaultParams(params);
                Log.i("callDriverProfile-Prams", "" + new JSONObject(params));
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<PayloutListResponse> resultCall = apiInterface.payoutListing(params);
                resultCall.enqueue(new Callback<PayloutListResponse>() {
                    @Override
                    public void onResponse(Call<PayloutListResponse> call, Response<PayloutListResponse> response) {
                        try {
                            relSearching.setVisibility(View.GONE);
                            if (200 == response.body().getFlag()) {
                                try{
                                    Gson gson = new Gson();
                                    String jsonString  = gson.toJson(response.body());
                                    JSONObject jObj;
                                    payoutListing = (ArrayList<PayloutListResponse.Datum>) response.body().getData().getData();
                                    totalRides = response.body().getData().getData().size();
                                    payoutHistoryAdapter.notifyList(totalRides,payoutListing);
                                    updateListData();
                                }catch (Exception e){
                                    e.printStackTrace();
                                    updateListData();
                                }
                            }
                            else if (ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() == response.body().getFlag() ||
                                    ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() == response.body().getFlag()) {
                                Utils.logoutUser(mContext, PayoutHistoryActivity.this);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            updateListData();
                        }
                    }
                    @Override
                    public void onFailure(Call<PayloutListResponse> call, Throwable t) {
                        t.printStackTrace();
                        updateListData();
                        relSearching.setVisibility(View.GONE);
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            relSearching.setVisibility(View.GONE);
        }
    }

}
