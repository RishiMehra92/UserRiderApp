package com.inride.client.presentation.auth.account.editaccount

import android.Manifest
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.inride.client.BuildConfig
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.util.LocaleHelper
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.core.receiver.MyReceiver
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Calendar
import java.util.Locale
import java.util.Objects
import java.util.UUID
import com.inride.client.presentation.auth.account.editaccount.ui.EditAccountScreen
import com.inride.client.presentation.auth.account.editaccount.ui.EditAccountUiState
import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.domain.models.LogouResponse
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse

/**
 * MVVM + Hilt + Compose replacement for EditAccountActivity.
 * Old EditAccountActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class EditAccountActivity : BaseComposeActivity() {

    private val viewModel: EditAccountViewModel by viewModels()

    private var mReceiver: BroadcastReceiver? = null
    private var mPhotoFile: File? = null
    private var photoTakenUri: Uri? = null

    // ── Compose State ────────────────────────────────────────
    private var uiState by mutableStateOf(EditAccountUiState())

    companion object {
        var updateMenuBar = false
        private val PERMISSIONS_ARRAY = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }

    // ─────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mReceiver = MyReceiver(this)
        @Suppress("DEPRECATION")
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        initState()
        observeViewModel()

        setThemedContent {
                EditAccountScreen(
                    uiState = uiState,
                    onBackClick = {
                        Utils.hideKeyboard(this)
                        onBackPressedDispatcher.onBackPressed()
                    },
                    onNameChange = { newName ->
                        onNameChanged(newName)
                    },
                    onClearName = {
                        uiState = uiState.copy(
                            userName = "",
                            isNameError = true,
                            showDoneButton = true
                        )
                    },
                    onGenderSelected = { index ->
                        uiState = uiState.copy(
                            selectedGenderIndex = index,
                            isGenderError = false,
                            showDoneButton = true
                        )
                    },
                    onProfileImageClick = {
                        handleProfileImageClick()
                    },
                    onDoneClick = {
                        onDoneButtonClicked()
                    }
                )
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mReceiver != null) {
                unregisterReceiver(mReceiver)
            }
        } catch (_: Exception) {
        }
    }

    // ─────────────────────────────────────────────────────────────
    // STATE INITIALIZATION
    // ─────────────────────────────────────────────────────────────

    private fun initState() {
        val userName = Preferences.get(this, Preferences.USER_NAME) ?: ""
        val userPhone = Preferences.get(this, Preferences.USER_PHONE) ?: ""
        val userImage = Preferences.get(this, Preferences.USER_IMAGE) ?: ""
        val savedGender = Preferences.getInt(this, Preferences.KEY_GENDER)

        val genderOptions = listOf(
            getString(R.string.select_gender),
            getString(R.string.male),
            getString(R.string.female),
            getString(R.string.prefer_not_say)
        )

        uiState = EditAccountUiState(
            userName = userName,
            originalUserName = userName,
            selectedGenderIndex = savedGender,
            genderOptions = genderOptions,
            phoneNumber = userPhone,
            profileImageUrl = userImage,
            showDoneButton = false
        )
    }

    // ─────────────────────────────────────────────────────────────
    // NAME HANDLING
    // ─────────────────────────────────────────────────────────────

    private fun onNameChanged(newName: String) {
        val hasChanged = newName != uiState.originalUserName
        uiState = uiState.copy(
            userName = newName,
            isNameError = newName.isEmpty(),
            showDoneButton = hasChanged
        )
    }

    // ─────────────────────────────────────────────────────────────
    // DONE BUTTON / VALIDATION
    // ─────────────────────────────────────────────────────────────

    private fun onDoneButtonClicked() {
        if (uiState.userName.isEmpty()) {
            uiState = uiState.copy(isNameError = true)
            return
        }
        if (uiState.selectedGenderIndex == 0) {
            uiState = uiState.copy(isGenderError = true)
            return
        }
        callApiUpdateUserInfo()
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        // Update user info response
        viewModel.updateInfoState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isLoading = true, showDoneButton = false)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isLoading = false, showDoneButton = true)
                    handleUpdateInfoResponse(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isLoading = false, showDoneButton = true)
                    if (result.code == 401 || result.code == 101) {
                        Utils.logoutUser(this, this)
                    } else {
                        showSomethingWentWrongDialog()
                    }
                }
            }
        }

        // Upload profile image response
        viewModel.uploadImageState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    uiState = uiState.copy(isImageUploading = true)
                }
                is BaseResult.Success -> {
                    uiState = uiState.copy(isImageUploading = false)
                    handleUploadImageResponse(result.data)
                }
                is BaseResult.Error -> {
                    uiState = uiState.copy(isImageUploading = false)
                    if (result.code == 401 || result.code == 101) {
                        Utils.logoutUser(this, this)
                    } else {
                        Toast.makeText(
                            this,
                            getString(R.string.we_are_unable_to_process_your_request),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE USER INFO (mirrors old callApiUpdateUserInfo)
    // ─────────────────────────────────────────────────────────────

    private fun callApiUpdateUserInfo() {
        Utils.hideKeyboard(this)
        if (!MyApplication.getInstance().isOnline()) return

        try {
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@EditAccountActivity, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("user_name", uiState.userName.trim())
                put("gender", uiState.selectedGenderIndex.toString())
                HomeUtil().putDefaultParams(this)
            }
            viewModel.updateUserInfo(params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleUpdateInfoResponse(data: VerifyOTPResponse?) {
        try {
            if (data == null) return

            when {
                data.flag == 200 -> {
                    Preferences.save(this, Preferences.USER_NAME, uiState.userName.trim())
                    Preferences.saveInt(this, Preferences.KEY_GENDER, uiState.selectedGenderIndex)
                    finish()
                }
                data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    Utils.logoutUser(this, this)
                }
                data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    showSomethingWentWrongDialog()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // UPLOAD PROFILE IMAGE (mirrors old updateUserProfileImage)
    // ─────────────────────────────────────────────────────────────

    private fun uploadUserProfileImage(file: File) {
        if (!MyApplication.getInstance().isOnline()) return

        try {
            Utils.hideKeyboard(this)
            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val locale = LocaleHelper.getLanguage(MyApplication.getInstance())
            val operatorToken = "249469694e7e17f335cf23e203dd64ba"
            val lat = Preferences.get(this, Preferences.KEY_LATITUDE) ?: "0.0"
            val lon = Preferences.get(this, Preferences.KEY_LONGITUDE) ?: "0.0"

            val textPlain = "text/plain".toMediaType()
            val params = HashMap<String, RequestBody>().apply {
                put(Constants.KEY_CLIENT_ID, Constants.AUTOS_CLIENT_ID.toRequestBody(textPlain))
                put("access_token", accessToken.toRequestBody(textPlain))
                put("locale", (locale ?: "").toRequestBody(textPlain))
                put("operator_token", operatorToken.toRequestBody(textPlain))
                put("latitude", lat.toRequestBody(textPlain))
                put("longitude", lon.toRequestBody(textPlain))
            }

            val imgBody = file.asRequestBody("image/*".toMediaType())
            val part = MultipartBody.Part.createFormData("updated_user_image", file.name, imgBody)

            /* 
            // Previous dynamic URL logic
            val payoutBaseUrl = Preferences.get(this, Preferences.PAYOUT_BASE_URL)
            val finalBaseUrl = if (payoutBaseUrl.isNullOrEmpty()) Constants.BASE_URL else payoutBaseUrl
            val fullUrl = Constants.ensureTrailingSlash(finalBaseUrl) + "upload_image"
            viewModel.uploadProfileImage(fullUrl, params, part)
            */

            // Calling the previous style (fixed endpoint) as requested
            viewModel.uploadProfileImageOld(params, part)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Exception", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleUploadImageResponse(data: LogouResponse?) {
        if (data == null) {
            showSomethingWentWrongDialog()
            return
        }

        val flag = data.flag
        when {
            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                Utils.logoutUser(this, this)
            }
            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                showSomethingWentWrongDialog()
            }
            else -> {
                Toast.makeText(this, getString(R.string.profile_pic_updated), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CAMERA / GALLERY / CROP (mirrors old image picker logic)
    // ─────────────────────────────────────────────────────────────

    private fun handleProfileImageClick() {
        val currentApiVersion = Build.VERSION.SDK_INT
        if (currentApiVersion >= Build.VERSION_CODES.TIRAMISU) {
            val cameraPermission = arrayOf(Manifest.permission.CAMERA)
            if (Utils.hasPermissions(this, *cameraPermission)) {
                callCropCamera()
            } else {
                ActivityCompat.requestPermissions(this, cameraPermission, 1010)
            }
        } else {
            if (Utils.hasPermissions(this, *PERMISSIONS_ARRAY)) {
                callCropCamera()
            } else {
                ActivityCompat.requestPermissions(this, PERMISSIONS_ARRAY, 1010)
            }
        }
    }

    fun callCropCamera() {
        val options = arrayOf(
            getString(R.string.lbl_take_camera_picture),
            getString(R.string.lbl_choose_from_gallery)
        )
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.lbl_set_profile_photo))
            .setItems(options) { _dialog, which ->
                when (which) {
                    0 -> takePhoto()
                    1 -> {
                        val intent = Intent(
                            Intent.ACTION_PICK,
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                        )
                        startForResultFromGallery.launch(intent)
                    }
                }
            }
            .create()
            .show()
    }

    private fun takePhoto() {
        val uuid = UUID.randomUUID().toString()
        val outputDir = cacheDir
        try {
            mPhotoFile = File.createTempFile(uuid, ".jpg", outputDir)
        } catch (e: IOException) {
            e.printStackTrace()
            return
        }
        try {
            photoTakenUri = FileProvider.getUriForFile(
                Objects.requireNonNull(applicationContext),
                BuildConfig.APPLICATION_ID + ".provider",
                mPhotoFile!!
            )
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
            return
        }
        takeAPhoto.launch(photoTakenUri)
    }

    private val takeAPhoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { result ->
        if (!result) return@registerForActivityResult
        photoTakenUri?.let { cropImageIntent(it) }
    }

    private val startForResultFromGallery = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            try {
                result.data?.data?.let { uri -> cropImageIntent(uri) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun cropImageIntent(selectedImageUri: Uri) {
        val options = CropImageContractOptions(
            selectedImageUri,
            CropImageOptions().apply {
                cropShape = CropImageView.CropShape.OVAL
                fixAspectRatio = true
            }
        )
        cropImage.launch(options)
    }

    private val cropImage = registerForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            try {
                val selectedImageUri = result.uriContent ?: return@registerForActivityResult
                val bitmap = BitmapFactory.decodeStream(
                    baseContext.contentResolver.openInputStream(selectedImageUri)
                )
                // Update compose state with the new bitmap
                uiState = uiState.copy(profileImageBitmap = bitmap)
                saveImage(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // IMAGE SAVE HELPER (mirrors old saveImage)
    // ─────────────────────────────────────────────────────────────

    private fun saveImage(bitmap: Bitmap): String {
        val bytes = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 30, bytes)
        val dirPath: String = getExternalFilesDir(null)?.absolutePath ?: return ""
        val wallpaperDirectory = File(dirPath)

        if (!wallpaperDirectory.exists()) {
            wallpaperDirectory.mkdirs()
        }

        return try {
            val fileName = "${Calendar.getInstance().timeInMillis}.jpg"
            val file = File(wallpaperDirectory, fileName)
            file.createNewFile()
            val fo = FileOutputStream(file)
            fo.write(bytes.toByteArray())
            fo.flush()
            MediaScannerConnection.scanFile(
                this, arrayOf(file.path), arrayOf("image/jpeg"), null
            )
            fo.close()
            uploadUserProfileImage(file)
            file.absolutePath
        } catch (e: IOException) {
            e.printStackTrace()
            ""
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PERMISSION RESULT
    // ─────────────────────────────────────────────────────────────

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1010) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                callCropCamera()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DIALOGS
    // ─────────────────────────────────────────────────────────────

    private fun showSomethingWentWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.something_went_wrong))
            .setMessage(getString(R.string.please_check_your_internet_connection_and_try_again))
            .setPositiveButton("Close") { dialog, _which -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    // ─────────────────────────────────────────────────────────────
    // LANGUAGE (replaces BaseActivity.ChangeLang())
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    private fun ChangeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: return
        val myLocale = Locale(lang)
        val res = resources
        val conf: Configuration = res.configuration
        conf.setLocale(myLocale)
        res.updateConfiguration(conf, res.displayMetrics)
    }
}
