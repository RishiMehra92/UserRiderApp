package com.inride.client.presentation.activity.Signup

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class GenderDropdownAdapter(
    context: Context,
    resource: Int,
    private val genders: List<Gender>,
    private val selectedPosition: Int
) : ArrayAdapter<Gender>(context, resource, genders) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getView(position, convertView, parent) as TextView
        view.text = genders[position].name
        view.setTextColor(Color.BLACK)
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = super.getDropDownView(position, convertView, parent) as TextView
        view.text = genders[position].name
        view.setTextColor(Color.BLACK)
        return view
    }
}
