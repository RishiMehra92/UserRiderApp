package com.inride.client.presentation.wallet;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.webkit.CookieSyncManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.presentation.wallet.WalletBalanceActivityNew;


public class WebViewAddCArdActivity extends BaseActivity {

    private WebView webView;
    private TextView textViewTitle;
    private ImageView imageViewBack;
    boolean cancelTransaction = false;
    private ProgressBar progressBar;
    private final String HYPERPAY_SUCCESS_URL = "/hyperpay/paymentUpdate";
    @Override
    protected void onResume() {
        super.onResume();
      //  HomeActivity.checkForAccessTokenChange(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet_recharge_webview);
        textViewTitle =  findViewById(R.id.textViewTitle);
        imageViewBack =  findViewById(R.id.imageViewBack);
        imageViewBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        progressBar = (ProgressBar) findViewById(R.id.progressBar);
        progressBar.setVisibility(View.GONE);
        Intent in = getIntent();
        String url = in.getStringExtra("URL");
        String title = in.getStringExtra("title");
        textViewTitle.setText(title);
        initWebView(url);
    }
    private void initWebView(String url){
        CookieSyncManager.createInstance(this).sync();
        webView = (WebView) findViewById(R.id.webview);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setSupportMultipleWindows(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webView.setWebViewClient(new MyAppWebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        loadHTMLContent(url);
    }
    public void loadHTMLContent(String data) {
        final String mimeType = "text/html";
        final String encoding = "UTF-8";
        webView.loadDataWithBaseURL("", data, mimeType, encoding, "");
    }
    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    @Override
    public void onBackPressed() {
        performBackPressed();
    }


    @Override
    protected void onDestroy() {
        // LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
        super.onDestroy();
        webView.clearCache(true);
        webView.clearHistory();
        webView.destroy();
    }

    class MyAppWebViewClient extends WebViewClient {

        @Override
        public void onLoadResource(WebView view, String url) {
            super.onLoadResource(view, url);
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            progressBar.setVisibility(View.VISIBLE);
            Log.e("onPageStarted urlk", "=" + url);
            urlRedirectionCallback(url);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (webView.getProgress() > 50) {
                progressBar.setVisibility(View.GONE);
            }
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return false;
        }


        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            Log.e("onReceivedError url", "== errorCode=" + errorCode + " description=" + description + " failingUrl=" + failingUrl);
            super.onReceivedError(view, errorCode, description, failingUrl);
        }

    }
    private void urlRedirectionCallback(String url){
        try {
            Log.e("url", "=" + url);

                if (url.contains(HYPERPAY_SUCCESS_URL)) {

                    Intent returnIntent = getIntent();
                    Map<String, List<String>> params = new HashMap<String, List<String>>();
                    String[] urlParts = url.split("\\?");
                    if (urlParts.length > 1) {
                        String query = urlParts[1];
                        for (String param : query.split("&")) {
                            String pair[] = param.split("=");
                            String key = URLDecoder.decode(pair[0], "UTF-8");
                            String value = "";
                            if (pair.length > 1) {
                                value = URLDecoder.decode(pair[1], "UTF-8");
                            }
                            List<String> values = params.get(key);
                            if (values == null) {
                                values = new ArrayList<>();
                                params.put(key, values);
                            }
                            values.add(value);
                        }
                    }
                    //returnIntent.putExtra("id", params.get("id").get(0));
                    //returnIntent.putExtra("paymentType", PaymentOption.HYPERPAY.getOrdinal());
                    //setResult(WalletAddMoneyState.SUCCESS.getOrdinal(), returnIntent);
                    Intent i = new Intent(WebViewAddCArdActivity.this, WalletBalanceActivityNew.class);
                    startActivity(i);
                    finish();
                }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
