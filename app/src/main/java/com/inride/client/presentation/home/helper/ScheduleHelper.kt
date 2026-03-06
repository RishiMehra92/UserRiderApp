package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Intent
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.github.florent37.singledateandtimepicker.SingleDateAndTimePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.inride.client.Models.regionfare.Region
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.R
import com.inride.client.Utils.DateOperations
import com.inride.client.activity.OfferYourFareActivity
import com.inride.client.adapters.VehiclesRegionAdapter
import com.inride.client.presentation.home.HomeActivityNew
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew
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
        activity.SchedulebottomSheetDialog = BottomSheetDialog(activity)
        activity.SchedulebottomSheetDialog!!.setContentView(R.layout.schedule_dialog_layout)
        activity.SchedulebottomSheetDialog!!.setCancelable(false)
        val currentdate = Date()
        val calendar = Calendar.getInstance()
        calendar.setTime(currentdate)
        calendar.add(Calendar.HOUR, 2)
        val currentDate = calendar.getTime()
        val singleDateAndTimePicker =
            activity.SchedulebottomSheetDialog!!.findViewById<SingleDateAndTimePicker?>(R.id.single_day_picker)
        singleDateAndTimePicker!!.setCustomLocale(Locale.forLanguageTag("EN"))
        singleDateAndTimePicker.setDefaultDate(currentDate)
        singleDateAndTimePicker.setMinDate(currentDate)


        val changeListener =
            SingleDateAndTimePicker.OnDateChangedListener { displayed: String?, date: Date? ->
                display(date!!)
            }

        singleDateAndTimePicker.addOnDateChangedListener(changeListener)


        activity.buttonScheduleTime =
            activity.SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.buttonScheduleTime)
        activity.cancelTxtView = activity.SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.cancelTxtView)
        if (activity.isScheduleON) {
            activity.cancelTxtView!!.text = activity.getString(R.string.set_current_date)
        } else {
            activity.cancelTxtView!!.text = activity.getString(R.string.cancel)
        }

        activity.cancelTxtView!!.setOnClickListener(View.OnClickListener { v: View? ->
            activity.isScheduleON = false
            activity.scheduleDateTime = ""
            activity.scheduleDateTimeFormate = ""
            activity.SchedulebottomSheetDialog!!.dismiss()

            activity.binding!!.includeHomeInitial.slidingLayoutInital!!.visibility = View.VISIBLE
            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
            activity.singleClickScheduleRIde = true
        })

        activity.buttonScheduleTime!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (!activity.scheduleDateTime.equals("", ignoreCase = true)) {
                try {
                    Log.e("scheduleDateTime===", activity.scheduleDateTime)
                    val outputFormat = "yyyy-MM-dd HH:mm:ss"
                    // Parse input date
                    val inputFormatter = SimpleDateFormat("EEE dd MMM H:mm", Locale.ENGLISH)
                    var date = inputFormatter.parse(activity.scheduleDateTime)
                    // Get the current year
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    // Set the current year to the parsed date
                    val ScheduleCalendar = Calendar.getInstance()
                    ScheduleCalendar.setTime(date)
                    ScheduleCalendar.set(Calendar.YEAR, currentYear)
                    date = ScheduleCalendar.getTime()

                    // Format the date to the desired output format
                    val outputFormatter = SimpleDateFormat(outputFormat, Locale.ENGLISH)
                    val outputDate = outputFormatter.format(date)

                    activity.scheduleDateTimeFormate = outputDate
                    Log.i("Current Date+", activity.scheduleDateTimeFormate)
                } catch (e: ParseException) {
                    e.printStackTrace()
                }
                activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.GONE
                activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.VISIBLE
                activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.text = activity.scheduleDateTime
                activity.isScheduleON = true
                activity.SchedulebottomSheetDialog!!.dismiss()
                activity.binding!!.includeHomeInitial.slidingLayoutInital!!.visibility = View.VISIBLE
                activity.singleClickScheduleRIde = true
                getCurretDateAndTimeForRide(activity.scheduleDateTime)

            }
        })
        activity.SchedulebottomSheetDialog!!.show()
    }


    fun openScheduleDialogFromFindDriver() {
        activity.SchedulebottomSheetDialog = BottomSheetDialog(activity)
        activity.SchedulebottomSheetDialog!!.setContentView(R.layout.schedule_dialog_layout)
        activity.SchedulebottomSheetDialog!!.setCancelable(false)
        activity.SchedulebottomSheetDialog!!.window!!.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
        )
        activity.SchedulebottomSheetDialog!!.getBehavior().isDraggable = false
        activity.SchedulebottomSheetDialog!!.getBehavior().maxHeight = 600 * 3


        //new Date picker and set 2 hours later time
        val currentdate = Date()
        val calendar = Calendar.getInstance()
        calendar.setTime(currentdate)
        calendar.add(Calendar.HOUR, 2)
        val currentDateWith2Hour = calendar.getTime()
        val singleDateAndTimePicker =
            activity.SchedulebottomSheetDialog!!.findViewById<SingleDateAndTimePicker?>(R.id.single_day_picker)
        singleDateAndTimePicker!!.setDefaultDate(currentDateWith2Hour)
        singleDateAndTimePicker.setMinDate(currentDateWith2Hour)
        singleDateAndTimePicker.setCustomLocale(Locale.ENGLISH)
        val changeListener =
            SingleDateAndTimePicker.OnDateChangedListener { displayed: String?, date: Date? ->
                display(date!!)
            }

        singleDateAndTimePicker.addOnDateChangedListener(changeListener)
        activity.buttonScheduleTime =
            activity.SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.buttonScheduleTime)
        activity.cancelTxtView = activity.SchedulebottomSheetDialog!!.findViewById<TextView?>(R.id.cancelTxtView)
        if (activity.isScheduleON) {
            activity.cancelTxtView!!.text = activity.getString(R.string.set_current_date)
        } else {
            activity.cancelTxtView!!.text = activity.getString(R.string.cancel)
        }

        activity.cancelTxtView!!.setOnClickListener(View.OnClickListener { v: View? ->
            activity.isScheduleON = false
            activity.singleClickScheduleRIde = true
            activity.scheduleDateTime = ""
            activity.scheduleDateTimeFormate = ""
            activity.binding!!.includeHomeInitial.txtNewScheduleView!!.visibility = View.VISIBLE
            activity.binding!!.includeHomeInitial.txtScheduleTimeView!!.visibility = View.GONE
            activity.SchedulebottomSheetDialog!!.dismiss()
            activity.binding!!.includeFindDriver.llNowFindDSchedule!!.visibility = View.VISIBLE
            activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.visibility = View.GONE
            callApiGetRegionFareFromSchedule()
        })

        activity.buttonScheduleTime!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (!activity.scheduleDateTime.equals("", ignoreCase = true)) {
                try {
                    val outputFormat = "yyyy-MM-dd HH:mm:ss"
                    // Parse input date
                    val inputFormatter = SimpleDateFormat("EEE dd MMM h:mm a", Locale.ENGLISH)
                    var date = inputFormatter.parse(activity.scheduleDateTime)
                    // Get the current year
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    // Set the current year to the parsed date
                    val ScheduleCalendar = Calendar.getInstance()
                    ScheduleCalendar.setTime(date)
                    ScheduleCalendar.set(Calendar.YEAR, currentYear)
                    date = ScheduleCalendar.getTime()

                    // Format the date to the desired output format
                    val outputFormatter = SimpleDateFormat(outputFormat, Locale.ENGLISH)
                    val outputDate = outputFormatter.format(date)

                    activity.scheduleDateTimeFormate = outputDate
                    Log.i("Current Date+", activity.scheduleDateTimeFormate)
                } catch (e: ParseException) {
                    e.printStackTrace()
                }


                activity.binding!!.includeFindDriver.llNowFindDSchedule!!.visibility = View.GONE
                activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.visibility = View.VISIBLE
                activity.binding!!.includeFindDriver.txtfindDriverScheduleTime!!.text = activity.scheduleDateTime
                activity.isScheduleON = true
                activity.SchedulebottomSheetDialog!!.dismiss()
                getCurretDateAndTimeForRide(activity.scheduleDateTime)
                activity.singleClickScheduleRIde = true
                callApiGetRegionFareFromSchedule()
            }
        })
        activity.SchedulebottomSheetDialog!!.show()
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
