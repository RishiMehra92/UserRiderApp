package com.inride.android.activity.Signup

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.inride.android.R

class GenderDropdownAdapter(context: Context, resource: Int, objects: MutableList<Gender>,
                            val selectedGenderPosition:Int) : ArrayAdapter<Gender>(context, resource, objects)
{

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View = super.getView(position, convertView, parent)
        if (view is TextView) {
          //  (view).typeface = Fonts.mavenRegular(context)
            if(selectedGenderPosition == 0 && position == 0) {
                view.setTextColor(ContextCompat.getColor(parent.context, R.color.text_color_light))
            } else {
                view.setTextColor(ContextCompat.getColor(parent.context, R.color.text_color))
            }
        }

        return view
    }


    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = super.getDropDownView(position, convertView, parent)
        if (view is TextView) {
            //(view).typeface = Fonts.mavenRegular(context)
            if(position == 0) {
                view.setTextColor(ContextCompat.getColor(parent!!.context, R.color.text_color_light))
            } else {
                view.setTextColor(ContextCompat.getColor(parent!!.context, R.color.text_color))
            }
        }

        return view
    }

}