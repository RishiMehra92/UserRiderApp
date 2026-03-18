package com.inride.client.presentation.picker

import android.content.Context
import android.content.res.Resources
import android.telephony.TelephonyManager

import androidx.fragment.app.FragmentManager

import java.util.Locale

import com.inride.client.R
import com.inride.client.core.util.MyApplication

class CountryPicker private constructor(builder: Builder) :
    CountryPickerDialog.CountryPickerDialogInteractionListener {

    companion object {
        const val SORT_BY_NONE = 0
        const val SORT_BY_NAME = 1
        const val SORT_BY_ISO = 2
        const val SORT_BY_DIAL_CODE = 3
        private const val COUNTRY_TAG = "COUNTRY_PICKER"

        val COUNTRIES: Array<Country> = arrayOf(
//          Country("AD", MyApplication.getInstance().mActivity!!.getString(R.string.andorra), "+376", R.drawable.flag_ad, "EUR"),
//          Country("AE", MyApplication.getInstance().mActivity!!.getString(R.string.uae), "+971", R.drawable.flag_ae, "AED"),
//          Country("AF", MyApplication.getInstance().mActivity!!.getString(R.string.afghanistan), "+93", R.drawable.flag_af, "AFN"),
//          Country("AG", MyApplication.getInstance().mActivity!!.getString(R.string.antigua_and_barbuda), "+1", R.drawable.flag_ag, "XCD"),
//          Country("AI", MyApplication.getInstance().mActivity!!.getString(R.string.anguilla), "+1", R.drawable.flag_ai, "XCD"),
//          Country("AL", MyApplication.getInstance().mActivity!!.getString(R.string.albania), "+355", R.drawable.flag_al, "ALL"),
//          Country("AM", MyApplication.getInstance().mActivity!!.getString(R.string.armenia), "+374", R.drawable.flag_am, "AMD"),
//          Country("AO", MyApplication.getInstance().mActivity!!.getString(R.string.angola), "+244", R.drawable.flag_ao, "AOA"),
//          Country("AR", MyApplication.getInstance().mActivity!!.getString(R.string.argentina), "+54", R.drawable.flag_ar, "ARS"),
//          Country("AS", MyApplication.getInstance().mActivity!!.getString(R.string.american_samoa), "+1", R.drawable.flag_as, "USD"),
//          Country("AT", MyApplication.getInstance().mActivity!!.getString(R.string.austria), "+43", R.drawable.flag_at, "EUR"),
//          Country("AU", MyApplication.getInstance().mActivity!!.getString(R.string.australia), "+61", R.drawable.flag_au, "AUD"),
//          Country("AW", MyApplication.getInstance().mActivity!!.getString(R.string.aruba), "+297", R.drawable.flag_aw, "AWG"),
//          Country("AZ", MyApplication.getInstance().mActivity!!.getString(R.string.azerbaijan), "+994", R.drawable.flag_az, "AZN"),
//          Country("BA", MyApplication.getInstance().mActivity!!.getString(R.string.bosnia_and_herzegovina), "+387", R.drawable.flag_ba, "BAM"),
//          Country("BB", MyApplication.getInstance().mActivity!!.getString(R.string.barbados), "+1", R.drawable.flag_bb, "BBD"),
//          Country("BD", MyApplication.getInstance().mActivity!!.getString(R.string.bangladesh), "+880", R.drawable.flag_bd, "BDT"),
//          Country("BE", MyApplication.getInstance().mActivity!!.getString(R.string.belgium), "+32", R.drawable.flag_be, "EUR"),
//          Country("BF", MyApplication.getInstance().mActivity!!.getString(R.string.burkina_faso), "+226", R.drawable.flag_bf, "XOF"),
//          Country("BG", MyApplication.getInstance().mActivity!!.getString(R.string.bulgaria), "+359", R.drawable.flag_bg, "BGN"),
//          Country("BH", MyApplication.getInstance().mActivity!!.getString(R.string.bahrain), "+973", R.drawable.flag_bh, "BHD"),
//          Country("BI", MyApplication.getInstance().mActivity!!.getString(R.string.burundi), "+257", R.drawable.flag_bi, "BIF"),
//          Country("BJ", MyApplication.getInstance().mActivity!!.getString(R.string.benin), "+229", R.drawable.flag_bj, "XOF"),
//          Country("BM", MyApplication.getInstance().mActivity!!.getString(R.string.bermuda), "+1", R.drawable.flag_bm, "BMD"),
//          Country("BN", MyApplication.getInstance().mActivity!!.getString(R.string.brunei_darussalam), "+673", R.drawable.flag_bn, "BND"),
//          Country("BO", MyApplication.getInstance().mActivity!!.getString(R.string.bolivia_plurinational_state_of), "+591", R.drawable.flag_bo, "BOB"),
//          Country("BR", MyApplication.getInstance().mActivity!!.getString(R.string.brazil), "+55", R.drawable.flag_br, "BRL"),
//          Country("BS", MyApplication.getInstance().mActivity!!.getString(R.string.bahamas), "+1", R.drawable.flag_bs, "BSD"),
//          Country("BT", MyApplication.getInstance().mActivity!!.getString(R.string.bhutan), "+975", R.drawable.flag_bt, "BTN"),
//          Country("BW", MyApplication.getInstance().mActivity!!.getString(R.string.botswana), "+267", R.drawable.flag_bw, "BWP"),
//          Country("BY", MyApplication.getInstance().mActivity!!.getString(R.string.belarus), "+375", R.drawable.flag_by, "BYR"),
//          Country("BZ", MyApplication.getInstance().mActivity!!.getString(R.string.belize), "+501", R.drawable.flag_bz, "BZD"),
//          Country("CA", MyApplication.getInstance().mActivity!!.getString(R.string.canada), "+1", R.drawable.flag_ca, "CAD"),
//          Country("CD", MyApplication.getInstance().mActivity!!.getString(R.string.congo_the_democratic_republic_of_the), "+243", R.drawable.flag_cd, "CDF"),
//          Country("CF", MyApplication.getInstance().mActivity!!.getString(R.string.central_african_republic), "+236", R.drawable.flag_cf, "XAF"),
//          Country("CG", MyApplication.getInstance().mActivity!!.getString(R.string.congo), "+242", R.drawable.flag_cg, "XAF"),
//          Country("CH", MyApplication.getInstance().mActivity!!.getString(R.string.switzerland), "+41", R.drawable.flag_ch, "CHF"),
//          Country("CI", MyApplication.getInstance().mActivity!!.getString(R.string.ivory_coast), "+225", R.drawable.flag_ci, "XOF"),
//          Country("CK", MyApplication.getInstance().mActivity!!.getString(R.string.cook_islands), "+682", R.drawable.flag_ck, "NZD"),
//          Country("CL", MyApplication.getInstance().mActivity!!.getString(R.string.chile), "+56", R.drawable.flag_cl, "CLP"),
//          Country("CM", MyApplication.getInstance().mActivity!!.getString(R.string.cameroon), "+237", R.drawable.flag_cm, "XAF"),
//          Country("CN", MyApplication.getInstance().mActivity!!.getString(R.string.china), "+86", R.drawable.flag_cn, "CNY"),
//          Country("CO", MyApplication.getInstance().mActivity!!.getString(R.string.colombia), "+57", R.drawable.flag_co, "COP"),
//          Country("CR", MyApplication.getInstance().mActivity!!.getString(R.string.costa_rica), "+506", R.drawable.flag_cr, "CRC"),
//          Country("CU", MyApplication.getInstance().mActivity!!.getString(R.string.cuba), "+53", R.drawable.flag_cu, "CUP"),
//          Country("CV", MyApplication.getInstance().mActivity!!.getString(R.string.cape_verde), "+238", R.drawable.flag_cv, "CVE"),
//          Country("CX", MyApplication.getInstance().mActivity!!.getString(R.string.christmas_island), "+61", R.drawable.flag_cx, "AUD"),
//          Country("CY", MyApplication.getInstance().mActivity!!.getString(R.string.cyprus), "+357", R.drawable.flag_cy, "EUR"),
//          Country("CZ", MyApplication.getInstance().mActivity!!.getString(R.string.czech_republic), "+420", R.drawable.flag_cz, "CZK"),
//          Country("DE", MyApplication.getInstance().mActivity!!.getString(R.string.germany), "+49", R.drawable.flag_de, "EUR"),
//          Country("DK", MyApplication.getInstance().mActivity!!.getString(R.string.denmark), "+45", R.drawable.flag_dk, "DKK"),
//          Country("DZ", MyApplication.getInstance().mActivity!!.getString(R.string.algeria), "+213", R.drawable.flag_dz, "DZD"),
//          Country("EE", MyApplication.getInstance().mActivity!!.getString(R.string.estonia), "+372", R.drawable.flag_ee, "EUR"),
            Country("EG", MyApplication.getInstance().mActivity!!.getString(R.string.egypt), "+20", R.drawable.flag_eg_new, "EGP"),
            Country("IN", MyApplication.getInstance().mActivity!!.getString(R.string.india), "+91", R.drawable.flag_in_new, "INR"),
            Country("JO", MyApplication.getInstance().mActivity!!.getString(R.string.jordan), "+962", R.drawable.flag_jo_new, "JOD"),
            Country("PK", MyApplication.getInstance().mActivity!!.getString(R.string.pakistan), "+92", R.drawable.flag_pk_new, "PKR"),
            Country("SA", MyApplication.getInstance().mActivity!!.getString(R.string.saudi_arabia), "+966", R.drawable.flag_sa_new, "SAR"),
        )

        @JvmStatic
        fun getCountryFromSIM(context: Context): Country? {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            return if (telephonyManager != null && telephonyManager.simState != TelephonyManager.SIM_STATE_ABSENT) {
                getCountryByISO(telephonyManager.simCountryIso)
            } else null
        }

        @JvmStatic
        fun getCountryLocale(context: Context): Country? {
            return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                val iso = Resources.getSystem().configuration.locales[0].country.lowercase()
                getCountryByISO(iso)
            } else {
                @Suppress("DEPRECATION")
                val locale = context.resources.configuration.locale.country.lowercase()
                getCountryByISO(locale)
            }
        }

        @JvmStatic
        fun getCountryByISO(countryIsoCode: String): Country? {
            val upper = countryIsoCode.uppercase()
            return COUNTRIES.find { it.code.equals(upper, ignoreCase = true) }
        }

        @JvmStatic
        fun getCountryByDialCode(countryDialCode: String): Country? {
            return COUNTRIES.find { it.dialCode == countryDialCode }
        }

        // Comparators for binary search (Java interop)
        class ISOCodeComparator : Comparator<Country> {
            override fun compare(country: Country, nextCountry: Country): Int =
                country.code.compareTo(nextCountry.code)
        }
        class DialCodeComparator : Comparator<Country> {
            override fun compare(country: Country, nextCountry: Country): Int =
                country.dialCode.compareTo(nextCountry.dialCode)
        }
        class NameComparator : Comparator<Country> {
            override fun compare(country: Country, nextCountry: Country): Int =
                country.name.compareTo(nextCountry.name)
        }
    }

    private val context: Context = builder.context
    private val sortBy: Int = builder.sortBy
    private val onCountryPickerListener: OnCountryPickerListener? = builder.onCountryPickerListener
    private val _canSearch: Boolean = builder.canSearch
    private var countries: MutableList<Country> = COUNTRIES.toMutableList().also { sortCountries(it) }

    fun filterCountries(codesToFilter: ArrayList<String>?) {
        codesToFilter ?: return
        countries = COUNTRIES.filter { codesToFilter.contains(it.code) }.toMutableList()
        sortCountries(countries)
    }

    override fun sortCountries(countries: List<Country>) {
        val mutable = countries as? MutableList ?: return
        when (sortBy) {
            SORT_BY_NAME -> mutable.sortWith(Comparator { c1, c2 -> c1.name.trim().compareTo(c2.name.trim(), ignoreCase = true) })
            SORT_BY_ISO -> mutable.sortWith(Comparator { c1, c2 -> c1.code.trim().compareTo(c2.code.trim(), ignoreCase = true) })
            SORT_BY_DIAL_CODE -> mutable.sortWith(Comparator { c1, c2 -> c1.dialCode.trim().compareTo(c2.dialCode.trim(), ignoreCase = true) })
        }
    }

    override fun getAllCountries(): List<Country> = countries

    override fun canSearch(): Boolean = _canSearch

    fun showDialog(supportFragmentManager: FragmentManager) {
        if (countries.isEmpty()) {
            throw IllegalArgumentException(context.getString(R.string.error_no_countries_found))
        }
        val dialog = CountryPickerDialog.newInstance()
        dialog.setCountryPickerListener(onCountryPickerListener)
        dialog.setDialogInteractionListener(this)
        dialog.show(supportFragmentManager, COUNTRY_TAG)
    }

    fun setCountries(countries: List<Country>) {
        this.countries.clear()
        this.countries.addAll(countries)
        sortCountries(this.countries)
    }

    fun getCountryByLocale(locale: Locale): Country? {
        val countryIsoCode = locale.country.lowercase()
        return getCountryByISO(countryIsoCode)
    }

    fun getCountryByName(countryName: String): Country? {
        return COUNTRIES.find { it.name.equals(countryName, ignoreCase = true) }
    }

    class Builder {
        lateinit var context: Context
        var sortBy: Int = SORT_BY_NONE
        var canSearch: Boolean = true
        var onCountryPickerListener: OnCountryPickerListener? = null

        fun with(context: Context): Builder = apply { this.context = context }
        fun sortBy(sortBy: Int): Builder = apply { this.sortBy = sortBy }
        fun listener(onCountryPickerListener: OnCountryPickerListener): Builder = apply { this.onCountryPickerListener = onCountryPickerListener }
        fun canSearch(canSearch: Boolean): Builder = apply { this.canSearch = canSearch }

        fun build(): CountryPicker {
            if (onCountryPickerListener == null) {
                throw IllegalArgumentException(context.getString(R.string.error_listener_not_set))
            }
            return CountryPicker(this)
        }
    }
}
