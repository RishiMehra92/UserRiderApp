package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of AddNotesActivity.
 * Returns the note text via setResult with key "note".
 */
@AndroidEntryPoint
class AddNotesActivityNew : BaseComposeActivity() {

    private var uiState by mutableStateOf(AddNotesUiState())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()

        // Pre-populate if existing note was passed
        val existingNote = intent.getStringExtra("getData") ?: ""
        uiState = uiState.copy(noteText = existingNote)

        setContent {
            InRideTheme {
                AddNotesScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onNoteChange = { uiState = uiState.copy(noteText = it) },
                    onDoneClick = { submitNote() }
                )
            }
        }
    }

    private fun submitNote() {
        val note = uiState.noteText.trim()
        val resultIntent = Intent()
        resultIntent.putExtra("note", note)
        setResult(101, resultIntent)
        finish()
    }

    private fun performBackPressed() {
        val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(window.decorView.windowToken, 0)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.left_in, R.anim.left_out)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        performBackPressed()
    }

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}
