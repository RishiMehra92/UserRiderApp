package com.inride.android.adapters;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.inride.android.Models.hometab.Datum;
import com.inride.android.activity.HomeActivity;
import com.inride.android.fragment.FragmentHomeList;

import java.util.List;

public class ViewPager2Adapter extends FragmentStateAdapter {

    Context mcontext;
    int count;
    String listType;
    List<Datum> homeListTab;

    public ViewPager2Adapter(Context mcontext, @NonNull FragmentManager fm, int behavior, int count,
                             List<Datum> homeListTab, String listType,@NonNull Lifecycle lifecycle) {
        super(fm,lifecycle);
        // super(fm);
        this.mcontext = mcontext;
        this.count = count;
        this.listType = listType;
        this.homeListTab = homeListTab;
    }

  /*  @Override
    public Fragment getItem(int position) {
        if(homeListTab.size()>0){
            return new FragmentHomeList(homeListTab.get(position).getList(),
                    homeListTab.get(position).getTypeName(),listType);
        }
        return  null;
     } */


    public void setList(List<Datum> updateHomeList){
        homeListTab.clear();
        homeListTab.addAll(updateHomeList);
        notifyDataSetChanged();
   }

    public void clear(List<Datum> updateHomeList){
        homeListTab.clear();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if(homeListTab.size()>0){
            return new FragmentHomeList(homeListTab.get(position).getList(),
                    homeListTab.get(position).getTypeName(),listType);
        }
        return null;
    }

    @Override
    public int getItemCount() {
        return count;
    }
}
