package com.inride.client.presentation.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.auth.splash.SplashScreenActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.core.base.BaseComposeActivity

class NoInternetActivityNew : BaseComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InRideTheme {
                NoInternetScreen(
                    onTryAgain = { onTryAgainClicked() }
                )
            }
        }
    }

    private fun onTryAgainClicked() {
        if (MyApplication.getInstance().isOnline()) {
            val intent = Intent(this, SplashScreenActivityNew::class.java)
            startActivity(intent)
        }
    }
}

@Composable
fun NoInternetScreen(onTryAgain: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Center message
            PoppinsText(
                text = "You have no internet connection",
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = InRideColors.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            // Try Again button at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .align(Alignment.CenterHorizontally)
                    .height(45.dp)
                    .background(
                        color = InRideColors.DarkBlue,
                        shape = RoundedCornerShape(25.dp)
                    )
                    .clickable { onTryAgain() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Try Again",
                    fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = InRideColors.White,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
