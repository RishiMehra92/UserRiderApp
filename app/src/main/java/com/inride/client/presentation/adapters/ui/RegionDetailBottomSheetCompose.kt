package com.inride.client.presentation.adapters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Composable for Region Detail Bottom Sheet
 * Used by MyBottomSheetDialog to display region fare information
 */
@Composable
fun RegionDetailBottomSheet(
    region: Region,
    isHourly: Boolean = false,
    onClose: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InRideColors.White)
            .padding(top = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Handle bar
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp)
                .width(30.dp)
                .height(7.dp)
                .background(
                    color = InRideColors.GreyLight2,
                    shape = RoundedCornerShape(3.5.dp)
                )
        )

        // Image
        AsyncImage(
            model = if (isHourly) region.image_detail_banner_hourly else region.image_detail_banner,
            contentDescription = "Region Image",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(top = 12.dp),
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(InRideColors.GreyLight),
            error = ColorPainter(InRideColors.GreyLight)
        )

        // Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PoppinsText(
                text = region.regionName ?: "",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            PoppinsText(
                text = region.region_desc ?: "",
                fontSize = 13.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center
            )

            PoppinsText(
                text = if (isHourly) (region.popup_heading_top_houry ?: "") else (region.popup_heading_top ?: ""),
                fontSize = 13.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )

            // Fare list (would be replaced with actual RecyclerView or LazyColumn)
            // For now, just a placeholder for RegionFareList

            PoppinsText(
                text = if (isHourly) (region.popup_heading_buttom_houry ?: "") else (region.popup_heading_buttom ?: ""),
                fontSize = 13.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 17.dp, vertical = 10.dp)
            )
        }
    }
}

