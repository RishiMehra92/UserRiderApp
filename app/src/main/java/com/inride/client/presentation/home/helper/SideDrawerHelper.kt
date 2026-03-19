package com.inride.client.presentation.home.helper

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.domain.models.settingModel.SideMenu
import com.inride.client.R
import com.inride.client.presentation.adapters.MenuListAdapter
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.Utils
import com.inride.client.presentation.account.AccountActivityNew
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.notification.NotificationCenterActivityNew
import com.inride.client.presentation.promotion.PromotionActivityNew
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.presentation.ticket.TicketActivityNew
import com.inride.client.presentation.wallet.WalletBalanceActivityNew
import com.squareup.picasso.Picasso

class SideDrawerHelper(private val activity: HomeActivityNew) {

    fun setupDrawer() {
        activity.drawerLayout = activity.binding!!.drawerLayout
        activity.menuImgView = activity.binding!!.menuImgView
        activity.menuImgView!!.setOnClickListener {
            activity.drawerLayout!!.openDrawer(GravityCompat.START)
        }
        activity.menuImgViewForNoInternet = activity.binding!!.menuImgViewForNoInternet
        activity.menuImgViewForNoInternet!!.setOnClickListener {
            activity.drawerLayout!!.openDrawer(GravityCompat.START)
        }
        activity.drawerLayout!!.setDrawerListener(activity)
        val navigationView = activity.binding!!.navigationView
        navigationView.itemIconTintList = null
        val width = 0.75f * activity.resources.displayMetrics.widthPixels
        val params = navigationView.layoutParams as DrawerLayout.LayoutParams
        params.width = width.toInt()
        navigationView.layoutParams = params
        activity.navigationMenu = navigationView.menu
        activity.RIUserImage = activity.binding!!.includeNavHeader.navImageProfile
        activity.rr_becomeDriverView = activity.binding!!.rrBecomeDriverView
        val profile_headerView = activity.binding!!.includeNavHeader.profileHeaderView
        activity.txt_TextUserName = activity.binding!!.includeNavHeader.txtTextUserName
        activity.txt_TextUserName!!.text = "Guest"
        activity.recyclerMenuList = activity.binding!!.recyclerMenuList
        val mLayoutManager5 = LinearLayoutManager(activity.applicationContext)
        activity.recyclerMenuList!!.setLayoutManager(mLayoutManager5)
    }

