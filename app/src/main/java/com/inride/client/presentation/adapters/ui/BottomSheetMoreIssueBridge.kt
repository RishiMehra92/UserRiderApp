package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetMoreIssueBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        onClose: () -> Unit
    ) {
        val bottomSheetCompose = BottomSheetMoreIssueCompose(context)
        bottomSheetCompose.setCallbacks(onClose)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetMoreIssueContent()
            }
        }
    }
}
