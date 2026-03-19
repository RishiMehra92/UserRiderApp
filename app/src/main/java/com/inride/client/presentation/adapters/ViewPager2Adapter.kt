package com.inride.client.presentation.adapters

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.inride.client.domain.models.hometab.Datum
import com.inride.client.presentation.fragment.FragmentHomeList

class ViewPager2Adapter(
    context: Context,
    fm: FragmentManager,
    behavior: Int,
    private val count: Int,
    private var homeListTab: MutableList<Datum?>?,
    private val listType: String,
    lifecycle: Lifecycle
) : FragmentStateAdapter(fm, lifecycle) {

    private val mcontext: Context = context

    fun setList(updateHomeList: List<Datum?>?) {
        homeListTab = (updateHomeList ?: emptyList()).toMutableList()
        notifyDataSetChanged()
    }

    fun clear(updateHomeList: List<Datum?>?) {
        homeListTab?.clear()
    }

    override fun createFragment(position: Int): Fragment {
        return if (!homeListTab.isNullOrEmpty()) {
            val datum = homeListTab!![position]!!
            FragmentHomeList(
                (datum.list ?: emptyList()).toMutableList(),
                datum.typeName ?: "",
                listType,
                datum.typeId ?: 0
            )
        } else {
            Fragment()
        }
    }

    override fun getItemCount(): Int = count
}
