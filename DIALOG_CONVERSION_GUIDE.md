# Dialog XML to Jetpack Compose Conversion Guide

This document maps the original Android XML dialog layouts to their new Jetpack Compose equivalents.

## Conversion Summary

All 12 dialog layouts have been successfully converted from XML to Jetpack Compose with Java/Kotlin bridge helpers for backward compatibility.

### File Mapping

| XML Layout | Compose Component | Bridge Helper | Location |
|------------|-------------------|---------------|----------|
| `dialog_cancel_ride.xml` | `DialogCancelRideCompose.kt` | `DialogCancelRideBridge.kt` | adapters/ |
| `dialog_cancel_schedule_ride.xml` | `DialogCancelScheduleRideCompose.kt` | `DialogCancelScheduleRideBridge.kt` | adapters/ |
| `dialog_conf_schedule_ride.xml` | `DialogConfScheduleRideCompose.kt` | `DialogConfScheduleRideBridge.kt` | adapters/ |
| `dialog_custom_one_button.xml` | `DialogCustomOneButtonCompose.kt` | `DialogCustomOneButtonBridge.kt` | adapters/ |
| `dialog_issue.xml` | `DialogIssueCompose.kt` | `DialogIssueBridge.kt` | adapters/ |
| `dialog_loading_box.xml` | `DialogLoadingBoxCompose.kt` | `DialogLoadingBoxBridge.kt` | adapters/ |
| `dialog_low_wallet.xml` | `DialogLowWalletCompose.kt` | `DialogLowWalletBridge.kt` | adapters/ |
| `dialog_promo_code.xml` | `DialogPromoCodeCompose.kt` | `DialogPromoCodeBridge.kt` | adapters/ |
| `dialog_submit_issue.xml` | `DialogSubmitIssueCompose.kt` | `DialogSubmitIssueBridge.kt` | adapters/ |
| `dialog_user_account_delete.xml` | `DialogUserAccountDeleteCompose.kt` | `DialogUserAccountDeleteBridge.kt` | adapters/ |
| `dialog_user_changelocation.xml` | `DialogUserChangeLocationCompose.kt` | `DialogUserChangeLocationBridge.kt` | adapters/ |
| `confirm_schedule_dialog_layout.xml` | `ConfirmScheduleDialogCompose.kt` | `ConfirmScheduleDialogBridge.kt` | adapters/ |

## Dialog Components Overview

### 1. DialogCancelRideCompose
**Purpose**: Confirms ride cancellation with warning message
**Features**:
- Title: "Do you really want to cancel the ride?"
- Message: "You might have to wait longer if you cancel"
- Two buttons: Back (grey), Confirm (red)
**Bridge Usage**:
```kotlin
DialogCancelRideBridge.showDialog(context,
    onBackClick = { /* handle back */ },
    onConfirmClick = { /* handle confirm */ }
)
```

### 2. DialogCancelScheduleRideCompose
**Purpose**: Cancels a scheduled ride with loading indicator
**Features**:
- Title: "Are you sure you want to cancel?"
- Message: "We're finding your nearest driver"
- Loading progress button support
- Two buttons: "No, keep ride", "Yes, cancel"
**Bridge Usage**:
```kotlin
DialogCancelScheduleRideBridge.showDialog(context,
    isLoading = false,
    onKeepRideClick = { /* ... */ },
    onCancelClick = { /* ... */ }
)
```

### 3. DialogConfScheduleRideCompose
**Purpose**: Displays confirmed schedule ride details
**Features**:
- Pickup location with icon
- Pickup time
- Two buttons: "Okay got it", "Manage this ride"
**Bridge Usage**:
```kotlin
DialogConfScheduleRideBridge.showDialog(context,
    pickupLocation = "...",
    pickupTime = "...",
    onOkClick = { /* ... */ },
    onManageClick = { /* ... */ }
)
```

### 4. DialogCustomOneButtonCompose
**Purpose**: Generic one-button alert dialog
**Features**:
- Optional title (hidden if empty)
- Customizable message and button text
- Suitable for general alerts
**Bridge Usage**:
```kotlin
DialogCustomOneButtonBridge.showDialog(context,
    title = "Alert Title",
    message = "Alert message",
    buttonText = "OK",
    onButtonClick = { /* ... */ }
)
```

### 5. DialogIssueCompose
**Purpose**: Display issue/error message with single confirmation button
**Features**:
- Title and message with proper sizing
- Single OK button
- Auto-linkable text support
**Bridge Usage**:
```kotlin
DialogIssueBridge.showDialog(context,
    title = "Title",
    message = "Message",
    onOkClick = { /* ... */ }
)
```

### 6. DialogLoadingBoxCompose
**Purpose**: Pure loading spinner dialog
**Features**:
- Circular progress indicator (60x60 dp)
- Transparent background
- Non-dismissible
**Bridge Usage**:
```kotlin
val progressDialog = DialogLoadingBoxBridge.showLoadingDialog(context)
// Later:
DialogLoadingBoxBridge.dismissLoadingDialog(progressDialog)
```

### 7. DialogLowWalletCompose
**Purpose**: Warning about low wallet balance
**Features**:
- Title: "Low Wallet"
- Warning message about data loss
- Single OK button
**Bridge Usage**:
```kotlin
DialogLowWalletBridge.showDialog(context,
    onOkClick = { /* ... */ }
)
```

