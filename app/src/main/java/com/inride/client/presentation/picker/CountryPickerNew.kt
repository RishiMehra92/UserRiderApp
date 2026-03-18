package com.inride.client.presentation.picker

import android.content.Context
import android.content.res.Resources
import android.telephony.TelephonyManager
import androidx.fragment.app.FragmentManager
import com.inride.client.R
import com.inride.client.core.util.MyApplication

/**
 * NEW Kotlin version of CountryPicker (MVVM + Hilt migration).
 * Replaces the old CountryPicker.java for migrated flow.
 * Old CountryPicker.java is NOT modified or deleted.
 *
 * Uses Kotlin idiomatic builder DSL and typed sorting.
 * Reuses the existing Country.java model for compatibility.
 */
class CountryPickerNew private constructor(
    private val context: Context,
    private val sortBy: SortBy,
    private val onCountryPickerListener: OnCountryPickerListener,
    private val canSearch: Boolean
) : CountryPickerDialogNew.CountryPickerDialogInteractionListener {

    enum class SortBy {
        NONE, NAME, ISO, DIAL_CODE
    }

    private var countries: MutableList<Country> = buildCountries().toMutableList()

    init {
        sortCountries(countries)
    }

    // ─────────────────────────────────────────────────────────────
    // COUNTRIES DATA (same 5 enabled countries as old code)
    // ─────────────────────────────────────────────────────────────

    private fun buildCountries(): List<Country> {
        val activity = MyApplication.getInstance().mActivity!!
        return listOf(
            Country("EG", activity.getString(R.string.egypt), "+20", R.drawable.flag_eg_new, "EGP"),
            Country("IN", activity.getString(R.string.india), "+91", R.drawable.flag_in_new, "INR"),
            Country("JO", activity.getString(R.string.jordan), "+962", R.drawable.flag_jo_new, "JOD"),
            Country("PK", activity.getString(R.string.pakistan), "+92", R.drawable.flag_pk_new, "PKR"),
            Country("SA", activity.getString(R.string.saudi_arabia), "+966", R.drawable.flag_sa_new, "SAR")
        )
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOG INTERACTION LISTENER
    // ─────────────────────────────────────────────────────────────

    override fun sortCountries(countries: MutableList<Country>) {
        when (sortBy) {
            SortBy.NAME -> countries.sortWith(compareBy { it.name.trim().lowercase() })
            SortBy.ISO -> countries.sortWith(compareBy { it.code.trim().lowercase() })
            SortBy.DIAL_CODE -> countries.sortWith(compareBy { it.dialCode.trim().lowercase() })
            SortBy.NONE -> { /* keep original order */ }
        }
    }

    override fun getAllCountries(): List<Country> = countries

    override fun canSearch(): Boolean = canSearch

    // ─────────────────────────────────────────────────────────────
    // PUBLIC API
    // ─────────────────────────────────────────────────────────────

    fun showDialog(supportFragmentManager: FragmentManager) {
        require(countries.isNotEmpty()) { context.getString(R.string.error_no_countries_found) }

        val dialog = CountryPickerDialogNew.newInstance()
        dialog.setCountryPickerListener(onCountryPickerListener)
        dialog.setDialogInteractionListener(this)
        dialog.show(supportFragmentManager, COUNTRY_TAG)
    }

    fun filterCountries(codesToFilter: List<String>) {
        countries = buildCountries()
            .filter { it.code in codesToFilter }
            .toMutableList()
        sortCountries(countries)
    }

    fun setCountries(newCountries: List<Country>) {
        countries.clear()
        countries.addAll(newCountries)
        sortCountries(countries)
    }

    // ─────────────────────────────────────────────────────────────
    // BUILDER
    // ─────────────────────────────────────────────────────────────

    class Builder(private val context: Context) {
        private var sortBy: SortBy = SortBy.NONE
        private var canSearch: Boolean = true
        private var listener: OnCountryPickerListener? = null

        fun sortBy(sortBy: SortBy) = apply { this.sortBy = sortBy }
        fun canSearch(canSearch: Boolean) = apply { this.canSearch = canSearch }
        fun listener(listener: OnCountryPickerListener) = apply { this.listener = listener }

        fun build(): CountryPickerNew {
            requireNotNull(listener) { context.getString(R.string.error_listener_not_set) }
            return CountryPickerNew(context, sortBy, listener!!, canSearch)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // STATIC UTILITY METHODS
    // ─────────────────────────────────────────────────────────────

    companion object {
        private const val COUNTRY_TAG = "COUNTRY_PICKER"

        /**
         * All enabled countries (static access for utility lookups).
         * Lazy-initialized to avoid issues when MyApplication is not yet ready.
         */
        val COUNTRIES: Array<Country> by lazy {
            val activity = MyApplication.getInstance().mActivity!!
            arrayOf(
                Country("EG", activity.getString(R.string.egypt), "+20", R.drawable.flag_eg_new, "EGP"),
                Country("IN", activity.getString(R.string.india), "+91", R.drawable.flag_in_new, "INR"),
                Country("JO", activity.getString(R.string.jordan), "+962", R.drawable.flag_jo_new, "JOD"),
                Country("PK", activity.getString(R.string.pakistan), "+92", R.drawable.flag_pk_new, "PKR"),
                Country("SA", activity.getString(R.string.saudi_arabia), "+966", R.drawable.flag_sa_new, "SAR")
            )
        }

        fun getCountryFromSIM(context: Context): Country? {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            if (tm != null && tm.simState != TelephonyManager.SIM_STATE_ABSENT) {
                return getCountryByISO(tm.simCountryIso)
            }
            return null
        }

        fun getCountryLocale(context: Context): Country? {
            val iso = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                Resources.getSystem().configuration.locales[0].isO3Country
                    .substring(0, 2).lowercase()
            } else {
                @Suppress("DEPRECATION")
                context.resources.configuration.locale.country
                    .substring(0, 2).lowercase()
            }
            return getCountryByISO(iso)
        }

        fun getCountryByISO(countryIsoCode: String): Country? {
            val code = countryIsoCode.uppercase()
            return COUNTRIES.firstOrNull { it.code.equals(code, ignoreCase = true) }
        }

        fun getCountryByDialCode(dialCode: String): Country? {
            return COUNTRIES.firstOrNull { it.dialCode == dialCode }
        }

        fun getCountryByName(countryName: String): Country? {
            return COUNTRIES.firstOrNull { it.name.equals(countryName, ignoreCase = true) }
        }
    }
}
