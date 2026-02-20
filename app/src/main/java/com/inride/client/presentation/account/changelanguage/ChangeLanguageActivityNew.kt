package com.inride.client.presentation.account.changelanguage

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.inride.client.HomeUtil
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.SplashScreenActivity
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityChangeLanguageBinding
import com.inride.client.receiver.MyReceiver
import com.inride.client.responseModel.changelangugage.LocaleSet
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * MVVM + Hilt replacement for ChangeLanguageActivity.
 * Old ChangeLanguageActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class ChangeLanguageActivityNew : BaseActivity() {

    private lateinit var binding: ActivityChangeLanguageBinding
    private val viewModel: ChangeLanguageViewModel by viewModels()
    private var mReceiver: BroadcastReceiver? = null

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeLanguageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mReceiver = MyReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        setupToolbar()
        setupRecyclerView()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        fetchActiveLanguages()
    }

    // ─────────────────────────────────────────────────────────────
    // UI SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupToolbar() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.change_language)
        binding.toolBar.rrBackView.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        binding.rvLanguages.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        // Fetch languages response
        viewModel.languagesState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    handleFetchLanguagesResponse(result.data)
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Change language response
        viewModel.changeLanguageState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    handleChangeLanguageResponse(result.data)
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FETCH ACTIVE LANGUAGES (mirrors old callFetchActiveLanguage)
    // ─────────────────────────────────────────────────────────────

    private fun fetchActiveLanguages() {
        if (!MyApplication.getInstance().isOnline) return

        val params = HashMap<String, String>().apply {
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("access_token", Preferences.get(this@ChangeLanguageActivityNew, Preferences.ACCESS_TOKEN))
            HomeUtil().putDefaultParams(this)
        }
        viewModel.fetchActiveLanguages(params)
    }

    private fun handleFetchLanguagesResponse(data: com.inride.client.responseModel.changelangugage.ChangeLanguageModel?) {
        try {
            if (data == null) return

            when {
                data.flag == 143 -> {
                    val localeList = data.localeSet
                    if (!localeList.isNullOrEmpty()) {
                        val adapter = LanguageListAdapter(localeList) { selectedLocale ->
                            callChangeLanguage(selectedLocale)
                        }
                        binding.rvLanguages.adapter = adapter
                    } else {
                        Toast.makeText(this, getString(R.string.no_data_available), Toast.LENGTH_SHORT).show()
                    }
                }
                data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    com.inride.client.Utils.Utils.logoutUser(this, this)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CHANGE LANGUAGE (mirrors old callChangeLanguage)
    // ─────────────────────────────────────────────────────────────

    private var selectedLanguage: String = ""

    fun callChangeLanguage(selectLanguage: String) {
        if (!MyApplication.getInstance().isOnline) return

        selectedLanguage = selectLanguage
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("updated_locale", selectLanguage)
            put("access_token", Preferences.get(this@ChangeLanguageActivityNew, Preferences.ACCESS_TOKEN))
            put(Constants.KEY_APP_VERSION, MyApplication.getInstance().appVersion().toString())
            put(Constants.KEY_DEVICE_TYPE, "0")
            put(Constants.KEY_LOGIN_TYPE, "0")
            put(Constants.KEY_OPERATOR_TOKEN, MyApplication.getInstance().getString(R.string.operator_token))
            put(Constants.KEY_CUSTOMER_PACKAGE_NAME, MyApplication.getInstance().packageName)
        }
        viewModel.changeLanguage(params)
    }

    private fun handleChangeLanguageResponse(data: com.inride.client.Models.verifyOTP.VerifyOTPResponse?) {
        if (data == null) return

        when {
            data.flag == 200 -> {
                Preferences.save(this, Preferences.KEY_LANGUAGE, selectedLanguage)
                changeLang()
                val intent = Intent(this, SplashScreenActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intent)
            }
            data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                com.inride.client.Utils.Utils.logoutUser(this, this)
            }
            data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                somethingWentWrongDialog()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // LOCALE HELPER (mirrors old ChangeLang)
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun changeLang() {
        val languageToLoad = Preferences.get(this, Preferences.KEY_LANGUAGE)
        val locale = Locale(languageToLoad)
        Locale.setDefault(locale)
        val config = Configuration()
        config.locale = locale
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    // ─────────────────────────────────────────────────────────────
    // INNER ADAPTER (replaces old LanguagesAdapter for this screen)
    // Old LanguagesAdapter remains UNTOUCHED.
    // ─────────────────────────────────────────────────────────────

    private inner class LanguageListAdapter(
        private val locales: List<LocaleSet>,
        private val onLanguageSelected: (String) -> Unit
    ) : RecyclerView.Adapter<LanguageListAdapter.LanguageVH>() {

        inner class LanguageVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val textView: TextView = itemView.findViewById(R.id.textView)
            val imgTick: ImageView = itemView.findViewById(R.id.imgTick)
            val imgFlag: ImageView = itemView.findViewById(R.id.imgFlag)
            val llLanguageMaster: RelativeLayout = itemView.findViewById(R.id.llLanguageMaster)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageVH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.adapter_language, parent, false)
            return LanguageVH(view)
        }

        override fun onBindViewHolder(holder: LanguageVH, position: Int) {
            val locale = locales[position]
            holder.textView.text = locale.name

            val currentLang = Preferences.get(this@ChangeLanguageActivityNew, Preferences.KEY_LANGUAGE)
            holder.imgTick.visibility = if (currentLang == locale.locale) View.VISIBLE else View.GONE

            @Suppress("DEPRECATION")
            val flagDrawable = if (locale.locale == "en") {
                resources.getDrawable(R.drawable.flag_english)
            } else {
                resources.getDrawable(R.drawable.saudi_arabia)
            }
            holder.imgFlag.background = flagDrawable

            holder.llLanguageMaster.setOnClickListener {
                onLanguageSelected(locale.locale)
            }
        }

        override fun getItemCount(): Int = locales.size
    }
}
