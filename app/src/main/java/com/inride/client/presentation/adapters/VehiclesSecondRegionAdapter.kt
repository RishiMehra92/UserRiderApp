package com.inride.client.presentation.adapters

import android.content.Context
import android.graphics.drawable.Drawable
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

class VehiclesSecondRegionAdapter(
    mContext: Context,
    fragmentManager: FragmentManager,
    regions: ArrayList<Region?>?,
    currency: String,
    behaviorConfirm: BottomSheetBehavior<*>,
    Oldregions: ArrayList<Region?>?,
    newregions: ArrayList<Region?>,
    isScheduleON: Boolean
) : RecyclerView.Adapter<VehiclesSecondRegionAdapter.ViewHolder?>() {
    private var regions: ArrayList<Region?>? = ArrayList<Region?>()
    private var Oldregions: ArrayList<Region?>? = ArrayList<Region?>()
    private var newregions = ArrayList<Region?>()
    private val showRegionFares = false
    var mContext: Context
    private val fragmentManager: FragmentManager
    private val buttonClick = 0

    var currency: String
    var behaviorConfirm: BottomSheetBehavior<*>
    var isScheduleON: Boolean

    init {
        this.regions = regions
        this.mContext = mContext
        this.fragmentManager = fragmentManager
        this.Oldregions = regions
        this.newregions = newregions
        this.isScheduleON = isScheduleON
        if (regions != null && regions.size > 0) {
            for (i in regions!!.indices) {
                val region = regions!!.get(i)
                if (region != null) {
                    if (i == 0) {
                        region.setSelected(true)
                    } else {
                        region.setSelected(false)
                    }
                    if (region.getNearestDriverEta() == 0) {
                        region.setBusy(true)
                    } else {
                        region.setBusy(false)
                    }

                    val se = setSelectedHour(region)
                    region.setHourlyPos(se)
                }
            }
            (mContext as HomeActivityNew).changeConfirmButtonName(regions!!.get(0)?.getRegionName())

            // ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
        }

        if (Oldregions != null && Oldregions!!.size > 0) {
            for (i in Oldregions!!.indices) {
                val region = Oldregions!!.get(i)
                if (region != null) {
                    if (i == 0) {
                        region.setSelected(true)
                    } else {
                        region.setSelected(false)
                    }
                    if (region.getNearestDriverEta() == 0) {
                        region.setBusy(true)
                    } else {
                        region.setBusy(false)
                    }
                }
            }
            (mContext as HomeActivityNew).changeConfirmButtonName(regions!!.get(0)?.getRegionName())
            //  ((HomeActivity)mContext).changeTimeInMarkerRegion(regions,0);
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
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.getType()
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.isNotEmpty()) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.slot_matched == cityHourlyRates[i]!!
                                    .hourlyRate!![j]!!.id
                            ) {
                                Log.e(
                                    "SlotMatchID",
                                    regionObj.getSlot_matched()
                                        .toString() + "," + cityHourlyRates[i]!!.hourlyRate?.get(j)!!.id + "," + j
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
        v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.list_item_vehicle_region, parent, false)
        return ViewHolder(v)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        Log.w("IMRAN", "QWQWWQWQWQW2121")

        val region: Region?

        region = regions!!.get(position)
        if (region == null) return

        if (region.isHourly()) {
            holder.relative.setVisibility(View.GONE)
            holder.relativeHourly.setVisibility(View.VISIBLE)

            Picasso.get()
                .load(region.getImage_houry())
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTabHourly)

            Picasso.get()
                .load(region.getImage_houry())
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab_newHourly)

            holder.textViewVehicleNameHourly.setText(region?.getRegionName())

            holder.tvSeatsValueHourly.setText(" " + region.getMaxPeople())
            holder.tvVehicleFareHourly.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG)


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
                holder.tvVehicleFareHourly.setText(finalFareString)
            }


            /*SpannableStringBuilder ssb = new SpannableStringBuilder(" Hello world!");
            ssb.setSpan(new ImageSpan(mContext, R.drawable.saudi_riyal), 0, 1, Spannable.SPAN_INCLUSIVE_INCLUSIVE);
            holder.tvVehicleFareHourly.setText(ssb, TextView.BufferType.SPANNABLE);*/
            val hourLyTime = checkTime(region)
            holder.tvTimeHourly.setText(convertHoursToMinutesIfBelowOne(hourLyTime))

            if (region.getIsIncreaseDec() == 1) {
                holder.tvHourlyText.setText(region.getHoury_fare_desc())
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.red))
            } else if (region.getIsIncreaseDec() == 2) {
                holder.tvHourlyText.setText(region.getMax_houry_error_message())
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.red))
            } else {
                holder.tvHourlyText.setText(region.getHoury_fare_desc())
                holder.tvHourlyText.setTextColor(mContext.getColor(R.color.black))
            }

            if (!isScheduleON) {
                if (region.isSelected()) {
                    holder.tvSeatsValueHourly.setVisibility(View.VISIBLE)
                    holder.imgSeatHourly.setVisibility(View.VISIBLE)
                    if (region.getBusy()) {
                        holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected))
                        holder.relative_Shedow.setVisibility(View.VISIBLE)
                    } else {
                        holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected))
                    }

                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("6", regions, position)
                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg))
                    holder.relative_Shedow.setVisibility(View.GONE)

                    //   holder.relOfferFare.setVisibility(View.GONE);
                }
                holder.imgTimeHourly.setVisibility(View.VISIBLE)
                holder.tvETAHourly.setVisibility(View.VISIBLE)
                if (region.getBusy()) {
                    holder.relDecrease.setAlpha(0.5f)
                    holder.relIncrease.setAlpha(0.5f)
                    holder.tvTimeHourly.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.tvSeatsValueHourly.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.tvVehicleFareHourly.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.textViewVehicleNameHourly.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETAHourly.setText(mContext.getString(R.string.busy))
                    if (region.isSelected()) {
                        // ((HomeActivity) mContext).changeTimeInMarkerRegion("5",regions, position);
                    }
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new)
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new)
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {
                    holder.relDecrease.setAlpha(1f)
                    holder.relIncrease.setAlpha(1f)
                    holder.tvTimeHourly.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.tvSeatsValueHourly.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.tvVehicleFareHourly.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.textViewVehicleNameHourly.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.imgTimeHourly.setVisibility(View.VISIBLE)
                    holder.tvETAHourly.setText(
                        region.getNearestDriverEta().toString() + " " + mContext.getResources()
                            .getString(R.string.min) + " " + mContext.getResources()
                            .getString(R.string.away)
                    )
                    holder.relative_Shedow.setVisibility(View.GONE)
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected()) {
                        holder.relativeHourly.setBackground(
                            mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected)
                        )
                        holder.imgTimeHourly.setImageResource(R.drawable.ic_time_pink_new)
                        holder.imgSeatHourly.setImageResource(R.drawable.ic_people_new)
                    } else {
                        holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new)
                        holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new)
                        holder.imageViewTabHourly.setVisibility(View.VISIBLE)
                        holder.imageViewTab_newHourly.setVisibility(View.GONE)
                        holder.relativeHourly.setBackground(
                            mContext.getResources().getDrawable(R.drawable.vehicle_list_bg)
                        )
                    }
                }
            } else {
                holder.imgTimeHourly.setVisibility(View.GONE)
                holder.tvETAHourly.setVisibility(View.GONE)
                if (region.isSelected()) {
                    holder.tvSeatsValueHourly.setVisibility(View.VISIBLE)
                    holder.imgSeatHourly.setVisibility(View.VISIBLE)
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected))
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_time_pink_new)
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_people_new)
                } else {
                    holder.relativeHourly.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg))
                    holder.relative_Shedow.setVisibility(View.GONE)
                    holder.imgTimeHourly.setImageResource(R.drawable.ic_grey_time_new)
                    holder.imgSeatHourly.setImageResource(R.drawable.ic_seat_new)
                    holder.imageViewTabHourly.setVisibility(View.VISIBLE)
                    holder.imageViewTab_newHourly.setVisibility(View.GONE)
                }
            }
        } else {
            holder.relative.setVisibility(View.VISIBLE)
            holder.relativeHourly.setVisibility(View.GONE)

            Picasso.get()
                .load(region.getImages().getHistoryIcon())
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab)

            Picasso.get()
                .load(region.getImages().getHistoryIcon())
                .placeholder(R.drawable.ic_car_white)
                .into(holder.imageViewTab_new)

            holder.textViewVehicleName.setText(region?.getRegionName())

            if (region.getFare() != null) {
                val fare = Math.round(region.getFare().toFloat())
                if (region.getPromo_applied() != 0) {
                    val promofare = Math.round(region.getAfter_promo_fare()).toInt()
                    holder.tvVehicleFareStrike.setVisibility(View.VISIBLE)
                    holder.txt_fareAdjustable.setVisibility(View.VISIBLE)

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
                        holder.tvVehicleFareStrike.setText(currency + " " + fare)
                        holder.tvVehicleFare.setText(currency + " " + promofare + "")
                    }
                } else {
                    holder.tvVehicleFareStrike.setVisibility(View.GONE)
                    holder.txt_fareAdjustable.setVisibility(View.VISIBLE)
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
                        holder.tvVehicleFare.setText(currency + " " + fare + "")
                    }
                }
            }

            if (!isScheduleON) {
                if (region.isSelected()) {
                    holder.tvSeatsValue.setVisibility(View.VISIBLE)
                    holder.imgSeat.setVisibility(View.VISIBLE)
                    if (region.getBusy()) {
                        holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_unselected))
                        holder.relative_Shedow.setVisibility(View.VISIBLE)
                    } else {
                        holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected))
                    }

                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("6", regions, position)

                    //  holder.relOfferFare.setVisibility(View.VISIBLE);
                } else {
                    // holder.tvSeatsValue.setVisibility(View.GONE);
                    //  holder.imgSeat.setVisibility(View.GONE);
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg))
                    holder.relative_Shedow.setVisibility(View.GONE)

                    //   holder.relOfferFare.setVisibility(View.GONE);
                }
                holder.imgTime.setVisibility(View.VISIBLE)
                holder.tvETA.setVisibility(View.VISIBLE)
                if (region.getBusy()) {
                    holder.tvSeatsValue.setText(region.getMaxPeople().toString() + "")
                    holder.tvSeatsValue.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.tvVehicleFare.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.textViewVehicleName.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.tvETA.setTextColor(
                        mContext.getResources().getColor(R.color.text_color_light)
                    )
                    holder.imgInfo.setAlpha(0.5f)

                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.greyText))
                    holder.txt_fareAdjustable.setBackground(mContext.getDrawable(R.drawable.button_capsule_gray))


                    //  holder.imgTime.setVisibility(View.GONE);
                    holder.tvETA.setText(mContext.getString(R.string.busy))
                    if (region.isSelected()) {
                        // ((HomeActivity) mContext).changeTimeInMarkerRegion("5",regions, position);
                    }
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new)
                    //  holder.relative_Shedow.setVisibility(View.VISIBLE);
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new)
                    //  holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_grey_filled));
                } else {
                    var timeToReachCustomer = 0
                    var timeToReachDestination = 0

                    timeToReachCustomer = region.getNearestDriverEta()
                    timeToReachDestination = region.getRideTime()

                    val currentTimeNow = Calendar.getInstance()
                    println("Current time now : " + currentTimeNow.getTime())
                    currentTimeNow.add(
                        Calendar.MINUTE,
                        (timeToReachCustomer + timeToReachDestination)
                    )
                    val tenMinsFromNow = currentTimeNow.getTime()
                    val sdf = SimpleDateFormat("hh:mm", Locale.getDefault())
                    val currentDateandTime = sdf.format(tenMinsFromNow)

                    holder.tvSeatsValue.setText(
                        region.getMaxPeople()
                            .toString() + " • " + mContext.getString(R.string.arrived_by) + " " + currentDateandTime
                    )

                    holder.imgInfo.setAlpha(1.0f)
                    holder.txt_fareAdjustable.setTextColor(mContext.getColor(R.color.white))
                    holder.txt_fareAdjustable.setBackground(mContext.getDrawable(R.drawable.button_capsule))

                    holder.tvSeatsValue.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.tvVehicleFare.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.textViewVehicleName.setTextColor(
                        mContext.getResources().getColor(R.color.black)
                    )
                    holder.tvETA.setTextColor(mContext.getResources().getColor(R.color.black))
                    holder.imgTime.setVisibility(View.VISIBLE)
                    holder.tvETA.setText(
                        region.getNearestDriverEta().toString() + " " + mContext.getResources()
                            .getString(R.string.min) + " " + mContext.getResources()
                            .getString(R.string.away)
                    )
                    holder.relative_Shedow.setVisibility(View.GONE)
                    // holder.relOfferFare.setBackground(mContext.getDrawable(R.drawable.rounded_blue_filled));
                    if (region.isSelected()) {
                        holder.txt_fareAdjustable.setVisibility(View.VISIBLE)

                        holder.relative.setBackground(
                            mContext.getResources().getDrawable(R.drawable.vehicle_list_bg_selected)
                        )
                        holder.imgTime.setImageResource(R.drawable.ic_time_pink_new)
                        holder.imgSeat.setImageResource(R.drawable.ic_people_new)

                        //((HomeActivity) mContext).changeTimeInMarkerRegion(regions, position);
                    } else {
                        holder.txt_fareAdjustable.setVisibility(View.VISIBLE)
                        // ((HomeActivity) mContext).changeTimeInMarkerRegion("6",regions, position);
                        holder.imgTime.setImageResource(R.drawable.ic_grey_time_new)
                        holder.imgSeat.setImageResource(R.drawable.ic_seat_new)
                        holder.imageViewTab.setVisibility(View.VISIBLE)
                        holder.imageViewTab_new.setVisibility(View.GONE)
                        holder.relative.setBackground(
                            mContext.getResources().getDrawable(R.drawable.vehicle_list_bg)
                        )
                    }
                }
            } else {
                holder.imgTime.setVisibility(View.GONE)
                holder.tvETA.setVisibility(View.GONE)
                if (region.isSelected()) {
                    holder.tvSeatsValue.setVisibility(View.VISIBLE)
                    holder.imgSeat.setVisibility(View.VISIBLE)
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg_selected))
                    holder.imgTime.setImageResource(R.drawable.ic_time_pink_new)
                    holder.imgSeat.setImageResource(R.drawable.ic_people_new)
                } else {
                    holder.relative.setBackground(mContext.getDrawable(R.drawable.vehicle_list_bg))
                    holder.relative_Shedow.setVisibility(View.GONE)
                    holder.imgTime.setImageResource(R.drawable.ic_grey_time_new)
                    holder.imgSeat.setImageResource(R.drawable.ic_seat_new)
                    holder.imageViewTab.setVisibility(View.VISIBLE)
                    holder.imageViewTab_new.setVisibility(View.GONE)
                }
            }
        }

        holder.relIncrease.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (!region.getBusy()) {
                    if (getHourlyRateSize(region) == (region.getHourlyPos() + 1)) {
                        region.setIsIncreaseDec(2)
                    } else {
                        region.setIsIncreaseDec(0)
                        val updatePos = region.getHourlyPos() + 1
                        region.setHourlyPos(updatePos)
                    }
                    notifyDataSetChanged()
                }
            }
        })

        holder.relDecrease.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (!region.getBusy()) {
                    if (region.getHourlyPos() == setSelectedHour(region)) {
                        region.setIsIncreaseDec(1)
                    } else {
                        region.setIsIncreaseDec(0)
                        val updatePos = region.getHourlyPos() - 1
                        region.setHourlyPos(updatePos)
                    }
                    notifyDataSetChanged()
                }
            }
        })


        holder.relative.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                if (position == 2) {
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_EXPANDED)
                } else {
                    if (MyApplication.getInstance().isOnline()) {
                        if (region.isSelected()) {
                            val bottomSheet = MyBottomSheetDialog.newInstance(region, false)
                            bottomSheet.show(fragmentManager, "BottomSheet")
                        } else {
                            for (i in regions!!.indices) {
                            regions!!.get(i)?.setSelected(false)
                            }
                            for (i in newregions.indices) {
                                newregions.get(i)?.setSelected(false)
                            }

                            region.setSelected(true)


                            /*for (int i = 0; i <newregions.size() ; i++) {
                                boolean selected = newregions.get(i).isSelected();
                                int  id = newregions.get(i).getRegionId();
                                for (int j = 0; j <regions.size() ; j++) {
                                    boolean Oldselected = regions.get(j).isSelected();
                                    int  Oldid = regions.get(j).getRegionId();

                                    if (id == Oldid){
                                        newregions.get(i).setSelected(Oldselected);
                                    }
                                }

                            }*/
                            (mContext as HomeActivityNew).changeConfirmButtonName(
                                regions!!.get(
                                    position
                                )?.getRegionName()
                            )
                            (mContext as HomeActivityNew).changeTimeInMarkerRegion(
                                "8",
                                regions,
                                position
                            )
                            notifyDataSetChanged()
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
            }
        })

        holder.relativeHourly.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                if (position == 2) {
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_EXPANDED)
                } else {
                    if (MyApplication.getInstance().isOnline()) {
                        if (region.isSelected()) {
                            val bottomSheet = MyBottomSheetDialog.newInstance(region, true)
                            bottomSheet.show(fragmentManager, "BottomSheet")
                        } else {
                            for (i in regions!!.indices) {
                            regions!!.get(i)?.setSelected(false)
                            }
                            for (i in newregions.indices) {
                                newregions.get(i)?.setSelected(false)
                            }

                            region.setSelected(true)

                            (mContext as HomeActivityNew).changeConfirmButtonName(
                                regions!!.get(
                                    position
                                )?.getRegionName()
                            )
                            (mContext as HomeActivityNew).changeTimeInMarkerRegion(
                                "8",
                                regions,
                                position
                            )
                            notifyDataSetChanged()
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
            }
        })

        holder.frameForClickHourly.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                Log.e("Selected====", region.isSelected().toString() + "")
                if (region.isSelected()) {
                    val bottomSheet = MyBottomSheetDialog.newInstance(region, true)
                    bottomSheet.show(fragmentManager, "BottomSheet")
                } else {
                    for (i in regions!!.indices) {
                        regions!!.get(i)?.setSelected(false)
                    }

                    region.setSelected(true)

                    (mContext as HomeActivityNew).changeConfirmButtonName(
                        regions!!.get(position)?.getRegionName()
                    )
                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("8", regions, position)
                    notifyDataSetChanged()
                }
            }
        })

        holder.frameForClick.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                Log.e("Selected====", region.isSelected().toString() + "")
                if (region.isSelected()) {
                    val bottomSheet = MyBottomSheetDialog.newInstance(region, false)
                    bottomSheet.show(fragmentManager, "BottomSheet")
                } else {
                    for (i in regions!!.indices) {
                        regions!!.get(i)?.setSelected(false)
                    }

                    region.setSelected(true)

                    (mContext as HomeActivityNew).changeConfirmButtonName(
                        regions!!.get(position)?.getRegionName()
                    )
                    (mContext as HomeActivityNew).changeTimeInMarkerRegion("8", regions, position)
                    notifyDataSetChanged()
                }
            }
        })

        holder.txt_fareAdjustable.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View?) {
                if (region.isSelected()) {
                    (mContext as HomeActivityNew).gotoOfferFareActivity(region)
                }
            }
        })
    }


    override fun getItemCount(): Int {
        if (regions != null && regions!!.size > 2) {
            return 3
        } else {
            return regions!!.size
        }
    }

    val selectedRegion: Region?
        get() {
            if (regions != null && regions!!.size > 0) {
                for (i in regions!!.indices) {
                    if (regions!!.get(i)?.isSelected() == true) return regions!!.get(i)
                }
                return regions!!.get(0)
            } else {
                return regions!!.get(0)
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
            imgSeat = itemView.findViewById<ImageView>(R.id.imgSeat)
            txt_fareAdjustable = itemView.findViewById<TextView>(R.id.txt_fareAdjustable)
            imgTime = itemView.findViewById<ImageView>(R.id.imgTime)
            tvSeatsValue = itemView.findViewById<TextView>(R.id.tvSeatsValue)
            imgInfo = itemView.findViewById<ImageView>(R.id.imgInfo)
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


            imgSeatHourly = itemView.findViewById<ImageView>(R.id.imgSeatHourly)
            imgTimeHourly = itemView.findViewById<ImageView>(R.id.imgTimeHourly)
            tvSeatsValueHourly = itemView.findViewById<TextView>(R.id.tvSeatsValueHourly)
            relativeHourly = itemView.findViewById<View?>(R.id.relativeHourly) as RelativeLayout
            imageViewTabHourly = itemView.findViewById<View?>(R.id.imageViewTabHourly) as ImageView
            imageViewTab_newHourly =
                itemView.findViewById<View?>(R.id.imageViewTab_newHourly) as ImageView
            imageViewSelectedHourly =
                itemView.findViewById<ImageView?>(R.id.imageViewSelectedHourly)
            textViewVehicleNameHourly =
                itemView.findViewById<TextView>(R.id.textViewVehicleNameHourly)
            tvETAHourly = itemView.findViewById<View?>(R.id.tvETAHourly) as TextView
            tvVehicleFareHourly = itemView.findViewById<TextView>(R.id.tvVehicleFareHourly)
            tvHourlyText = itemView.findViewById<TextView>(R.id.tvHourlyText)
            tvTimeHourly = itemView.findViewById<TextView>(R.id.tvTimeHourly)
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
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.getType()
        )

        val finalFare = "NA"
        if (cityHourlyRates != null && cityHourlyRates.size > 0) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates.get(i)!!.regionId == regionObj.getRegionId()) {
                    if (cityHourlyRates.get(i)!!.hourlyRate != null && cityHourlyRates.get(i)!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates.get(i)!!.hourlyRate!!.indices) {
                            if (regionObj.getHourlyPos() == j) {
                                val getFare =
                                    cityHourlyRates.get(i)!!.hourlyRate!!.get(j)!!.fare
                                        .toString() + " " + currency + " • " + convertHoursToMinutesIfBelowOne(
                                        cityHourlyRates.get(i)!!.hourlyRate!!.get(j)!!.getHours()
                                    ) + " • " + cityHourlyRates.get(i)!!.hourlyRate!!.get(index = j)!!
                                        .getMaxDistance() + " " + mContext.getString(R.string.km)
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


    fun checkTime(regionObj: Region?): Double {
        if (regionObj == null) return 0.0
        var cityHourlyRates: ArrayList<CityHourlyRate?>? = ArrayList<CityHourlyRate?>()
        val gsonList = GsonBuilder().create()
        cityHourlyRates = gsonList.fromJson<ArrayList<CityHourlyRate?>?>(
            Preferences.get(
                mContext,
                Preferences.HOURLY_LIST
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.getType()
        )

        val finalFare = 0.0
        if (cityHourlyRates != null && cityHourlyRates.size > 0) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates[i]!!.regionId == regionObj.regionId) {
                    if (cityHourlyRates[i]!!.hourlyRate != null && cityHourlyRates[i]!!
                            .hourlyRate!!.isNotEmpty()
                    ) {
                        for (j in cityHourlyRates[i]!!.hourlyRate!!.indices) {
                            if (regionObj.hourlyPos == j) {
                                val getHoursInDec =
                                    cityHourlyRates[i]!!.hourlyRate!![j]!!.getHours()
                                regionObj.slot_hour = getHoursInDec.toString()
                                regionObj.slot_fare =
                                    cityHourlyRates[i]!!.hourlyRate!![j]!!.getFare()
                                        .toString()
                                regionObj.selected_slot_matched =
                                    cityHourlyRates[i]!!.hourlyRate!![j]!!.getId()
                                return getHoursInDec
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
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.getType()
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.size > 0) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates.get(i)!!.regionId == regionObj.getRegionId()) {
                    return cityHourlyRates.get(i)!!.hourlyRate!!.size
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
            ), object : TypeToken<MutableList<CityHourlyRate?>?>() {}.getType()
        )

        val finalFare = ""
        if (cityHourlyRates != null && cityHourlyRates.size > 0) {
            for (i in cityHourlyRates.indices) {
                if (cityHourlyRates.get(i)!!.regionId == regionObj.getRegionId()) {
                    if (cityHourlyRates.get(i)!!.hourlyRate != null && cityHourlyRates.get(i)!!
                            .hourlyRate!!.size > 0
                    ) {
                        for (j in cityHourlyRates.get(i)!!.hourlyRate!!.indices) {
                            if (regionObj.getHourlyPos() == j) {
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
                                    cityHourlyRates.get(i)!!.hourlyRate!!.get(j)!!.getFare()
                                        .toString() + " "
                                )

                                ssb.append(" • ")
                                ssb.append(
                                    convertHoursToMinutesIfBelowOne(
                                        cityHourlyRates.get(i)!!.hourlyRate!!.get(j)!!.getHours()
                                    )
                                )
                                ssb.append(" • ")

                                ssb.append(
                                    cityHourlyRates.get(i)!!.hourlyRate!!.get(j)!!.getMaxDistance()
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
}
