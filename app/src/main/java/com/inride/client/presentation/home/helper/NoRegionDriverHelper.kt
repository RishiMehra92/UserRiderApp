package com.inride.client.presentation.home.helper

import android.app.Activity
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.inride.client.R
import com.inride.client.presentation.home.ui.NoRegionDriverBottomSheet
import com.inride.client.presentation.home.ui.NoRegionDriverSheetState
import com.inride.client.presentation.theme.InRideTheme

/**
 * Self-contained helper for showing the "No Region Driver" bottom sheet.
 * Shown when the API response indicates the region is not serviced (flags 204/205/206).
 *
 * Manages its own Compose state and overlay — just call [show].
 */
class NoRegionDriverHelper(
    private val activity: Activity,
    private val onChangeDestination: () -> Unit
) {

    /** Compose state driving the NoRegionDriverBottomSheet. */
    var sheetState by mutableStateOf(NoRegionDriverSheetState())
        private set

    private var overlay: ComposeView? = null

    // ─── Public API ──────────────────────────────────────────────

    /**
     * Shows the no-region-driver bottom sheet.
     * @param title  Title text from the API response message.
     * @param subtitle  Subtitle text (defaults to "Please select another destination").
     * @param targetHeightPx  Optional height in pixels to match (e.g. from vehicle listing).
     */
    fun show(title: String, subtitle: String = "", targetHeightPx: Int = 0) {
        val resolvedSubtitle = subtitle.ifEmpty {
            activity.getString(R.string.please_select_another_destination)
        }
        sheetState = NoRegionDriverSheetState(
            isVisible = true,
            title = title,
            subtitle = resolvedSubtitle,
            targetHeightPx = targetHeightPx
        )
        ensureOverlay()
        overlay?.visibility = android.view.View.VISIBLE
        overlay?.bringToFront()
    }

    /** Dismisses the bottom sheet. */
    fun dismiss() {
        sheetState = NoRegionDriverSheetState(isVisible = false)
        overlay?.visibility = android.view.View.GONE
    }

    /** Returns true if the sheet is currently visible. */
    val isVisible: Boolean
        get() = sheetState.isVisible

    // ─── Overlay Setup ───────────────────────────────────────────

    private fun ensureOverlay() {
        if (overlay != null) return

        overlay = ComposeView(activity).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            if (activity is androidx.lifecycle.LifecycleOwner) {
                setViewTreeLifecycleOwner(activity as androidx.lifecycle.LifecycleOwner)
            }
            if (activity is androidx.savedstate.SavedStateRegistryOwner) {
                setViewTreeSavedStateRegistryOwner(activity as androidx.savedstate.SavedStateRegistryOwner)
            }
        }

        // Add to the content ConstraintLayout inside DrawerLayout (if HomeActivity),
        // otherwise fall back to android.R.id.content.
        val addedToContent = try {
            val drawerLayout = activity.findViewById<ViewGroup>(R.id.drawerLayout)
            val contentLayout = drawerLayout?.getChildAt(0) as? ViewGroup
            if (contentLayout != null) {
                contentLayout.addView(overlay!!)
                true
            } else false
        } catch (_: Exception) { false }

        if (!addedToContent) {
            val root = activity.findViewById<ViewGroup>(android.R.id.content)
            root?.addView(overlay!!)
        }

        overlay!!.setContent {
            InRideTheme {
                NoRegionDriverBottomSheet(
                    state = sheetState,
                    onChangeDestination = {
                        dismiss()
                        onChangeDestination()
                    },
                    onDismiss = { dismiss() }
                )
            }
        }
    }
}
