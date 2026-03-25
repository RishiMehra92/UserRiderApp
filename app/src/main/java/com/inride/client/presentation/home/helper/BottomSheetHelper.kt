package com.inride.client.presentation.home.helper

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Handler
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import android.transition.AutoTransition
import android.transition.TransitionManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.core.common.TopSheetBehavior.TopSheetCallback
import com.inride.client.core.util.Utils
import com.inride.client.presentation.home.HomeActivityNew

class BottomSheetHelper(private val activity: HomeActivityNew) {

    // Shared base zoom for map zoom calculations across slide and state changes
    private var baseZoom: Float = -1f
    private var lastAppliedZoom: Float = -1f

    /**
     * Apply map zoom for a given sheet offset during drag (throttled).
     * Only updates the camera when the zoom change exceeds a threshold
     * to avoid jittery updates on every pixel of drag.
     */
    private fun applyMapZoomOnSlide(slideOffset: Float) {
        try {
            if (activity.mMap != null) {
                if (baseZoom < 0f) {
                    baseZoom = activity.mMap!!.cameraPosition.zoom
                    lastAppliedZoom = baseZoom
                }
                val targetZoom = baseZoom + (slideOffset * 1.5f)
                // Only update if zoom changed by at least 0.15 levels to avoid jitter
                if (Math.abs(targetZoom - lastAppliedZoom) >= 0.15f || slideOffset <= 0f || slideOffset >= 1f) {
                    activity.mMap!!.moveCamera(
                        CameraUpdateFactory.zoomTo(targetZoom)
                    )
                    lastAppliedZoom = targetZoom
                }
                // Reset base zoom when fully collapsed so next drag captures fresh
                if (slideOffset <= 0f) {
                    baseZoom = -1f
                    lastAppliedZoom = -1f
                }
            }
        } catch (_: Exception) {}
    }

    /**
     * Apply map zoom with smooth animation when the sheet settles at a state.
     * Uses animateCamera for a gentle transition over [durationMs].
     */
    private fun applyMapZoomAnimated(slideOffset: Float, durationMs: Int = 400) {
        try {
            if (activity.mMap != null) {
                if (baseZoom < 0f) {
                    baseZoom = activity.mMap!!.cameraPosition.zoom
                }
                val targetZoom = baseZoom + (slideOffset * 1.5f)
                activity.mMap!!.animateCamera(
                    CameraUpdateFactory.zoomTo(targetZoom),
                    durationMs,
                    null
                )
                lastAppliedZoom = targetZoom
                // Reset base zoom when fully collapsed
                if (slideOffset <= 0f) {
                    baseZoom = -1f
                    lastAppliedZoom = -1f
                }
            }
        } catch (_: Exception) {}
    }

    fun setupBehaviorConfirmCallbacks() {
        activity.behaviorConfirm!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                // Skip vehicle list visibility changes while region fare API is loading
                // (shimmer is active — don't let sheet callbacks re-show the old data)
                if (activity.isRegionFareLoading) {
                    // Still handle payment bar visibility
                    when (newState) {
                        BottomSheetBehavior.STATE_COLLAPSED -> {
                            activity.behaviorConfirmButton!!.isHideable = false
                            activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                            activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        }
                        BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                            activity.behaviorConfirmButton!!.isHideable = false
                            activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                            activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        }
                        BottomSheetBehavior.STATE_EXPANDED -> {
                            activity.behaviorConfirmButton!!.isHideable = true
                            activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                        }
                    }
                    return
                }

