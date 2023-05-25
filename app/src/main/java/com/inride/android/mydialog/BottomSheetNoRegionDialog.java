package com.inride.android.mydialog;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import com.inride.android.R;
import com.inride.android.activity.HomeActivity;


public class BottomSheetNoRegionDialog extends BottomSheetDialogFragment   {

    Context mContext;
    Activity activity;
    public BottomSheetNoRegionDialog(Context mContext, Activity activity) {

        this.mContext = mContext;
        this.activity = activity;

    }


    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable
                                                      ViewGroup container, @Nullable Bundle savedInstanceState)
    {

        View v = inflater.inflate(R.layout.bottomsheet_no_region,
                                  container, false);
  
        ImageView imgBack = v.findViewById(R.id.imgBack);
        LinearLayout ll_mainDiag = v.findViewById(R.id.ll_mainDiag);
        Button btnConfirm = v.findViewById(R.id.btnConfirm);
        TextView tvUnformately = v.findViewById(R.id.tvUnformately);
        TextView tvRequest = v.findViewById(R.id.tvRequest);

        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                Intent i = new Intent(mContext, HomeActivity.class);
                startActivity(i);
                activity.finishAffinity();
            }
        });
        return v;
    }


    @NonNull @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        BottomSheetDialog dialog =
                new BottomSheetDialog(getActivity());

        dialog.setContentView(R.layout.bottomsheet_no_region);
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