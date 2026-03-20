package com.inride.client.presentation.rideissuesupport

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inride.client.R
import com.inride.client.presentation.ridehistory.RideSummaryModel._4
import com.inride.client.core.base.BaseActivity
import com.inride.client.presentation.composables.RideCancelIssueScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of RideCancelIssueActivity (MVVM + Hilt migration).
 * Old RideCancelIssueActivity.java is NOT modified or deleted.
 *
 * Displays cancel issue sub-selection list.
 */
@AndroidEntryPoint
class RideCancelIssueActivityNew : BaseActivity() {

    // Intent extras
    private var issueHeading = ""
    private var phone = ""
    private var engagementID = ""
    private var rideCancel = ""
    private var supportID = ""
    private var date = ""
    private var successResponse = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extract intent extras
        issueHeading = intent.getStringExtra("Issue") ?: ""
        phone = intent.getStringExtra("phone") ?: ""
        engagementID = intent.getStringExtra("engagementID") ?: ""
        rideCancel = intent.getStringExtra("rideCancel") ?: ""
        supportID = intent.getStringExtra("supportID") ?: ""
        date = intent.getStringExtra("date") ?: ""
        successResponse = intent.getStringExtra("successResponse") ?: ""

        // Parse successResponse JSON to list of _4
        val listFromGson: ArrayList<_4> = try {
            Gson().fromJson(
                successResponse,
                object : TypeToken<ArrayList<_4>>() {}.type
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ArrayList()
        }

        // Setup ComposeView with RideCancelIssueScreen
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                RideCancelIssueScreen(
                    onBackClick = { finish() },
                    listContent = {
                        AndroidView(
                            factory = { ctx ->
                                RecyclerView(ctx).apply {
                                    layoutManager = LinearLayoutManager(ctx)
                                    itemAnimator = DefaultItemAnimator()
                                    setHasFixedSize(false)
                                    val adapter = CancelSubFaqAdapter(listFromGson) { _, item ->
                                        handleItemClick(item)
                                    }
                                    this.adapter = adapter
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
            }
        }
        setContentView(composeView)
    }

    private fun handleItemClick(item: _4) {
        val intent = Intent(this, RideSuccessIssueSupportActivityNew::class.java).apply {
            putExtra("Issue", item.items?.get(0)?.text ?: "")
            putExtra("description", item.items?.get(0)?.items?.get(0)?.text ?: "")
            putExtra("engagementID", engagementID)
            putExtra("date", date)
            putExtra("supportID", item.items?.get(0)?.items?.get(0)?.supportId?.toString() ?: "")
        }
        startActivity(intent)
    }
}

// ─────────────────────────────────────────────────────────────
// CancelSubFaqAdapter — uses SupportFaqItem composable via ComposeView
// Replaces old SupportRideCancelSubAdapter.java with lambda callbacks
// Note: displays first sub-item text (item.items[0].text), matching original
// ─────────────────────────────────────────────────────────────

class CancelSubFaqAdapter(
    private val items: ArrayList<_4>,
    private val onItemClick: (Int, _4) -> Unit
) : RecyclerView.Adapter<CancelSubFaqAdapter.ComposeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComposeViewHolder {
        val composeView = androidx.compose.ui.platform.ComposeView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return ComposeViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: ComposeViewHolder, position: Int) {
        val item = items[position]
        holder.composeView.setContent {
            com.inride.client.presentation.composables.SupportFaqItem(
                faqName = item.items?.get(0)?.text ?: "",
                showSeparator = position != itemCount - 1,
                onClick = { onItemClick(position, item) }
            )
        }
    }

    override fun getItemCount(): Int = items.size

    class ComposeViewHolder(val composeView: androidx.compose.ui.platform.ComposeView) :
        RecyclerView.ViewHolder(composeView)
}
