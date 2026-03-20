package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetAccountBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        onBack: () -> Unit,
        onSubmit: (String, String) -> Unit
    ) {
        val bottomSheetCompose = BottomSheetAccountCompose(context)
        bottomSheetCompose.setCallbacks(onBack, onSubmit)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetAccountContent()
            }
        }
    }
}
