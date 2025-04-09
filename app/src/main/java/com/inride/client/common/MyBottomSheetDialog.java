package com.inride.client.common;

import android.app.Dialog;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.inride.client.Models.regionfare.Region;
import com.inride.client.R;
import com.squareup.picasso.Picasso;

public class MyBottomSheetDialog extends BottomSheetDialogFragment {



    public static MyBottomSheetDialog newInstance(Region mRegion) {
        MyBottomSheetDialog fragment = new MyBottomSheetDialog();
        Bundle args = new Bundle();
        args.putSerializable("region", mRegion);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Region region = (Region) getArguments().getSerializable("region");

        if (region != null) {
            ImageView imgRegion = view.findViewById(R.id.imgRegion);

            if(region.getBanner_image() != null){
                Picasso.get()
                        .load(region.getBanner_image())
                        .into(imgRegion);
            }
        }
    }



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_region_detail, container, false);
    }


    @Override
    public void onStart() {
        super.onStart();

        Dialog dialog = getDialog();
        if (dialog != null) {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                int desiredHeight = (int) (getScreenHeight() * 0.9);

                // Set height of bottom sheet
                bottomSheet.getLayoutParams().height = desiredHeight;
                bottomSheet.requestLayout();

                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setPeekHeight(desiredHeight, true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        }
    }

    private int getScreenHeight() {
        return Resources.getSystem().getDisplayMetrics().heightPixels;
    }
}