                when (newState) {
                    BottomSheetBehavior.STATE_DRAGGING, BottomSheetBehavior.STATE_SETTLING -> {
                        // Disable internal list scroll during drag so gestures go to the sheet
                        activity.isVehicleSheetExpanded = false
                        // During drag/settle, refresh lists so Compose shows latest selection
                        activity.refreshVehicleLists()
                        // Ensure BOTH lists are visible for crossfade
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                        return
                    }
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        // Collapsed: show collapsed list (3 items) + payment visible
                        activity.isVehicleSheetExpanded = false
                        activity.behaviorConfirmButton!!.isHideable = false
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                        activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        activity.refreshVehicleLists()

                        // Show collapsed list, hide full list
                        activity.recyclerViewVehicle!!.visibility = View.GONE
                        activity.recyclerViewVehicle!!.alpha = 0f
                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicleSecond!!.alpha = 1f
                        activity.isupDonw = false

                        // Show current location button above collapsed sheet
                        activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
                    }
                    BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                        // Half-expanded: show full vehicle list + payment still visible
                        activity.isVehicleSheetExpanded = false
                        activity.behaviorConfirmButton!!.isHideable = false
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                        activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        activity.refreshVehicleLists()

                        // Show full vehicle list, hide collapsed list
                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                        activity.recyclerViewVehicleSecond!!.alpha = 0f
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicle!!.alpha = 1f
                        activity.isupDonw = true

