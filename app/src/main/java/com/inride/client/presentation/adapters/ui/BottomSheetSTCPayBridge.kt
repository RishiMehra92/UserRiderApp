package com.inride.client.presentation.adapters.ui

import android.content.Context
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

object BottomSheetSTCPayBridge {
    @JvmStatic
    fun setupContent(
        composeView: ComposeView,
        context: Context,
        noteText: String = "Please enter valid amount",
        onBack: () -> Unit,
        onSubmit: (String) -> Unit
    ) {
        val bottomSheetCompose = BottomSheetSTCPayCompose(context, noteText)
        bottomSheetCompose.setCallbacks(onBack, onSubmit)

        composeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                bottomSheetCompose.BottomSheetSTCPayContent()
            }
        }
    }
}
