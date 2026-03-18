package com.inride.client.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.inride.client.HomeUtil;
import com.inride.client.Models.hometab.MessageEvent;
import com.inride.client.R;
import com.inride.client.adapters.HomeTabAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;

public class FragmentHomeList extends Fragment {

    RecyclerView recyclerHomeList;
    String listType;
    String tabName;
    List<com.inride.client.Models.hometab.List> homePageList;
    HomeTabAdapter homeTabAdapter;
    int typeId;

    public FragmentHomeList() {
//  An empty constructor for Android System to use, otherwise exception may occur.
    }

    public FragmentHomeList(List<com.inride.client.Models.hometab.List> homePageList, String tabName, String listType,int typeId) {
        this.homePageList = homePageList;
        this.listType = listType;
        this.tabName = tabName;
        this.typeId = typeId;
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


        if(typeId == 13 || typeId == 22){
            homePageList.clear();
            String metroJson = HomeUtil.loadMetroStation(getActivity());
            if(!metroJson.equalsIgnoreCase("")){
                try {

                    JSONArray jsonArray = new JSONArray(metroJson);
                    for (int i=0;i<jsonArray.length();i++){
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        com.inride.client.Models.hometab.List mList = new com.inride.client.Models.hometab.List();
                        mList.setBg_color(jsonObject.getInt("bg_color"));
                        if(Preferences.get(getActivity(),Preferences.KEY_LANGUAGE).equalsIgnoreCase("ar")){
                            mList.setAddressName(jsonObject.getString("address_name_ar"));
                            mList.setAddressDes(jsonObject.getString("address_des_ar"));
                        }else{
                            mList.setAddressName(jsonObject.getString("address_name"));
                            mList.setAddressDes(jsonObject.getString("address_des"));
                        }


                        mList.setLatitude(jsonObject.getDouble("latitude"));
                        mList.setLongitude(jsonObject.getDouble("longitude"));
                        Double lati = Double.parseDouble(Preferences.get(getActivity(),Preferences.KEY_LATITUDE));
                        Double longi = Double.parseDouble(Preferences.get(getActivity(),Preferences.KEY_LONGITUDE));
                        Float finalDistance = HomeUtil.calculateDistance(lati,longi,jsonObject.getDouble("latitude"),jsonObject.getDouble("longitude"));
                        mList.setDistanceBetweenInFlaot(finalDistance);
                        String formattedDistance = String.format("%.2f", finalDistance);
                        mList.setDistanceBetween(formattedDistance);

                        homePageList.add(mList);
                    }

                    Collections.sort(homePageList, Comparator.comparingDouble(l -> l.getDistanceBetweenInFlaot()));


                    homeTabAdapter = new HomeTabAdapter(getActivity(),
                            (ArrayList<com.inride.client.Models.hometab.List>) homePageList,tabName,listType,typeId);
                    recyclerHomeList.setAdapter(homeTabAdapter);
                }catch (Exception e){
                    e.printStackTrace();
                }

            }

        }else{
            homeTabAdapter = new HomeTabAdapter(getActivity(),
                    (ArrayList<com.inride.client.Models.hometab.List>) homePageList,tabName,listType,typeId);
            recyclerHomeList.setAdapter(homeTabAdapter);
        }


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
