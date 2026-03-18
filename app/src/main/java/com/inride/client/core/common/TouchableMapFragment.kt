package com.inride.client.core.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.maps.SupportMapFragment

class TouchableMapFragment : SupportMapFragment() {

    private var mOriginalContentView: View? = null
    private lateinit var mTouchView: TouchableWrapper

    fun setTouchListener(onTouchListener: TouchableWrapper.OnTouchListener) {
        mTouchView.setTouchListener(onTouchListener)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        parent: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mOriginalContentView = super.onCreateView(inflater, parent, savedInstanceState)

        mTouchView = TouchableWrapper(requireActivity())
        mOriginalContentView?.let { mTouchView.addView(it) }

        return mTouchView
    }

    override fun getView(): View? {
        return mOriginalContentView
    }
}
