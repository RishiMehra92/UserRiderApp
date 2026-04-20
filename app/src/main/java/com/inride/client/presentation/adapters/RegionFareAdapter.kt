package com.inride.client.presentation.adapters

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.domain.models.regionfare.RegionDetail
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText

@Composable
fun RegionFareList(
    regionDetails: ArrayList<RegionDetail>
) {
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        itemsIndexed(regionDetails) { index, detail ->
            RegionFareItem(detail)
            if (index < regionDetails.size - 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .height(1.dp)
                        .background(InRideColors.GreyLight)
                )
            }
        }
    }
}

@Composable
private fun RegionFareItem(regionDetail: RegionDetail) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PoppinsText(
            text = regionDetail.key ?: "",
            fontSize = 14.sp,
            color = InRideColors.GreyText,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(16.dp))

        PoppinsText(
            text = regionDetail.value ?: "",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = InRideColors.DarkBlue
        )
    }
}
