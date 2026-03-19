package com.inride.client.presentation.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.hometab.List
import com.inride.client.domain.models.hometab.MessageEvent
import com.inride.client.R
import com.inride.client.presentation.adapters.HomeTabAdapter
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.Utils
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONArray
import java.util.Collections
import java.util.function.ToDoubleFunction

class FragmentHomeList : Fragment {
    var recyclerHomeList: RecyclerView? = null
    var listType: String? = null
    var tabName: String? = null
    var homePageList: MutableList<List?>? = null
    var homeTabAdapter: HomeTabAdapter? = null
    var typeId: Int = 0

    constructor()

    constructor(homePageList: MutableList<List?>, tabName: String, listType: String, typeId: Int) {
        this.homePageList = homePageList
        this.listType = listType
        this.tabName = tabName
        this.typeId = typeId
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView = inflater.inflate(R.layout.fragment_home_list, container, false)
        recyclerHomeList = rootView.findViewById<RecyclerView>(R.id.recyclerHomeList)
        val lm: RecyclerView.LayoutManager = LinearLayoutManager(getContext())
        recyclerHomeList!!.setNestedScrollingEnabled(false)
        recyclerHomeList!!.setLayoutManager(lm)


        recyclerHomeList!!.setOnTouchListener(View.OnTouchListener { view: View?, motionEvent: MotionEvent? ->
            Utils.hideKeyboard(getActivity()!!)
            false
        })


        if (typeId == 13 || typeId == 22) {
            homePageList!!.clear()
            val metroJson = HomeUtil.loadMetroStation(getActivity())
            if (!metroJson.equals("", ignoreCase = true)) {
                try {
                    val jsonArray = JSONArray(metroJson)
                    for (i in 0..<jsonArray.length()) {
                        val jsonObject = jsonArray.getJSONObject(i)
                        val mList = List()
                        mList.bg_color = jsonObject.getInt("bg_color")
                        if (Preferences.get(getActivity()!!, Preferences.KEY_LANGUAGE)
                                .equals("ar", ignoreCase = true)
                        ) {
                            mList.addressName = jsonObject.getString("address_name_ar")
                            mList.addressDes = jsonObject.getString("address_des_ar")
                        } else {
                            mList.addressName = jsonObject.getString("address_name")
                            mList.addressDes = jsonObject.getString("address_des")
                        }


                        mList.latitude = jsonObject.getDouble("latitude")
                        mList.longitude = jsonObject.getDouble("longitude")
                        val lati =
                            Preferences.get(getActivity()!!, Preferences.KEY_LATITUDE).toDouble()
                        val longi =
                            Preferences.get(getActivity()!!, Preferences.KEY_LONGITUDE).toDouble()
                        val finalDistance = HomeUtil.calculateDistance(
                            lati,
                            longi,
                            jsonObject.getDouble("latitude"),
                            jsonObject.getDouble("longitude")
                        )
                        mList.distanceBetweenInFlaot = finalDistance
                        val formattedDistance = String.format("%.2f", finalDistance)
                        mList.distanceBetween = formattedDistance

                        homePageList!!.add(mList)
                    }

                    Collections.sort<List?>(
                        homePageList, Comparator.comparingDouble<List?>(
                            ToDoubleFunction { l: List? -> l!!.distanceBetweenInFlaot.toDouble() })
                    )


                    homeTabAdapter = HomeTabAdapter(
                        getActivity()!!,
                        tabName!!, listType!!, typeId
                    )
                    homeTabAdapter!!.setList(homePageList as ArrayList<List>)
                    replaceRecyclerWithCompose(rootView, homeTabAdapter!!)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            homeTabAdapter = HomeTabAdapter(
                getActivity()!!,
                tabName!!, listType!!, typeId
            )
            homeTabAdapter!!.setList(homePageList as ArrayList<List>)
            replaceRecyclerWithCompose(rootView, homeTabAdapter!!)
        }


        return rootView
    }

    private fun replaceRecyclerWithCompose(rootView: View, adapter: HomeTabAdapter) {
        val parent = recyclerHomeList!!.parent as ViewGroup
        val index = parent.indexOfChild(recyclerHomeList)
        val layoutParams = recyclerHomeList!!.layoutParams

        parent.removeView(recyclerHomeList)

        val composeView = ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                adapter.ComposeAdapter()
            }
        }
        parent.addView(composeView, index, layoutParams)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: MessageEvent) {
        //Log.e("ANSHULLL",event.getMessage());
        homeTabAdapter!!.setSelectedCursor(event.getMessage() ?: "")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    override fun onStart() {
        super.onStart()
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
    }


    override fun onStop() {
        super.onStop()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }
}
