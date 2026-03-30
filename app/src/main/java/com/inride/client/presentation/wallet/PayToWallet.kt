package com.inride.client.presentation.wallet

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.inride.client.presentation.theme.InRideTheme
import com.inride.client.core.base.BaseComposeActivity

class PayToWallet : BaseComposeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InRideTheme {
                PayToWalletScreen()
            }
        }
    }
}

@Composable
fun PayToWalletScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Empty screen - XML layout was empty
    }
}
