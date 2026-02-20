package com.inride.client.presentation.account.editaccount

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.media.MediaScannerConnection
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.inride.client.BuildConfig
import com.inride.client.HomeUtil
import com.inride.client.LocaleHelper
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.Utils.Utils
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.Signup.Gender
import com.inride.client.activity.Signup.GenderDropdownAdapter
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityEditAccountBinding
import com.inride.client.receiver.MyReceiver
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import com.squareup.picasso.Picasso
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
import java.util.Objects
import java.util.UUID

/**
 * MVVM + Hilt replacement for EditAccountActivity.
 * Old EditAccountActivity remains UNTOUCHED.
 */
@AndroidEntryPoint
class EditAccountActivityNew : BaseActivity() {

    private lateinit var binding: ActivityEditAccountBinding
    private val viewModel: EditAccountViewModel by viewModels()

    private var mReceiver: BroadcastReceiver? = null
    private var selectedGenderPosition = 0
    private var mPhotoFile: File? = null
    private var photoTakenUri: Uri? = null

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
        binding = ActivityEditAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mReceiver = MyReceiver(this)
        registerReceiver(mReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))

        setupToolbar()
        setupProfileImage()
        setupUserNameField()
        setupGenderSpinner()
        setupPhoneField()
        setupDoneButton()
        observeViewModel()
    }

    // ─────────────────────────────────────────────────────────────
    // UI SETUP
    // ─────────────────────────────────────────────────────────────

    private fun setupToolbar() {
        binding.toolBar.tvToolbarTitle.text = getString(R.string.edit_profile)
        binding.toolBar.rrBackView.setOnClickListener {
            Utils.hideKeyboard(this)
            onBackPressed()
        }
    }

    private fun setupProfileImage() {
        val userImage = Preferences.get(this, Preferences.USER_IMAGE)
        if (userImage.isNotEmpty()) {
            Picasso.get()
                .load(userImage)
                .error(R.drawable.ic_driver)
                .placeholder(R.drawable.ic_driver)
                .into(binding.imgViewProfileImage)
        }

        binding.imgViewProfileImage.setOnClickListener {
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
    }

    private fun setupUserNameField() {
        val userName = Preferences.get(this, Preferences.USER_NAME)

        binding.itUserName.setText(if (userName.isNotEmpty()) userName else "")

        binding.imgCross.setOnClickListener {
            binding.itUserName.setText("")
            binding.imgCross.visibility = View.GONE
        }

        binding.itUserName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.btnDone.visibility =
                    if (userName == s.toString()) View.GONE else View.VISIBLE
            }

            override fun afterTextChanged(s: Editable?) {
                if (s.toString().isEmpty()) {
                    binding.imgCross.visibility = View.GONE
                    binding.rrNameView.background =
                        ContextCompat.getDrawable(this@EditAccountActivityNew, R.drawable.bg_edittext_border_color_red)
                } else {
                    @Suppress("DEPRECATION")
                    binding.rrNameView.setBackgroundDrawable(
                        ContextCompat.getDrawable(this@EditAccountActivityNew, R.drawable.bg_edittext_border_color)
                    )
                    binding.imgCross.visibility = View.VISIBLE
                }
            }
        })

        binding.itUserName.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.imgCross.visibility = View.VISIBLE
                @Suppress("DEPRECATION")
                binding.rrNameView.setBackgroundDrawable(
                    ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
                )
                @Suppress("DEPRECATION")
                binding.rlGender.setBackgroundDrawable(
                    ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
                )
            } else {
                binding.imgCross.visibility = View.GONE
                @Suppress("DEPRECATION")
                binding.rrNameView.setBackgroundDrawable(
                    ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
                )
            }
        }
    }

    private fun setupGenderSpinner() {
        val genders = arrayListOf(
            Gender(0, getString(R.string.select_gender)),
            Gender(1, getString(R.string.male)),
            Gender(2, getString(R.string.female)),
            Gender(3, getString(R.string.prefer_not_say))
        )

        selectedGenderPosition = Preferences.getInt(this, Preferences.KEY_GENDER)
        val adapter = GenderDropdownAdapter(this, R.layout.simple_spinner, genders, selectedGenderPosition)
        binding.spinnerGender.adapter = adapter
        binding.spinnerGender.setSelection(selectedGenderPosition, true)
        adapter.notifyDataSetChanged()

        binding.spinnerGender.setOnTouchListener { _, _ ->
            binding.rlGender.background =
                ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color)
            false
        }

        binding.spinnerGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedGenderPosition = position
                binding.rlGender.background =
                    ContextCompat.getDrawable(this@EditAccountActivityNew, R.drawable.bg_edittext_border_color)
                binding.btnDone.visibility = View.VISIBLE
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupPhoneField() {
        binding.itMobile.setText(Preferences.get(this, Preferences.USER_PHONE))
    }

    private fun setupDoneButton() {
        binding.btnDone.setOnClickListener {
            if (binding.itUserName.text.toString().isEmpty()) {
                binding.rrNameView.background =
                    ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
            }
            if (binding.spinnerGender.selectedItemPosition == 0) {
                binding.rlGender.background =
                    ContextCompat.getDrawable(this, R.drawable.bg_edittext_border_color_red)
                return@setOnClickListener
            }
            callApiUpdateUserInfo()
        }
    }

    // ─────────────────────────────────────────────────────────────
    // OBSERVERS
    // ─────────────────────────────────────────────────────────────

    private fun observeViewModel() {
        // Update user info response
        viewModel.updateInfoState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoadingDone.visibility = View.VISIBLE
                    binding.btnDone.visibility = View.GONE
                }
                is BaseResult.Success -> {
                    binding.pdLoadingDone.visibility = View.GONE
                    binding.btnDone.visibility = View.VISIBLE
                    handleUpdateInfoResponse(result.data)
                }
                is BaseResult.Error -> {
                    binding.pdLoadingDone.visibility = View.GONE
                    binding.btnDone.visibility = View.VISIBLE
                    somethingWentWrongDialog()
                }
            }
        }

        // Upload profile image response
        viewModel.uploadImageState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    binding.pdLoading.visibility = View.VISIBLE
                }
                is BaseResult.Success -> {
                    binding.pdLoading.visibility = View.GONE
                    handleUploadImageResponse(result.data)
                }
                is BaseResult.Error -> {
                    binding.pdLoading.visibility = View.GONE
                    somethingWentWrongDialog()
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE USER INFO (mirrors old callApiUpdateUserInfo)
    // ─────────────────────────────────────────────────────────────

    private fun callApiUpdateUserInfo() {
        Utils.hideKeyboard(this)
        if (!MyApplication.getInstance().isOnline) return

        try {
            val params = HashMap<String, String>().apply {
                put("client_id", "EEBUOvQq7RRJBxJm")
                put("access_token", Preferences.get(this@EditAccountActivityNew, Preferences.ACCESS_TOKEN))
                put("operator_token", "249469694e7e17f335cf23e203dd64ba")
                put("user_name", binding.itUserName.text.toString().trim())
                put("gender", selectedGenderPosition.toString())
                HomeUtil().putDefaultParams(this)
            }
            viewModel.updateUserInfo(params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleUpdateInfoResponse(data: com.inride.client.Models.verifyOTP.VerifyOTPResponse?) {
        try {
            if (data == null) return

            when {
                data.flag == 200 -> {
                    Preferences.save(this, Preferences.USER_NAME, binding.itUserName.text.toString().trim())
                    Preferences.saveInt(this, Preferences.KEY_GENDER, selectedGenderPosition)
                    finish()
                }
                data.flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                data.flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                    com.inride.client.Utils.Utils.logoutUser(this, this)
                }
                data.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                    somethingWentWrongDialog()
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
        if (!MyApplication.getInstance().isOnline) return

        try {
            Utils.hideKeyboard(this)
            val accessToken = Preferences.get(this, Preferences.ACCESS_TOKEN)
            val locale = LocaleHelper.getLanguage(MyApplication.getInstance())
            val operatorToken = "249469694e7e17f335cf23e203dd64ba"

            val textPlain = "text/plain".toMediaType()
            val params = HashMap<String, RequestBody>().apply {
                put(Constants.KEY_CLIENT_ID, Constants.AUTOS_CLIENT_ID.toRequestBody(textPlain))
                put("access_token", accessToken.toRequestBody(textPlain))
                put("locale", locale.toRequestBody(textPlain))
                put("operator_token", operatorToken.toRequestBody(textPlain))
            }

            val imgBody = file.asRequestBody("image/*".toMediaType())
            val part = MultipartBody.Part.createFormData("updated_user_image", file.name, imgBody)

            viewModel.uploadProfileImage(params, part)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Exception", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleUploadImageResponse(data: com.inride.client.Models.LogouResponse?) {
        if (data == null) {
            somethingWentWrongDialog()
            return
        }

        val flag = data.flag
        when {
            flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
            flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() -> {
                com.inride.client.Utils.Utils.logoutUser(this, this)
            }
            flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal() -> {
                somethingWentWrongDialog()
            }
            else -> {
                Toast.makeText(this, "Profile pic has been updated", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CAMERA / GALLERY / CROP (mirrors old image picker logic)
    // ─────────────────────────────────────────────────────────────

    fun callCropCamera() {
        val options = arrayOf(
            getString(R.string.lbl_take_camera_picture),
            getString(R.string.lbl_choose_from_gallery)
        )
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.lbl_set_profile_photo))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> takePhoto()
                    1 -> {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_PICK,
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
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                result.data?.data?.let { uri -> cropImageIntent(uri) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun cropImageIntent(selectedImageUri: Uri) {
        val options = CropImageContractOptions(selectedImageUri, CropImageOptions())
        cropImage.launch(options)
    }

    private val cropImage = registerForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            try {
                val selectedImageUri = result.uriContent ?: return@registerForActivityResult
                val bitmap = BitmapFactory.decodeStream(
                    baseContext.contentResolver.openInputStream(selectedImageUri)
                )
                binding.imgViewProfileImage.setImageBitmap(bitmap)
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
    // TOUCH DISPATCH (mirrors old dispatchTouchEvent)
    // ─────────────────────────────────────────────────────────────

    @Suppress("DEPRECATION")
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        binding.rlGender.setBackgroundDrawable(
            ContextCompat.getDrawable(this, R.drawable.bg_menu_item_color_f7_r)
        )

        if (ev.action == MotionEvent.ACTION_DOWN) {
            val view = currentFocus
            if (view is EditText) {
                val r = Rect()
                view.getGlobalVisibleRect(r)
                val rawX = ev.rawX.toInt()
                val rawY = ev.rawY.toInt()
                if (!r.contains(rawX, rawY)) {
                    view.clearFocus()
                    val imm = getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(view.windowToken, 0)
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }
}
