# XML to Compose Migration - Layout Files

## Summary
Successfully converted 11 XML layout files to Jetpack Compose equivalents. All new Compose files are located in:
`app/src/main/java/com/inride/client/presentation/compose/`

## Files Converted

| XML Layout | Compose File | Location |
|-----------|-------------|----------|
| add_card_dialog_layout.xml | AddCardDialogLayout.kt | compose/ |
| add_card_layout.xml | AddCardLayout.kt | compose/ |
| addd_note_layout.xml | AdddNoteLayout.kt | compose/ |
| card_cvv_dialog.xml | CardCvvDialog.kt | compose/ |
| card_instruction_dialog.xml | CardInstructionDialog.kt | compose/ |
| cashback_item.xml | CashbackItem.kt | compose/ |
| confirm_snackbar.xml | ConfirmSnackbar.kt | compose/ |
| custom_snackbar.xml | CustomSnackbar.kt | compose/ |
| country_picker.xml | CountryPickerLayout.kt | compose/ |
| discount_layout.xml | DiscountLayout.kt | compose/ |
| issue_resion_submit_view.xml | IssueRegionSubmitView.kt | compose/ |

## Java/Kotlin Bridge

A `ComposeBridge.kt` object is provided for Java compatibility. Each composable has a corresponding `@JvmStatic` factory method:

```kotlin
object ComposeBridge {
    @JvmStatic
    fun createAddCardDialogLayout(
        context: Context,
        onCrossClick: () -> Unit = {},
        onCardSelected: (String) -> Unit = {},
        onNextClick: () -> Unit = {}
    ): ComposeView

    // ... other factory methods
}
```

## Files That Need Updating

The following files still reference the old XML layouts and need to be updated:

### 1. MyInternetReceiver.java
- **Reference**: `R.layout.custom_snackbar`
- **Line 70**: Create snackbar view
- **Update**: Use `ComposeBridge.createCustomSnackbar(context, message)`

### 2. PromotionCashbackAdapter.kt
- **Reference**: `R.layout.cashback_item`
- **Update**: Replace `LayoutInflater.inflate()` with direct Compose usage or list rendering

### 3. CountryPickerDialog.kt
- **Reference**: `R.layout.country_picker`
- **Update**: Replace with `ComposeBridge.createCountryPickerLayout()`

### 4. FindADriverActivity.java
- **Reference**: `R.layout.discount_layout` (commented out)
- **Status**: No action needed (commented)

### 5. RideSuccessIssueSupportActivity.java
- **Reference**: `R.layout.issue_resion_submit_view`
- **Line**: `setContentView(R.layout.issue_resion_submit_view)`
- **Update**: Use `ComposeBridge.createIssueRegionSubmitView()`

### 6. WalletBalanceActivity.java
- **Reference**: `R.layout.add_card_dialog_layout`
- **Update**: Use `ComposeBridge.createAddCardDialogLayout()`

### 7. RequestPayoutActivity.java
- **Reference**: `R.layout.add_card_dialog_layout`
- **Update**: Use `ComposeBridge.createAddCardDialogLayout()`

### 8. AddCardsActivity.java
- **References**:
  - `R.layout.add_card_layout` - Main content view
  - `R.layout.card_instruction_dialog` - Bottom sheet
  - `R.layout.card_cvv_dialog` - Bottom sheet
- **Update**: Use ComposeBridge methods for each

### 9. AddNotesActivity.java
- **Reference**: `R.layout.addd_note_layout`
- **Update**: Use `ComposeBridge.createAdddNoteLayout()`

### 10. RideDetailActivity.java
- **Reference**: `R.layout.confirm_snackbar`
- **Update**: Use `ComposeBridge.createConfirmSnackbar()`

### 11. CustomUIActivity.java
- **References**:
  - `R.layout.card_instruction_dialog`
  - `R.layout.card_cvv_dialog`
- **Update**: Use corresponding ComposeBridge methods

## Migration Example

### Before (XML):
```java
View customSnackView = context.getLayoutInflater().inflate(R.layout.custom_snackbar, null);
Snackbar snackbar = Snackbar.make(view, "", Snackbar.LENGTH_LONG);
snackbar.setView(customSnackView);
snackbar.show();
```

### After (Compose):
```java
ComposeView snackView = ComposeBridge.createCustomSnackbar(context, "No Internet Connection");
Snackbar snackbar = Snackbar.make(view, "", Snackbar.LENGTH_LONG);
snackbar.setView(snackView);
snackbar.show();
```

## Design System Integration

All Compose files use:
- **Theme**: InRideTheme
- **Colors**: InRideColors (DarkBlue, BlueLight, White, Black, GreyIcon, GreyLight, GreyLight2, GreyLight3, Green, Red, RedNew, LightPink, GreyText, GreyButton, Transparent)
- **Text**: PoppinsText composable (params: text, modifier, fontSize, fontWeight, color, textAlign, maxLines, overflow, textDecoration, lineHeight)
- **No HorizontalDivider**: Used Box(Modifier.fillMaxWidth().height(1.dp).background(color)) instead
- **Material3**: All Material3 components used

## Notes

- XML layout files in `app/src/main/res/layout/` have been deleted
- All Compose files follow Material3 guidelines
- Callback functions are optional with default implementations
- ComposeView is wrapped with InRideTheme for proper theming
- Bridge functions are marked with @JvmStatic for easy Java access