    fun setupDrawerClickListeners() {
        val profile_headerView = activity.binding!!.includeNavHeader.profileHeaderView
        profile_headerView.setOnClickListener {
            activity.drawerLayout!!.closeDrawers()
            val intent = Intent(activity, AccountActivityNew::class.java)
            activity.startActivity(intent)
        }
        activity.rr_becomeDriverView!!.setOnClickListener {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://inride-driver.onelink.me/0wDs/1qgxifc9")
            )
            activity.startActivity(browserIntent)
        }
    }

    fun setupSocialLinks() {
        activity.binding!!.llInstagram.setOnClickListener { SocialHelper().openInstagram(activity.mContext) }
        activity.binding!!.llFacebook.setOnClickListener { SocialHelper().openFacebookPage(activity.mContext) }
        activity.binding!!.llTwitter.setOnClickListener { SocialHelper().openTwitterProfile(activity.mContext) }
    }

    fun setProfileData() {
        val userName = Preferences.get(activity, Preferences.USER_NAME)
        val userImage = Preferences.get(activity, Preferences.USER_IMAGE)
        val userRating = Preferences.get(activity, Preferences.USER_RATING)
        if (!TextUtils.isEmpty(userName)) {
            if (activity.txt_TextUserName != null) {
                activity.txt_TextUserName!!.visibility = View.VISIBLE
                activity.txt_TextUserName!!.text = userName
            }
        } else {
            activity.txt_TextUserName!!.visibility = View.GONE
        }
        val txtRating = activity.binding?.includeNavHeader?.txtUserRating
        if (!userRating.isNullOrEmpty() && userRating != "0.0") {
            txtRating?.text = userRating
        } else {
            txtRating?.text = "0.0"
        }
        if (!"".equals(userImage, ignoreCase = true) && userImage != null) {
            Picasso.get()
                .load(userImage)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(activity.RIUserImage)
        } else {
            activity.RIUserImage!!.setImageDrawable(
                ContextCompat.getDrawable(activity, R.drawable.ic_driver)
            )
        }
    }

    fun onDrawerSlide(drawerView: View, slideOffset: Float) {}

    fun onDrawerOpened(drawerView: View) {
        activity.window.navigationBarColor = Color.WHITE
    }

    fun onDrawerClosed(drawerView: View) {}

    fun onDrawerStateChanged(newState: Int) {}

    fun setupMenuList(sideMenus: List<SideMenu?>, unReadMessageCount: String) {
        activity.newMenu.clear()
        activity.mUserMenu = sideMenus as MutableList<SideMenu?>
        if (activity.mUserMenu != null && activity.mUserMenu!!.size > 0) {
            for (i in activity.mUserMenu!!.indices) {
                val menuTag = activity.mUserMenu!![i]!!.tag
                if (menuTag != "call_support") {
                    activity.newMenu.add(activity.mUserMenu!![i])
                }
                activity.newMenu[i]!!.isNotificationShow = false
                if (menuTag == "tickets") {
                    if (unReadMessageCount.isNotEmpty() && unReadMessageCount != "0") {
                        activity.newMenu[i]!!.isNotificationShow = true
                    }
                }
            }
            val menuListAdapter = MenuListAdapter(
                activity.newMenu,
                activity.mContext,
                activity.drawerLayout
            )
            replaceRecyclerWithCompose(menuListAdapter)
        }
    }

    private fun replaceRecyclerWithCompose(adapter: MenuListAdapter) {
        val parent = activity.recyclerMenuList!!.parent as ViewGroup
        val index = parent.indexOfChild(activity.recyclerMenuList)
        val layoutParams = activity.recyclerMenuList!!.layoutParams

        parent.removeView(activity.recyclerMenuList)

        val composeView = ComposeView(activity.mContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                adapter.ComposeAdapter()
            }
        }
        parent.addView(composeView, index, layoutParams)
    }

    // ─── Compose Drawer Callbacks ─────────────────────────────

    fun handleMenuItemClick(menuItem: SideMenu) {
        activity.drawerLayout?.closeDrawers()
        when (menuItem.tag) {
            "offers" -> {
                activity.startActivity(Intent(activity, PromotionActivityNew::class.java))
            }
            "wallet" -> {
                activity.startActivity(Intent(activity, WalletBalanceActivityNew::class.java))
            }
            "history" -> {
                val intent = Intent(activity, RideTransactionsActivityNew::class.java)
                intent.putExtra("fromWhere", "menu")
                activity.startActivity(intent)
            }
            "tickets" -> {
                val intent = Intent(activity, TicketActivityNew::class.java)
                intent.putExtra("fromWhere", "menu")
                activity.startActivity(intent)
            }
            "call_support" -> {
                val supportNumber = Preferences.get(activity, Preferences.CusetomerSupportNumber)
                Utils.openCallIntent(activity, supportNumber)
            }
            "notifications" -> {
                activity.startActivity(Intent(activity, NotificationCenterActivityNew::class.java))
            }
        }
    }

    fun openInstagram() {
        SocialHelper().openInstagram(activity.mContext)
    }

    fun openTwitter() {
        SocialHelper().openTwitterProfile(activity.mContext)
    }

    fun openFacebook() {
        SocialHelper().openFacebookPage(activity.mContext)
    }

    fun openBecomeDriver() {
        val browserIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://inride-driver.onelink.me/0wDs/1qgxifc9")
        )
        activity.startActivity(browserIntent)
    }
}