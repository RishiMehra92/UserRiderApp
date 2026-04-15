package com.inride.client.presentation.auth.location.ui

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.inride.client.R
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsButton
import com.inride.client.presentation.theme.PoppinsText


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
      //  Spacer(modifier = Modifier.weight(1f))

        // Location permission Lottie animation
        val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.detecting_location)
        )
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier
                .size(280.dp)
                .padding(15.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Title
        Column (modifier = Modifier.padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
            ) {
            PoppinsText(
                text = stringResource(R.string.location_permission_not_enabled),
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                maxLines = 2,
                textAlign = TextAlign.Center,
                color = InRideColors.DarkBlue
            )
            Spacer(modifier = Modifier.height(40.dp))

            // Description
            PoppinsText(
                text = stringResource(R.string.sharing_location_permission),
                fontSize = 16.sp,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }



        Spacer(modifier = Modifier.weight(1f))

        // Allow Permission button
      Column(
          modifier = Modifier.padding(horizontal = 20.dp)
      ) {
          PoppinsButton(
              text = stringResource(R.string.allow_permission),
              onClick = onAllowClick,
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 20.dp),
          )

          Spacer(modifier = Modifier.height(15.dp))

          PoppinsButton(
              text = stringResource(R.string.not_now),
              backgroundColor = InRideColors.White,
              borderColor = InRideColors.GreyLight2,
              textColor = InRideColors.Black,
              modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 20.dp, vertical = 10.dp),
              onClick = onCancelClick,

              )

      }



        Spacer(modifier = Modifier.height(20.dp))
    }
}
