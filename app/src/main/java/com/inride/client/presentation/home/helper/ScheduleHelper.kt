package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Intent
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.github.florent37.singledateandtimepicker.SingleDateAndTimePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.inride.client.Models.regionfare.Region
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.R
import com.inride.client.Utils.DateOperations
import com.inride.client.presentation.offeryourfare.OfferYourFareActivityNew
import com.inride.client.adapters.VehiclesRegionAdapter
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.home.ui.SchedulePickerSheet
import com.inride.client.presentation.home.ui.SchedulePickerResult
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
import com.inride.client.presentation.theme.InRideTheme
import retrofit2.Response
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ScheduleHelper(private val activity: HomeActivityNew) {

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
                if (selectedRegion != null && activity.vehiclesRegionAdapter != null) {
                    callScheduleRideApi(activity.vehiclesRegionAdapter!!)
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
        Log.i("SchedulePicker", "display=${result.displayText} formatted=${result.formattedDateTime}")

        if (isFromFindDriver) {
            activity.binding!!.includeFindDriver.llNowFindDSchedule!!.visibility = View.GONE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.text = activity.scheduleDateTime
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

        if (isFromFindDriver) {
            callApiGetRegionFareFromSchedule()
        }
    }

    private fun handleScheduleCancel(isFromFindDriver: Boolean) {
        activity.isScheduleON = false
        activity.singleClickScheduleRIde = true
        activity.scheduleDateTime = ""
        activity.scheduleDateTimeFormate = ""

        activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
        activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
        activity.SchedulebottomSheetDialog!!.dismiss()

        if (isFromFindDriver) {
            activity.binding!!.includeFindDriver.llNowFindDSchedule!!.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.visibility = View.GONE
            callApiGetRegionFareFromSchedule()
        } else {
            activity.binding!!.includeHomeInitial.slidingLayoutInital!!.visibility = View.VISIBLE
        }
    }

    //new Schedule aman
    fun ConfirmScheduleDialog(response: Response<ScheduleNewModel?>) {
        activity.binding!!.includeFindDriver.RRLoader!!.visibility = View.GONE
        activity.binding!!.includeFindDriver.buttonConfirmSchedule!!.isClickable = true
        activity.binding!!.includeFindDriver.buttonConfirmSchedule!!.isEnabled = true
        activity.ConfirmSchedulebottomSheetDialog = BottomSheetDialog(activity)
        activity.ConfirmSchedulebottomSheetDialog!!.setContentView(R.layout.confirm_schedule_dialog_layout)
        activity.ConfirmSchedulebottomSheetDialog!!.setCancelable(false)
        val buttonManaegRide =
            activity.ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.buttonManaegRide)
        val ok = activity.ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.ok)
        val txt_scheduleTime =
            activity.ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.txt_scheduleTime)
        val tvPickup2 = activity.ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.tvPickup2)
        val tvDropLoc = activity.ConfirmSchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.tvDropLoc)
        txt_scheduleTime!!.text = activity.scheduleDateTime
        tvPickup2!!.text = response.body()!!.data.pickupLocationAddress
        tvDropLoc!!.text = response.body()!!.data.dropLocationAddress


        ok!!.setOnClickListener(View.OnClickListener { v: View? ->
            activity.ConfirmSchedulebottomSheetDialog!!.dismiss()
            activity.isScheduleON = false
            activity.scheduleDateTime = ""
            activity.scheduleDateTimeFormate = ""
            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
            activity.binding!!.includeFindDriver.imgDestinationBack!!.performClick()
        })

        buttonManaegRide!!.setOnClickListener(View.OnClickListener { v: View? ->
            activity.scheduleDateTime = ""
            activity.scheduleDateTimeFormate = ""
            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
            activity.binding!!.includeFindDriver.imgDestinationBack!!.performClick()
            activity.ConfirmSchedulebottomSheetDialog!!.dismiss()
            val `in` = Intent(activity.mContext, RideTransactionsActivityNew::class.java)
            `in`.putExtra("type", "2")
            activity.startActivity(`in`)
        })
        activity.ConfirmSchedulebottomSheetDialog!!.show()
    }

    fun gotoOfferFareActivity(mRegionFromFare: Region?) {
        val gson = Gson()
        val selectedRegionData = gson.toJson(mRegionFromFare)

        val i = Intent(activity.mContext, OfferYourFareActivityNew::class.java)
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
        val sdf = SimpleDateFormat("EEE dd MMM H:mm a", Locale.ENGLISH)
        activity.scheduleDateTime = sdf.format(date)
    }

    fun callScheduleRideApi(vehiclesRegionAdapter: VehiclesRegionAdapter) {
        activity.apiHelper.callScheduleRideApi(vehiclesRegionAdapter)
    }

    fun callApiGetRegionFareFromSchedule() {
        activity.apiHelper.callApiGetRegionFareFromSchedule()
    }

    companion object {
        fun getFormattedDateTime(scheduleDateTime: String?): String {
            val date = DateOperations.parseDateChange(scheduleDateTime)
            return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
        }

        fun getFormattedCurrentDateTime(scheduleDateTime: String?): String {
            val date = DateOperations.CurrentDateChange(scheduleDateTime)
            return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR)
        }
    }
}
