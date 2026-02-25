package com.inride.client.presentation.auth.location

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsFamily

private val LightBlue = Color(0xFF6F71C3)

@Composable
fun LocationPermissionScreen(
    onAllowClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        // Location permission image
        Image(
            painter = painterResource(R.drawable.location_permission),
            contentDescription = "Location Permission",
            modifier = Modifier
                .size(230.dp)
                .padding(15.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Title
        Text(
            text = stringResource(R.string.location_permission_not_enabled),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = InRideColors.DarkBlue
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Description
        Text(
            text = stringResource(R.string.sharing_location_permission),
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = InRideColors.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Allow Permission button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
                .height(45.dp)
                .clip(RoundedCornerShape(52.dp))
                .background(LightBlue)
                .clickable { onAllowClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.allow_permission),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = InRideColors.White,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Not Now button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
                .height(45.dp)
                .clip(RoundedCornerShape(40.dp))
                .background(InRideColors.DarkBlue)
                .clickable { onCancelClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.not_now),
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = InRideColors.White,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
