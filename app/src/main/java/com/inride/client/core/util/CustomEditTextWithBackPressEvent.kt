package com.inride.client.core.util

import android.content.Context
import android.util.AttributeSet
import android.view.KeyEvent
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CustomEditTextWithBackPressEvent @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatEditText(context, attrs) {

    private var onBackPressListener: MyEditTextListener? = null

    fun setOnBackPressListener(onBackPressListener: MyEditTextListener?) {
        this.onBackPressListener = onBackPressListener
    }

    override fun onKeyPreIme(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
            // back button pressed
            val insets = ViewCompat.getRootWindowInsets(rootView)
            if (insets != null && insets.isVisible(WindowInsetsCompat.Type.ime())) {
                // keyboard is open
                onBackPressListener?.callback()
            }
            return false
        }
        return super.dispatchKeyEvent(event)
    }

    interface MyEditTextListener {
        fun callback()
    }
}
