package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetIssueDetailBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        reasonText: String = "More Details",
        onDone: () -> Unit,
        onClose: () -> Unit
    ) {
        val bottomSheetCompose = BottomSheetIssueDetailCompose(context, reasonText)
        bottomSheetCompose.setCallbacks(onDone, onClose)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetIssueDetailContent()
            }
        }
    }
}
