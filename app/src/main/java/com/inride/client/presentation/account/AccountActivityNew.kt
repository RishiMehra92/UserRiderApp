package com.inride.client.presentation.account

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.inride.client.presentation.account.changelanguage.ChangeLanguageActivityNew
import com.inride.client.presentation.account.editaccount.EditAccountActivityNew
import com.inride.client.presentation.savedlocation.SavedLocationActivityNew
import com.inride.client.HomeUtil
import com.inride.client.Models.hometab.List
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.activity.AddSavedPlaceActivity
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.SessionExpiredActivity
import com.inride.client.activity.SplashScreenActivity
import com.inride.client.adapters.AddedPlaceAdapter
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityAccountBinding
import com.inride.client.presentation.auth.verifyemail.VerifyEmailActivityNew
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint

/**
 * NEW Kotlin version of AccountActivity (MVVM + Hilt migration).
 * Replaces the old AccountActivity for migrated flow.
 * Old AccountActivity.java is NOT modified or deleted.
 *
 * Flow: HomeActivity → AccountActivityNew
 */
@AndroidEntryPoint
class AccountActivityNew : BaseActivity() {

    private val viewModel: AccountViewModel by viewModels()
    private lateinit var binding: ActivityAccountBinding

    companion object {
        private const val TAG = "AccountNew"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setupClickListeners()
        observeLogoutState()
        observeDeleteAccountState()
        observeProfileState()
    }

    override fun onResume() {
        super.onResume()
        reloadProfile()
        setLocalList()
    }

    // ─────────────────────────────────────────────────────────────
    // VIEW INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initViews() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.title_my_profile)
        binding.toolBar.imgEdit.visibility = View.VISIBLE

        binding.recyclerSavedPlace.layoutManager = LinearLayoutManager(this)
        binding.txtTextUserMobile.text = Preferences.get(this, Preferences.USER_PHONE)

