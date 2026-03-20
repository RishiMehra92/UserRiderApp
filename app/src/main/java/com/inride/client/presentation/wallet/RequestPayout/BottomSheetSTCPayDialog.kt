package com.inride.client.presentation.wallet.RequestPayout

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.inride.client.presentation.adapters.ui.BottomSheetSTCPayCompose
import com.inride.client.presentation.theme.InRideTheme

/**
 * Compose-based BottomSheetDialogFragment for STC Pay input.
 * Replaces the old XML-based BottomSheetSTCPayDialog.java.
 */
class BottomSheetSTCPayDialog(
    private val mActivity: Activity,
    private val listener: Activity,
    private val amount: String
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                InRideTheme {
                    val compose = BottomSheetSTCPayCompose(mActivity)
                    compose.setCallbacks(
                        onBack = { dismiss() },
                        onSubmit = { stcNumber ->
                            dismiss()
                        }
                    )
                    compose.BottomSheetSTCPayContent()
                }
            }
        }
    }
}
