package com.inride.client.presentation.home.helper

import android.content.Intent
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.auth.login.ChooseLoginActivity
import com.inride.client.core.util.MyApplication
import com.inride.client.data.cache.FindDriverSessionCache
import com.inride.client.presentation.home.HomeActivity

class UserDataHelper(private val activity: HomeActivity) {

    fun logoutUser() {
        try {
            // Full logout: clear session/auth data (not clearPreference, which restores token/login keys).
            MyApplication.getInstance().getSocketManager()?.disconnectSocket()
            MyApplication.getInstance().getSocketRequestManager()?.disconnectSocket()
            FindDriverSessionCache.clearAll()
            Preferences.clearAllPreferences(activity.mContext)

            activity.runOnUiThread(object : Runnable {
                override fun run() {
                    val intent = Intent(activity.mContext, ChooseLoginActivity::class.java)
                    intent.putExtra("no_anim", "yes")
                    intent.putExtra(ChooseLoginActivity.EXTRA_SKIP_STARTUP_RETRY_DIALOG, true)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    activity.mContext.startActivity(intent)
                    activity.finish()
                    activity.overridePendingTransition(
                        R.anim.left_in,
                        R.anim.left_out
                    )
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun fetchWalletBalance() {
        activity.apiHelper.fetchWalletBalance()
    }
}
