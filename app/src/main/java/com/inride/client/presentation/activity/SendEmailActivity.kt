package com.inride.client.presentation.activity

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Bundle
import androidx.compose.ui.platform.ComposeView
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.Preferences.get
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.presentation.activity.ui.SendEmailScreenHelper.setupSendEmailScreen

class SendEmailActivity : BaseActivity() {
    var mContext: Context = this
    private var mReciever: BroadcastReceiver? = null
    var supportEmail: String? = null

    fun broadcastIntent() {
        registerReceiver(mReciever, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    protected override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportEmail = get(mContext, Preferences.Support_Email)

        val composeView = ComposeView(this)
        setupSendEmailScreen(
            composeView,
            getString(R.string.email_support),
            {
                finish()
                Unit
            },
            { message: String? ->
                val userName = get(mContext, Preferences.USER_NAME)
                val userID = get(mContext, Preferences.KEY_USER_ID)

                val intent = Intent(Intent.ACTION_SENDTO)
                intent.setData(Uri.parse("mailto:"))
                intent.putExtra(Intent.EXTRA_EMAIL, arrayOf<String?>(supportEmail))
                intent.putExtra(Intent.EXTRA_SUBJECT, userName + " / UserID :" + userID)
                intent.putExtra(Intent.EXTRA_TEXT, message)
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent)
                }
                Unit
            }
        )

        setContentView(composeView)
        mReciever = MyReceiver(this)
    }
}
