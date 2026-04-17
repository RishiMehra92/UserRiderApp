package com.inride.client.core.util

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.Toast
//import com.androidadvance.topsnackbar.TSnackBar
//import com.inride.client.R

/**
 * A centralized utility for showing standard Android Toasts and Snackbars.
 */
object AppToast {

    // ─────────────────────────────────────────────────────────────
    // TOAST METHODS
    // ─────────────────────────────────────────────────────────────

    fun show(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun showLong(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    fun success(context: Context, message: String) {
        // Standard toasts have limited customization in newer Android versions, 
        // but we'll provide the semantic method.
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun error(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun warning(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // ─────────────────────────────────────────────────────────────
    // SNACKBAR METHODS (TSnackBar)
    // ─────────────────────────────────────────────────────────────

//    fun showSuccess(view: View, message: String) {
//        val snackbar = TSnackBar.make(view, message, TSnackBar.LENGTH_SHORT)
//        snackbar.view.setBackgroundColor(Color.parseColor("#E8F5E9")) // Light Green
//        snackbar.setMessageTextColor(Color.parseColor("#2E7D32")) // Dark Green
//        snackbar.show()
//    }
//
//    fun showError(view: View, message: String) {
//        val snackbar = TSnackBar.make(view, message, TSnackBar.LENGTH_SHORT)
//        snackbar.view.setBackgroundColor(Color.parseColor("#FFEBEE")) // Light Red
//        snackbar.setMessageTextColor(Color.parseColor("#C62828")) // Dark Red
//        snackbar.show()
//    }
//
//    fun showWarning(view: View, message: String) {
//        val snackbar = TSnackBar.make(view, message, TSnackBar.LENGTH_SHORT)
//        snackbar.view.setBackgroundColor(Color.parseColor("#FFF3E0")) // Light Orange
//        snackbar.setMessageTextColor(Color.parseColor("#EF6C00")) // Dark Orange
//        snackbar.show()
//    }
}

