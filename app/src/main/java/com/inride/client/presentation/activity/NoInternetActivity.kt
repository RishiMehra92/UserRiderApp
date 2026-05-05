package com.inride.client.presentation.activity

import android.content.Intent
import android.os.Bundle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import androidx.compose.ui.res.stringResource
import com.inride.client.core.util.MyApplication
import com.inride.client.presentation.auth.splash.SplashScreenActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import com.inride.client.core.base.BaseComposeActivity

class NoInternetActivity : BaseComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setThemedContent {
                NoInternetScreen(
                    onTryAgain = { onTryAgainClicked() }
                )
            }
    }

    private fun onTryAgainClicked() {
        if (MyApplication.getInstance().isOnline()) {
            val intent = Intent(this, SplashScreenActivity::class.java)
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
                text = stringResource(R.string.no_internet_connection),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = InRideColors.Black,
                textAlign = TextAlign.Center,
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
                    text = stringResource(R.string.try_again),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InRideColors.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
