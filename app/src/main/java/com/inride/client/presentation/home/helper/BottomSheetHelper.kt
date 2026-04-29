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
            logger.w(
                "resolveEditDestinationText: detected mirrored source/destination. " +
                    "Using driver toolbar destination fallback."
            )
            return driverToolbarDestination
        }
        return resolved
    }

    /**
     * Fast non-blocking current-location label for UI hydration.
     * Never performs reverse geocode on the main thread.
     */
    private fun getCachedCurrentLocationLabel(): String {
        val cached = Preferences.get(activity, Preferences.KEY_CURRENT_LOCATION) ?: ""
        return if (cached.isNotBlank()) cached else activity.getString(R.string.current_location)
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
                        BottomSheetBehavior.STATE_COLLAPSED -> {
                            activity.behaviorConfirmButton!!.isHideable = false
                            activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                            activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        }
                        BottomSheetBehavior.STATE_EXPANDED -> {
                            // Expanded at 75% — hide payment bar
                            activity.behaviorConfirmButton!!.isHideable = true
                            activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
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
                    }
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        // Expanded (75% max): full vehicle list, payment hidden
                        activity.isVehicleSheetExpanded = true
                        activity.behaviorConfirmButton!!.isHideable = true
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                        activity.refreshVehicleLists()

                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                        activity.recyclerViewVehicleSecond!!.alpha = 0f
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicle!!.alpha = 1f
                        activity.isupDonw = true

                        activity.updateNativeRecenterVisibility(false)
                    }
                }
                if (activity.promoBannerState.isVisible) {
                    activity.binding!!.includeFindDriver.composePromoBanner.visibility = View.VISIBLE
                    activity.binding!!.includeFindDriver.composePromoBanner.alpha = 1f
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (activity.promoBannerState.isVisible) {
                    activity.binding!!.includeFindDriver.composePromoBanner.alpha = 1f
                }

                // Crossfade: collapsed list → full list between 0.0 → 0.3
                val listSwapProgress = (slideOffset / 0.3f).coerceIn(0f, 1f)
                activity.recyclerViewVehicleSecond!!.alpha = 1f - listSwapProgress
                activity.recyclerViewVehicle!!.alpha = listSwapProgress

                // Payment section: fade out as sheet expands (0.5→1.0)
                try {
                    val paymentAlpha = ((1f - slideOffset) / 0.5f).coerceIn(0f, 1f)
                    activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha =
                        if (slideOffset > 0.5f) paymentAlpha else 1f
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
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    logger.w("RideCancelRestore: BottomSheet EXPANDED. isBackFromVehicleListing=${activity.isBackFromVehicleListing}")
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
                        activity.binding!!.includeHomeInitial.rrWhereTOBackground.background =
                            activity.getDrawable(R.drawable.plan_rounded_dialog)

                        // Determine source text: "Current Location" unless user explicitly selected
                        val srcName = Preferences.get(activity.mContext, Preferences.KEY_SOURCE_NAME) ?: ""
                        val isCustomSrc = activity.isPickupProtectedFromGpsOverwrite()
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
                            val preservedSourceResults = activity.whereToState.sourceSearchResults
                            val preservedDestinationResults = activity.whereToState.destinationSearchResults
                            val lastConfirmedDestination = Preferences.get(activity.mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME") ?: ""
                            val destDisplayName = Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
                            val destNameFromPrefs = if (lastConfirmedDestination.isNotBlank()) {
                                lastConfirmedDestination
                            } else if (destDisplayName.isNotBlank()) {
                                destDisplayName
                            } else {
                                Preferences.get(activity.mContext, Preferences.KEY_DESTINATION_NAME) ?: ""
                            }
                            val destName = resolveEditDestinationText(srcText, destNameFromPrefs)
                            
                            logger.d("RideCancelRestore: restoring destination='$destName' from preferences (BackFromVehicle path)")
                            
                            if (destName.isNotBlank()) {
                                Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME, destName)
                                Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, destName)
                                Preferences.save(activity.mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", destName)
                            }
                            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destName)
                            val destinationHasQuery = destName.trim().length >= 3
                            val hasCachedDestinationResults = preservedDestinationResults.isNotEmpty()
                            activity.whereToState = activity.whereToState.copy(
                                sourceText = srcText,
                                destinationText = destName,
                                isSearching = destinationHasQuery && hasCachedDestinationResults,
                                sourceSearchResults = preservedSourceResults,
                                destinationSearchResults = preservedDestinationResults,
                                sourceHasTyped = srcText.trim().length >= 3 && preservedSourceResults.isNotEmpty(),
                                destinationHasTyped = destinationHasQuery && hasCachedDestinationResults,
                                showCurrentLocation = false,
                                requestDestinationFocus = true,
                                isSourceFocused = false,
                                isDestinationFocused = true,
                                isStartSearchActive = false,
                                isDestinationSearchActive = destinationHasQuery,
                                isStartSearchInProgress = false,
                                isDestinationSearchInProgress = destinationHasQuery && hasCachedDestinationResults,
                                selectAllDestination = true,
                                scheduleText = expandScheduleText
                            )
                        } else {
                            // Normal expand — clear destination for fresh entry
                            logger.d("RideCancelRestore: clearing destination for fresh entry (Normal path)")
                            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME, "")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_NAME_DISPLAY, "")
                            Preferences.save(activity.mContext, "KEY_LAST_CONFIRMED_DESTINATION_NAME", "")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_LAT, "0.0")
                            Preferences.save(activity.mContext, Preferences.KEY_DESTINATION_LONG, "0.0")
                            activity.destinationLatitude = 0.0
                            activity.destinationLongitude = 0.0
                            activity.whereToState = activity.whereToState.copy(
                                sourceText = srcText,
                                destinationText = "",
                                isSearching = false,
                                sourceSearchResults = emptyList(),
                                destinationSearchResults = emptyList(),
                                sourceHasTyped = false,
                                destinationHasTyped = false,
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
                    activity.updateHamburgerVisibilityForCurrentScreen()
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

        HomeActivity.behaviorInitial!!.removeBottomSheetCallback(object : BottomSheetCallback() {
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
                    logger.e("editTextSearchDestInitial2 KeyboardFocus: clear")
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
            val wasBackFromVehicleListing = activity.isBackFromVehicleListing
            if (!wasBackFromVehicleListing) {
                activity.searchHelper.resetState()
            }
            activity.noRegionDriverHelper.dismiss()
            activity.currentEditFocus = focusDestination
            activity.isBottomSheetSlide = true

            // Read Preferences for current state
            val lastConfirmedDestination = Preferences.get(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME") ?: ""
            val savedDestDisplayName = Preferences.get(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY) ?: ""
            val savedDestName = if (lastConfirmedDestination.isNotBlank()) {
                lastConfirmedDestination
            } else if (savedDestDisplayName.isNotBlank()) {
                savedDestDisplayName
            } else {
                Preferences.get(activity, Preferences.KEY_DESTINATION_NAME) ?: ""
            }
            logger.d(
                "openWhereToBotoomSheet: wasBackFromVehicleListing=$wasBackFromVehicleListing, " +
                    "lastConfirmedDest='$lastConfirmedDestination', " +
                    "savedDestDisplay='$savedDestDisplayName', " +
                    "savedDest='${Preferences.get(activity, Preferences.KEY_DESTINATION_NAME)}'"
            )
            val savedSourceName = Preferences.get(activity, Preferences.KEY_SOURCE_NAME) ?: ""
            val savedSourceLat = Preferences.get(activity, Preferences.KEY_SOURCE_LAT) ?: ""
            val savedSourceLng = Preferences.get(activity, Preferences.KEY_SOURCE_LONG) ?: ""

            // Determine source text: show saved custom address only if user explicitly selected it.
            // If not custom, default to the "Current Location" label immediately to avoid
            // flashing a previous address from a past ride session.
            val isSourceCustom = activity.isPickupProtectedFromGpsOverwrite()
            val sourceTextToSet: String
            if (isSourceCustom && savedSourceName.isNotEmpty()
                && savedSourceName != activity.getString(R.string.current_location)) {
                sourceTextToSet = savedSourceName
            } else {
                // Prefer resolved cached current address to avoid showing raw "Current Location" label.
                sourceTextToSet = getCachedCurrentLocationLabel()
            }

            // If coming back from vehicle listing, preserve the selected destination.
            // Otherwise, clear destination for a fresh selection.
            val destTextToSet: String
            if (wasBackFromVehicleListing) {
                // Priority: use persisted destination text from Preferences.
                // Fallback to in-memory model only when prefs are empty.
                val rawDestText = if (savedDestName.isNotBlank()) {
                    savedDestName
                } else {
                    activity.selectedDestinationLocation?.address ?: ""
                }
                destTextToSet = resolveEditDestinationText(sourceTextToSet, rawDestText)
                if (destTextToSet.isNotBlank()) {
                    Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, destTextToSet)
                    Preferences.save(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY, destTextToSet)
                    Preferences.save(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME", destTextToSet)
                }
                
                val savedDestLat = Preferences.get(activity, Preferences.KEY_DESTINATION_LAT) ?: "0.0"
                val savedDestLng = Preferences.get(activity, Preferences.KEY_DESTINATION_LONG) ?: "0.0"
                activity.destinationLatitude = savedDestLat.toDoubleOrNull() ?: 0.0
                activity.destinationLongitude = savedDestLng.toDoubleOrNull() ?: 0.0
                
                // Ensure LocationModel is populated if we only had Preferences
                if (activity.selectedDestinationLocation == null && destTextToSet.isNotEmpty()) {
                    activity.selectedDestinationLocation = com.inride.client.domain.models.LocationModel(
                        address = destTextToSet,
                        lat = activity.destinationLatitude,
                        lng = activity.destinationLongitude,
                        source = com.inride.client.domain.models.LocationSource.SEARCH
                    )
                }
            } else {
                // Normal expand — clear destination for fresh entry
                destTextToSet = ""
                activity.selectedDestinationLocation = null
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME, "")
                Preferences.save(activity, Preferences.KEY_DESTINATION_NAME_DISPLAY, "")
                Preferences.save(activity, "KEY_LAST_CONFIRMED_DESTINATION_NAME", "")
                Preferences.save(activity, Preferences.KEY_DESTINATION_LAT, "0.0")
                Preferences.save(activity, Preferences.KEY_DESTINATION_LONG, "0.0")
                activity.destinationLatitude = 0.0
                activity.destinationLongitude = 0.0
            }

            // Programmatic prefill should not trigger autocomplete API calls.
            activity.setSkipNextSearchTrigger(true)

            val preservedSourceResults = if (wasBackFromVehicleListing) activity.whereToState.sourceSearchResults else emptyList()
            val preservedDestinationResults = if (wasBackFromVehicleListing) activity.whereToState.destinationSearchResults else emptyList()
            val sourceHasQuery = sourceTextToSet.trim().length >= 3
            val destinationHasQuery = destTextToSet.trim().length >= 3
            val shouldShowPreservedResults = wasBackFromVehicleListing && (
                (focusDestination && destinationHasQuery && preservedDestinationResults.isNotEmpty()) ||
                    (!focusDestination && sourceHasQuery && preservedSourceResults.isNotEmpty())
                )

            // Update XML EditText values BEFORE expanding so they are ready when sheet slides up
            activity.binding!!.includeHomeInitial.editTextSearchInitial.setText(sourceTextToSet)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText(destTextToSet)

            // Sync Compose state BEFORE expanding
            activity.whereToState = activity.whereToState.copy(
                sourceText = sourceTextToSet,
                destinationText = destTextToSet,
                isSearching = shouldShowPreservedResults,
                sourceSearchResults = preservedSourceResults,
                destinationSearchResults = preservedDestinationResults,
                sourceHasTyped = sourceHasQuery && preservedSourceResults.isNotEmpty(),
                destinationHasTyped = destinationHasQuery && preservedDestinationResults.isNotEmpty(),
                showCurrentLocation = false,
                requestDestinationFocus = true,
                isSourceFocused = !focusDestination,
                isDestinationFocused = focusDestination,
                isStartSearchActive = !focusDestination && sourceHasQuery,
                isDestinationSearchActive = focusDestination && destinationHasQuery,
                isStartSearchInProgress = !focusDestination && sourceHasQuery && preservedSourceResults.isNotEmpty(),
                isDestinationSearchInProgress = focusDestination && destinationHasQuery && preservedDestinationResults.isNotEmpty()
            )

            // Refresh tab data so items are always available
            activity.refreshWhereToTabs()

            // NOW expand the sheet
            activity.binding?.menuImgView?.visibility = View.GONE
            activity.binding?.menuImgViewForNoInternet?.visibility = View.GONE
            HomeActivity.behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
            activity.updateHamburgerVisibilityForCurrentScreen()

            // IMPORTANT: coordinate decision MUST mirror the text decision above.
            // isSourceCustom == true  → user explicitly picked a custom address → use saved coords.
            // isSourceCustom == false → source is "Current Location" → ALWAYS use fresh GPS,
            //   even if KEY_SOURCE_LAT contains stale coordinates from a previous session
            //   in a different city/country (e.g. Saudi Arabia from a past booking).
            if (isSourceCustom && savedSourceLat.isNotEmpty() && savedSourceLat != "0.0") {
                // User explicitly selected a custom pickup — preserve those coordinates.
                activity.sourceLatitude = savedSourceLat.toDoubleOrNull() ?: activity.currentLatitude
                activity.sourceLongitude = savedSourceLng.toDoubleOrNull() ?: activity.currentLongitude
            } else {
                // "Current Location" mode — always use fresh GPS and wipe any stale saved coords
                // so they cannot leak into API calls or future sheet opens.
                activity.sourceLatitude = activity.currentLatitude
                activity.sourceLongitude = activity.currentLongitude
                Preferences.save(activity, Preferences.KEY_SOURCE_LAT, activity.currentLatitude.toString())
                Preferences.save(activity, Preferences.KEY_SOURCE_LONG, activity.currentLongitude.toString())
                Preferences.save(activity, Preferences.KEY_SOURCE_NAME, sourceTextToSet)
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
                logger.e("llWhereTo measuredHeight=${activity.binding!!.includeHomeInitial.topBarAnimation.measuredHeight}")
                activity.topBehaviour!!.setPeekHeight(activity.binding!!.includeHomeInitial.topBarAnimation.measuredHeight)
                activity.binding!!.includeHomeInitial.topBarAnimation.requestLayout()

                // When Compose is active, focus is handled by Compose FocusRequester
                if (!activity.isComposeWhereToActive() && focusDestination) {
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                }
            }
            // Re-enable search trigger after programmatic text updates are done.
            Handler().post { activity.setSkipNextSearchTrigger(false) }
        } catch (e12: Exception) {
            logger.e("Error opening Where To bottom sheet", e12)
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
