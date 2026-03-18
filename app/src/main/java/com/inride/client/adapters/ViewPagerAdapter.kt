package com.inride.client.adapters;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import java.util.List;

import com.inride.client.Models.hometab.Datum;
import com.inride.client.fragment.FragmentHomeList;

public class ViewPagerAdapter extends FragmentStatePagerAdapter {

    Context mcontext;
    int count;
    String listType;
    List<Datum> homeListTab;

    public ViewPagerAdapter(Context mcontext, @NonNull FragmentManager fm, int behavior, int count,
                            List<Datum> homeListTab,String listType) {
        super(fm, behavior);
        this.mcontext = mcontext;
        this.count = count;
        this.listType = listType;
        this.homeListTab = homeListTab;
    }

    @Override
    public Fragment getItem(int position) {
        if(homeListTab.size()>0){
            return new FragmentHomeList(homeListTab.get(position).getList(),
                    homeListTab.get(position).getTypeName(),listType,homeListTab.get(position).getTypeId());
        }
        return  null;
     }



    @Override
    public int getCount() {
        return count;
    }

    public void setList(List<Datum> updateHomeList){
        homeListTab.clear();
        homeListTab.addAll(updateHomeList);
        notifyDataSetChanged();
   }

    public void clear(List<Datum> updateHomeList){
        homeListTab.clear();
    }

}
