package com.inride.client.presentation.promotion

import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.findViewTreeSavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.presentation.promotion.Pmodel.Cashbackey
import com.inride.client.presentation.composables.CashbackItem

class PromotionCashbackAdapter(
    private val listArrayList: ArrayList<Cashbackey>,
    private val mcContext: Context,
    private val font_color: String
) : RecyclerView.Adapter<PromotionCashbackAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val composeView = ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            // Inherit lifecycle owner from parent (RecyclerView)
            parent.findViewTreeLifecycleOwner()?.let { setViewTreeLifecycleOwner(it) }
            parent.findViewTreeSavedStateRegistryOwner()?.let { setViewTreeSavedStateRegistryOwner(it) }
        }
        return ViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listArrayList[position]
        var textColor = ComposeColor.Black

        if (font_color.isNotEmpty()) {
            try {
                val color = Color.parseColor(font_color)
                textColor = ComposeColor(color)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        holder.composeView.setContent {
            CashbackItem(
                label = item.key.orEmpty(),
                value = item.values.orEmpty(),
                fontColor = textColor
            )
        }
    }

    override fun getItemCount(): Int = listArrayList.size

    class ViewHolder(val composeView: ComposeView) : RecyclerView.ViewHolder(composeView)
}
