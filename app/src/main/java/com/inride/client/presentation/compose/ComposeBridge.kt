package com.inride.client.presentation.compose

import android.content.Context
import android.view.ViewGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import com.inride.client.presentation.theme.InRideTheme

object ComposeBridge {
    @JvmStatic
    fun createAddCardDialogLayout(
        context: Context,
        onCrossClick: () -> Unit = {},
        onCardSelected: (String) -> Unit = {},
        onNextClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    AddCardDialogLayout(
                        onCrossClick = onCrossClick,
                        onCardSelected = onCardSelected,
                        onNextClick = onNextClick
                    )
                }
            }
        }
    }

    @JvmStatic
    fun createAddCardLayout(
        context: Context,
        onCardHolderChanged: (String) -> Unit = {},
        onCardNumberChanged: (String) -> Unit = {},
        onExpiryMonthChanged: (String) -> Unit = {},
        onExpiryYearChanged: (String) -> Unit = {},
        onCVVChanged: (String) -> Unit = {},
        onAddCardClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    AddCardLayout(
                        onCardHolderChanged = onCardHolderChanged,
                        onCardNumberChanged = onCardNumberChanged,
                        onExpiryMonthChanged = onExpiryMonthChanged,
                        onExpiryYearChanged = onExpiryYearChanged,
                        onCVVChanged = onCVVChanged,
                        onAddCardClick = onAddCardClick
                    )
                }
            }
        }
    }

    @JvmStatic
    fun createAdddNoteLayout(
        context: Context,
        onNoteChanged: (String) -> Unit = {},
        onDoneClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    AdddNoteLayout(
                        onNoteChanged = onNoteChanged,
                        onDoneClick = onDoneClick
                    )
                }
            }
        }
    }

    @JvmStatic
    fun createCardCvvDialog(
        context: Context,
        onGotItClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    CardCvvDialog(onGotItClick = onGotItClick)
                }
            }
        }
    }

    @JvmStatic
    fun createCardInstructionDialog(
        context: Context,
        onGotItClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    CardInstructionDialog(onGotItClick = onGotItClick)
                }
            }
        }
    }

    @JvmStatic
    fun createCashbackItem(
        context: Context,
        label: String = "Maximum Promo",
        value: String = "Maximum Promo"
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    CashbackItem(label = label, value = value)
                }
            }
        }
    }

    @JvmStatic
    fun createConfirmSnackbar(
        context: Context,
        message: String = "Receipt wasn't sent"
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    ConfirmSnackbar(message = message)
                }
            }
        }
    }

    @JvmStatic
    fun createCustomSnackbar(
        context: Context,
        message: String = "No Internet Connection"
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    CustomSnackbar(message = message)
                }
            }
        }
    }

    @JvmStatic
    fun createCountryPickerLayout(
        context: Context,
        onSearch: (String) -> Unit = {},
        countries: List<String> = emptyList(),
        onCountrySelected: (String) -> Unit = {},
        showNoData: Boolean = false
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    CountryPickerLayout(
                        onSearch = onSearch,
                        countries = countries,
                        onCountrySelected = onCountrySelected,
                        showNoData = showNoData
                    )
                }
            }
        }
    }

    @JvmStatic
    fun createDiscountLayout(
        context: Context,
        onPromoCodeChanged: (String) -> Unit = {},
        onActivateClick: () -> Unit = {},
        onCloseClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    DiscountLayout(
                        onPromoCodeChanged = onPromoCodeChanged,
                        onActivateClick = onActivateClick,
                        onCloseClick = onCloseClick
                    )
                }
            }
        }
    }

    @JvmStatic
    fun createIssueRegionSubmitView(
        context: Context,
        onSupportCaseClick: () -> Unit = {},
        onRideOneClick: () -> Unit = {},
        onRideTwoClick: () -> Unit = {}
    ): ComposeView {
        return ComposeView(context).apply {
            setContent {
                InRideTheme {
                    IssueRegionSubmitView(
                        onSupportCaseClick = onSupportCaseClick,
                        onRideOneClick = onRideOneClick,
                        onRideTwoClick = onRideTwoClick
                    )
                }
            }
        }
    }
}
