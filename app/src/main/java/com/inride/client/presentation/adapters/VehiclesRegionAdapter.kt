package com.inride.client.presentation.adapters

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.common.reflect.TypeToken
import com.google.gson.GsonBuilder
import com.inride.client.domain.models.regionfare.Region
import com.inride.client.domain.models.settingModel.CityHourlyRate
import com.inride.client.R
import com.inride.client.core.util.DiscountedFareTextView
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.MyBottomSheetDialog
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.dialog.DialogPopup
import com.inride.client.presentation.home.HomeActivityNew
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class VehiclesRegionAdapter(
    var mContext: Context,
    fragmentManager: FragmentManager,
    regions: ArrayList<Region?>?,
    currency: String,
    behaviorConfirm: BottomSheetBehavior<*>,
    Oldregions: ArrayList<Region?>?,
    Secondregions: ArrayList<Region?>,
    vehiclesSecondRegionAdapter: VehiclesSecondRegionAdapter,
    isScheduleON: Boolean
) : RecyclerView.Adapter<VehiclesRegionAdapter.ViewHolder?>() {
    private var regions: ArrayList<Region?>? = ArrayList<Region?>()
    private var Oldregions: ArrayList<Region?>? = ArrayList<Region?>()
    private var Secondregions = ArrayList<Region?>()
    private val showRegionFares = false
    var currency: String
    var isScheduleON: Boolean
    private val buttonClick = 0
    private val fragmentManager: FragmentManager


    var behaviorConfirm: BottomSheetBehavior<*>
    var vehiclesSecondRegionAdapter: VehiclesSecondRegionAdapter

    init {
        this.regions = regions
        this.fragmentManager = fragmentManager
        this.Oldregions = Oldregions
        this.Secondregions = Secondregions
        this.isScheduleON = isScheduleON
        this.vehiclesSecondRegionAdapter = vehiclesSecondRegionAdapter
        if (regions != null && regions.size > 0) {
            for (i in regions!!.indices) {
                val region = regions!!.get(i)
                if (region != null) {
                    if (i == 0) {
                        region.isSelected = true
                    } else {
                        region.isSelected = false
                    }
                    if (region.nearestDriverEta == 0) {
                        region.busy = true
                    } else {
                        region.busy = false
                    }

                    val se = setSelectedHour(region)
                    region.hourlyPos = se
                }
            }
            (mContext as HomeActivityNew).changeConfirmButtonName(regions!!.get(0)?.regionName)
            //((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
        }

        if (Oldregions != null && Oldregions.size > 0) {
            for (i in Oldregions!!.indices) {
                val region = Oldregions!!.get(i)
                if (region != null) {
                    if (i == 0) {
                        region.isSelected = true
                    } else {
                        region.isSelected = false
                    }
                    if (region.nearestDriverEta == 0) {
                        region.busy = true
                    } else {
                        region.busy = false
                    }

                    val se = setSelectedHour(region)
                    region.hourlyPos = se
                }
            }
            (mContext as HomeActivityNew).changeConfirmButtonName(Oldregions!!.get(0)?.regionName)
            // ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
        }
        this.currency = currency
        this.behaviorConfirm = behaviorConfirm
    }

    fun setSelectedHour(regionObj: Region?): Int {
        if (regionObj == null) return 0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(
                mContext,
                Preferences.HOURLY_LIST
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.size > 0) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates.get(i)!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates.get(i)!!.hourlyRate != null && cityHourlyRates.get(i)!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates.get(i)!!.hourlyRate!!.indices) {
                            if (regionObj.slot_matched == cityHourlyRates.get(i)!!
                                    .hourlyRate!![j]!!.id
                            ) {
                                Log.e(
                                    "SlotMatchID",
                                    regionObj.slot_matched
                                        .toString() + "," + cityHourlyRates.get(i)!!.hourlyRate!![j]!!.id + "," + j
                                )
                                return j
                            }
                        }
                    }
                }
            }
        }
        return 0
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        var v: View? = null
        v = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_vehicle_region, parent, false)
        return ViewHolder(v)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val region: Region?
        if (behaviorConfirm.getState() == BottomSheetBehavior.STATE_COLLAPSED) {
            region = regions!!.get(position)
        } else {
            region = Oldregions!!.get(position)
        }
        if (region == null) return


        if (region.isHourly) {
            holder.relative.visibility = View.GONE
            holder.relativeHourly.visibility = View.VISIBLE
            Picasso.get()
                .load(region.image_houry)
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTabHourly)

            Picasso.get()
                .load(region.image_houry)
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab_newHourly)

            holder.textViewVehicleNameHourly.text = region?.regionName
            holder.tvSeatsValueHourly.text = " " + region.maxPeople



            if (currency.equals("SAR", ignoreCase = true)) {
                val drawable = AppCompatResources.getDrawable(
                    mContext,
                    R.drawable.saudi_riyal_symbol
                ) // SVG supported
                if (drawable != null) {
                    val width = 37 // your desired width in pixels
                    val height = 40 // your desired height in pixels
                    drawable.setBounds(0, 0, width, height) // set custom size
                    val finalFareString = priceWithImage(region, drawable)
                    holder.tvVehicleFareHourly.setText(
                        finalFareString,
                        TextView.BufferType.SPANNABLE
                    )
                }
            } else {
                val finalFareString = checkHoursTimeDistance(region)
                holder.tvVehicleFareHourly.text = finalFareString
            }




            if (region.isIncreaseDec == 1) {
                holder.tvHourlyText.text = region.houry_fare_desc
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.red))
            } else if (region.isIncreaseDec == 2) {
                holder.tvHourlyText.text = region.max_houry_error_message
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.red))
            } else {
                holder.tvHourlyText.text = region.houry_fare_desc
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.black))
            }

            val hourLyTime = checkTime(region)

            holder.tvTimeHourly.text = convertHoursToMinutesIfBelowOne(hourLyTime)

            if (!isScheduleON) {
                holder.imgTimeHourly.visibility = View.VISIBLE
                holder.tvETAHourly.visibility = View.VISIBLE
                if (region.isSelected) {
                    // if (!isScheduleON) {
                    holder.tvSeatsValueHourly.visibility = View.VISIBLE
                    holder.imgSeatHourly.visibility = View.VISIBLE
                    if (region.busy) {
                        holder.relativeHourly.background = mContext.getDrawable(R.drawable.vehicle_list_unselected)
                        holder.relative_Shedow.visibility = View.VISIBLE
                    } else {
                        holder.relativeHourly.background = mContext.getDrawable(R.drawable.vehicle_list_bg_selected)
                        //}
                    }

                    Log.e("HEYYYY", "INNNN")

                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("6", regions, position)
                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relativeHourly.background = mContext.getDrawable(R.drawable.vehicle_list_bg)
                    holder.relative_Shedow.visibility = View.GONE
                }
                if (region.busy) {
                    holder.relDecrease.alpha = 0.5f
                    holder.relIncrease.alpha = 0.5f
                    holder.tvSeatsValueHourly.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    holder.tvVehicleFareHourly.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    holder.textViewVehicleNameHourly.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETAHourly.text = mContext.getString(R.string.busy)
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new)
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new)
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {
                    holder.relDecrease.alpha = 1f
                    holder.relIncrease.alpha = 1f
                    holder.imgTimeHourly.visibility = View.VISIBLE
                    holder.tvETAHourly.visibility = View.VISIBLE
                    holder.tvSeatsValueHourly.setTextColor(
                        mContext.resources.getColor(R.color.black)
                    )
                    holder.tvVehicleFareHourly.setTextColor(
                        mContext.resources.getColor(R.color.black)
                    )
                    holder.textViewVehicleNameHourly.setTextColor(
                        mContext.resources.getColor(R.color.black)
                    )


                    holder.tvETAHourly.text = region.nearestDriverEta.toString() + " " + mContext.resources
                        .getString(R.string.min) + " " + mContext.resources
                        .getString(R.string.away)
                    holder.relative_Shedow.visibility = View.GONE
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected) {
                        holder.relativeHourly.background = mContext.resources.getDrawable(R.drawable.vehicle_list_bg_selected)
                        holder.imgTimeHourly.setImageResource(R.drawable.ic_time_pink_new)
                        holder.imgSeatHourly.setImageResource(R.drawable.ic_people_new)
                    } else {
                        holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new)
                        holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new)
                        holder.imageViewTabHourly.visibility = View.VISIBLE
                        holder.imageViewTab_newHourly.visibility = View.GONE
                        holder.relativeHourly.background = mContext.resources.getDrawable(R.drawable.vehicle_list_bg)
                    }
                }
            } else {
                holder.imgTimeHourly.visibility = View.GONE
                holder.tvETAHourly.visibility = View.GONE
                if (region.isSelected) {
                    holder.tvSeatsValueHourly.visibility = View.VISIBLE
                    holder.imgSeatHourly.visibility = View.VISIBLE
                    holder.relativeHourly.background = mContext.getDrawable(R.drawable.vehicle_list_bg_selected)
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_time_pink_new)
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_people_new)
                } else {
                    holder.relativeHourly.background = mContext.getDrawable(R.drawable.vehicle_list_bg)
                    holder.relative_Shedow.visibility = View.GONE
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new)
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new)
                    holder.imageViewTabHourly.visibility = View.VISIBLE
                    holder.imageViewTab_newHourly.visibility = View.GONE
                }
            }
        } else {
            holder.relative.visibility = View.VISIBLE
            holder.relativeHourly.visibility = View.GONE

            Picasso.get()
                .load(region.images?.historyIcon)
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab)

            Picasso.get()
                .load(region.images?.historyIcon)
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab_new)

            holder.textViewVehicleName.text = region?.regionName

            val fare = Math.round((region.fare ?: 0).toFloat())
            if (region.promo_applied != 0) {
                val promofare = Math.round(region.after_promo_fare ?: 0.0).toInt()
                holder.tvVehicleFareStrike.visibility = View.VISIBLE
                holder.txt_fareAdjustable.visibility = View.VISIBLE


                if (currency.equals("SAR", ignoreCase = true)) {
                    val drawable = AppCompatResources.getDrawable(
                        mContext,
                        R.drawable.saudi_riyal_symbol
                    ) // SVG supported
                    if (drawable != null) {
                        val width = 37 // your desired width in pixels
                        val height = 40 // your desired height in pixels
                        drawable.setBounds(0, 0, width, height) // set custom size

                        val ssb = SpannableStringBuilder()
                        val start = ssb.length
                        ssb.append(" ") // Important: add space first
                        val end = ssb.length

                        val imageSpan = ImageSpan(drawable, ImageSpan.ALIGN_CENTER)
                        ssb.setSpan(imageSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        ssb.append("  ") // This space will be replaced with the image
                        ssb.append(fare.toString() + " ")

                        holder.tvVehicleFareStrike.setText(ssb, TextView.BufferType.SPANNABLE)

                        val ssbPromo = SpannableStringBuilder()
                        val startPromo = ssbPromo.length
                        ssbPromo.append(" ") // Important: add space first
                        val endPromo = ssbPromo.length

                        ssbPromo.setSpan(
                            imageSpan,
                            startPromo,
                            endPromo,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        ssbPromo.append("  ") // This space will be replaced with the image
                        ssbPromo.append(promofare.toString() + " ")

                        holder.tvVehicleFare.setText(ssbPromo, TextView.BufferType.SPANNABLE)
                    }
                } else {
                    holder.tvVehicleFareStrike.text = currency + " " + fare
                    holder.tvVehicleFare.text = currency + " " + promofare + ""
                }
            } else {
                holder.tvVehicleFareStrike.visibility = View.GONE
                holder.txt_fareAdjustable.visibility = View.VISIBLE

                if (currency.equals("SAR", ignoreCase = true)) {
                    val drawable = AppCompatResources.getDrawable(
                        mContext,
                        R.drawable.saudi_riyal_symbol
                    ) // SVG supported
                    if (drawable != null) {
                        val width = 37 // your desired width in pixels
                        val height = 40 // your desired height in pixels
                        drawable.setBounds(0, 0, width, height) // set custom size

                        val ssb = SpannableStringBuilder()
                        val start = ssb.length
                        ssb.append(" ") // Important: add space first
                        val end = ssb.length

                        val imageSpan = ImageSpan(drawable, ImageSpan.ALIGN_CENTER)
                        ssb.setSpan(imageSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        ssb.append(" ")
                        ssb.append(fare.toString() + " ")

                        holder.tvVehicleFare.setText(ssb, TextView.BufferType.SPANNABLE)
                    }
                } else {
                    holder.tvVehicleFare.text = currency + " " + fare + ""
                }
            }

            if (!isScheduleON) {
                holder.imgTime.visibility = View.VISIBLE
                holder.tvETA.visibility = View.VISIBLE
                if (region.isSelected) {
                    // if (!isScheduleON) {
                    holder.tvSeatsValue.visibility = View.VISIBLE
                    holder.imgSeat.visibility = View.VISIBLE
                    if (region.busy) {
                        holder.relative.background = mContext.getDrawable(R.drawable.vehicle_list_unselected)
                        holder.relative_Shedow.visibility = View.VISIBLE
                    } else {
                        holder.relative.background = mContext.getDrawable(R.drawable.vehicle_list_bg_selected)
                        //}
                    }

                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("6", regions, position)
                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relative.background = mContext.getDrawable(R.drawable.vehicle_list_bg)
                    holder.relative_Shedow.visibility = View.GONE
                }


                if (region.busy) {
                    holder.tvSeatsValue.text = region.maxPeople.toString() + ""
                    holder.imgInfo.alpha = 0.5f

                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.greyText))
                    holder.txt_fareAdjustable.background = mContext.getDrawable(R.drawable.button_capsule_gray)


                    holder.tvSeatsValue.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    holder.tvVehicleFare.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    holder.textViewVehicleName.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    holder.tvETA.setTextColor(
                        mContext.resources.getColor(R.color.text_color_light)
                    )
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETA.text = mContext.getString(R.string.busy)
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new)
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new)
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {
                    var timeToReachCustomer = 0
                    var timeToReachDestination = 0

                    timeToReachCustomer = region.nearestDriverEta ?: 0
                    timeToReachDestination = region.rideTime ?: 0

                    val currentTimeNow = Calendar.getInstance()
                    println("Current time now : " + currentTimeNow.getTime())
                    currentTimeNow.add(
                        Calendar.MINUTE,
                        (timeToReachCustomer + timeToReachDestination)
                    )
                    val tenMinsFromNow = currentTimeNow.getTime()
                    val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
                    val currentDateandTime = sdf.format(tenMinsFromNow)

                    holder.tvSeatsValue.text = region.maxPeople
                        .toString() + " • " + mContext.getString(R.string.arrived_by) + " " + currentDateandTime

                    holder.imgInfo.alpha = 1.0f
                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.white))
                    holder.txt_fareAdjustable.background = mContext.getDrawable(R.drawable.button_capsule)

                    holder.imgTime.visibility = View.VISIBLE
                    holder.tvETA.visibility = View.VISIBLE

                    holder.tvSeatsValue.setTextColor(
                        mContext.resources.getColor(R.color.black)
                    )
                    holder.tvVehicleFare.setTextColor(
                        mContext.resources.getColor(R.color.black)
                    )
                    holder.textViewVehicleName.setTextColor(
                        mContext.resources.getColor(R.color.black)
                    )
                    holder.tvETA.setTextColor(mContext.resources.getColor(R.color.black))


                    holder.tvETA.text = (region.nearestDriverEta ?: 0).toString() + " " + mContext.resources
                        .getString(R.string.min) + " " + mContext.getString(R.string.away)
                    holder.relative_Shedow.visibility = View.GONE
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected) {
                        holder.txt_fareAdjustable.visibility = View.VISIBLE
                        holder.relative.background = mContext.resources.getDrawable(R.drawable.vehicle_list_bg_selected)
                        holder.imgTime.setImageResource(R.drawable.ic_time_pink_new)
                        holder.imgSeat.setImageResource(R.drawable.ic_people_new)
                    } else {
                        holder.txt_fareAdjustable.visibility = View.VISIBLE
                        holder.imgTime.setImageResource(R.drawable.ic_grey_time_new)
                        holder.imgSeat.setImageResource(R.drawable.ic_seat_new)
                        holder.imageViewTab.visibility = View.VISIBLE
                        holder.imageViewTab_new.visibility = View.GONE
                        holder.relative.background = mContext.resources.getDrawable(R.drawable.vehicle_list_bg)
                    }
                }
            } else {
                holder.imgTime.visibility = View.GONE
                holder.tvETA.visibility = View.GONE
                if (region.isSelected) {
                    holder.tvSeatsValue.visibility = View.VISIBLE
                    holder.imgSeat.visibility = View.VISIBLE
                    holder.relative.background = mContext.getDrawable(R.drawable.vehicle_list_bg_selected)
                    holder.imgTime.setImageResource(R.drawable.ic_time_pink_new)
                    holder.imgSeat.setImageResource(R.drawable.ic_people_new)
                } else {
                    holder.relative.background = mContext.getDrawable(R.drawable.vehicle_list_bg)
                    holder.relative_Shedow.visibility = View.GONE
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new)
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new)
                    holder.imageViewTab.visibility = View.VISIBLE
                    holder.imageViewTab_new.visibility = View.GONE
                }
            }
        }


        holder.relIncrease.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (!region.busy) {
                    if (getHourlyRateSize(region) == (region.hourlyPos + 1)) {
                        region.isIncreaseDec = 2
                    } else {
                        region.isIncreaseDec = 0
                        val updatePos = region.hourlyPos + 1
                        region.hourlyPos = updatePos
                    }
                    notifyDataSetChanged()
                }
            }
        })

        holder.relDecrease.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (!region.busy) {
                    if (region.hourlyPos == setSelectedHour(region)) {
                        region.isIncreaseDec = 1
                    } else {
                        region.isIncreaseDec = 0
                        val updatePos = region.hourlyPos - 1
                        region.hourlyPos = updatePos
                    }
                    notifyDataSetChanged()
                }
            }
        })

        holder.relative.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                if (MyApplication.getInstance().isOnline()) {
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED)
                    if (region.isSelected) {
                        val bottomSheet = MyBottomSheetDialog.newInstance(region, false)
                        bottomSheet.show(fragmentManager, "BottomSheet")
                    } else {
                        for (i in regions!!.indices) {
                            regions!!.get(i)?.isSelected = false
                        }

                        region.isSelected = true

                        if (position == 0) {
                            regions!!.clear()
                            regions!!.addAll(Oldregions!!)

                            val handler = Handler(Looper.getMainLooper())
                            handler.postDelayed(object : Runnable {
                                override fun run() {
                                    (mContext as HomeActivityNew).changeConfirmButtonName(
                                        regions!!.get(
                                            position
                                        )?.regionName
                                    )
                                    (mContext as HomeActivityNew).changeTimeInMarkerRegion(
                                        "3",
                                        regions,
                                        position
                                    )
                                }
                            }, 400)
                        } else {
                            regions!!.remove(region)
                            regions!!.add(1, region)
                            notifyDataSetChanged()
                            (mContext as HomeActivityNew).changeConfirmButtonName(
                                regions!!.get(1)?.regionName
                            )
                            (mContext as HomeActivityNew).changeTimeInMarkerRegion("4", regions, 1)
                        }
                        notifyDataSetChanged()

                        Secondregions.clear()
                        Secondregions.addAll(regions!!)
                        val handler = Handler(Looper.getMainLooper())
                        handler.postDelayed(object : Runnable {
                            override fun run() {
                                vehiclesSecondRegionAdapter.notifyDataSetChanged()
                            }
                        }, 200)
                    }
                    Log.e("clicked main button", "----------")
                } else {
                    DialogPopup.alertPopup(
                        mContext,
                        "",
                        mContext.getString(R.string.connection_lost_desc)
                    )
                }
            }
        })

        holder.relativeHourly.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                if (MyApplication.getInstance().isOnline()) {
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED)

                    if (region.isSelected) {
                        val bottomSheet = MyBottomSheetDialog.newInstance(region, true)
                        bottomSheet.show(fragmentManager, "BottomSheet")
                    } else {
                        for (i in regions!!.indices) {
                            regions!!.get(i)?.isSelected = false
                        }

                        region.isSelected = true

                        if (position == 0) {
                            regions!!.clear()
                            regions!!.addAll(Oldregions!!)

                            val handler = Handler(Looper.getMainLooper())
                            handler.postDelayed(object : Runnable {
                                override fun run() {
                                    (mContext as HomeActivityNew).changeConfirmButtonName(
                                        regions!!.get(
                                            position
                                        )?.regionName
                                    )
                                    (mContext as HomeActivityNew).changeTimeInMarkerRegion(
                                        "3",
                                        regions,
                                        position
                                    )
                                }
                            }, 400)
                        } else {
                            regions!!.remove(region)
                            regions!!.add(1, region)
                            notifyDataSetChanged()
                            (mContext as HomeActivityNew).changeConfirmButtonName(
                                regions!!.get(1)?.regionName
                            )
                            (mContext as HomeActivityNew).changeTimeInMarkerRegion("4", regions, 1)
                        }
                        notifyDataSetChanged()

                        Secondregions.clear()
                        Secondregions.addAll(regions!!)
                        val handler = Handler(Looper.getMainLooper())
                        handler.postDelayed(object : Runnable {
                            override fun run() {
                                vehiclesSecondRegionAdapter.notifyDataSetChanged()
                            }
                        }, 200)
                    }
                    Log.e("clicked main button", "----------")
                } else {
                    DialogPopup.alertPopup(
                        mContext,
                        "",
                        mContext.getString(R.string.connection_lost_desc)
                    )
                }
            }
        })


        holder.frameForClickHourly.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                Log.e("Selected====", region.isSelected.toString() + "")
                if (region.isSelected) {
                    val bottomSheet = MyBottomSheetDialog.newInstance(region, true)
                    bottomSheet.show(fragmentManager, "BottomSheet")
                } else {
                    for (i in regions!!.indices) {
                        regions!!.get(i)?.isSelected = false
                    }

                    region.isSelected = true

                    (mContext as HomeActivityNew).changeConfirmButtonName(
                        regions!!.get(position)?.regionName
                    )
                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("8", regions, position)
                    notifyDataSetChanged()
                }
            }
        })

        holder.frameForClick.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                Log.e("Selected====", region.isSelected.toString() + "")
                if (region.isSelected) {
                    val bottomSheet = MyBottomSheetDialog.newInstance(region, false)
                    bottomSheet.show(fragmentManager, "BottomSheet")
                } else {
                    for (i in regions!!.indices) {
                        regions!!.get(i)?.isSelected = false
                    }

                    region.isSelected = true

                    (mContext as HomeActivityNew).changeConfirmButtonName(
                        regions!!.get(position)?.regionName
                    )
                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("8", regions, position)
                    notifyDataSetChanged()
                }
            }
        })

        holder.txt_fareAdjustable.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (region.isSelected) {
                    (mContext as HomeActivityNew).gotoOfferFareActivity(region)
                }
            }
        })
    }

    override fun getItemCount(): Int {
        return regions!!.size
    }

    val selectedRegion: Region?
        get() {
            if (regions != null && regions!!.size > 0) {
                for (i in regions!!.indices) {
                    if (regions!!.get(i)?.isSelected == true) return regions!!.get(i)
                }
                return regions!!.get(0)
            } else {
                return Region()
            }
        }


    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var relative: RelativeLayout
        var imageViewTab: ImageView
        var relative_Shedow: RelativeLayout
        var imageViewTab_new: ImageView
        var imageViewSelected: ImageView?
        var tvETA: TextView
        var textViewVehicleName: TextView
        var tvVehicleFare: TextView
        var tvOfferTag: TextView
        var tvVehicleFareStrike: DiscountedFareTextView
        var imgSeat: ImageView
        var imgTime: ImageView
        var tvSeatsValue: TextView
        var txt_fareAdjustable: TextView
        var imgInfo: ImageView


        var relativeHourly: RelativeLayout
        var imageViewTabHourly: ImageView
        var imageViewTab_newHourly: ImageView
        var imageViewSelectedHourly: ImageView?
        var tvETAHourly: TextView
        var textViewVehicleNameHourly: TextView
        var tvVehicleFareHourly: TextView
        var imgSeatHourly: ImageView
        var imgTimeHourly: ImageView
        var tvSeatsValueHourly: TextView
        var tvHourlyText: TextView
        var tvTimeHourly: TextView
        var relIncrease: RelativeLayout
        var relDecrease: RelativeLayout
        var frameForClickHourly: FrameLayout
        var frameForClick: FrameLayout


        init {
            txt_fareAdjustable = itemView.findViewById<TextView>(R.id.txt_fareAdjustable)
            imgSeat = itemView.findViewById<ImageView>(R.id.imgSeat)
            imgTime = itemView.findViewById<ImageView>(R.id.imgTime)
            tvSeatsValue = itemView.findViewById<TextView>(R.id.tvSeatsValue)
            relative = itemView.findViewById<View?>(R.id.relative) as RelativeLayout
            relative_Shedow = itemView.findViewById<View?>(R.id.relative_Shedow) as RelativeLayout
            imageViewTab = itemView.findViewById<View?>(R.id.imageViewTab) as ImageView
            imageViewTab_new = itemView.findViewById<View?>(R.id.imageViewTab_new) as ImageView
            imageViewSelected = itemView.findViewById<View?>(R.id.imageViewSelected) as ImageView?
            textViewVehicleName = itemView.findViewById<View?>(R.id.textViewVehicleName) as TextView
            tvETA = itemView.findViewById<View?>(R.id.tvETA) as TextView
            tvVehicleFare = itemView.findViewById<View?>(R.id.tvVehicleFare) as TextView
            tvOfferTag = itemView.findViewById<View?>(R.id.tvOfferTag) as TextView
            tvVehicleFareStrike =
                itemView.findViewById<View?>(R.id.tvVehicleFareStrike) as DiscountedFareTextView
            frameForClick = itemView.findViewById<FrameLayout>(R.id.frameForClick)
            imgInfo = itemView.findViewById<ImageView>(R.id.imgInfo)


            imgSeatHourly = itemView.findViewById<ImageView>(R.id.imgSeatHourly)
            imgTimeHourly = itemView.findViewById<ImageView>(R.id.imgTimeHourly)
            tvSeatsValueHourly = itemView.findViewById<TextView>(R.id.tvSeatsValueHourly)
            relativeHourly = itemView.findViewById<View?>(R.id.relativeHourly) as RelativeLayout
            imageViewTabHourly = itemView.findViewById<View?>(R.id.imageViewTabHourly) as ImageView
            imageViewTab_newHourly =
                itemView.findViewById<View?>(R.id.imageViewTab_newHourly) as ImageView
            imageViewSelectedHourly =
                itemView.findViewById<View?>(R.id.imageViewSelectedHourly) as ImageView?
            textViewVehicleNameHourly =
                itemView.findViewById<View?>(R.id.textViewVehicleNameHourly) as TextView
            tvETAHourly = itemView.findViewById<View?>(R.id.tvETAHourly) as TextView
            tvVehicleFareHourly = itemView.findViewById<View?>(R.id.tvVehicleFareHourly) as TextView
            tvHourlyText = itemView.findViewById<View?>(R.id.tvHourlyText) as TextView
            tvTimeHourly = itemView.findViewById<View?>(R.id.tvTimeHourly) as TextView
            relIncrease = itemView.findViewById<RelativeLayout>(R.id.relIncrease)
            relDecrease = itemView.findViewById<RelativeLayout>(R.id.relDecrease)
            frameForClickHourly = itemView.findViewById<FrameLayout>(R.id.frameForClickHourly)
        }
    }


    fun checkHoursTimeDistance(regionObj: Region?): String {
        if (regionObj == null) return ""
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(
                mContext,
                Preferences.HOURLY_LIST
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates.get(i)!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates.get(i)!!.hourlyRate != null && cityHourlyRates.get(i)!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates.get(i)!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val getFare =
                                    cityHourlyRates.get(i)!!.hourlyRate!![j]!!.fare
                                        .toString() + " " + currency + " • " + convertHoursToMinutesIfBelowOne(
                                        cityHourlyRates.get(i)!!.hourlyRate!![j]!!.hours ?: 0.0
                                    ) + " • " + cityHourlyRates[i]!!.hourlyRate!![j]!!
                                        .maxDistance + " KMS"
                                return getFare
                            }
                        }
                    }
                    break
                }
            }
        }
        return finalFare
    }


    fun priceWithImage(regionObj: Region?, drawable: Drawable): SpannableStringBuilder {
        if (regionObj == null) return SpannableStringBuilder("")
        val ssb = SpannableStringBuilder()
        val LRM = "\u200E" // Left-to-Right Mark

        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(
                mContext,
                Preferences.HOURLY_LIST
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates.get(i)!!.hourlyRate != null && cityHourlyRates.get(i)!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates.get(i)!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val start = ssb.length
                                ssb.append(" ") // Important: add space first
                                val end = ssb.length

                                val imageSpan = ImageSpan(drawable, ImageSpan.ALIGN_CENTER)
                                ssb.setSpan(
                                    imageSpan,
                                    start,
                                    end,
                                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                                )

                                ssb.append(" ")
                                ssb.append(
                                    cityHourlyRates[i]!!.hourlyRate!![j]!!.fare
                                        .toString() + " "
                                )

                                ssb.append(" • ")
                                ssb.append(
                                    convertHoursToMinutesIfBelowOne(
                                        cityHourlyRates[i]!!.hourlyRate?.get(j)?.hours ?: 0.0
                                    )
                                )
                                ssb.append(" • ")

                                ssb.append(
                                    cityHourlyRates[i]!!.hourlyRate!![j]!!.maxDistance
                                        .toString() + " " + mContext.getString(R.string.km)
                                )

                                return ssb
                            }
                        }
                    }
                    break
                }
            }
        }
        return ssb
    }


    fun checkTime(regionObj: Region?): Double {
        if (regionObj == null) return 0.0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(
                mContext,
                Preferences.HOURLY_LIST
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        val finalFare = 0.0
        if (!cityHourlyRates.isNullOrEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val getHoursInDec =
                                    cityHourlyRates[i]!!.hourlyRate!![j]!!.hours
                                regionObj.slot_hour = getHoursInDec.toString()
                                regionObj.slot_fare = cityHourlyRates[i]!!.hourlyRate!![j]!!.fare
                                    .toString()
                                regionObj.slot_matched = cityHourlyRates.get(i)!!.hourlyRate!![j]!!.regionId
                                return getHoursInDec ?: 0.0
                            }
                        }
                    }
                    break
                }
            }
        }
        return finalFare
    }


    fun getHourlyRateSize(regionObj: Region?): Int {
        if (regionObj == null) return 0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(
                mContext,
                Preferences.HOURLY_LIST
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.type
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    return cityHourlyRates[i]!!.hourlyRate!!.size
                }
            }
        }
        return 0
    }

    fun convertHoursToMinutesIfBelowOne(hours: Double): String {
        if (hours < 1.0) {
            val minutes = (hours * 60).toInt()
            if (minutes > 1) {
                return minutes.toString() + " " + mContext.getString(R.string.mins)
            } else {
                return minutes.toString() + " " + mContext.getString(R.string.min)
            }
        } else {
            return hours.toString() + " " + mContext.getString(R.string.hrs)
        }
    }
}
