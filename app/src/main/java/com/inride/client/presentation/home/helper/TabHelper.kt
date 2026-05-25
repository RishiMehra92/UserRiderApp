package com.inride.client.presentation.home.helper

import android.view.View
import com.google.common.reflect.TypeToken
import com.google.gson.GsonBuilder
import com.inride.client.domain.models.hometab.Datum
import com.inride.client.presentation.adapters.ViewPager2Adapter
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.home.HomeActivity
import androidx.fragment.app.FragmentStatePagerAdapter
import com.google.android.material.tabs.TabLayout

class TabHelper(private val activity: HomeActivity) {

    fun updateTabAddress() {
        if (Preferences.get(activity.mContext, Preferences.KEY_HOME_TAB_LIST) != "") {
            val gson = GsonBuilder().create()
            activity.homeTabListModel = gson.fromJson<MutableList<Datum?>?>(
                Preferences.get(
                    activity.mContext,
                    Preferences.KEY_HOME_TAB_LIST
                ), object : TypeToken<MutableList<Datum?>?>() {
                }.type
            )
            activity.binding!!.includeHomeInitial.shimmerViewHome!!.visibility = View.GONE

            if (activity.viewPagerAdapter == null) {
                activity.viewPagerAdapter = ViewPager2Adapter(
                    activity.mContext, activity.supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    activity.homeTabListModel!!.size, activity.homeTabListModel, "1", activity.lifecycle
                )

                for (i in 0..<activity.viewPagerAdapter!!.itemCount) {
                    activity.binding!!.includeHomeInitial.tabs.addTab(
                        activity.binding!!.includeHomeInitial.tabs.newTab().setText(activity.homeTabListModel!![i]!!.typeName)
                    )
                }
                activity.binding!!.includeHomeInitial.tabs.setTabGravity(TabLayout.GRAVITY_FILL)
                activity.binding!!.includeHomeInitial.viewPager.setAdapter(activity.viewPagerAdapter)
                if (activity.homeTabListModel!!.size > 0) {
                    activity.binding!!.includeHomeInitial.viewPager.setOffscreenPageLimit(activity.homeTabListModel!!.size)
                }
            } else {
                activity.binding!!.includeHomeInitial.viewPager.isSaveFromParentEnabled = false
                activity.viewPagerAdapter = null
                activity.binding!!.includeHomeInitial.tabs.removeAllTabs()

                activity.viewPagerAdapter = ViewPager2Adapter(
                    activity.mContext, activity.supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    activity.homeTabListModel!!.size, activity.homeTabListModel, "1", activity.lifecycle
                )

                for (i in 0..<activity.viewPagerAdapter!!.itemCount) {
                    activity.binding!!.includeHomeInitial.tabs.addTab(
                        activity.binding!!.includeHomeInitial.tabs.newTab().setText(activity.homeTabListModel!![i]!!.typeName)
                    )
                }
                activity.binding!!.includeHomeInitial.viewPager.setAdapter(activity.viewPagerAdapter)
                if (activity.homeTabListModel!!.size > 0) {
                    activity.binding!!.includeHomeInitial.viewPager.setOffscreenPageLimit(activity.homeTabListModel!!.size)
                }
            }

            if (activity.viewPagerAdapterInside == null) {
                activity.viewPagerAdapterInside = ViewPager2Adapter(
                    activity.mContext, activity.supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    activity.homeTabListModel!!.size, activity.homeTabListModel, "2", activity.lifecycle
                )

                for (i in 0..<activity.viewPagerAdapterInside!!.itemCount) {
                    activity.binding!!.includeHomeInitial.tabsInside.addTab(
                        activity.binding!!.includeHomeInitial.tabsInside.newTab().setText(activity.homeTabListModel!![i]!!.typeName)
                    )
                }
                activity.binding!!.includeHomeInitial.tabsInside.setTabGravity(TabLayout.GRAVITY_FILL)
                activity.binding!!.includeHomeInitial.viewPagerInside.setAdapter(activity.viewPagerAdapterInside)
                if (activity.homeTabListModel!!.size > 0) {
                    activity.binding!!.includeHomeInitial.viewPagerInside.setOffscreenPageLimit(activity.homeTabListModel!!.size)
                }
            } else {
                activity.binding!!.includeHomeInitial.viewPagerInside.isSaveFromParentEnabled = false
                activity.viewPagerAdapterInside = null
                activity.binding!!.includeHomeInitial.tabsInside.removeAllTabs()

                activity.viewPagerAdapterInside = ViewPager2Adapter(
                    activity.mContext, activity.supportFragmentManager,
                    FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                    activity.homeTabListModel!!.size, activity.homeTabListModel, "2", activity.lifecycle
                )

                for (i in 0..<activity.viewPagerAdapterInside!!.itemCount) {
                    activity.binding!!.includeHomeInitial.tabsInside.addTab(
                        activity.binding!!.includeHomeInitial.tabsInside.newTab().setText(activity.homeTabListModel!![i]!!.typeName)
                    )
                }
                activity.binding!!.includeHomeInitial.viewPagerInside.setAdapter(activity.viewPagerAdapterInside)
                if (activity.homeTabListModel!!.size > 0) {
                    activity.binding!!.includeHomeInitial.viewPagerInside.setOffscreenPageLimit(activity.homeTabListModel!!.size)
                }
            }

            // Sync tab data to Compose Where-To UI
            activity.refreshWhereToTabs()
        }
    }
}
