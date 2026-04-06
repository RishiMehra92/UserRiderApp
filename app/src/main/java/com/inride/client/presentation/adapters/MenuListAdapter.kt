package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.inride.client.domain.models.settingModel.SideMenu
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.Utils
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.notification.NotificationCenterActivityNew
import com.inride.client.presentation.promotion.PromotionActivityNew
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.presentation.ticket.TicketActivityNew
import com.inride.client.presentation.wallet.WalletBalanceActivityNew
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.theme.PoppinsText

/**
 * Compose-based adapter for side menu items.
 * Displays menu icon, title, notification badge, and "new" badge.
 * Handles navigation to appropriate activities and drawer close.
 */
class MenuListAdapter(
    private val userData: MutableList<SideMenu?>,
    private val context: Context,
    private val mDrawerLayout: DrawerLayout?
) {
    private val menuItems: MutableState<MutableList<SideMenu?>> = mutableStateOf(userData)

    @Composable
    fun ComposeAdapter() {
        val items = menuItems.value.filterNotNull()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
        ) {
            items.forEachIndexed { index, menuItem ->
                if (index == 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
                MenuItem(menuItem = menuItem)
                if (index == items.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    @Composable
    private fun MenuItem(menuItem: SideMenu) {
        val iconRes = getIconResource(menuItem.tag)
        val showNewBadge = menuItem.tag == "offers" && Preferences.getInt(context, Preferences.IS_NEW_PROMO) == 1

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(InRideColors.White)
                .clickable { handleMenuClick(menuItem) }
                .padding(start = 20.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = menuItem.name.orEmpty(),
                modifier = Modifier.size(20.dp),
                tint = Color.Unspecified
            )

            Spacer(modifier = Modifier.width(12.dp))

            PoppinsText(
                text = menuItem.name.orEmpty(),
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = InRideColors.TextColor
            )

            if (showNewBadge) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(InRideColors.Red, CircleShape)
                )
            }

            if (menuItem.isNotificationShow) {
                Box(
                    modifier = Modifier
                        .background(InRideColors.Red.copy(alpha = 0.1f), androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    PoppinsText(
                        text = "New",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InRideColors.Red
                    )
                }
            }
        }
    }

    private fun getIconResource(tag: String?): Int = when (tag) {
        "offers" -> R.drawable.promotion_new
        "wallet" -> R.drawable.payments_new
        "history" -> R.drawable.my_rides_new
        "call_support", "tickets" -> R.drawable.support_new
        "notifications" -> R.drawable.notification_new
        else -> R.drawable.support_new
    }

    private fun handleMenuClick(menuItem: SideMenu) {
        mDrawerLayout?.closeDrawer(GravityCompat.START)

        Handler(Looper.getMainLooper()).postDelayed({
            if (context is HomeActivityNew) {
                context.sideDrawerHelper.handleMenuItemClick(menuItem)
            } else {
                navigateToMenuItem(menuItem)
            }
        }, 180)
    }

    private fun navigateToMenuItem(menuItem: SideMenu) {
        when (menuItem.tag) {
            "offers" -> context.startActivity(Intent(context, PromotionActivityNew::class.java))
            "wallet" -> context.startActivity(Intent(context, WalletBalanceActivityNew::class.java))
            "history" -> {
                val intent = Intent(context, RideTransactionsActivityNew::class.java).apply {
                    putExtra("type", "1")
                }
                context.startActivity(intent)
            }
            "tickets" -> {
                val intent = Intent(context, TicketActivityNew::class.java).apply {
                    putExtra("type", "1")
                }
                context.startActivity(intent)
            }
            "call_support" -> {
                val supportNumber = Preferences.get(context, Preferences.CusetomerSupportNumber)
                Utils.openCallIntent(context as HomeActivityNew, supportNumber)
            }
            "notifications" -> context.startActivity(Intent(context, NotificationCenterActivityNew::class.java))
        }
    }
}
