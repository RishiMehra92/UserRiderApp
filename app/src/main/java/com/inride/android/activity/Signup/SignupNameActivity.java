package com.inride.android.activity.Signup;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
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
import com.inride.android.R;
import com.inride.android.Utils.Utils;
import com.inride.android.activity.BaseActivity;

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


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_signup_name);
        init();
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

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

    }



}