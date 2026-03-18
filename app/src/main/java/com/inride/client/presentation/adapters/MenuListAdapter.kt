package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.domain.models.settingModel.SideMenu
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Utils
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.notification.NotificationCenterActivityNew
import com.inride.client.presentation.promotion.PromotionActivityNew
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.presentation.ticket.TicketActivityNew
import com.inride.client.presentation.wallet.WalletBalanceActivityNew

class MenuListAdapter(
    private val userData: MutableList<SideMenu?>,
    private val context: Context,
    private val mDrawerLayout: DrawerLayout?
) : RecyclerView.Adapter<MenuListAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val llMenuMaster: LinearLayout = view.findViewById(R.id.llMenuMaster)
        val tvMenuTitle: TextView = view.findViewById(R.id.tvMenuTitle)
        val imgIcon: ImageView = view.findViewById(R.id.imgIcon)
        val imgMenuTitleNew: ImageView = view.findViewById(R.id.imgMenuTitleNew)
        val imgMenuNotification: ImageView = view.findViewById(R.id.imgMenuNotification)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_menu, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val menuList = userData[position] ?: return
        holder.tvMenuTitle.text = menuList.name

        when (menuList.tag) {
            "offers" -> {
                holder.imgIcon.setImageResource(R.drawable.promotion_new)
                holder.imgMenuTitleNew.visibility =
                    if (Preferences.getInt(context, Preferences.IS_NEW_PROMO) == 1) View.VISIBLE else View.GONE
            }
            "wallet" -> holder.imgIcon.setImageResource(R.drawable.payments_new)
            "history" -> holder.imgIcon.setImageResource(R.drawable.my_rides_new)
            "call_support", "tickets" -> holder.imgIcon.setImageResource(R.drawable.support_new)
            "notifications" -> holder.imgIcon.setImageResource(R.drawable.notification_new)
        }

        holder.imgMenuNotification.visibility =
            if (menuList.isNotificationShow) View.VISIBLE else View.GONE

        holder.llMenuMaster.setOnClickListener {
            mDrawerLayout?.closeDrawer(GravityCompat.START)

            Handler(Looper.getMainLooper()).postDelayed({
                if (context is HomeActivityNew) {
                    context.sideDrawerHelper.handleMenuItemClick(menuList)
                } else {
                    when (menuList.tag) {
                        "offers" -> context.startActivity(Intent(context, PromotionActivityNew::class.java))
                        "wallet" -> context.startActivity(Intent(context, WalletBalanceActivityNew::class.java))
                        "history" -> {
                            val intent = Intent(context, RideTransactionsActivityNew::class.java)
                            intent.putExtra("type", "1")
                            context.startActivity(intent)
                        }
                        "tickets" -> {
                            val intent = Intent(context, TicketActivityNew::class.java)
                            intent.putExtra("type", "1")
                            context.startActivity(intent)
                        }
                        "call_support" -> {
                            val supportNumber = Preferences.get(context, Preferences.CusetomerSupportNumber)
                            Utils.openCallIntent(context as HomeActivityNew, supportNumber)
                        }
                        "notifications" -> context.startActivity(Intent(context, NotificationCenterActivityNew::class.java))
                    }
                }
            }, 180)
        }
    }

    override fun getItemCount(): Int = userData.size
}
