package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetSTCPayBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        noteText: String = "",   // kept for call-site compat, no longer used in compose
        onBack: () -> Unit,
        onSubmit: (String) -> Unit
    ) {
        val bottomSheetCompose = BottomSheetSTCPayCompose(context)
        bottomSheetCompose.setCallbacks(onBack, onSubmit)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetSTCPayContent()
            }
        }
    }
}
