package com.inride.client.presentation.home.helper

import android.content.Intent
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew
import com.inride.client.presentation.home.HomeActivityNew

class UserDataHelper(private val activity: HomeActivityNew) {

    fun logoutUser() {
        try {
            Preferences.clearPreference(activity.mContext)

            activity.runOnUiThread(object : Runnable {
                override fun run() {
                    val intent = Intent(activity.mContext, ChooseLoginActivityNew::class.java)
                    intent.putExtra("no_anim", "yes")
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
