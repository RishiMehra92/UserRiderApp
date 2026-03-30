package com.inride.client.presentation.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.Constants
import com.inride.client.presentation.auth.login.LoginMobileActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.presentation.theme.PoppinsText
import com.inride.client.core.base.BaseComposeActivity

class SessionExpiredActivityNew : BaseComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Clear all notifications
        NotificationManagerCompat.from(this).cancelAll()

        setContent {
            InRideTheme {
                SessionExpiredScreen(
                    onSignInAgain = { onSignInAgainClicked() }
                )
            }
        }
    }

    private fun onSignInAgainClicked() {
        Constants.BASE_URL = Preferences.get(this, Preferences.REMOTE_BASE_URL)
        val intent = Intent(this, LoginMobileActivityNew::class.java)
        intent.putExtra("no_anim", "yes")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }
}

@Composable
fun SessionExpiredScreen(onSignInAgain: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InRideColors.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Toolbar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(InRideColors.White),
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "Session expired",
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center
                )
            }

            // Content: Logout icon + message
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logout icon
                Icon(
                    painter = painterResource(id = R.drawable.logout_ic_icon),
                    contentDescription = "Logout",
                    tint = InRideColors.Black,
                    modifier = Modifier.size(110.dp)
                )

                // Message
                PoppinsText(
                    text = "You have bee logged out and logged-in on another device",
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    color = InRideColors.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp,
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 50.dp)
                        .fillMaxWidth()
                )
            }

            // Sign In Again button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp, vertical = 25.dp)
                    .height(50.dp)
                    .background(
                        color = InRideColors.DarkBlue,
                        shape = RoundedCornerShape(25.dp)
                    )
                    .clickable { onSignInAgain() },
                contentAlignment = Alignment.Center
            ) {
                PoppinsText(
                    text = "SIGN-INAGAIN",
                    fontSize = 18.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = InRideColors.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
