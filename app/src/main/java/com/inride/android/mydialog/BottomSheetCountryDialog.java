package com.inride.android.mydialog;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.inride.android.R;
import com.inride.android.activity.HomeActivity;
import com.inride.android.adapters.CountryCodeAdapter;
import com.inride.android.picker.CountryPickerModelList;


public class BottomSheetCountryDialog extends BottomSheetDialogFragment   {

    Context mContext;
    Activity activity;
    CountryCodeAdapter countryCodeAdapter;
    public BottomSheetCountryDialog(Context mContext, Activity activity) {

        this.mContext = mContext;
        this.activity = activity;

    }


    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable
                                                      ViewGroup container, @Nullable Bundle savedInstanceState)
    {

        View v = inflater.inflate(R.layout.layout_select_country,
                                  container, false);
  
        ImageView imgBack = v.findViewById(R.id.imgBack);
        EditText etCountryCode = v.findViewById(R.id.etCountryCode);
        RecyclerView recyclerCountry = v.findViewById(R.id.recyclerCountry);
        recyclerCountry.setLayoutManager(new LinearLayoutManager(getActivity()));

        countryCodeAdapter = new CountryCodeAdapter(mContext, CountryPickerModelList.COUNTRIES);
        recyclerCountry.setAdapter(countryCodeAdapter);


        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        return v;
    }


    @NonNull @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        BottomSheetDialog dialog =
                new BottomSheetDialog(getActivity());

        dialog.setContentView(R.layout.layout_select_country);
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialog) {
                BottomSheetDialog d = (BottomSheetDialog) dialog;

                FrameLayout bottomSheet = (FrameLayout) d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        return dialog;
    }




}