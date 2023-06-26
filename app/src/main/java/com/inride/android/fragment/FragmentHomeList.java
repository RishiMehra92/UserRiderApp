package com.inride.android.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

import com.inride.android.Models.hometab.MessageEvent;
import com.inride.android.R;
import com.inride.android.adapters.HomeTabAdapter;
import com.inride.android.common.Utils;

public class FragmentHomeList extends Fragment {

    RecyclerView recyclerHomeList;
    String listType;
    String tabName;
    List<com.inride.android.Models.hometab.List> homePageList;
    HomeTabAdapter homeTabAdapter;

    public FragmentHomeList() {
//  An empty constructor for Android System to use, otherwise exception may occur.
    }

    public FragmentHomeList(List<com.inride.android.Models.hometab.List> homePageList, String tabName, String listType) {
        this.homePageList = homePageList;
        this.listType = listType;
        this.tabName = tabName;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_home_list, container, false);
        recyclerHomeList = rootView.findViewById(R.id.recyclerHomeList);
        RecyclerView.LayoutManager lm = new LinearLayoutManager(getContext());
        recyclerHomeList.setNestedScrollingEnabled(false);
        recyclerHomeList.setLayoutManager(lm);


        recyclerHomeList.setOnTouchListener((view, motionEvent) -> {
            Utils.hideKeyboard(getActivity());
            return false;
        });


        homeTabAdapter = new HomeTabAdapter(getActivity(),
                (ArrayList<com.inride.android.Models.hometab.List>) homePageList,tabName,listType);
        recyclerHomeList.setAdapter(homeTabAdapter);

        return rootView;

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(MessageEvent event) {
        //Log.e("ANSHULLL",event.getMessage());
        homeTabAdapter.setSelectedCursor(event.getMessage());
        homeTabAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }


        @Override
        public void onStop() {
            super.onStop();
            if (EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().unregister(this);
            }
        }

}
