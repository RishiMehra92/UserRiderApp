package com.inride.android.activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.android.R;
import com.inride.android.adapters.CustomAdapter;

import com.inride.android.picker.CountryPicker;
import com.inride.android.picker.OnCountryPickerListener;
import com.mukesh.countrypicker.Country;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class SelectCountryActivity extends BaseActivity  {
    TextView txt_heading;
    RelativeLayout rr_back;
    EditText editTextCountry;
    ImageView iv_cancel;

    RecyclerView recyclerView;

    ArrayList<List<com.inride.android.picker.Country>> country_List;

    //  ArrayList<String> names;


    TextView tvToolbarTitle;
    Context mContext = this;
    RelativeLayout rr_backView;
    CustomAdapter adapter;
    private CountryPicker countryPicker;
    List<Country> countries;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_country);




        editTextCountry = findViewById(R.id.editTextCountry);
        tvToolbarTitle =  findViewById(R.id.tvToolbarTitle);
        iv_cancel =  findViewById(R.id.iv_cancel);
        // tvToolbarTitle.setText(mContext.getString(R.string.saved_places));
        tvToolbarTitle.setText(getString(R.string.select_forur_a_country));
        rr_backView = findViewById(R.id.rr_backView);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


       /* countryPicker =
                new CountryPicker.Builder().with(this)
                        .build();


        country_List = new ArrayList<List<com.inride.android.picker.Country>>();
        country_List.add(countryPicker.getAllCountries());*/

        countries = Country.getAllCountries();

       /* names = new ArrayList<>();
        names.add("Bhopal");
        names.add("Indore");
        names.add("Mumbai");
        names.add("Pune");
        names.add("Jaipur");
        names.add("Lakhnow");
        names.add("Nagpur");
        names.add("Jabalpur");
        names.add("Bhopal");
        names.add("Indore");
        names.add("Mumbai");
        names.add("Pune");
        names.add("Jaipur");
        names.add("Lakhnow");
        names.add("Nagpur");
        names.add("Jabalpur");*/


        recyclerView = (RecyclerView) findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        //  adapter = new CustomAdapter(country_List.get(0),this);
        adapter = new CustomAdapter(countries,this);
        recyclerView.setAdapter(adapter);
        editTextCountry.requestFocus();
        iv_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editTextCountry.getText().clear();
                iv_cancel.setVisibility(View.GONE);
            }
        });

        editTextCountry.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                //after the change calling the method and passing the search input
                if (editable.length()>0){
                    iv_cancel.setVisibility(View.VISIBLE);
                }else{
                    iv_cancel.setVisibility(View.GONE);
                }
                filter(editable.toString());
            }
        });

    }

    private void filter(String text) {
        //new array list that will hold the filtered data
        //  ArrayList<String> filterdNames = new ArrayList<>();
        //looping through existing elements
        List <Country>    listArrayList = new ArrayList<>();
        for (int i = 0; i < countries.size(); i++) {
            if (countries.get(i).getName().toLowerCase().contains(text.toLowerCase())) {
                //adding the element to filtered list
                listArrayList.add(countries.get(i));

            }
        }

        //calling a method of the adapter class and passing the filtered list
        adapter.filterList(listArrayList);
    }

}