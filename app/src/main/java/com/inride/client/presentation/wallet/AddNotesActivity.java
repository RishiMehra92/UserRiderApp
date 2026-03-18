package com.inride.client.presentation.wallet;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatTextView;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;

public class AddNotesActivity extends BaseActivity {
    RelativeLayout rr_backView;
    Context mContext = this;
    private ApiInterface apiInterface;

    TextView tvToolbarTitle,buttonRecharge;
    EditText editTextMessage;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }
    RelativeLayout rr_next;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.addd_note_layout);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.add_note));
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        buttonRecharge =  findViewById(R.id.buttonRecharge);
        editTextMessage =  findViewById(R.id.editTextMessage);
        rr_next =  findViewById(R.id.rr_next);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        editTextMessage.requestFocus();
        init();
        String myNote = getIntent().getStringExtra("getData");
        editTextMessage.setText(myNote);

    }

    private void init(){

        editTextMessage.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() >0){
                    rr_next.setClickable(true);
                    rr_next.setEnabled(true);
                    rr_next.setBackgroundResource(R.drawable.button_capsule);
                }else{
                    rr_next.setClickable(false);
                    rr_next.setEnabled(false);
                    rr_next.setBackgroundResource(R.drawable.button_light_capsule);
                }
            }
        });

        rr_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (editTextMessage.getText().toString().equalsIgnoreCase("")){
                    Toast.makeText(mContext, "Please add note", Toast.LENGTH_SHORT).show();
                }else{
                    Intent gfgResultAnalyze = new Intent();
                    gfgResultAnalyze.putExtra("result", editTextMessage.getText().toString());
                    setResult(101,gfgResultAnalyze);
                    finish();
                }
              
            }
        });

    }

    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }
    public   void hideKeyboard(Activity activity){
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        performBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

}
