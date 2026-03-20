package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetPromoCodeBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        onBack: () -> Unit,
        onSubmit: (String) -> Unit
    ) {
        val bottomSheetCompose = BottomSheetPromoCodeCompose(context)
        bottomSheetCompose.setCallbacks(onBack, onSubmit)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetPromoCodeContent()
            }
        }
    }
}