### 8. DialogPromoCodeCompose
**Purpose**: Promo code entry dialog with validation
**Features**:
- Editable text field for promo code
- Error message display
- Loading state for apply button
- Enabled/disabled apply button states
- Close button with down arrow icon
**Bridge Usage**:
```kotlin
DialogPromoCodeBridge.showDialog(context,
    initialCode = "",
    isApplyEnabled = true,
    onCodeChange = { code -> /* ... */ },
    onApplyClick = { /* ... */ },
    onCloseClick = { /* ... */ }
)
```

### 9. DialogSubmitIssueCompose
**Purpose**: Confirmation dialog after submitting issue
**Features**:
- Title: "Thanks"
- Message: "We have received your feedback"
- Single OK button
**Bridge Usage**:
```kotlin
DialogSubmitIssueBridge.showDialog(context,
    onOkClick = { /* ... */ }
)
```

### 10. DialogUserAccountDeleteCompose
**Purpose**: Account deletion confirmation
**Features**:
- Title: "Delete Account?"
- Warning message about data loss
- Two buttons: "Delete Account" (red), "Back" (grey)
**Bridge Usage**:
```kotlin
DialogUserAccountDeleteBridge.showDialog(context,
    onDeleteClick = { /* ... */ },
    onBackClick = { /* ... */ }
)
```

### 11. DialogUserChangeLocationCompose
**Purpose**: Confirmation for drop location change
**Features**:
- Title: "Change Drop Location"
- Message: "Your current drop location will be changed"
- Two buttons: "OK" (red), "Back" (grey)
**Bridge Usage**:
```kotlin
DialogUserChangeLocationBridge.showDialog(context,
    onOkClick = { /* ... */ },
    onBackClick = { /* ... */ }
)
```

### 12. ConfirmScheduleDialogCompose
**Purpose**: Schedule ride confirmation with route details
**Features**:
- Full pickup/drop location with icons
- Pickup and drop location details
- Schedule time display
- Two buttons: "Okay got it", "Manage this ride"
**Bridge Usage**:
```kotlin
ConfirmScheduleDialogBridge.showDialog(context,
    pickupLocation = "...",
    pickupTime = "...",
    dropLocation = "...",
    scheduleTime = "...",
    onOkClick = { /* ... */ },
    onManageRideClick = { /* ... */ }
)
```

## Key Design Principles Used

### 1. InRideColors Integration
All dialogs use the standardized `InRideColors` object:
- DarkBlue, BlueLight, White, Black
- GreyIcon, GreyLight, GreyLight2, GreyLight3
- Green, Red, RedNew, LightPink
- GreyText, GreyButton, Transparent

### 2. PoppinsText Composable
All text uses the `PoppinsText` composable which provides:
- Consistent Poppins font family
- Customizable fontSize, fontWeight, color
- textAlign, maxLines, overflow, textDecoration
- lineHeight support
- NO inline `style` or `fontFamily` parameters

### 3. Material3 Components
- `material3.Icon` and `material3.IconButton` (NO AutoMirrored)
- `CircularProgressIndicator` for loading states
- Proper accessibility with contentDescription

### 4. Dialog Architecture
Each dialog has two components:
- **@Composable Component**: Pure UI (reusable, testable)
- **Bridge Object**: Java interop with @JvmStatic methods

### 5. Window Management
All dialogs handle:
- `Theme_Translucent_NoTitleBar` for transparent backgrounds
- Dim amount (0.6f) with FLAG_DIM_BEHIND
- Proper ComposeView setup with ViewCompositionStrategy
- InRideTheme wrapping for Material3 compatibility

## Migration Checklist

For each Java/Activity that uses the old XML dialogs:

1. Find the old dialog layout reference: `R.layout.dialog_*`
2. Replace with corresponding Bridge helper:
   ```kotlin
   // Old (deprecated)
   Dialog(context).apply {
       setContentView(R.layout.dialog_cancel_ride)
       // ... findViewById, setOnClickListener, etc.
   }

   // New (Compose)
   DialogCancelRideBridge.showDialog(context,
       onBackClick = { /* ... */ },
       onConfirmClick = { /* ... */ }
   )
   ```

3. Update callback parameters to use lambda functions
4. Test callback behavior matches original implementation

## File Locations

All new Compose dialog files are located in:
```
app/src/main/java/com/inride/client/presentation/adapters/
```

Original XML layouts (deprecated):
```
app/src/main/res/layout/dialog_*.xml
confirm_schedule_dialog_layout.xml
```

Theme files (referenced):
```
app/src/main/java/com/inride/client/presentation/theme/
  - InRideTheme.kt      (Material3 theme setup)
  - InRideColors.kt     (Color definitions)
  - PoppinsText.kt      (Text composable)
  - PoppinsFamily       (Font family)
```

## Testing Notes

- All dialogs use `InRideTheme` for consistent Material3 styling
- Dialog animations and transitions are handled by Material3
- Loading states use `CircularProgressIndicator`
- Error messages properly styled with InRideColors.Red
- Text wrapping and sizing matches original XML layouts

## Next Steps

1. Update Java/Kotlin files that reference old XML layouts
2. Replace ProgressDialog usages with DialogLoadingBoxBridge
3. Update AlertDialog.Builder calls with appropriate Compose bridges
4. Remove deprecated XML layout files after verification
5. Run tests to ensure callback behavior is preserved

---

**Generated**: March 20, 2026
**Framework**: Jetpack Compose + Material3
**Backward Compatibility**: Full (via Bridge helpers)
