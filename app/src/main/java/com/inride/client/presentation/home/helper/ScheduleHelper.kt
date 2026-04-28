package com.inride.client.presentation.home.helper

import android.content.Intent
import com.inride.client.core.util.AppLogger
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.presentation.schedule.ScheduleNewModel
import com.inride.client.core.util.DateOperations
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.offeryourfare.OfferYourFareActivity
import com.inride.client.presentation.home.ui.ConfirmScheduleSheet
import com.inride.client.presentation.home.ui.ScheduleConfirmData
import com.inride.client.presentation.home.ui.SchedulePickerSheet
import com.inride.client.presentation.home.ui.SchedulePickerResult
import com.inride.client.presentation.ridehistory.RideTransactionsActivity
import com.inride.client.presentation.theme.InRideTheme
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ScheduleHelper(private val activity: HomeActivity) {
    private val logger = AppLogger.create<ScheduleHelper>()
    private var liveAvailabilitySnapshot: Map<Int, LiveAvailability> = emptyMap()

    private data class LiveAvailability(
        val busy: Boolean,
        val nearestDriverEta: Int?,
        val nearestDriverDistance: String?
    )

    fun setupScheduleClickListeners() {
        //aman schedule
        activity.binding!!.includeHomeInitial.llSchedule!!.setOnClickListener(View.OnClickListener { v: View? ->
            /*Intent i = new Intent(mContext, AndroidDatabaseManager.class);
            startActivity(i);*/
            if (activity.singleClickScheduleRIde) {
                activity.singleClickScheduleRIde = false
                openScheduleDialog()
            }
        })
        activity.binding!!.includeFindDriver.llFinddriverScheduleride!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (activity.singleClickScheduleRIde) {
                activity.singleClickScheduleRIde = false
                openScheduleDialogFromFindDriver()
            }
        })
    }

    fun setupConfirmScheduleClickListener() {
        activity.binding!!.includeFindDriver.buttonConfirmSchedule!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                // Find selected region from Compose-managed region lists for schedule
                @Suppress("UNCHECKED_CAST")
                val selectedRegion = (activity.regions as? ArrayList<Region>)?.firstOrNull { it.isSelected }
                if (selectedRegion != null) {
                    activity.ensureNotificationPermissionBeforeRide {
                        callScheduleRideApi(selectedRegion)
                    }
                }
            }
        })
    }

    fun openScheduleDialog() {
        val dialog = BottomSheetDialog(activity)
        activity.SchedulebottomSheetDialog = dialog
        dialog.setCancelable(false)

        val composeView = ComposeView(activity).apply {
            setContent {
                InRideTheme {
                    SchedulePickerSheet(
                        isScheduleOn = activity.isScheduleON,
                        onConfirm = { result ->
                            handleScheduleConfirm(result, isFromFindDriver = false)
                        },
                        onCancel = {
                            handleScheduleCancel(isFromFindDriver = false)
                        }
                    )
                }
            }
        }

        dialog.setContentView(composeView)
        // Set lifecycle owner on the dialog's decorView so ComposeView can find it
        dialog.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(activity)
            decorView.setViewTreeSavedStateRegistryOwner(activity)
        }
        dialog.show()
    }


    fun openScheduleDialogFromFindDriver() {
        val dialog = BottomSheetDialog(activity)
        activity.SchedulebottomSheetDialog = dialog
        dialog.setCancelable(false)
        dialog.getBehavior().isDraggable = false
        dialog.getBehavior().maxHeight = 600 * 3

        val composeView = ComposeView(activity).apply {
            setContent {
                InRideTheme {
                    SchedulePickerSheet(
                        isScheduleOn = activity.isScheduleON,
                        onConfirm = { result ->
                            handleScheduleConfirm(result, isFromFindDriver = true)
                        },
                        onCancel = {
                            handleScheduleCancel(isFromFindDriver = true)
                        }
                    )
                }
            }
        }

        dialog.setContentView(composeView)
        // Set lifecycle owner on the dialog's decorView so ComposeView can find it
        dialog.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(activity)
            decorView.setViewTreeSavedStateRegistryOwner(activity)
        }
        dialog.show()
    }

    // ─── Shared Compose picker callbacks ────────────────────────

    private fun handleScheduleConfirm(result: SchedulePickerResult, isFromFindDriver: Boolean) {
        activity.scheduleDateTime = result.displayText
        activity.scheduleDateTimeFormate = result.formattedDateTime
        logger.i("SchedulePicker display=${result.displayText} formatted=${result.formattedDateTime}")

        if (isFromFindDriver) {
            activity.binding!!.includeFindDriver.llNowFindDSchedule!!.visibility = View.GONE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.text = activity.scheduleDateTime
            hidePromoForSchedule()
        } else {
            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.GONE
            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.VISIBLE
            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.text = activity.scheduleDateTime
            activity.binding!!.includeHomeInitial.slidingLayoutInital!!.visibility = View.VISIBLE
        }

        activity.isScheduleON = true
        activity.SchedulebottomSheetDialog!!.dismiss()
        activity.singleClickScheduleRIde = true
        getCurretDateAndTimeForRide(activity.scheduleDateTime)

        // Update Compose state with schedule text
        activity.whereToState = activity.whereToState.copy(
            scheduleText = result.displayText
        )

        if (isFromFindDriver) {
            captureLiveAvailabilitySnapshot()
            callApiGetRegionFareFromSchedule()
        } else {
            // Expand the existing Where To bottom sheet with destination focused
            // (source is already set to current location from schedule flow)
            activity.openWhereToBotoomSheet(focusDestination = true)
        }
    }

    private fun handleScheduleCancel(isFromFindDriver: Boolean) {
        activity.isScheduleON = false
        activity.singleClickScheduleRIde = true
        activity.scheduleDateTime = ""
        activity.scheduleDateTimeFormate = ""

        // Clear Compose schedule text
        activity.whereToState = activity.whereToState.copy(scheduleText = "")

        activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
        activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
        activity.SchedulebottomSheetDialog!!.dismiss()

        if (isFromFindDriver) {
            activity.binding!!.includeFindDriver.llNowFindDSchedule!!.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.visibility = View.GONE
            restorePromoAfterScheduleCancel()
            restoreLiveAvailabilitySnapshot()
            showCurrentVehicleListImmediately()
            activity.callApiGetRegionFare(showShimmer = false)
        } else {
            activity.binding!!.includeHomeInitial.slidingLayoutInital!!.visibility = View.VISIBLE
        }
    }

    private fun captureLiveAvailabilitySnapshot() {
        liveAvailabilitySnapshot = activity.regions
            .filterNotNull()
            .mapNotNull { region ->
                val id = region.regionId ?: return@mapNotNull null
                id to LiveAvailability(
                    busy = region.busy,
                    nearestDriverEta = region.nearestDriverEta,
                    nearestDriverDistance = region.nearestDriverDistance
                )
            }
            .toMap()
        logger.d("ScheduleCancel: captured live availability for ${liveAvailabilitySnapshot.size} regions")
    }

    private fun restoreLiveAvailabilitySnapshot() {
        if (liveAvailabilitySnapshot.isEmpty()) return
        val restoreList: (ArrayList<Region?>) -> Unit = { list ->
            list.filterNotNull().forEach { region ->
                val availability = liveAvailabilitySnapshot[region.regionId] ?: return@forEach
                region.busy = availability.busy
                region.nearestDriverEta = availability.nearestDriverEta
                region.nearestDriverDistance = availability.nearestDriverDistance
            }
        }
        restoreList(activity.regions)
        restoreList(activity.Oldregions)
        restoreList(activity.Secondregions)
        logger.d("ScheduleCancel: restored live availability snapshot")
    }

    private fun showCurrentVehicleListImmediately() {
        activity.isRegionFareLoading = false
        activity.shimmerLayout?.stopShimmer()
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.stopShimmer()
        activity.shimmer_view_container_two?.stopShimmer()
        activity.shimmerLayout?.visibility = View.GONE
        activity.binding!!.includeFindDriver.shimmerViewContainerCarList.visibility = View.GONE
        activity.shimmer_view_dialogFindDriverConfirm?.visibility = View.GONE

        activity.binding!!.includeFindDriver.rrPaymentView.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.buttonConfirmRequest.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.buttonConfirmSchedule.visibility = View.GONE
        activity.binding!!.includeFindDriver.btnConfirmRequestDisabled.visibility = View.GONE

        val currentState = activity.behaviorConfirm?.state
        if (currentState == com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_HALF_EXPANDED ||
            currentState == com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
        ) {
            activity.recyclerViewVehicle?.visibility = View.VISIBLE
            activity.recyclerViewVehicleSecond?.visibility = View.GONE
        } else {
            activity.recyclerViewVehicle?.visibility = View.GONE
            activity.recyclerViewVehicleSecond?.visibility = View.VISIBLE
        }
        activity.refreshVehicleLists()
        activity.refreshDriverMarkers()
        activity.startDriverLookupPolling()
    }

    private fun hidePromoForSchedule() {
        activity.binding!!.includeFindDriver.llPromoCode.visibility = View.GONE
        activity.binding!!.includeFindDriver.relPromoCodeView.visibility = View.GONE
        activity.promoHelper.hidePromoBanner()
        logger.d("SchedulePromo: hidden promo UI while schedule ride is active")
    }

    private fun restorePromoAfterScheduleCancel() {
        activity.binding!!.includeFindDriver.llPromoCode.visibility = View.VISIBLE
        activity.binding!!.includeFindDriver.tvEnterCode.text =
            if (activity.appliedPromo == 0) {
                activity.getString(com.inride.client.R.string.enter_code)
            } else {
                activity.getString(com.inride.client.R.string.coupon_applied_new)
            }
        if (activity.appliedPromo == 0) {
            activity.checkPromoAppliedStrip()
        }
        logger.d("SchedulePromo: restored promo UI after schedule cancel")
    }

    //new Schedule aman — Compose version
    fun ConfirmScheduleDialog(response: Response<ScheduleNewModel?>) {
        activity.binding!!.includeFindDriver.RRLoader!!.visibility = View.GONE
        activity.binding!!.includeFindDriver.buttonConfirmSchedule!!.isClickable = true
        activity.binding!!.includeFindDriver.buttonConfirmSchedule!!.isEnabled = true

        val dialog = BottomSheetDialog(activity)
        activity.ConfirmSchedulebottomSheetDialog = dialog
        dialog.setCancelable(false)

        val data = response.body()?.data
        val confirmData = ScheduleConfirmData(
            pickupAddress = data?.pickupLocationAddress ?: "",
            dropAddress = data?.dropLocationAddress ?: "",
            scheduleDateTime = activity.scheduleDateTime
        )

        val composeView = ComposeView(activity).apply {
            setContent {
                InRideTheme {
                    ConfirmScheduleSheet(
                        data = confirmData,
                        onOkayClick = {
                            dialog.dismiss()
                            activity.isScheduleON = false
                            activity.scheduleDateTime = ""
                            activity.scheduleDateTimeFormate = ""
                            activity.whereToState = activity.whereToState.copy(scheduleText = "")
                            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
                            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
                            activity.binding!!.includeFindDriver.imgDestinationBack!!.performClick()
                        },
                        onManageRideClick = {
                            activity.scheduleDateTime = ""
                            activity.scheduleDateTimeFormate = ""
                            activity.whereToState = activity.whereToState.copy(scheduleText = "")
                            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
                            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
                            activity.binding!!.includeFindDriver.imgDestinationBack!!.performClick()
                            dialog.dismiss()
                            val intent = Intent(activity.mContext, RideTransactionsActivity::class.java)
                            intent.putExtra("type", "2")
                            activity.startActivity(intent)
                        }
                    )
                }
            }
        }

        dialog.setContentView(composeView)
        // Set lifecycle owner so ComposeView can find it
        dialog.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(activity)
            decorView.setViewTreeSavedStateRegistryOwner(activity)
        }
        dialog.show()
    }

    fun gotoOfferFareActivity(mRegionFromFare: Region?) {
        val gson = Gson()
        val selectedRegionData = gson.toJson(mRegionFromFare)

        val i = Intent(activity.mContext, OfferYourFareActivity::class.java)
        i.putExtra("latitude", activity.sourceLatitude)
        i.putExtra("longitude", activity.sourceLongitude)
        i.putExtra("op_drop_latitude", activity.destinationLatitude)
        i.putExtra("op_drop_longitude", activity.destinationLongitude)
        i.putExtra("currency", activity.mCurrency)
        i.putExtra("selectedRegionData", selectedRegionData)
        activity.startActivityForResult(i, 1001)
    }

    fun getCurretDateAndTimeForRide(scheduleDate: String?): Long {
        val currentdate = SimpleDateFormat("yyyy-MM-dd HH:mm a", Locale.getDefault())
        val cdate = currentdate.format(Date())
        val start_date: String = getFormattedCurrentDateTime(cdate)
        val end_date: String = getFormattedDateTime(scheduleDate)
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm")
        try {
            val d1 = sdf.parse(start_date)
            val d2 = sdf.parse(end_date)
            val difference_In_Time = d2!!.time - d1!!.time
            (difference_In_Time / (1000 * 60)) % 60

            val difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24

            (difference_In_Time / (1000L * 60 * 60 * 24 * 365))

            (difference_In_Time / (1000 * 60 * 60 * 24)) % 365
            return difference_In_Hours
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return 0
    }

    fun display(date: Date) {
        val sdf = SimpleDateFormat("d MMM, h:mm a", Locale.ENGLISH)
        activity.scheduleDateTime = sdf.format(date)
    }

    fun callScheduleRideApi(selectedRegion: Region) {
        activity.apiHelper.callScheduleRideApi(selectedRegion)
    }

    fun callApiGetRegionFareFromSchedule() {
        activity.apiHelper.callApiGetRegionFareFromSchedule()
    }

    companion object {
        fun getFormattedDateTime(scheduleDateTime: String?): String {
            val date = DateOperations.parseDateChange(scheduleDateTime ?: "")
            return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
        }

        fun getFormattedCurrentDateTime(scheduleDateTime: String?): String {
            val date = DateOperations.CurrentDateChange(scheduleDateTime ?: "")
            return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
        }
    }
}