                        // Show current location button above half-expanded sheet
                        activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.VISIBLE
                    }
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        // Fully expanded: all vehicles, list can scroll internally
                        activity.isVehicleSheetExpanded = true
                        activity.behaviorConfirmButton!!.isHideable = true
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                        activity.refreshVehicleLists()

                        // Full vehicle list visible
                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                        activity.recyclerViewVehicleSecond!!.alpha = 0f
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicle!!.alpha = 1f

                        // Hide current location button when sheet is fully expanded
                        activity.binding!!.includeMapIcon.imgCurrentLocation.visibility = View.GONE
                    }
                }
                // Promo banner stays visible in all states
                if (activity.promoBannerState.isVisible) {
                    activity.binding!!.includeFindDriver.composePromoBanner.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.composePromoBanner.alpha = 1f
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                // No grey overlay on map — remove dimmer
                // activity.binding!!.includeFindDriver.imgDimmer!!.alpha = slideOffset

                // Promo banner stays visible always (sticky at top)
                if (activity.promoBannerState.isVisible) {
                    activity.binding!!.includeFindDriver.composePromoBanner.alpha = 1f
                }

                // Crossfade: collapsed list → full list between 0.0 → 0.3
                // IMPORTANT: Only change alpha during slide — visibility changes trigger relayout
                // which fights with the BottomSheetBehavior and causes the sheet to get stuck.
                // Actual visibility toggling is done in onStateChanged.
                val listSwapProgress = (slideOffset / 0.3f).coerceIn(0f, 1f)
                activity.recyclerViewVehicleSecond!!.alpha = 1f - listSwapProgress
                activity.recyclerViewVehicle!!.alpha = listSwapProgress

                // Payment section: fade out approaching expanded (0.7→1.0)
                // DO NOT call setState here — it fights with 3-state snapping.
                val paymentAlpha = ((1f - slideOffset) / 0.3f).coerceIn(0f, 1f)
                try {
                    activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha =
                        if (slideOffset > 0.7f) paymentAlpha else 1f
                } catch (_: Exception) {}

                // Slide current location button with bottom sheet
                try {
                    val dp = activity.resources.displayMetrics.density
                    val buttonPadding = (12 * dp).toInt()
                    val sheetTopMargin = activity.screenHeight - bottomSheet.top
                    val newMargin = sheetTopMargin + buttonPadding

                    val params = activity.binding!!.includeMapIcon.imgCurrentLocation.layoutParams as android.widget.RelativeLayout.LayoutParams
                    params.bottomMargin = newMargin
                    activity.binding!!.includeMapIcon.imgCurrentLocation.layoutParams = params

                    val paramsGoogle = activity.binding!!.includeMapIcon.googleLogo.layoutParams as android.widget.RelativeLayout.LayoutParams
                    paramsGoogle.bottomMargin = newMargin
                    activity.binding!!.includeMapIcon.googleLogo.layoutParams = paramsGoogle
                } catch (_: Exception) {}

                activity.isupDonw = slideOffset > 0.1f
            }
        })
        activity.behaviorConfirmButton!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
            }
        })
    }

    fun setupBehaviorInitialCallbacks() {
        HomeActivityNew.behaviorInitial!!.isDraggable = true
        activity.binding!!.includeHomeInitial.slidingLayoutInital!!.setOnDragListener { view, dragEvent ->
            Log.e("Aman--", "dragEvent+ " + dragEvent)
            false
        }

        activity.topBehaviour!!.setTopSheetCallback(object : TopSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                Log.d("TopBehavioue", newState.toString() + "")
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
            }
        })

        if (activity.intent.getBooleanExtra("isFromRatingScreen", false)) {
            try {
                Handler().postDelayed({
                    HomeActivityNew.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                    activity.topBehaviour!!.setState(TopSheetBehavior.STATE_COLLAPSED)
                }, 100)
            } catch (e12: Exception) {
                e12.printStackTrace()
            }
        }

        HomeActivityNew.behaviorInitial!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                val isComposeActive = activity.isComposeWhereToActive()

                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    Log.e("BottomSheetBehavior", "STATE_COLLAPSED")
                    activity.updateWhereToSlideOffset(0f)
                    activity.showInAppBannerIfNeeded()
                    activity.fromDriver = false
                    Utils.hideKeyboard(activity)

                    if (isComposeActive) {
                        // Compose handles its own collapsed UI — hide ALL XML content views
                        activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE
                        // Clear search state, schedule display, and reset focus request
                        // so next expand can toggle requestDestinationFocus from false→true reliably
                        activity.whereToState = activity.whereToState.copy(
                            isSearching = false,
                            searchResults = emptyList(),
                            requestDestinationFocus = false,
                            selectAllDestination = false,
                            selectAllSource = false,
                            isSourceFocused = false,
                            isDestinationFocused = false,
                            showCurrentLocation = false,
                            scheduleText = ""
                        )
                    } else {
                        // XML-only path: original behavior
                        activity.binding!!.includeHomeInitial.llWhereTo.alpha = 1f
                        activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.VISIBLE
                        activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.VISIBLE

                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.alpha = 0f
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.alpha = 0f
                        activity.binding!!.includeHomeInitial.imgCollepseSheet.alpha = 0f
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.alpha = 0f
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                    }

                    // Save source text before clearFocus to prevent focus-change listener from clearing it
                    val sourceText = activity.binding!!.includeHomeInitial.editTextSearchInitial.text.toString()
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()
                    activity.binding!!.includeHomeInitial.editTextSearchInitial.clearFocus()
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                    // Restore source text that may have been cleared by focus-change listener
                    if (sourceText.isNotEmpty()) {
                        activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(sourceText)
                    }
                    if (activity.isScheduleON) {
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.text = activity.scheduleDateTime
                    } else {
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.text = activity.getString(R.string.assigning_state_edit_text_hint)
                    }
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    Log.e("BottomSheetBehavior", "STATE_EXPANDED")
                    activity.updateWhereToSlideOffset(1f)
                    activity.hideInAppBanner()

                    if (isComposeActive) {
                        // Compose handles its own expanded UI — hide ALL XML content views
                        activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                            activity.getDrawable(R.drawable.plan_rounded_dialog)

                        // Determine source text: "Current Location" unless user explicitly selected
                        val srcName = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME) ?: ""
                        val isCustomSrc = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
                        val srcText = if (isCustomSrc && srcName.isNotEmpty()
                            && srcName != activity.getString(R.string.current_location)) srcName
                            else activity.getString(R.string.current_location)

                        // Refresh tab data and force recomposition — ensures items
                        // show even on rapid repeated slide gestures
                        activity.refreshWhereToTabs()

                        // Restore schedule visibility and text on expand
                        val expandScheduleText = if (activity.isScheduleON) activity.scheduleDateTime else ""

                        if (activity.isBackFromVehicleListing) {
                            // Back from vehicle listing — keep selected destination, focus with select-all
                            activity.isBackFromVehicleListing = false
                            val destName = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
                            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destName)
                            activity.whereToState = activity.whereToState.copy(
                                sourceText = srcText,
                                destinationText = destName,
                                isSearching = false,
                                searchResults = emptyList(),
                                showCurrentLocation = false,
                                requestDestinationFocus = true,
                                selectAllDestination = true,
                                scheduleText = expandScheduleText
                            )
                        } else {
                            // Normal expand — clear destination for fresh entry
                            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME, "")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_LAT, "0.0")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_LONG, "0.0")
                            activity.destinationLatitude = 0.0
                            activity.destinationLongitude = 0.0
                            activity.whereToState = activity.whereToState.copy(
                                sourceText = srcText,
                                destinationText = "",
                                isSearching = false,
                                searchResults = emptyList(),
                                showCurrentLocation = false,
                                requestDestinationFocus = true,
                                scheduleText = expandScheduleText
                            )
                        }
                        // Reset focus to destination
                        activity.currentEditFocus = true

                        // Force Compose layout pass — needed for rapid expand/collapse cycles
                        // where ComposeView may not get an invalidation signal
                        activity.forceComposeReLayout()
                    } else {
                        // XML-only path: original behavior
                        activity.binding!!.includeHomeInitial.llWhereTo.alpha = 0f
                        activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE

                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.alpha = 1f
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.alpha = 1f
                        activity.binding!!.includeHomeInitial.imgCollepseSheet.alpha = 1f
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.alpha = 1f
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.VISIBLE
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.VISIBLE

                        activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                            activity.getDrawable(R.drawable.plan_rounded_dialog)

                        // Delay keyboard until fade-in completes
                        Handler().postDelayed({
                            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                            Utils.showKeyboard(activity, activity.binding!!.includeHomeInitial.editTextSearchDestInitial)
                        }, 300)
                    }
                }
            }

            @SuppressLint("WrongConstant")
            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                // Update Compose Where-To UI with current slide offset
                activity.updateWhereToSlideOffset(slideOffset)

                // Instantly cancel search if user actively starts sliding the sheet down.
                // This guarantees the UI smoothly transitions to the Tab view *during* the slide.
                if (slideOffset < 0.98f && activity.whereToState.isSearching) {
                    activity.whereToState = activity.whereToState.copy(
                        isSearching = false,
                        searchResults = emptyList()
                    )
                }

                // Hide/show InApp popup banner based on slide direction
                if (slideOffset > 0.05f) {
                    activity.hideInAppBanner()
                }

                // When Compose is active, it handles its own animations via slideOffset —
                // skip all XML view manipulations to avoid visual overlap.
                if (activity.isComposeWhereToActive()) {
                    // Still update background shape for the bottom sheet container
                    if (slideOffset > 0.5f) {
                        activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                            activity.getDrawable(R.drawable.plan_rounded_dialog)
                    } else {
                        activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                            activity.getDrawable(R.drawable.rounded_dialog)
                    }
                    if (slideOffset <= 0f) {
                        activity.fromDriver = false
                    }
                    return
                }

                // ── XML-only path: Smooth crossfade ──

                // Where To: fully visible at 0, fully transparent by 0.4
                val whereToAlpha = (1f - (slideOffset / 0.4f)).coerceIn(0f, 1f)
                activity.binding!!.includeHomeInitial.llWhereTo.alpha = whereToAlpha

                // Set Destination: starts fading in at 0.3, fully visible by 0.7
                val destAlpha = ((slideOffset - 0.3f) / 0.4f).coerceIn(0f, 1f)
                activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.alpha = destAlpha
                activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.alpha = destAlpha
                activity.binding!!.includeHomeInitial.imgCollepseSheet.alpha = destAlpha
                activity.binding!!.includeHomeInitial.textScheduleTimeDate.alpha = destAlpha

                // Bidirectional visibility management based on alpha thresholds
                if (slideOffset > 0.3f) {
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.VISIBLE
                } else {
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE
                }

                if (slideOffset >= 0.4f) {
                    activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.plan_rounded_dialog)
                } else {
                    activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                }

                if (slideOffset <= 0f) {
                    activity.fromDriver = false
                }

                if (slideOffset <= 0f) {
                    activity.fromDriver = false
                }
            }
        })

        HomeActivityNew.behaviorInitial!!.removeBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    TransitionManager.beginDelayedTransition(activity.binding!!.includeHomeInitial.llWhereTo, AutoTransition())
                    activity.binding!!.includeHomeInitial.llWhereTo.animate().alpha(1.0f).start()
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0.0f).start()
                    Utils.hideKeyboard(activity)
                    activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()
                    Log.e("editTextSearchDestInitial2 KeyboardFocus", "clear")
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")

                    TransitionManager.beginDelayedTransition(
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms,
                        AutoTransition()
                    )
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    TransitionManager.beginDelayedTransition(activity.binding!!.includeHomeInitial.llWhereTo, AutoTransition())
                    TransitionManager.beginDelayedTransition(
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms,
                        AutoTransition()
                    )

                    activity.binding!!.includeHomeInitial.llWhereTo.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(1.0f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(1.0f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(1.0f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(1.0f).start()

                    activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.VISIBLE

                    // Delay keyboard until Set Destination slide-down animation completes
                    Handler().postDelayed({
                        activity.binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                        Utils.showKeyboard(activity, activity.binding!!.includeHomeInitial.editTextSearchDestInitial)
                    }, 400)
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (slideOffset > 0.8) {
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.plan_rounded_dialog)
                } else if (slideOffset > 0.7) {
                    activity.binding!!.includeHomeInitial.llWhereTo.alpha = 0f
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.plan_rounded_dialog)
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(1f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(1f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(1f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(1f).start()
                } else if (slideOffset > 0.6) {
                    activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.VISIBLE

                    activity.binding!!.includeHomeInitial.llWhereTo.alpha = 0.3f
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0.5f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0.5f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0.5f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0.5f).start()
                } else if (slideOffset > 0.5) {
                    activity.binding!!.includeHomeInitial.llWhereTo.alpha = 0.5f
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0.5f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0.5f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0.5f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0.5f).start()
                } else if (slideOffset > 0.4) {
                    activity.binding!!.includeHomeInitial.llWhereTo.alpha = 0.7f
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0.4f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0.4f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0.4f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0.4f).start()
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                } else if (slideOffset > 0.2) {
                    activity.binding!!.includeHomeInitial.llWhereTo.alpha = 1f
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0.2f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0.2f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0.2f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0.2f).start()
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                } else if (slideOffset.toDouble() == 0.0) {
                    activity.binding!!.includeHomeInitial.llWhereTo.animate().alpha(1f)
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground!!.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0f).start()
                }
            }
        })
    }

    /**
     * Opens the Where To bottom sheet.
     * @param focusDestination If true, auto-focus on the destination field
     *        (used when coming from schedule flow where source is already set).
     *        If false, default behavior — source field focused.
     */
    fun openWhereToBotoomSheet(focusDestination: Boolean = false) {
        try {
            activity.noRegionDriverHelper.dismiss()
            activity.currentEditFocus = focusDestination
            activity.isBottomSheetSlide = true

            // Capture flag BEFORE setState — setState triggers STATE_EXPANDED callback
            // synchronously, which resets isBackFromVehicleListing to false
            val wasBackFromVehicleListing = activity.isBackFromVehicleListing

            // Read Preferences BEFORE setState to avoid callback clearing them
            val savedDestName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME) ?: ""
            val savedSourceName = Preferences.get(activity, Preferences.KEY_SOURCE_NAME) ?: ""
            val savedSourceLat = Preferences.get(activity, Preferences.KEY_SOURCE_LAT) ?: ""
            val savedSourceLng = Preferences.get(activity, Preferences.KEY_SOURCE_LONG) ?: ""

            HomeActivityNew.behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)

            // Determine source text: show saved address only if user explicitly selected it,
            // otherwise always show "Current Location" label (even if geocoder saved an address)
            val isSourceCustom = Preferences.get(activity, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
            val sourceTextToSet: String
            if (isSourceCustom && savedSourceName.isNotEmpty()
                && savedSourceName != activity.getString(R.string.current_location)) {
                sourceTextToSet = savedSourceName
            } else {
                sourceTextToSet = activity.getString(R.string.current_location)
            }

            // If coming back from vehicle listing, preserve the selected destination.
            // Otherwise, clear destination for a fresh selection.
            val destTextToSet: String
            if (wasBackFromVehicleListing) {
                // Preserve destination from Preferences — user already selected one
                destTextToSet = savedDestName
                val savedDestLat = Preferences.get(activity, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
                val savedDestLng = Preferences.get(activity, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
                activity.destinationLatitude = savedDestLat.toDoubleOrNull() ?: 0.0
                activity.destinationLongitude = savedDestLng.toDoubleOrNull() ?: 0.0
            } else {
                // Normal expand — clear destination for fresh entry
                destTextToSet = ""
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, "")
                Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, "0.0")
                Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, "0.0")
                activity.destinationLatitude = 0.0
                activity.destinationLongitude = 0.0
            }

            // Set XML EditText values
            activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(sourceTextToSet)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destTextToSet)

            // Refresh tab data so items are always available
            activity.refreshWhereToTabs()

            // Sync Compose state — focus defaults to Destination, so showCurrentLocation = false
            // (Current Location only shows when user focuses on Start field)
            activity.whereToState = activity.whereToState.copy(
                sourceText = sourceTextToSet,
                destinationText = destTextToSet,
                isSearching = false,
                searchResults = emptyList(),
                showCurrentLocation = false,
                requestDestinationFocus = true
            )

            // Set source lat/lng from Preferences or GPS
            if (savedSourceLat.isNotEmpty() && savedSourceLat != "0.0") {
                // User had previously selected a source — preserve those coordinates
                activity.sourceLatitude = savedSourceLat.toDoubleOrNull() ?: activity.currentLatitude
                activity.sourceLongitude = savedSourceLng.toDoubleOrNull() ?: activity.currentLongitude
            } else {
                // No previous source set — use current GPS location
                Preferences.save(activity, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                Preferences.save(activity, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
            }

            // When Compose is active, hide XML content views so they don't overlap
            if (activity.isComposeWhereToActive()) {
                activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE
            }

            Handler().post {
                Log.e("AmanRajhans", "llWhereTo")
                activity.topBehaviour!!.setPeekHeight(activity.binding!!.includeHomeInitial.topBarAnimation.measuredHeight)
                activity.binding!!.includeHomeInitial.topBarAnimation.requestLayout()

                // When Compose is active, focus is handled by Compose FocusRequester
                if (!activity.isComposeWhereToActive() && focusDestination) {
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                }
            }
        } catch (e12: Exception) {
            e12.printStackTrace()
        }
    }

    fun setUpTopAndBottomBehaviourPeekHght() {
        Handler().postDelayed(object : Runnable {
            override fun run() {
                val totalHght = activity.binding!!.includeHomeInitial.slidingLayoutInital!!.measuredHeight
                val totalPeekHeight: Int = HomeActivityNew.behaviorInitial!!.peekHeight
                val finalDefaultHgt = totalHght - totalPeekHeight

                val mVal = activity.binding!!.includeHomeInitial.topBarAnimation.measuredHeight - finalDefaultHgt
                val calcualtePerce = ((activity.screenHeight / 100.0f) * 22).toDouble()
                val mValWithPlus = mVal + calcualtePerce
                Log.d("MMMMMM", mValWithPlus.toString() + "")
                activity.topBehaviour!!.setPeekHeight(0)

                HomeActivityNew.behaviorInitial!!.peekHeight = totalPeekHeight

                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        HomeActivityNew.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                        activity.topBehaviour!!.setState(TopSheetBehavior.STATE_COLLAPSED)
                    }
                }, 100)

                activity.binding!!.includeHomeInitial.topBarAnimation.requestLayout()
            }
        }, 100)
    }

    fun handleDispatchTouchEvent(ev: MotionEvent) {
        val currentState = activity.behaviorConfirm!!.getState()
        if (currentState == BottomSheetBehavior.STATE_EXPANDED ||
            currentState == BottomSheetBehavior.STATE_HALF_EXPANDED) {
            val outRect = Rect()
            activity.binding!!.includeFindDriver.slidingLayoutConfirm.getGlobalVisibleRect(outRect)

            if (!outRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                activity.behaviorConfirm!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            }
        }
    }
}