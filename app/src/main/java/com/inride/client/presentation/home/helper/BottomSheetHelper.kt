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
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.inride.client.R
import com.inride.client.common.TopSheetBehavior
import com.inride.client.common.TopSheetBehavior.TopSheetCallback
import com.inride.client.common.Utils
import com.inride.client.presentation.home.HomeActivityNew

class BottomSheetHelper(private val activity: HomeActivityNew) {

    fun setupBehaviorConfirmCallbacks() {
        activity.behaviorConfirm!!.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        // Collapsed: show collapsed list (3 items) + payment visible
                        activity.behaviorConfirmButton!!.isHideable = false
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                        activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        if (activity.vehiclesRegionAdapter != null) activity.refreshVehicleLists()

                        // Show collapsed list, hide full list
                        activity.recyclerViewVehicle!!.visibility = View.GONE
                        activity.recyclerViewVehicle!!.alpha = 0f
                        activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicleSecond!!.animate().alpha(1f).start()
                        activity.isupDonw = false
                    }
                    BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                        // Half-expanded: show full vehicle list + payment still visible
                        activity.behaviorConfirmButton!!.isHideable = false
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_EXPANDED)
                        activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha = 1f
                        activity.refreshVehicleLists()

                        // Show full vehicle list, hide collapsed list
                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                        activity.recyclerViewVehicleSecond!!.alpha = 0f
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicle!!.animate().alpha(1f).start()
                        activity.isupDonw = true
                    }
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        // Fully expanded: all vehicles, payment HIDDEN
                        activity.behaviorConfirmButton!!.isHideable = true
                        activity.behaviorConfirmButton!!.setState(BottomSheetBehavior.STATE_HIDDEN)
                        activity.refreshVehicleLists()

                        // Full vehicle list visible
                        activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                        activity.recyclerViewVehicleSecond!!.alpha = 0f
                        activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                        activity.recyclerViewVehicle!!.animate().alpha(1f).start()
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

                // halfExpandedRatio = 0.55, so:
                // slideOffset 0.0 → collapsed, ~0.55 → half, 1.0 → expanded
                // Crossfade: collapsed list → full list between 0.0 → 0.3
                val listSwapProgress = (slideOffset / 0.3f).coerceIn(0f, 1f)
                activity.recyclerViewVehicleSecond!!.alpha = 1f - listSwapProgress
                activity.recyclerViewVehicle!!.alpha = listSwapProgress

                if (listSwapProgress >= 1f) {
                    activity.recyclerViewVehicleSecond!!.visibility = View.GONE
                    activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                } else if (listSwapProgress <= 0f) {
                    activity.recyclerViewVehicle!!.visibility = View.GONE
                    activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                } else {
                    activity.recyclerViewVehicle!!.visibility = View.VISIBLE
                    activity.recyclerViewVehicleSecond!!.visibility = View.VISIBLE
                }

                // Payment section: fade out approaching expanded (0.7→1.0)
                // DO NOT call setState here — it fights with 3-state snapping.
                // Only use alpha for smooth visual transition during slide.
                // Actual hide/show is handled in onStateChanged.
                val paymentAlpha = ((1f - slideOffset) / 0.3f).coerceIn(0f, 1f)
                // paymentAlpha: 1.0 at offset ≤ 0.7, fades to 0.0 at offset = 1.0
                try {
                    activity.binding!!.includeFindDriver.slidingLayoutBottomConfirm.alpha =
                        if (slideOffset > 0.7f) paymentAlpha else 1f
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
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    Log.e("BottomSheetBehavior", "STATE_COLLAPSED")
                    activity.updateWhereToSlideOffset(0f)
                    activity.showInAppBannerIfNeeded()

                    activity.fromDriver = false
                    TransitionManager.beginDelayedTransition(activity.binding!!.includeHomeInitial.llWhereTo, AutoTransition())
                    activity.binding!!.includeHomeInitial.llWhereTo.animate().alpha(1.0f).start()
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.animate().alpha(0.0f).start()
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.animate().alpha(0.0f).start()
                    Utils.hideKeyboard(activity)
                    activity.binding!!.includeHomeInitial.llWhereTo.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.clearFocus()
                    activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")
                    if (activity.isScheduleON) {
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.text = activity.scheduleDateTime
                    } else {
                        activity.binding!!.includeHomeInitial.textScheduleTimeDate.text =
                            activity.getString(R.string.assigning_state_edit_text_hint)
                    }
                    TransitionManager.beginDelayedTransition(
                        activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms,
                        AutoTransition()
                    )
                    TransitionManager.beginDelayedTransition(
                        activity.binding!!.includeHomeInitial.llWhereSourceForBottoms,
                        AutoTransition()
                    )
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    Log.e("BottomSheetBehavior", "STATE_EXPANDED")
                    activity.updateWhereToSlideOffset(1f)
                    activity.hideInAppBanner()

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
                    activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.VISIBLE

                    // Delay keyboard until Set Destination slide-down animation completes
                    Handler().postDelayed({
                        activity.binding!!.includeHomeInitial.editTextSearchDestInitial.requestFocus()
                        Utils.showKeyboard(activity, activity.binding!!.includeHomeInitial.editTextSearchDestInitial)
                    }, 400)
                }
            }

            @SuppressLint("WrongConstant")
            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                // Update Compose Where-To UI with current slide offset
                activity.updateWhereToSlideOffset(slideOffset)

                // Hide/show InApp popup banner based on slide direction
                if (slideOffset > 0.05f) {
                    activity.hideInAppBanner()
                }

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
                    activity.binding!!.includeHomeInitial.vvLineinitial12.visibility = View.GONE
                    activity.binding!!.includeHomeInitial.llWhereDestinationForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.llWhereSourceForBottoms.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.imgCollepseSheet.visibility = View.VISIBLE
                    activity.binding!!.includeHomeInitial.textScheduleTimeDate.visibility = View.VISIBLE
                    try {
                        val imm = activity.getSystemService(AppCompatActivity.INPUT_METHOD_SERVICE) as InputMethodManager
                        imm.hideSoftInputFromWindow(
                            activity.binding!!.includeHomeInitial.imgCollepseSheet.windowToken,
                            InputMethodManager.RESULT_UNCHANGED_SHOWN
                        )
                    } catch (e: Exception) {
                    }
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
            HomeActivityNew.behaviorInitial!!.setState(BottomSheetBehavior.STATE_EXPANDED)
            activity.binding!!.includeHomeInitial.editTextSearchDestInitial.setText("")

            Handler().post {
                Log.e("AmanRajhans", "llWhereTo")
                activity.topBehaviour!!.setPeekHeight(activity.binding!!.includeHomeInitial.topBarAnimation.measuredHeight)
                activity.binding!!.includeHomeInitial.topBarAnimation.requestLayout()

                // When focusing destination, request focus on destination EditText
                if (focusDestination) {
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