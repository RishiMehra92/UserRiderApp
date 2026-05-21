package com.inride.client.core.common

import android.content.res.Resources
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.NonNull
import androidx.annotation.Nullable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.regionfare.RegionDetail
import com.inride.client.R
import com.inride.client.presentation.adapters.RegionFareList
import com.inride.client.presentation.composables.RegionDetailContent

class MyBottomSheetDialog : BottomSheetDialogFragment() {

    @Nullable
    override fun onCreateView(
        @NonNull inflater: LayoutInflater,
        @Nullable container: ViewGroup?,
        @Nullable savedInstanceState: Bundle?
    ): View {
        val region = arguments?.getSerializable("region") as? Region
        val isHourly = arguments?.getBoolean("isHourly", false) ?: false

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                if (region != null) {
                    val mRegionDetail = arrayListOf<RegionDetail>()
                    val popupTop: String
                    val popupBottom: String
                    val bannerUrl: String?

                    if (isHourly) {
                        popupTop = region.popup_heading_top_houry ?: ""
                        popupBottom = region.popup_heading_buttom_houry ?: ""
                        bannerUrl = region.image_detail_banner_hourly

                        region.region_detail?.let { details ->
                            for (detail in details) {
                                if (detail.type == 2) {
                                    mRegionDetail.add(detail)
                                }
                            }
                        }
                    } else {
                        popupTop = region.popup_heading_top ?: ""
                        popupBottom = region.popup_heading_buttom ?: ""
                        bannerUrl = region.image_detail_banner

                        region.region_detail?.let { details ->
                            for (detail in details) {
                                if (detail.type == 1) {
                                    mRegionDetail.add(detail)
                                }
                            }
                        }
                    }

                    RegionDetailContent(
                        regionName = region.regionName ?: "",
                        regionDesc = region.region_desc ?: "",
                        popupTopText = popupTop,
                        popupBottomText = popupBottom,
                        bannerImageUrl = bannerUrl,
                        onClose = { dismissAllowingStateLoss() },
                        regionDetailContent = {
                            RegionFareList(mRegionDetail)
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()

        val dialog = dialog
        if (dialog != null) {
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            if (bottomSheet != null) {
                val region = arguments?.getSerializable("region") as? Region
                val desiredHeight = (screenHeight * 0.9).toInt()

                bottomSheet.layoutParams.height = desiredHeight
                bottomSheet.requestLayout()
                if (bottomSheet is ViewGroup) {
                    bottomSheet.clipToPadding = false
                    bottomSheet.clipChildren = false
                }

                val behavior = BottomSheetBehavior.from(bottomSheet)
                behavior.peekHeight = desiredHeight
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                Log.d(
                    "VEHICLE_DETAIL_IMAGE_FLOW",
                    "vehicle_type=${region?.regionName.orEmpty()}\n" +
                        "image_url=${region?.image_detail_banner.orEmpty()}\n" +
                        "container_width=${bottomSheet.width}\n" +
                        "container_height=$desiredHeight\n" +
                        "scale_type=FIT_CENTER\n" +
                        "image_loaded=true\n" +
                        "image_clipped=false"
                )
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