        setProfileData()
    }

    // ─────────────────────────────────────────────────────────────
    // CLICK LISTENERS
    // ─────────────────────────────────────────────────────────────

    private fun setupClickListeners() {
        binding.toolBar.rrBackView.setOnClickListener { finish() }

        binding.llChangeLangugae.setOnClickListener {
            startActivity(Intent(this, ChangeLanguageActivityNew::class.java))
        }

        binding.buttonVerify.setOnClickListener {
            startActivity(Intent(this, VerifyEmailActivityNew::class.java))
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        }

        binding.llAddFavoriteLocation.setOnClickListener {
            startActivity(Intent(this, AddSavedPlaceActivity::class.java))
        }

        binding.tvViewAll.setOnClickListener {
            startActivity(Intent(this, SavedLocationActivityNew::class.java))
        }

        binding.toolBar.imgEdit.setOnClickListener {
            startActivity(Intent(this, EditAccountActivityNew::class.java))
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        }

        binding.rrProEdit.setOnClickListener {
            startActivity(Intent(this, EditAccountActivityNew::class.java))
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        }

        binding.rrEmailView.setOnClickListener {
            startActivity(Intent(this, VerifyEmailActivityNew::class.java))
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        }

        binding.rrLogout.setOnClickListener { showLogoutDialog() }
        binding.rrDelete.setOnClickListener { showDeleteAccountDialog() }
    }

    // ─────────────────────────────────────────────────────────────
    // PROFILE DATA (mirrors old setProfileData)
    // ─────────────────────────────────────────────────────────────

    private fun setProfileData() {
        val emailVerifyStr = Preferences.get(this, Preferences.EmailVerify) ?: ""
        if (emailVerifyStr.isNotEmpty()) {
            val emailVerifyStatus = try {
                emailVerifyStr.toInt()
            } catch (e: Exception) {
                0
            }

            if (emailVerifyStatus == 1) {
                binding.buttonVerify.visibility = View.GONE
                binding.imgVerified.visibility = View.VISIBLE
            } else {
                binding.buttonVerify.visibility = View.VISIBLE
                binding.imgVerified.visibility = View.GONE
            }

            val userName = Preferences.get(this, Preferences.USER_NAME) ?: ""
            val userEmail = Preferences.get(this, Preferences.USER_EMAIL) ?: ""

            if (userEmail.isNotEmpty()) {
                binding.etTextEmail.text = userEmail
            }
            if (userName.isNotEmpty()) {
                binding.txtTextUserName.visibility = View.VISIBLE
                binding.txtTextUserName.text = userName
            } else {
                binding.txtTextUserName.visibility = View.GONE
            }
        } else {
            binding.buttonVerify.visibility = View.VISIBLE
            binding.imgVerified.visibility = View.GONE
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SAVED LOCATIONS (mirrors old setLocalList)
    // ─────────────────────────────────────────────────────────────

    private fun setLocalList() {
        val savedLocalList: kotlin.collections.List<List> = Utils.getSavedAddres(this) ?: emptyList()

        if (savedLocalList.isNotEmpty()) {
            binding.tvViewAll.visibility = if (savedLocalList.size > 2) View.VISIBLE else View.GONE
            binding.llAddFavoriteLocation.visibility = View.GONE
            binding.recyclerSavedPlace.visibility = View.VISIBLE

            val savedPlaceAdapter = AddedPlaceAdapter(this, savedLocalList)
            binding.recyclerSavedPlace.adapter = savedPlaceAdapter
        } else {
            binding.tvViewAll.visibility = View.GONE
            binding.llAddFavoriteLocation.visibility = View.VISIBLE
            binding.recyclerSavedPlace.visibility = View.GONE
        }
    }

    // ─────────────────────────────────────────────────────────────
    // LOGOUT (mirrors old dialoLogout + logoutAsync)
    // ─────────────────────────────────────────────────────────────

    private fun showLogoutDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_logout)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<TextView>(R.id.brnCancel).setOnClickListener {
            dialog.dismiss()
            callLogout()
        }

        dialog.show()
    }

    private fun callLogout() {
        if (!MyApplication.getInstance().isOnline) return

        binding.pdLoading.visibility = View.VISIBLE
        Utils.hideKeyboard(this)

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", accessToken)
            put("is_access_token_new", "1")
            put("latitude", Preferences.get(this@AccountActivityNew, Preferences.KEY_LATITUDE) ?: "")
            put("longitude", Preferences.get(this@AccountActivityNew, Preferences.KEY_LONGITUDE) ?: "")
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
        }
        HomeUtil().putDefaultParams(params)

        viewModel.logoutUser(params)
    }

    private fun observeLogoutState() {
        viewModel.logoutState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Logging out...")
                }

                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    val response = result.data

                    when {
                        response.flag == ApiResponseFlags.AUTH_LOGOUT_FAILURE.getOrdinal() -> {
                            Toast.makeText(this, "error", Toast.LENGTH_SHORT).show()
                            Preferences.clearPreference(this)
                            startActivity(Intent(this, SplashScreenActivity::class.java))
                            finishAffinity()
                        }

                        response.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        response.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                            Utils.logoutUser(this, this)
                        }

                        response.flag == ApiResponseFlags.AUTH_LOGOUT_SUCCESSFUL.getOrdinal() -> {
                            Preferences.clearPreference(this)
                            startActivity(Intent(this, SplashScreenActivity::class.java))
                            finishAffinity()
                        }

                        response.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                            somethingWentWrongDialog()
                        }
                    }
                }

                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DELETE ACCOUNT (mirrors old dialogDeleteAccount + DeleteUserAccount)
    // ─────────────────────────────────────────────────────────────

    private fun showDeleteAccountDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_user_account_delete)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            dialog.dismiss()
        }

        dialog.findViewById<TextView>(R.id.brnCancel).setOnClickListener {
            dialog.dismiss()
            callDeleteAccount()
        }

        dialog.show()
    }

    private fun callDeleteAccount() {
        if (!MyApplication.getInstance().isOnline) return

        binding.pdLoading.visibility = View.VISIBLE

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val params = HashMap<String, String>().apply {
            put("access_token", accessToken)
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("latitude", Preferences.get(this@AccountActivityNew, Preferences.KEY_LATITUDE) ?: "")
            put("longitude", Preferences.get(this@AccountActivityNew, Preferences.KEY_LONGITUDE) ?: "")
        }
        HomeUtil().putDefaultParams(params)

        viewModel.deleteAccount(params)
    }

    private fun observeDeleteAccountState() {
        viewModel.deleteAccountState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    Log.d(TAG, "Deleting account...")
                }

                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    val response = result.data

                    when {
                        response.flag == ApiResponseFlags.ACTION_FAILED.getOrdinal() -> {
                            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
                        }

                        response.flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal() -> {
                            Preferences.clearPreference(this)
                            startActivity(Intent(this, SplashScreenActivity::class.java))
                            finishAffinity()
                        }

                        else -> {
                            Toast.makeText(
                                this,
                                getString(R.string.we_are_unable_to_process_your_request),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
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
    // RELOAD PROFILE (mirrors old reloadProfileAPI)
    // ─────────────────────────────────────────────────────────────

    private fun reloadProfile() {
        if (!MyApplication.getInstance().isOnline) return

        val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN) ?: ""
        val params = HashMap<String, String>().apply {
            put(Constants.KEY_CLIENT_ID, "EEBUOvQq7RRJBxJm")
            put(Constants.KEY_ACCESS_TOKEN, accessToken)
            put("is_access_token_new", "1")
        }
        HomeUtil().putDefaultParams(params)

        viewModel.reloadProfile(params)
    }

    private fun observeProfileState() {
        viewModel.profileState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {}

                is BaseResult.Success -> {
                    handleProfileResponse(result.data)
                }

                is BaseResult.Error -> {
                    if (!isDialodShow) {
                        somethingWentWrongDialog()
                    }
                }
            }
        }
    }

    private fun handleProfileResponse(profile: com.inride.client.Account.ProfileModel) {
        try {
            when {
                profile.flag == ApiResponseFlags.PROFILE_INFORMATION.getOrdinal() -> {
                    val userName = profile.userName ?: ""
                    val email = profile.userEmail ?: ""
                    val phoneNo = profile.phoneNo ?: ""
                    val emailVerificationStatus = profile.emailVerificationStatus ?: 0
                    val userImage = profile.userImage ?: ""

                    if (userImage.isNotEmpty()) {
                        Picasso.get()
                            .load(userImage)
                            .error(R.drawable.ic_driver)
                            .placeholder(R.drawable.ic_driver)
                            .into(binding.navImageProfile)
                    } else {
                        binding.navImageProfile.setImageDrawable(
                            ContextCompat.getDrawable(this, R.drawable.ic_driver)
                        )
                    }

                    Preferences.save(this, Preferences.USER_IMAGE, userImage)
                    Preferences.save(this, Preferences.USER_NAME, userName)
                    Preferences.save(this, Preferences.USER_EMAIL, email)
                    Preferences.save(this, Preferences.USER_PHONE, phoneNo)
                    Preferences.save(this, Preferences.EmailVerify, emailVerificationStatus.toString())

                    setProfileData()
                }

                profile.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                profile.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    Utils.logoutUser(this, this)
                }

                profile.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    if (!isDialodShow) {
                        somethingWentWrongDialog()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (!isDialodShow) {
                somethingWentWrongDialog()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SESSION EXPIRED LOGOUT (mirrors old logoutUser method)
    // ─────────────────────────────────────────────────────────────

    fun logoutUser() {
        try {
            Preferences.clearPreference(this)
            runOnUiThread {
                val intent = Intent(this, SessionExpiredActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
                overridePendingTransition(R.anim.left_in, R.anim.left_out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
