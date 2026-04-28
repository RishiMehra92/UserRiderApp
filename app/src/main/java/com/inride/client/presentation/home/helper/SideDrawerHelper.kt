package com.inride.client.presentation.home.helper

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.text.TextUtils
import com.inride.client.core.util.AppLogger
import android.view.View
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.inride.client.domain.models.settingModel.SideMenu
import com.inride.client.presentation.adapters.MenuListAdapter
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.Utils
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.notification.NotificationCenterActivity
import com.inride.client.presentation.promotion.PromotionActivity
import com.inride.client.presentation.ridehistory.RideTransactionsActivity
import com.inride.client.presentation.ticket.TicketActivity
import com.inride.client.presentation.wallet.WalletBalanceActivity
import com.inride.client.core.util.setSafeOnClickListener

class SideDrawerHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<SideDrawerHelper>()

    fun setupDrawer() {
        activity.drawerLayout = activity.binding!!.drawerLayout
        // Disable edge-swipe opening globally. Drawer should open only via hamburger click.
        activity.drawerLayout!!.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        activity.menuImgView = activity.binding!!.menuImgView
        activity.menuImgView!!.setSafeOnClickListener {
            openDrawerFromHamburger()
        }
        activity.menuImgViewForNoInternet = activity.binding!!.menuImgViewForNoInternet
        activity.menuImgViewForNoInternet!!.setSafeOnClickListener {
            openDrawerFromHamburger()
        }
        activity.drawerLayout!!.setDrawerListener(activity)
        val navigationView = activity.binding!!.navigationView
        navigationView.itemIconTintList = null
        val width = 0.75f * activity.resources.displayMetrics.widthPixels
        val params = navigationView.layoutParams as DrawerLayout.LayoutParams
        params.width = width.toInt()
        navigationView.layoutParams = params
        activity.navigationMenu = navigationView.menu
    }

    fun setupDrawerClickListeners() {
        // Profile click + become driver click are now handled in Compose (DrawerContent)
    }

    fun setupSocialLinks() {
        // Social links are now handled in Compose (DrawerContent)
    }

    fun setProfileData() {
        val userName = Preferences.get(activity, Preferences.USER_NAME)
        val userImage = Preferences.get(activity, Preferences.USER_IMAGE)
        val userRating = Preferences.get(activity, Preferences.USER_RATING)

        // Update Compose drawer state
        activity.drawerUserName = if (!TextUtils.isEmpty(userName)) userName else "Guest"
        activity.drawerProfileImageUrl = if (!userImage.isNullOrEmpty()) userImage else null
        
        val formattedRating = try {
            val ratingValue = userRating.toDoubleOrNull() ?: 0.0
            "%.1f".format(java.util.Locale.US, ratingValue)
        } catch (e: Exception) {
            "0.0"
        }
        activity.drawerUserRating = formattedRating

        // Legacy: still needed for RIUserImage in other places
        if (activity.RIUserImage == null) {
            // No-op: RIUserImage only used in legacy drawer header which is now Compose
        }
    }

    fun onDrawerSlide(drawerView: View, slideOffset: Float) {}

    fun onDrawerOpened(drawerView: View) {
        activity.window.navigationBarColor = Color.WHITE
    }

    fun onDrawerClosed(drawerView: View) {
        activity.drawerLayout?.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
    }

    private fun openDrawerFromHamburger() {
        if (activity.isDrawerOpenSuppressed()) {
            logger.d("openDrawerFromHamburger: ignored due to back-transition cooldown")
            return
        }
        val drawer = activity.drawerLayout ?: return
        // Temporarily unlock so programmatic open is always allowed.
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
        drawer.openDrawer(GravityCompat.START)
    }

    fun onDrawerStateChanged(newState: Int) {}

    fun setupMenuList(sideMenus: List<SideMenu?>, unReadMessageCount: String) {
        activity.newMenu.clear()
        activity.mUserMenu = sideMenus as MutableList<SideMenu?>
        if (activity.mUserMenu != null && activity.mUserMenu!!.size > 0) {
            for (i in activity.mUserMenu!!.indices) {
                val item = activity.mUserMenu!![i] ?: continue
                val menuTag = item.tag
                // Skip call_support — not shown in drawer
                if (menuTag == "call_support") continue

                item.isNotificationShow = false
                if (menuTag == "tickets") {
                    if (unReadMessageCount.isNotEmpty() && unReadMessageCount != "0") {
                        item.isNotificationShow = true
                    }
                }
                activity.newMenu.add(item)
            }
            logger.d("setupMenuList: ${activity.newMenu.size} items loaded")
            // Set the adapter on Compose state — DrawerContent will render it
            activity.drawerMenuAdapter = MenuListAdapter(
                activity.newMenu,
                activity.mContext,
                activity.drawerLayout
            )
        }
    }

    // ─── Compose Drawer Callbacks ─────────────────────────────

    fun handleMenuItemClick(menuItem: SideMenu) {
        activity.drawerLayout?.closeDrawers()
        when (menuItem.tag) {
            "offers" -> {
                activity.startActivity(Intent(activity, PromotionActivity::class.java))
            }
            "wallet" -> {
                activity.startActivity(Intent(activity, WalletBalanceActivity::class.java))
            }
            "history" -> {
                val intent = Intent(activity, RideTransactionsActivity::class.java)
                intent.putExtra("fromWhere", "menu")
                activity.startActivity(intent)
            }
            "tickets" -> {
                val intent = Intent(activity, TicketActivity::class.java)
                intent.putExtra("fromWhere", "menu")
                activity.startActivity(intent)
            }
            "call_support" -> {
                val supportNumber = Preferences.get(activity, Preferences.CusetomerSupportNumber)
                Utils.openCallIntent(activity, supportNumber)
            }
            "notifications" -> {
                activity.startActivity(Intent(activity, NotificationCenterActivity::class.java))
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
