package com.inride.client.common;

import android.app.Dialog;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.imageview.ShapeableImageView;
import com.inride.client.Models.regionfare.Region;
import com.inride.client.Models.regionfare.RegionDetail;
import com.inride.client.R;
import com.inride.client.adapters.MenuListAdapter;
import com.inride.client.adapters.RegionFareAdapter;
import com.squareup.picasso.MemoryPolicy;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;

public class MyBottomSheetDialog extends BottomSheetDialogFragment {



    public static MyBottomSheetDialog newInstance(Region mRegion,Boolean isHourly) {
        MyBottomSheetDialog fragment = new MyBottomSheetDialog();
        Bundle args = new Bundle();
        args.putSerializable("region", mRegion);
        args.putBoolean("isHourly", isHourly);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Region region = (Region) getArguments().getSerializable("region");
        Boolean isHourly = getArguments().getBoolean("isHourly",false);

        if (region != null) {
            TextView tvRegionName = view.findViewById(R.id.tvRegionName);
            TextView tvRegionDesc = view.findViewById(R.id.tvRegionDesc);
            TextView tvPopupTop = view.findViewById(R.id.tvPopupTop);
            TextView tvPopupBottom = view.findViewById(R.id.tvPopupBottom);
            ShapeableImageView imgRegion = view.findViewById(R.id.imgRegion);
            RecyclerView recyclerRegion = view.findViewById(R.id.recyclerRegion);
            tvRegionDesc.setText(region.getRegion_desc());
            tvRegionName.setText(region.getRegionName());
            LinearLayoutManager mLayoutManager5 = new LinearLayoutManager(getActivity());
            recyclerRegion.setLayoutManager(mLayoutManager5);

            ArrayList<RegionDetail> mRegionDetail = new ArrayList<>();

            if(isHourly){
                tvPopupTop.setText(region.getPopup_heading_top_houry());
                tvPopupBottom.setText(region.getPopup_heading_buttom());

                if(region.getRegion_detail() != null && region.getRegion_detail().size()>0){
                    for (int i=0;i<region.getRegion_detail().size();i++){
                        if(region.getRegion_detail().get(i).getType() == 2){
                            mRegionDetail.add(region.getRegion_detail().get(i));
                        }
                    }
                }

            }else{
                tvPopupTop.setText(region.getPopup_heading_top());
                tvPopupBottom.setText(region.getPopup_heading_buttom_houry());

                if(region.getRegion_detail() != null && region.getRegion_detail().size()>0){
                    for (int i=0;i<region.getRegion_detail().size();i++){
                        if(region.getRegion_detail().get(i).getType() == 1){
                            mRegionDetail.add(region.getRegion_detail().get(i));
                        }
                    }
                }

            }

            RegionFareAdapter regionFareAdapter = new RegionFareAdapter(getContext(),mRegionDetail);
            recyclerRegion.setAdapter(regionFareAdapter);

            if(isHourly){
                if(region.getImage_houry() != null){
                    Picasso.get()
                            .load(region.getImage_detail_banner_hourly())
                            .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                            .networkPolicy(NetworkPolicy.NO_CACHE, NetworkPolicy.NO_STORE)
                            .into(imgRegion);
                }
            }else{
                if(region.getImage_detail_banner() != null){
                    Picasso.get()
                            .load(region.getImage_detail_banner())
                            .memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                            .networkPolicy(NetworkPolicy.NO_CACHE, NetworkPolicy.NO_STORE)
                            .into(imgRegion);
                }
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

    @Override
    public int getTheme() {
        return R.style.MyBottomSheetDialogTheme;
    }
}
