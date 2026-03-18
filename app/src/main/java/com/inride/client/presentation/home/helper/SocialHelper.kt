package com.inride.client.presentation.home.helper

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Context.INPUT_METHOD_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat.getSystemService
import com.inride.client.core.network.retrofit.Constants

class SocialHelper {

    fun openTwitterProfile(mContext: Context) {
        val twitterUsername = Constants.twitter
        try {
            // Try opening in Twitter/X app first
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("twitter://user?screen_name=" + twitterUsername)
            )
            mContext.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Twitter app not installed, open in browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(twitterUsername))
            mContext.startActivity(intent)
        }
    }

    fun openFacebookPage(mContext: Context) {
        val facebookUrl = Constants.facebook_link
        try {
            // Try opening in Facebook app first
            val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse("fb://facewebmodal/f?href=" + facebookUrl))
            mContext.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Facebook app not installed or can't handle intent, open in browser
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(facebookUrl))
            mContext.startActivity(intent)
        }
    }

    fun openInstagram(mContext: Context){
        val uri = Uri.parse(Constants.instagram)
        val likeIng = Intent(Intent.ACTION_VIEW, uri)
        likeIng.setPackage("com.instagram.android")
        try {
            mContext.startActivity(likeIng)
        } catch (e: ActivityNotFoundException) {
            mContext.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(Constants.instagram)
                )
            )
        }
    }

    fun hideKeyboard(view: View,mContext: Context) {
        val inputMethodManager = mContext.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun isAppInstalled(context: Context, packageName: String): Boolean {
        val pm = context.packageManager
        try {
            pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
            return true
        } catch (e: PackageManager.NameNotFoundException) {
            return false
        }
    }
}