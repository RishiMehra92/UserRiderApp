package com.inride.client.presentation.home.helper

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Handler
import com.inride.client.core.util.AppLogger
import android.view.MotionEvent
import android.view.View
import android.transition.AutoTransition
import android.transition.TransitionManager
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.TopSheetBehavior
import com.inride.client.core.common.TopSheetBehavior.TopSheetCallback
import com.inride.client.core.util.AddressUtil
import com.inride.client.core.util.Utils
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.domain.models.LocationModel
import com.inride.client.domain.models.LocationSource

class BottomSheetHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<BottomSheetHelper>()

    // Shared base zoom for map zoom calculations across slide and state changes
    private var baseZoom: Float = -1f
    private var lastAppliedZoom: Float = -1f
    private var isExpandedPrepared = false
    private var isFocusRequestedOnSlide = false
    private var desiredFocusAfterExpand: Boolean? = null

    /**
     * Resolve destination text for edit flow and prevent accidental
     * source==destination mirroring from stale preference timing.
     */
    private fun resolveEditDestinationText(sourceText: String, prefDestination: String): String {
        val driverToolbarDestination =
            activity.binding?.includeFindDriver?.textViewDestSearchNew?.text?.toString()?.trim().orEmpty()

        val resolved = when {
            prefDestination.isNotBlank() -> prefDestination
            driverToolbarDestination.isNotBlank() -> driverToolbarDestination
            else -> ""
        }

        if (
            resolved.isNotBlank() &&
            sourceText.isNotBlank() &&
            resolved.equals(sourceText, ignoreCase = true) &&
            driverToolbarDestination.isNotBlank() &&
            !driverToolbarDestination.equals(sourceText, ignoreCase = true)
        ) {
            return driverToolbarDestination
        }
        
        return resolved
    }

    /**
     * Fast non-blocking current-location label for UI hydration.
     * Never performs reverse geocode on the main thread.
     */
    private fun getCachedCurrentLocationLabel(): String {
        val label = activity.getString(R.string.current_location)
        val savedName = Preferences.get(activity, Preferences.KEY_SOURCE_NAME)
        val cachedGeocode = Preferences.get(activity, Preferences.KEY_CURRENT_LOCATION)
        
        android.util.Log.d("WhereToSmoothness", "getCachedCurrentLocationLabel: label='$label', savedName='$savedName', cachedGeocode='$cachedGeocode'")
        
        // Reverting to always show "Current Location" initially for smoothness as per user request
        return label
    }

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
                    when (newState) {
                        BottomSheetBehavior.STATE_COLLAPSED, BottomSheetBehavior.STATE_EXPANDED -> {
                            // Payment card always visible regardless of loading state or sheet position
                            activity.behaviorConfirmButton!!.isHideable = false
                            activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                            activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        }
                    }
                    return
                }

                when (newState) {
                    BottomSheetBehavior.STATE_DRAGGING, BottomSheetBehavior.STATE_SETTLING -> {
                        activity.isVehicleSheetExpanded = false
                        activity.refreshVehicleLists()
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                        return
                    }
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        // Collapsed: show collapsed list + payment visible
                        activity.isVehicleSheetExpanded = false
                        activity.behaviorConfirmButton!!.isHideable = false
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                        activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        activity.refreshVehicleLists()

                        activity.recyclerViewVehicle!!.visibility = View.GONE
                        activity.recyclerViewVehicle!!.alpha = 0f
                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicleSecond!!.alpha = 1f
                        activity.isupDonw = false

                        activity.updateNativeRecenterVisibility(true)

                        // Requirement Step 5: Recenter map for collapsed sheet
                        activity.mapHelper.updateFindDriverCameraBoundsDebounced("bottom_sheet_collapsed")

                        android.util.Log.d("FIND_DRIVER_BOTTOM_SHEET_RENDER",
                            "sheetState=COLLAPSED " +
                            "vehicleListVisible=${activity.recyclerViewVehicleSecond?.visibility == View.VISIBLE} " +
                            "showPaymentCard=true")
                        activity.updateFindDriverDynamicSpacing("BOTTOM_SHEET_COLLAPSED")
                    }
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        // Expanded (75% max): full vehicle list, payment card STILL VISIBLE
                        activity.isVehicleSheetExpanded = true
                        // Keep payment bar visible and non-hideable in expanded state
                        activity.behaviorConfirmButton!!.isHideable = false
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                        activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        activity.refreshVehicleLists()

                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                        activity.recyclerViewVehicleSecond!!.alpha = 0f
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicle!!.alpha = 1f
                        activity.isupDonw = true

                        activity.updateNativeRecenterVisibility(false)

                        // Requirement Step 5: Recenter map for expanded sheet
                        activity.mapHelper.updateFindDriverCameraBoundsDebounced("bottom_sheet_expanded")

                        android.util.Log.d("FIND_DRIVER_BOTTOM_SHEET_RENDER",
                            "sheetState=EXPANDED " +
                            "vehicleListVisible=${activity.recyclerViewVehicle?.visibility == View.VISIBLE} " +
                            "showPaymentCard=true")
                        activity.updateFindDriverDynamicSpacing("BOTTOM_SHEET_EXPANDED")
                    }
                }
                if (activity.promoBannerState.isVisible) {
                    activity.binding!!.includeFindDriver.composePromoBanner.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.composePromoBanner.alpha = 1f
                }
                activity.updateFindDriverDynamicSpacing("BOTTOM_SHEET_STATE_CHANGED_$newState")
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (activity.promoBannerState.isVisible) {
                    activity.binding!!.includeFindDriver.composePromoBanner.alpha = 1f
                }

                // Crossfade: collapsed list → full list between 0.0 → 0.3
                val listSwapProgress = (slideOffset / 0.3f).coerceIn(0f, 1f)
                activity.recyclerViewVehicleSecond!!.alpha = 1f - listSwapProgress
                activity.recyclerViewVehicle!!.alpha = listSwapProgress

                // Payment card always visible at full opacity in all sheet positions
                try {
                    activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                } catch (_: Exception) {}

                // Slide current location button and Google logo with bottom sheet
                activity.updateMapOverlayPositions()

                activity.isupDonw = slideOffset > 0.1f

                // Requirement Step 5: Smoothly recenter while sliding (debounced to avoid jitter)
                activity.mapHelper.updateFindDriverCameraBoundsDebounced("bottom_sheet_sliding")
                activity.updateFindDriverDynamicSpacing("BOTTOM_SHEET_SLIDING")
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
        HomeActivity.behaviorInitial!!.isDraggable = true
        activity.binding!!.includeHomeInitial.slidingLayoutInital.setOnDragListener { view, dragEvent ->
             false
        }

        activity.topBehaviour!!.setTopSheetCallback(object : TopSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                logger.d("TopBehavioue ${newState}")
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
            }
        })

        if (activity.intent.getBooleanExtra("isFromRatingScreen", false)) {
            try {
                Handler().postDelayed({
                    HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                    activity.topBehaviour!!.setState(TopSheetBehavior.STATE_COLLAPSED)
                }, 100)
            } catch (e12: Exception) {
                logger.e("Error setting initial state from rating screen", e12)
            }
        }

        HomeActivity.behaviorInitial!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                val isComposeActive = activity.isComposeWhereToActive()

                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    logger.w("RideCancelRestore: BottomSheet COLLAPSED. isBackFromVehicleListing=${activity.isBackFromVehicleListing}")
                    isExpandedPrepared = false
                    isFocusRequestedOnSlide = false
                    activity.searchHelper.resetState()
                    activity.updateWhereToSlideOffset(0f)
                    activity.showInAppBannerIfNeeded()
                    activity.fromDriver = false
                    Utils.hideKeyboard(activity)

                    // Reset start location to "Current Location" ONLY IF we aren't proceeding to Vehicle Listing.
                    // This preserves the user's selected location when they successfully transition to FindADriverScreen.
                    if (!activity.isFromDriver && !activity.isBackFromVehicleListing) {
                        val freshCurrentAddress = getCachedCurrentLocationLabel()

                        if (isComposeActive) {
                            // Compose handles its own collapsed UI — hide ALL XML content views
                            activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE

                            // Clear search state and reset focus request, AND clear source
                            activity.whereToState = activity.whereToState.copy(
                                sourceText = freshCurrentAddress,
                                isSearching = false,
                                sourceSearchResults = emptyList(),
                                destinationSearchResults = emptyList(),
                                sourceHasTyped = false,
                                destinationHasTyped = false,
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

                        // Sync global state and preferences to Current Location
                        if (activity.currentLatitude != 0.0 && activity.currentLongitude != 0.0) {
                            activity.sourceLatitude = activity.currentLatitude
                            activity.sourceLongitude = activity.currentLongitude
                            Preferences.save(activity, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                            Preferences.save(activity, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
                            Preferences.save(activity, Preferences.KEY_SOURCE_NAME, freshCurrentAddress)
                            logger.d("RideCancelRestore: synced source to live GPS (${activity.currentLatitude}, ${activity.currentLongitude})")
                        } else {
                            logger.w("RideCancelRestore: skipped source sync to (0,0) guard - maintaining last valid: (${activity.sourceLatitude}, ${activity.sourceLongitude})")
                        }
                        activity.updatePickupManualSelection(false)

                        activity.binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()
                        activity.binding!!.includeHomeInitial.editTextSearchInitial.clearFocus()
                        activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                        activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(freshCurrentAddress)
                    } else {
                        // User IS proceeding to Vehicle Listing — keep their source data but hide the sheet cleanly
                        if (isComposeActive) {
                            activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                            activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE

                            activity.whereToState = activity.whereToState.copy(
                                isSearching = false,
                                sourceSearchResults = emptyList(),
                                destinationSearchResults = emptyList(),
                                sourceHasTyped = false,
                                destinationHasTyped = false,
                                requestDestinationFocus = false,
                                selectAllDestination = false,
                                selectAllSource = false,
                                isSourceFocused = false,
                                isDestinationFocused = false,
                                showCurrentLocation = false
                            )
                        }
                    }

                    if (activity.isScheduleON) {
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.text = activity.scheduleDateTime
                    } else {
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.text = activity.getString(R.string.assigning_state_edit_text_hint)
                    }
                    activity.binding!!.includeHomeInitial.rrWhereTOBackground.background =
                        activity.getDrawable(R.drawable.rounded_dialog)
                    activity.updateHamburgerVisibilityForCurrentScreen()
                    activity.updateWhereToCashbackLayout("WHERE_TO_OPEN")
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    logger.w("RideCancelRestore: BottomSheet EXPANDED. isBackFromVehicleListing=${activity.isBackFromVehicleListing}")
                    activity.updateWhereToSlideOffset(1f)
                    activity.hideInAppBanner()

                    // Ensure state is prepared if slide was too fast for onSlide or if opened programmatically
                    prepareWhereToForExpansion(activity.currentEditFocus)

                    if (isComposeActive) {
                        // Compose handles its own expanded UI — hide ALL XML content views
                        activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE
                        activity.binding!!.includeHomeInitial.rrWhereTOBackground.background =
                            activity.getDrawable(R.drawable.plan_rounded_dialog)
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
                    activity.updateHamburgerVisibilityForCurrentScreen()
                    activity.updateWhereToCashbackLayout("SET_DESTINATION_OPEN")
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
                        sourceSearchResults = emptyList(),
                        destinationSearchResults = emptyList(),
                        sourceHasTyped = false,
                        destinationHasTyped = false
                    )
                }

                // Hide/show InApp popup banner based on slide direction
                if (slideOffset > 0.05f) {
                    activity.hideInAppBanner()
                }

                // When Compose is active, it handles its own animations via slideOffset —
                // skip all XML view manipulations to avoid visual overlap.
                if (activity.isComposeWhereToActive()) {
                    // Prepare expanded state (e.g. Current Location label) as soon as expansion starts
                    // instead of waiting for 100% (STATE_EXPANDED). This makes the transition smooth.
                    if (slideOffset > 0.05f) {
                        prepareWhereToForExpansion(requestDestinationFocus = false)
                    }

                    // Request keyboard focus when the sheet is almost fully expanded (0.85).
                    // This makes the keyboard appear to finish the slide animation smoothly.
                    if (slideOffset > 0.85f && !isFocusRequestedOnSlide) {
                        isFocusRequestedOnSlide = true
                        
                        // Use the preserved intent if available, otherwise fallback to current activity state.
                        // This prevents transient focus-grabs by other fields during expansion from 
                        // overriding the user's actual target.
                        val targetFocusIsDest = desiredFocusAfterExpand ?: activity.currentEditFocus
                        
                        activity.whereToState = if (targetFocusIsDest) {
                            activity.whereToState.copy(requestDestinationFocus = true, requestSourceFocus = false)
                        } else {
                            activity.whereToState.copy(requestSourceFocus = true, requestDestinationFocus = false)
                        }
                        logger.d("BottomSheetHelper: onSlide 0.85 - Triggering focus request (dest=$targetFocusIsDest, intent=$desiredFocusAfterExpand)")
                        desiredFocusAfterExpand = null // Consumed
                    }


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

    }

    /**
     * Opens the Where To bottom sheet.
     * @param focusDestination If true, auto-focus on the destination field
     *        (used when coming from schedule flow where source is already set).
     *        If false, default behavior — source field focused.
     */
    fun openWhereToBotoomSheet(focusDestination: Boolean = false) {
        try {
            activity.updateWhereToCashbackLayout("SET_DESTINATION_OPEN")
            activity.currentEditFocus = focusDestination
            desiredFocusAfterExpand = focusDestination
            isFocusRequestedOnSlide = false // Allow onSlide to trigger focus at the end of animation
            
            // Prepare the UI state immediately before starting the expand animation
            // to ensure fields look correct from the very first frame of the slide.
            // We pass requestDestinationFocus=false here because we want to trigger it 
            // only when the sheet is actually visible/expanded (via onSlide or immediate if already expanded).
            prepareWhereToForExpansion(requestDestinationFocus = false)

            if (HomeActivity.behaviorInitial!!.state == BottomSheetBehavior.STATE_EXPANDED) {
                // Already expanded, trigger focus immediately
                isFocusRequestedOnSlide = true
                activity.whereToState = if (focusDestination) {
                    activity.whereToState.copy(requestDestinationFocus = true, requestSourceFocus = false)
                } else {
                    activity.whereToState.copy(requestSourceFocus = true, requestDestinationFocus = false)
                }
                desiredFocusAfterExpand = null // Consumed
            } else {

                // NOW expand the sheet
                HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
            }

            if (activity.binding!!.includeHomeInitial.whereToLayout.visibility != View.VISIBLE) {
                activity.binding!!.includeHomeInitial.whereToLayout.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            logger.e("Error opening Where To bottom sheet", e)
        }
    }

    /**
     * Hydrates the Where To UI (both XML and Compose) with the correct source/destination
     * values based on preferences, cached location, and ride restoration state.
     */
    /**
     * Resets the preparation flag to allow re-hydrating the expanded state.
     * Useful when switching modes (e.g. from Distance Error back to Edit).
     */
    fun resetPreparation() {
        isExpandedPrepared = false
    }

    /**
     * This is called early during the slide transition to ensure a smooth, flicker-free
     * experience where the user immediately sees "Current Location" instead of a raw address.
     */
    fun prepareWhereToForExpansion(requestDestinationFocus: Boolean) {
        if (isExpandedPrepared) return
        isExpandedPrepared = true

        val focusDestination = activity.currentEditFocus

        try {
            val wasBackFromVehicleListing = activity.isBackFromVehicleListing
            // We will reset this at the end of the expansion process to ensure it persists through multiple UI passes
            if (!wasBackFromVehicleListing) {
                activity.searchHelper.resetState()
            }
            activity.noRegionDriverHelper.dismiss()
            activity.isBottomSheetSlide = true

            // Read Preferences for current state
            val lastConfirmedDestination = Preferences.get(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME") ?: ""
            val savedDestDisplayName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
            val savedDestName = when {
                lastConfirmedDestination.isNotBlank() -> {

                    lastConfirmedDestination
                }
                savedDestDisplayName.isNotBlank() -> {

                    savedDestDisplayName
                }
                else -> {

                    Preferences.get(activity, Preferences.KEY_DESTINATION_NAME) ?: ""
                }
            }

            val savedSourceName = Preferences.get(activity, Preferences.KEY_SOURCE_NAME) ?: ""
            val savedSourceLat = Preferences.get(activity, Preferences.KEY_SOURCE_LAT) ?: ""
            val savedSourceLng = Preferences.get(activity, Preferences.KEY_SOURCE_LONG) ?: ""

            // Determine source text: show saved custom address only if user explicitly selected it.
            val isBookAgain = Preferences.get(activity, Preferences.KEY_IS_BOOK_AGAIN_ACTIVE) == "true"
            val isSourceCustom = activity.isPickupProtectedFromGpsOverwrite()
            val isComingFromFindDriver = wasBackFromVehicleListing || 
                                        activity.openFindDriverFrom.isNotBlank() ||
                                        activity.rideStateManager.currentPanel == HomeRidePanel.FIND_DRIVER
            
            var sourceTextToSet: String = ""
            var destTextToSet: String = ""
            
            if (isBookAgain) {
                sourceTextToSet = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_PICKUP_ADDRESS) ?: ""
                
                // Fallback for destination from dedicated keys then standard keys
                val baDrop = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_DROP_ADDRESS) ?: ""
                val prefDropDisplay = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
                val prefDrop = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME) ?: ""
                
                destTextToSet = when {
                    baDrop.isNotBlank() -> baDrop
                    prefDropDisplay.isNotBlank() -> prefDropDisplay
                    prefDrop.isNotBlank() -> prefDrop
                    else -> ""
                }
                
                // Also restore coordinates immediately from dedicated keys
                val baSrcLat = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_PICKUP_LAT) ?: "0.0"
                val baSrcLng = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_PICKUP_LNG) ?: "0.0"
                val baDestLat = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_DROP_LAT) ?: "0.0"
                val baDestLng = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_DROP_LNG) ?: "0.0"
                
                activity.sourceLatitude = baSrcLat.toDoubleOrNull() ?: 0.0
                activity.sourceLongitude = baSrcLng.toDoubleOrNull() ?: 0.0
                activity.destinationLatitude = baDestLat.toDoubleOrNull() ?: 0.0
                activity.destinationLongitude = baDestLng.toDoubleOrNull() ?: 0.0
                
            } else {
                sourceTextToSet = if (isSourceCustom && savedSourceName.isNotEmpty()
                    && savedSourceName != activity.getString(R.string.current_location)) {
                    android.util.Log.d("WhereToSmoothness", "Using custom saved source: $savedSourceName")
                    savedSourceName
                } else {
                    val label = getCachedCurrentLocationLabel()
                    android.util.Log.d("WhereToSmoothness", "Using generic label for smoothness: $label")
                    label
                }

                val rawDestText = if (savedDestName.isNotBlank()) savedDestName else activity.selectedDestinationLocation?.address ?: ""
                destTextToSet = if (isComingFromFindDriver) {
                    resolveEditDestinationText(sourceTextToSet, rawDestText)
                } else {
                    ""
                }
            }

            if (destTextToSet.isNotBlank()) {
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, destTextToSet)
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY, destTextToSet)
                Preferences.save(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME", destTextToSet)
                
                if (isBookAgain) {
                    val baDestLat = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_DROP_LAT) ?: "0.0"
                    val baDestLng = Preferences.get(activity, Preferences.KEY_BOOK_AGAIN_DROP_LNG) ?: "0.0"
                    activity.destinationLatitude = baDestLat.toDoubleOrNull() ?: 0.0
                    activity.destinationLongitude = baDestLng.toDoubleOrNull() ?: 0.0
                } else {
                    val savedDestLat = Preferences.get(activity, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
                    val savedDestLng = Preferences.get(activity, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
                    activity.destinationLatitude = savedDestLat.toDoubleOrNull() ?: 0.0
                    activity.destinationLongitude = savedDestLng.toDoubleOrNull() ?: 0.0
                }
                
                if (activity.selectedDestinationLocation == null || isComingFromFindDriver) {
                    activity.selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                        address = destTextToSet,
                        lat = activity.destinationLatitude,
                        lng = activity.destinationLongitude,
                        source = com.inride.client.domain.models.LocationSource.SEARCH
                    )
                }
            } else if (!isComingFromFindDriver && !isBookAgain) {
                // ONLY clear if it's a fresh search sheet open, not a back/edit navigation
                activity.selectedDestinationLocation = null
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, "")
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY, "")
                Preferences.save(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME", "")
                Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, "0.0")
                Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, "0.0")
                activity.destinationLatitude = 0.0
                activity.destinationLongitude = 0.0
            }

            activity.setSkipNextSearchTrigger(true)

            val preservedSourceResults = if (wasBackFromVehicleListing) activity.whereToState.sourceSearchResults else emptyList()
            val preservedDestinationResults = if (wasBackFromVehicleListing) activity.whereToState.destinationSearchResults else emptyList()
            val sourceHasQuery = sourceTextToSet.trim().length >= 3
            val destinationHasQuery = destTextToSet.trim().length >= 3
            val shouldShowPreservedResults = wasBackFromVehicleListing && (
                (focusDestination && destinationHasQuery && preservedDestinationResults.isNotEmpty()) ||
                    (!focusDestination && sourceHasQuery && preservedSourceResults.isNotEmpty())
                )

            // Expansion hydrates fields from Preferences automatically
            activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(sourceTextToSet)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destTextToSet)

            // Sync Compose state
            val expandScheduleText = if (activity.isScheduleON) activity.scheduleDateTime else ""
            // Determine whether the source field is showing the "Current Location" default label
            // or a real custom address. This keeps isPickupUsingCurrentLocation in sync so
            // onSourceFocused knows whether to auto-clear the field when the user taps it.
            val cachedLocLabel = getCachedCurrentLocationLabel()
            val isPickupCurrentLoc = sourceTextToSet.isEmpty() || sourceTextToSet == cachedLocLabel
            activity.whereToState = activity.whereToState.copy(
                sourceText = sourceTextToSet,
                destinationText = destTextToSet,
                isSearching = isBookAgain || shouldShowPreservedResults,
                sourceSearchResults = preservedSourceResults,
                destinationSearchResults = preservedDestinationResults,
                sourceHasTyped = !isBookAgain && sourceHasQuery && preservedSourceResults.isNotEmpty(),
                destinationHasTyped = !isBookAgain && destinationHasQuery && preservedDestinationResults.isNotEmpty(),
                showCurrentLocation = false,
                requestDestinationFocus = requestDestinationFocus,
                selectAllDestination = isBookAgain || activity.openFindDriverFrom == "LONG_DISTANCE",
                isSourceFocused = !focusDestination,
                isDestinationFocused = focusDestination,
                isStartSearchActive = false, // Edit Route mode
                isDestinationSearchActive = false, // Edit Route mode
                isStartSearchInProgress = false,
                isDestinationSearchInProgress = false,
                slideOffset = 1.0f,
                isLoading = false,
                scheduleText = expandScheduleText,
                isPickupUsingCurrentLocation = isPickupCurrentLoc
            )
            
            android.util.Log.d("EDIT_ROUTE_PREFILL", "✍️ sourceName='${activity.whereToState.sourceText}', sourceLatLng=(${activity.sourceLatitude},${activity.sourceLongitude}), destinationName='${activity.whereToState.destinationText}', destinationLatLng=(${activity.destinationLatitude},${activity.destinationLongitude})")
            




            activity.refreshWhereToTabs()

            // Coordinate sync
            if (isSourceCustom && savedSourceLat.isNotEmpty() && savedSourceLat != "0.0") {
                activity.sourceLatitude = savedSourceLat.toDoubleOrNull() ?: activity.currentLatitude
                activity.sourceLongitude = savedSourceLng.toDoubleOrNull() ?: activity.currentLongitude
            } else {
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
                Preferences.save(activity, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                Preferences.save(activity, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
                Preferences.save(activity, Preferences.KEY_SOURCE_NAME, sourceTextToSet)
            }

            if (activity.isComposeWhereToActive()) {
                activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.GONE
                activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.GONE
                activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.GONE
                activity.binding?.menuImgView?.visibility = View.GONE
                activity.binding?.menuImgViewForNoInternet?.visibility = View.GONE
            }

            activity.updateHamburgerVisibilityForCurrentScreen()
            activity.forceComposeReLayout()
            
            Handler().post { 
                activity.setSkipNextSearchTrigger(false)
                activity.isBackFromVehicleListing = false 
            }
        } catch (e: Exception) {
            logger.e("Error preparing Where To expansion", e)
            activity.setSkipNextSearchTrigger(false)
        }
    }

    fun setUpTopAndBottomBehaviourPeekHght() {
        Handler().postDelayed(object : Runnable {
            override fun run() {
                val totalHght = activity.binding!!.includeHomeInitial.slidingLayoutInital!!.measuredHeight
                val totalPeekHeight: Int = HomeActivity.behaviorInitial!!.peekHeight
                val finalDefaultHgt = totalHght - totalPeekHeight

                val mVal = activity.binding!!.includeHomeInitial.topBarAnimation.measuredHeight - finalDefaultHgt
                val calcualtePerce = ((activity.screenHeight / 100.0f) * 22).toDouble()
                val mValWithPlus = mVal + calcualtePerce
                logger.d("PeekHeight Calculation: mValWithPlus=$mValWithPlus")
                activity.topBehaviour!!.setPeekHeight(0)

                HomeActivity.behaviorInitial!!.peekHeight = totalPeekHeight

                Handler().postDelayed(object : Runnable {
                    override fun run() {
                        HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
                        activity.topBehaviour!!.setState(TopSheetBehavior.STATE_COLLAPSED)
                    }
                }, 100)

                activity.binding!!.includeHomeInitial.topBarAnimation.requestLayout()
            }
        }, 100)
    }

    fun handleDispatchTouchEvent(ev: MotionEvent) {
        val currentState = activity.behaviorConfirm!!.getState()
        if (currentState == BottomSheetBehavior.STATE_EXPANDED) {
            val outRect = Rect()
            activity.binding!!.includeFindDriver.slidingLayoutConfirm.getGlobalVisibleRect(outRect)

            if (!outRect.contains(ev.rawX.toInt(), ev.rawY.toInt())) {
                activity.behaviorConfirm!!.setState(BottomSheetBehavior.STATE_COLLAPSED)
            }
        }
    }
}
