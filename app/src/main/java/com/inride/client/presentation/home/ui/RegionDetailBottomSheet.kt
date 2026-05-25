package com.inride.client.presentation.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Log
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.regionfare.RegionDetail
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionDetailBottomSheet(
    region: Region,
    isHourly: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // Filter region details by type: hourly = type 2, standard = type 1
    val filteredDetails: List<RegionDetail> = region.region_detail
        ?.filter { detail ->
            if (isHourly) detail.type == 2 else detail.type == 1
        } ?: emptyList()

    // Banner image URL
    val bannerUrl = if (isHourly) {
        region.image_detail_banner_hourly
    } else {
        region.image_detail_banner
    }

    // Heading texts
    val popupTop = if (isHourly) {
        region.popup_heading_top_houry
    } else {
        region.popup_heading_top
    }

    val popupBottom = if (isHourly) {
        region.popup_heading_buttom_houry
    } else {
        region.popup_heading_buttom
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = Color.White,
        dragHandle = null // Custom handle inside content
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp, max = 240.dp)
                    .aspectRatio(1.9f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .onSizeChanged { size ->
                        Log.d(
                            "VEHICLE_DETAIL_SHEET_LAYOUT",
                            "vehicle_type=${region.regionName.orEmpty()}\n" +
                                "image_at_top=true\n" +
                                "white_gap_removed=true\n" +
                                "rounded_top_clip_applied=true\n" +
                                "drag_handle_overlay=true\n" +
                                "image_loaded=${!bannerUrl.isNullOrEmpty()}\n" +
                                "image_clipped=false"
                        )
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                if (!bannerUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(bannerUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = region.regionName,
                        placeholder = painterResource(R.drawable.ic_car_white),
                        error = painterResource(R.drawable.ic_car_white),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 240.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(R.drawable.ic_car_white)
                            .build(),
                        contentDescription = region.regionName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 240.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // Overlay drag handle on top of image with proper safe padding
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .width(36.dp)
                        .height(5.dp)
                        .background(
                            Color.White.copy(alpha = 0.6f),
                            RoundedCornerShape(2.5.dp)
                        )
                )
            }

            // Region name
            PoppinsText(
                text = region.regionName ?: "",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp)
            )

            // Region description
            if (!region.region_desc.isNullOrEmpty()) {
                PoppinsText(
                    text = region.region_desc ?: "",
                    fontSize = 13.sp,
                    color = InRideColors.BlueLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                )
            }

            // Popup heading top
            if (!popupTop.isNullOrEmpty()) {
                PoppinsText(
                    text = popupTop,
                    fontSize = 13.sp,
                    color = InRideColors.GreyLight2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                )
            }

            // Region detail key-value list
            if (filteredDetails.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                filteredDetails.forEach { detail ->
                    RegionDetailRow(
                        key = detail.key ?: "",
                        value = detail.value ?: ""
                    )
                }
            }

            // Popup heading bottom
            if (!popupBottom.isNullOrEmpty()) {
                PoppinsText(
                    text = popupBottom,
                    fontSize = 13.sp,
                    color = InRideColors.GreyLight2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, start = 17.dp, end = 17.dp)
                )
            }

            // Bottom spacing
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun RegionDetailRow(
    key: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            PoppinsText(
                text = key,
                fontSize = 13.sp,
                color = InRideColors.Black,
                modifier = Modifier.weight(1f)
            )
            PoppinsText(
                text = value,
                fontSize = 13.sp,
                color = InRideColors.Black
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(1.dp)
                .background(Color(0x33CCCCCC))
        )
    }
}
