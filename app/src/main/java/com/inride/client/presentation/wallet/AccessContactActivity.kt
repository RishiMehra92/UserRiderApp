package com.inride.client.presentation.wallet

import com.inride.client.presentation.wallet.ui.*
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.presentation.auth.login.LoginMobileActivity
import androidx.activity.result.contract.ActivityResultContracts
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import com.inride.client.core.base.BaseComposeActivity

/**
 * Compose version of AccessContactActivity.
 * Shows device contacts with search and returns selected contact.
 */
data class ContactModel(val name: String, val phoneNumber: String)

@AndroidEntryPoint
class AccessContactActivity : BaseComposeActivity() {

    private var uiState by mutableStateOf(AccessContactUiState())
    private var allContacts = mutableListOf<ContactModel>()

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    // Launcher for LoginMobileActivity — returns phone data via result
    private val loginMobileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val phone = data?.getStringExtra("phoneNumber") ?: ""
            val name = data?.getStringExtra("name") ?: ""
            if (phone.isNotEmpty()) {
                // Pass the result back to the caller (SendCreditActivity)
                Preferences.save(this, Preferences.CreditUserName, name.ifEmpty { phone })
                Preferences.save(this, Preferences.CreditUserNumber, phone)
                val intent = Intent()
                intent.putExtra("phoneNumber", phone)
                intent.putExtra("name", name)
                setResult(RESULT_OK, intent)
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        changeLang()
        checkAndLoadContacts()

        setThemedContent {
                AccessContactScreen(
                    uiState = uiState,
                    onBackClick = { performBackPressed() },
                    onSearchChange = { filterContacts(it) },
                    onNewPhoneNumberClick = { navigateToNewPhoneNumber() },
                    onContactClick = { onContactSelected(it) }
                )
            }
    }

    // ─────────────────────────────────────────────────────────
    // CONTACTS PERMISSION & LOADING
    // ─────────────────────────────────────────────────────────

    private fun checkAndLoadContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_CONTACTS),
                PERMISSION_REQUEST_CODE
            )
        } else {
            loadContacts()
        }
    }

    @Suppress("DEPRECATION")
    private fun loadContacts() {
        uiState = uiState.copy(isLoading = true)
        allContacts.clear()

        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null, null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val seenContacts = HashSet<Pair<String, String>>()
            while (it.moveToNext()) {
                val name = it.getString(nameIdx) ?: ""
                val number = it.getString(numberIdx) ?: ""
                if (name.isNotEmpty() && number.isNotEmpty()) {
                    val normalizedNumber = number.replace(Regex("[\\s\\-\\(\\)]"), "")
                    val key = Pair(name.trim(), normalizedNumber)
                    if (seenContacts.add(key)) {
                        allContacts.add(ContactModel(name, number))
                    }
                }
            }
        }

        uiState = uiState.copy(
            contacts = allContacts.toList(),
            filteredContacts = allContacts.toList(),
            isLoading = false
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadContacts()
            } else {
                uiState = uiState.copy(permissionDenied = true)
                Toast.makeText(this, "Permission denied to read contacts", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    // SEARCH
    // ─────────────────────────────────────────────────────────

    private fun filterContacts(query: String) {
        val filtered = if (query.isEmpty()) {
            allContacts
        } else {
            allContacts.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.phoneNumber.contains(query)
            }
        }
        uiState = uiState.copy(
            searchQuery = query,
            filteredContacts = filtered
        )
    }

    // ─────────────────────────────────────────────────────────
    // CONTACT SELECTION
    // ─────────────────────────────────────────────────────────

    private fun onContactSelected(contact: ContactModel) {
        Preferences.save(this, Preferences.CreditUserName, contact.name)
        Preferences.save(this, Preferences.CreditUserNumber, contact.phoneNumber)
        val intent = Intent()
        intent.putExtra("phoneNumber", contact.phoneNumber)
        intent.putExtra("name", contact.name)
        setResult(RESULT_OK, intent)
        finish()
    }

    // ─────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────

    private fun navigateToNewPhoneNumber() {
        val fromScreen = intent.getStringExtra("From") ?: ""
        val navIntent = Intent(this, LoginMobileActivity::class.java)
        navIntent.putExtra("From", fromScreen)
        loginMobileLauncher.launch(navIntent)
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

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
