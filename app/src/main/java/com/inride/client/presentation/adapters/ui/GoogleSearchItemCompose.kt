package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.domain.models.searchSelf.SelfServerSearchModel
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Composable for Google Search Item (used in location search adapters)
 */
@Composable
fun GoogleSearchItem(
    searchModel: SelfServerSearchModel,
    onItemClick: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSaveClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val addressName = searchModel.address_name
    val primaryText = if (addressName.contains(",")) {
        addressName.split(",")[0]
    } else {
        addressName
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onItemClick(addressName, searchModel.lat, searchModel.lon, addressName)
                }
                .background(InRideColors.White)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_place),
                contentDescription = "Search",
                tint = InRideColors.GreyIcon,
                modifier = Modifier.size(18.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                PoppinsText(
                    text = primaryText,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                PoppinsText(
                    text = addressName,
                    fontSize = 11.sp,
                    color = InRideColors.GreyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }

            IconButton(
                onClick = onSaveClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.new_saved_location),
                    contentDescription = "Save Location",
                    tint = InRideColors.GreyIcon,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
                .padding(horizontal = 25.dp)
        )
    }
}

/**
 * Composable for Saved Place Item
 */
@Composable
fun SavedPlaceItem(
    searchModel: SelfServerSearchModel,
    distanceKm: String? = null,
    onItemClick: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSaveClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val addressName = searchModel.address_name
    val primaryText = if (addressName.contains(",")) {
        addressName.split(",")[0]
    } else {
        addressName
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onItemClick(addressName, searchModel.lat, searchModel.lon, addressName)
                }
                .background(InRideColors.White)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_place),
                contentDescription = "Search",
                tint = InRideColors.GreyIcon,
                modifier = Modifier.size(17.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                PoppinsText(
                    text = primaryText,
                    fontSize = 14.sp,
                    color = InRideColors.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                PoppinsText(
                    text = addressName,
                    fontSize = 11.sp,
                    color = InRideColors.GreyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }

            Row(
                modifier = Modifier
                    .clickable(enabled = true) { onSaveClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!distanceKm.isNullOrEmpty()) {
                    PoppinsText(
                        text = distanceKm,
                        fontSize = 10.sp,
                        color = InRideColors.Black,
                        modifier = Modifier.padding(end = 5.dp)
                    )
                }

                Icon(
                    painter = painterResource(id = R.drawable.new_saved_location),
                    contentDescription = "Save Location",
                    tint = InRideColors.GreyIcon,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InRideColors.GreyLight)
                .padding(horizontal = 25.dp)
        )
    }
}
