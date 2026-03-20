package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetNoRegionBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        onBack: () -> Unit,
        onConfirm: () -> Unit
    ) {
        val bottomSheetCompose = BottomSheetNoRegionCompose(context)
        bottomSheetCompose.setCallbacks(onBack, onConfirm)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetNoRegionContent()
            }
        }
    }
}
