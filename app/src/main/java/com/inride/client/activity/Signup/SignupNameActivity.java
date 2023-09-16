package com.inride.client.activity.Signup;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.inride.client.R;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.BaseActivity;

public class SignupNameActivity extends BaseActivity {
    TextInputEditText etName;
    RelativeLayout rr_backView;
    Context mContext = this;
    TextView tvToolbarTitle;
    TextView btnContinue;
    RelativeLayout relName;
    ImageView imgCross;
    Spinner spinnerGender;
    RelativeLayout rlGender;
    private int selectedGenderPosition = 0;
    String phoneNumber = "";
    String countryCode = "";
    FirebaseAnalytics analytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_signup_name);
        init();
        analytics  = FirebaseAnalytics.getInstance(this);
    }

    private void init(){
        relName =   findViewById(R.id.relName);
        imgCross =   findViewById(R.id.imgCross);
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.enter_your_info));
        etName = findViewById(R.id.etName);
        etName.requestFocus();
        btnContinue =  findViewById(R.id.btnContinue);
        spinnerGender = findViewById(R.id.spinnerGender);
        rlGender =   findViewById(R.id.rlGender);
        rr_backView = findViewById(R.id.rr_backView);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        phoneNumber = getIntent().getStringExtra("phoneNumber");
        countryCode = getIntent().getStringExtra("countryCode");

        ArrayList<Gender> genders = new ArrayList<>();
        genders.add(new Gender(0, getString(R.string.select_gender)));
        genders.add(new Gender(1, getString(R.string.male)));
        genders.add(new Gender(2, getString(R.string.female)));
        genders.add(new Gender(3, getString(R.string.prefer_not_say)));
        ArrayAdapter<Gender> adapter = new GenderDropdownAdapter(this, R.layout.simple_spinner, genders, selectedGenderPosition);
        spinnerGender.setAdapter(adapter);
        spinnerGender.setSelection(selectedGenderPosition,true);
        adapter.notifyDataSetChanged();

        spinnerGender.setOnTouchListener(new View.OnTouchListener(){

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                rlGender.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );

                return false;
            }

        });
        spinnerGender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedGenderPosition = i;
                rlGender.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });


        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                etName.setText("");
            }
        });
        etName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.toString().equals("")){
                    imgCross.setVisibility(View.GONE);
                }else{
                    imgCross.setVisibility(View.VISIBLE);
                    relName.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
                }
            }
        });

        etName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    imgCross.setVisibility(View.VISIBLE);
                    // code to execute when EditText loses focus
                    relName.setBackgroundDrawable(ContextCompat.getDrawable(SignupNameActivity.this, R.drawable.bg_edittext_border_color) );
                    rlGender.setBackgroundDrawable(ContextCompat.getDrawable(SignupNameActivity.this, R.drawable.bg_menu_item_color_f7_r) );
                }else {
                    imgCross.setVisibility(View.GONE);
                    relName.setBackgroundDrawable(ContextCompat.getDrawable(SignupNameActivity.this, R.drawable.bg_menu_item_color_f7_r) );

                }
            }
        });

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {

                    String first = etName.getText().toString().trim();
                    if( TextUtils.isEmpty(first)){
                        relName.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                        return;
                    }
                    if( spinnerGender.getSelectedItemPosition() == 0){
                        rlGender.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                        return;
                    }

                    Utils.hideSoftKeyboard(SignupNameActivity.this, etName);
                    Intent i = new Intent(mContext,SignupEmailActivity.class);
                    i.putExtra("fullname",etName.getText().toString().trim());
                    i.putExtra("phoneNumber",phoneNumber);
                    i.putExtra("countryCode",countryCode);
                    i.putExtra("gender",String.valueOf(((Gender)spinnerGender.getSelectedItem()).getType()));

                    startActivity(i);


                    Bundle bundle =  new Bundle();
                    bundle.putString("screen","SignupName Screen");
                    bundle.putString("event","Next Click");
                    analytics.logEvent("Customer_registration_step2",bundle);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

    }


    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        rlGender.setBackgroundDrawable(ContextCompat.getDrawable(SignupNameActivity.this, R.drawable.bg_menu_item_color_f7_r) );

        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View view = getCurrentFocus();
            if (view != null && view instanceof EditText) {
                Rect r = new Rect();
                view.getGlobalVisibleRect(r);
                int rawX = (int)ev.getRawX();
                int rawY = (int)ev.getRawY();
                if (!r.contains(rawX, rawY)) {
                    view.clearFocus();
                    hideKeyboard(view);
                }
            }

        }



        return super.dispatchTouchEvent(ev);
    }
    public void hideKeyboard(View view) {
        InputMethodManager inputMethodManager =(InputMethodManager)getSystemService(Activity.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}