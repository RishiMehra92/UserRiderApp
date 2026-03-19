package com.inride.client.core.common

import android.app.Dialog
import android.content.res.Resources
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.NonNull
import androidx.annotation.Nullable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.imageview.ShapeableImageView
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.regionfare.RegionDetail
import com.inride.client.R
import com.inride.client.presentation.adapters.RegionFareList
import com.squareup.picasso.Picasso

class MyBottomSheetDialog : BottomSheetDialogFragment() {

    override fun onViewCreated(@NonNull view: View, @Nullable savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val region = arguments?.getSerializable("region") as? Region
        val isHourly = arguments?.getBoolean("isHourly", false) ?: false

        region?.let { region ->
            val tvRegionName = view.findViewById<TextView>(R.id.tvRegionName)
            val tvRegionDesc = view.findViewById<TextView>(R.id.tvRegionDesc)
            val tvPopupTop = view.findViewById<TextView>(R.id.tvPopupTop)
            val tvPopupBottom = view.findViewById<TextView>(R.id.tvPopupBottom)
            val imgRegion = view.findViewById<ShapeableImageView>(R.id.imgRegion)
            val recyclerRegion = view.findViewById<ViewGroup>(R.id.recyclerRegion)

            tvRegionDesc.text = region.region_desc
            tvRegionName.text = region.regionName

            val mRegionDetail = arrayListOf<RegionDetail>()

            if (isHourly) {
                tvPopupTop.text = region.popup_heading_top_houry
                tvPopupBottom.text = region.popup_heading_buttom_houry

                region.region_detail?.let { details ->
                    for (detail in details) {
                        if (detail.type == 2) {
                            mRegionDetail.add(detail)
                        }
                    }
                }
            } else {
                tvPopupTop.text = region.popup_heading_top
                tvPopupBottom.text = region.popup_heading_buttom

                region.region_detail?.let { details ->
                    for (detail in details) {
                        if (detail.type == 1) {
                            mRegionDetail.add(detail)
                        }
                    }
                }
            }

            val composeView = ComposeView(requireContext()).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                setContent {
                    RegionFareList(mRegionDetail)
                }
            }
            val parent = recyclerRegion.parent as ViewGroup
            val index = parent.indexOfChild(recyclerRegion)
            parent.removeView(recyclerRegion)
            parent.addView(composeView, index, recyclerRegion.layoutParams)

            if (isHourly) {
                region.image_houry?.let {
                    Picasso.get()
                        .load(region.image_detail_banner_hourly)
                        .into(imgRegion)
                }
            } else {
                region.image_detail_banner?.let {
                    Picasso.get()
                        .load(region.image_detail_banner)
                        .into(imgRegion)
                }
            }
        }
    }

    @Nullable
    override fun onCreateView(
        @NonNull inflater: LayoutInflater,
        @Nullable container: ViewGroup?,
        @Nullable savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_region_detail, container, false)
    }

    override fun onStart() {
        super.onStart()

        val dialog = dialog
        if (dialog != null) {
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            if (bottomSheet != null) {
                val desiredHeight = (screenHeight * 0.9).toInt()

                bottomSheet.layoutParams.height = desiredHeight
                bottomSheet.requestLayout()

                val behavior = BottomSheetBehavior.from(bottomSheet)
                behavior.peekHeight = desiredHeight
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
    }

    private val screenHeight: Int
        get() = Resources.getSystem().displayMetrics.heightPixels

    override fun getTheme(): Int {
        return R.style.MyBottomSheetDialogTheme
    }

    companion object {
        fun newInstance(mRegion: Region, isHourly: Boolean): MyBottomSheetDialog {
            val fragment = MyBottomSheetDialog()
            val args = Bundle()
            args.putSerializable("region", mRegion)
            args.putBoolean("isHourly", isHourly)
            fragment.arguments = args
            return fragment
        }
    }
}
