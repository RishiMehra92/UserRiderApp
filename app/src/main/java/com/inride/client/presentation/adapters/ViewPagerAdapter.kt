package com.inride.client.presentation.adapters

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import com.inride.client.domain.models.hometab.Datum
import com.inride.client.presentation.fragment.FragmentHomeList

class ViewPagerAdapter(
    context: Context,
    fm: FragmentManager,
    behavior: Int,
    private val count: Int,
    private var homeListTab: MutableList<Datum?>?,
    private val listType: String
) : FragmentStatePagerAdapter(fm, behavior) {

    private val mcontext: Context = context

    override fun getItem(position: Int): Fragment {
        return if (!homeListTab.isNullOrEmpty()) {
            val datum = homeListTab!![position]!!
            FragmentHomeList(datum.list?.toMutableList() ?: mutableListOf(), datum.typeName ?: "", listType, datum.typeId ?: 0)
        } else {
            Fragment()
        }
    }

    override fun getCount(): Int = count

    fun setList(updateHomeList: List<Datum?>?) {
        homeListTab = (updateHomeList ?: emptyList()).toMutableList()
        notifyDataSetChanged()
    }

    fun clear(updateHomeList: List<Datum?>?) {
        homeListTab?.clear()
    }
}
