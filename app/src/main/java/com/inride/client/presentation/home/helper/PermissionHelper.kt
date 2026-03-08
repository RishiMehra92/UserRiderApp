package com.inride.client.presentation.home.helper

import android.content.pm.PackageManager
import android.os.Build
import com.inride.client.presentation.home.HomeActivityNew

class PermissionHelper(private val activity: HomeActivityNew) {

    fun findUnAskedPermissions(wanted: ArrayList<String>): ArrayList<String> {
        val result = ArrayList<String>()
        for (perm in wanted) {
            if (!hasPermission(perm)) {
                result.add(perm)
            }
        }
        return result
    }

    fun hasPermission(permission: String?): Boolean {
        if (canMakeSmores()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return (activity.checkSelfPermission(permission!!) == PackageManager.PERMISSION_GRANTED)
            }
        }
        return true
    }

    fun canMakeSmores(): Boolean {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1)
    }
}
