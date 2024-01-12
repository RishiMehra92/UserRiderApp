package com.inride.client.activity;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.client.R;
import com.inride.client.receiver.MyReceiver;

public class TermaConditionActivity extends BaseActivity {
    TextView txt_heading;
    RelativeLayout rr_back;
    RelativeLayout relSearching,rr_fullview;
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
    String url = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terma_condition);
        txt_heading = findViewById(R.id.tvToolbarTitle);
        rr_back = findViewById(R.id.rr_backView);

        relSearching = findViewById(R.id.relSearching);

        rr_fullview = findViewById(R.id.rr_fullview);


        String heading =  getIntent().getStringExtra("Heading");
        if (heading.equals("Terms")){
            txt_heading.setText(R.string.terms_conditions_new);
            url = "https://website.riyadhappdev.com/public/index.php/site/terms";
        }
        else {
            txt_heading.setText(R.string.privacy_policy_new);
            url = "https://website.riyadhappdev.com/public/index.php/privacy-policy.php";
        }



        rr_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        loadView();
    }

    private void loadView(){
        WebView webView;
        webView = (WebView)findViewById(R.id.webview);
        webView.getSettings().setJavaScriptEnabled(true);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setDomStorageEnabled(true);
        webView.loadUrl(url);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                webView.loadUrl("javascript:myFunction()");

                relSearching.setVisibility(View.GONE);
                rr_fullview.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);

            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                relSearching.setVisibility(View.VISIBLE);
                rr_fullview.setVisibility(View.VISIBLE);
                webView.setVisibility(View.GONE);
            }
        });
    }

}