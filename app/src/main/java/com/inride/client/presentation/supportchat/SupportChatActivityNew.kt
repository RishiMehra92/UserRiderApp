package com.inride.client.presentation.supportchat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaRecorder
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.google.gson.JsonObject
import com.inride.client.BuildConfig
import com.inride.client.HomeUtil
import com.inride.client.Models.chatscreen.SupportChatListModel
import com.inride.client.R
import com.inride.client.Utils.MyApplication
import com.inride.client.activity.BaseActivity
import com.inride.client.activity.HomeActivity
import com.inride.client.adapters.SupportChatAdapter
import com.inride.client.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.databinding.ActivityChatSupportBinding
import com.inride.client.socketcode.CustomerSupportArrivedSocket
import com.inride.client.socketcode.SocketConstant
import com.inride.client.socketcode.SocketRequestManager
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Calendar
import java.util.UUID

/**
 * NEW Kotlin version of SupportChatActivity (MVVM + Hilt migration).
 * Replaces the old SupportChatActivity for migrated flow.
 * Old SupportChatActivity.java is NOT modified or deleted.
 */
@AndroidEntryPoint
class SupportChatActivityNew : BaseActivity(),
    SocketRequestManager.EmitSuccessCallback_ReceiveSupportMessage {

    private lateinit var binding: ActivityChatSupportBinding
    private val viewModel: SupportChatViewModel by viewModels()

    private var supportChatAdapter: SupportChatAdapter? = null
    private var mMessageList: MutableList<SupportChatListModel> = mutableListOf()

    private var engagementID: String = ""
    private var issueHeading: String = ""
    private var date: String = ""
    private var supportId: Int = 0
    private var ticketStatus: Int = -1

    // Camera / Gallery
    private var mPhotoFile: File? = null
    private var photoTakenUri: Uri? = null

    // Audio recording
    private var mRecorder: MediaRecorder? = null
    private var outPath: String? = null
    private var isRecording = false

    // Recording timer
    private val timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    private var startTime = 0L

    // Button padding cache
    private var padLeft = 0
    private var padTop = 0
    private var padRight = 0
    private var padBottom = 0

    companion object {
        private const val TAG = "SupportChatNew"
        private const val PERMISSION_REQUEST_CODE = 1010
        private val CAMERA_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
        private val LEGACY_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatSupportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        extractIntentData()
        initViews()
        setupClickListeners()
        setupTextWatcher()
        setupRecordingTouch()
        setupSocketCallbacks()
        observeViewModel()

        getChatHistory()

        binding.etMessage.requestFocus()
        com.inride.client.common.Utils.showKeyboard(this, binding.etMessage)
    }

    private fun extractIntentData() {
        issueHeading = intent.getStringExtra("Issue").orEmpty()
        date = intent.getStringExtra("date").orEmpty()
        supportId = intent.getIntExtra("support_id", 0)
        ticketStatus = intent.getIntExtra("ticket_status", -1)
        engagementID = intent.getStringExtra("engagementID").orEmpty()
    }

    private fun initViews() {
        binding.tvTitle.text = "${getString(R.string.team_inride)} #$engagementID"
        binding.relBottomFixMessage.visibility = View.GONE

        padLeft = binding.imgRecording.paddingLeft
        padTop = binding.imgRecording.paddingTop
        padRight = binding.imgRecording.paddingRight
        padBottom = binding.imgRecording.paddingBottom

        // RecyclerView
        binding.recyclerChatList.setHasFixedSize(true)
        val manager = LinearLayoutManager(applicationContext).apply { reverseLayout = true }
        binding.recyclerChatList.layoutManager = manager

        blink(binding.imgRedDot)

        if (ticketStatus == 1) {
            binding.rrEditview.visibility = View.GONE
        } else {
            binding.rrEditview.visibility = View.VISIBLE
        }

        // Initial message for new ticket
        if (ticketStatus == -1) {
            supportChatAdapter = SupportChatAdapter(this, mMessageList)
            binding.recyclerChatList.adapter = supportChatAdapter

            val params = hashMapOf(
                "sender_id" to Preferences.get(this, Preferences.KEY_USER_ID),
                "receiver_id" to "1",
                "message" to issueHeading,
                "engagement_id" to engagementID,
                "sender_type" to "2",
                "receiver_type" to "1",
                "message_type" to "1",
                "option_id" to "$supportId",
                "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
            )

            Log.i(TAG, "InitialMessage param=${JSONObject(params as Map<*, *>)}")

            MyApplication.REF_SMART_APPLICATION.socketRequestManager
                .emitSocketEvent_SendSupportMessage(
                    SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, JSONObject(params as Map<*, *>), 11
                )

            val initialMsg = SupportChatListModel().apply {
                message = issueHeading
                senderId = Preferences.get(this@SupportChatActivityNew, Preferences.KEY_USER_ID).toIntOrNull() ?: 0
                messageType = 1
                senderType = 2
            }
            mMessageList.add(0, initialMsg)
            supportChatAdapter?.addAll(mMessageList)
            scrollToBottom()

            submitFeedback()
        }
    }

    private fun setupClickListeners() {
        binding.rrBack.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }

        binding.imgSend.setOnClickListener { onSendClicked() }

        binding.imgAttachement.setOnClickListener { onAttachmentClicked() }

        binding.imgDelete.setOnClickListener {
            binding.llRecroding.visibility = View.GONE
            binding.etMessage.visibility = View.VISIBLE
            binding.imgSend.visibility = View.GONE
            binding.imgRecording.visibility = View.VISIBLE
            stopRecording()
        }
    }

    private fun onSendClicked() {
        if (binding.llRecroding.visibility == View.VISIBLE) {
            val path = outPath
            if (path != null) {
                sendFileToS3(File(path), "Audio")
                binding.llRecroding.visibility = View.GONE
                binding.etMessage.visibility = View.VISIBLE
                binding.imgSend.visibility = View.GONE
                binding.imgRecording.visibility = View.VISIBLE
            } else {
                Toast.makeText(this, "Something went wrong. Please record again", Toast.LENGTH_SHORT).show()
            }
        } else {
            val msg = binding.etMessage.text.toString().trim()
            if (msg.isNotEmpty()) {
                val params = hashMapOf(
                    "message" to msg,
                    "engagement_id" to engagementID,
                    "sender_id" to Preferences.get(this, Preferences.KEY_USER_ID),
                    "receiver_id" to "1",
                    "sender_type" to "2",
                    "receiver_type" to "1",
                    "message_type" to "1",
                    "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
                )

                Log.i(TAG, "SendMessage param=${JSONObject(params as Map<*, *>)}")

                MyApplication.REF_SMART_APPLICATION.socketRequestManager
                    .emitSocketEvent_SendSupportMessage(
                        SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, JSONObject(params as Map<*, *>), 11
                    )

                val chatMsg = SupportChatListModel().apply {
                    message = msg
                    senderId = Preferences.get(this@SupportChatActivityNew, Preferences.KEY_USER_ID).toIntOrNull() ?: 0
                    messageType = 1
                    senderType = 2
                }
                mMessageList.add(0, chatMsg)
                supportChatAdapter?.addAll(mMessageList)
                scrollToBottom()
                binding.etMessage.setText("")
            }
        }
    }

    private fun onAttachmentClicked() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            CAMERA_PERMISSIONS
        } else {
            LEGACY_PERMISSIONS
        }

        if (com.inride.client.Utils.Utils.hasPermissions(this, *perms)) {
            callCropCamera()
        } else {
            Toast.makeText(this, getString(R.string.grant_permission), Toast.LENGTH_SHORT).show()
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            startActivity(intent)
        }
    }

    private fun setupTextWatcher() {
        binding.etMessage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if ((s?.length ?: 0) > 0) {
                    binding.imgRecording.visibility = View.GONE
                    binding.imgSend.visibility = View.VISIBLE
                } else {
                    binding.imgRecording.visibility = View.VISIBLE
                    binding.imgSend.visibility = View.GONE
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    @Suppress("ClickableViewAccessibility")
    private fun setupRecordingTouch() {
        binding.imgRecording.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (!checkRecordPermission()) {
                        requestRecordPermission()
                    } else {
                        binding.imgRecording.setPadding(0, 0, 0, 0)
                        binding.llRecordingDot.visibility = View.VISIBLE
                        binding.imgDelete.visibility = View.GONE
                        binding.llRecroding.visibility = View.VISIBLE
                        binding.etMessage.visibility = View.GONE
                        binding.imgRecording.setImageResource(R.drawable.red_mic)
                        startRecording()
                        animateButton(binding.imgRecording, 0.96f)

                        startTime = System.currentTimeMillis()
                        timerRunnable = object : Runnable {
                            override fun run() {
                                val millis = System.currentTimeMillis() - startTime
                                val seconds = (millis / 1000).toInt()
                                val mins = seconds / 60
                                val secs = seconds % 60
                                binding.tvTimer.text = String.format("%02d:%02d", mins, secs)
                                timerHandler.postDelayed(this, 1000)
                            }
                        }
                        timerHandler.post(timerRunnable!!)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!checkRecordPermission()) {
                        requestRecordPermission()
                    } else {
                        binding.imgRecording.setPadding(padLeft, padTop, padRight, padBottom)
                        binding.llRecordingDot.visibility = View.GONE
                        binding.imgDelete.visibility = View.VISIBLE
                        binding.imgRecording.setImageResource(R.drawable.mic_blue)
                        binding.imgRecording.visibility = View.GONE
                        binding.imgSend.visibility = View.VISIBLE
                        stopRecording()
                        animateButton(binding.imgRecording, 1.0f)
                        timerRunnable?.let { timerHandler.removeCallbacks(it) }
                    }
                    true
                }
                else -> false
            }
        }
    }

    // ─────────────────── ViewModel Observers ───────────────────

    private fun observeViewModel() {
        viewModel.supportTicketState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* no-op */ }
                is BaseResult.Success -> {
                    Log.i(TAG, "Support ticket generated: ${result.data}")
                    Handler(Looper.getMainLooper()).postDelayed({ getChatHistory() }, 1000)
                }
                is BaseResult.Error -> {
                    Log.e(TAG, "Support ticket error: ${result.message}")
                    if (!isDialodShow) somethingWentWrongDialog()
                }
            }
        }

        viewModel.chatHistoryState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* no-op */ }
                is BaseResult.Success -> {
                    val body = result.data
                    if (body.flag != null && body.flag == 200) {
                        mMessageList = body.data.chatHistory
                        if (supportChatAdapter != null) {
                            supportChatAdapter!!.addAll(mMessageList)
                        } else {
                            supportChatAdapter = SupportChatAdapter(this, mMessageList)
                            binding.recyclerChatList.adapter = supportChatAdapter
                        }
                        scrollToBottom()
                    }
                }
                is BaseResult.Error -> {
                    Log.e(TAG, "Chat history error: ${result.message}")
                    if (!isDialodShow) somethingWentWrongDialog()
                }
            }
        }

        viewModel.uploadState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* no-op */ }
                is BaseResult.Success -> handleUploadSuccess(result.data)
                is BaseResult.Error -> {
                    Log.e(TAG, "Upload error: ${result.message}")
                    Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ─────────────────── API Call Methods (via ViewModel) ───────────────────

    private fun submitFeedback() {
        if (!MyApplication.getInstance().isOnline) return
        val params = hashMapOf(
            "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN),
            "support_feedback_text" to issueHeading,
            "issue_title" to issueHeading,
            "support_id" to "$supportId",
            "engagement_id" to engagementID,
            "ride_date" to date
        )
        HomeUtil().putDefaultParams(params)
        viewModel.generateSupportTicket(params)
    }

    private fun getChatHistory() {
        if (!MyApplication.getInstance().isOnline) return
        val url = "${SocketConstant.SERVER_URL_REQUEST}/v8/customer/rides/get-ride-chat"
        val params = hashMapOf(
            "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN),
            "engagement_id" to engagementID,
            "page" to "1",
            "record_par_page" to "20"
        )
        HomeUtil().putDefaultParams(params)
        viewModel.getRideChat(url, params)
    }

    private fun sendFileToS3(file: File, type: String) {
        try {
            val imgBody = file.asRequestBody("audio/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, imgBody)
            val params = HashMap<String, RequestBody>()
            val url = "${Preferences.get(this, Preferences.PAYOUT_BASE_URL)}audio/upload_img_to_s3"
            viewModel.uploadVoiceNote(url, params, part)

            // Store type for use in observer
            uploadFileType = type
        } catch (e: Exception) {
            Log.e(TAG, "sendFileToS3 error", e)
        }
    }

    private var uploadFileType: String = ""

    private fun handleUploadSuccess(response: JsonObject) {
        try {
            val jObj = JSONObject(response.toString())
            if (jObj.getInt("status") == 143) {
                val fileUrl = jObj.getString("url")
                ticketStatus = 0

                val msgType = if (uploadFileType.equals("Image", ignoreCase = true)) 2 else 3
                val chatMsg = SupportChatListModel().apply {
                    message = fileUrl
                    senderId = Preferences.get(this@SupportChatActivityNew, Preferences.KEY_USER_ID).toIntOrNull() ?: 0
                    createdAt = "now"
                    messageType = msgType
                    senderType = 2
                }
                mMessageList.add(0, chatMsg)
                supportChatAdapter?.addAll(mMessageList)
                scrollToBottom()

                // Emit via socket
                val chatDetails = JSONObject().apply {
                    put("length", binding.tvTimer.text.toString())
                    put("label", getString(R.string.voice_message_sent))
                }

                val params = hashMapOf(
                    "sender_id" to Preferences.get(this, Preferences.KEY_USER_ID),
                    "receiver_id" to "1",
                    "message" to fileUrl,
                    "engagement_id" to engagementID,
                    "sender_type" to "2",
                    "receiver_type" to "1",
                    "message_type" to "$msgType",
                    "chat_details" to chatDetails.toString(),
                    "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
                )

                MyApplication.REF_SMART_APPLICATION.socketRequestManager
                    .emitSocketEvent_SendSupportMessage(
                        SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, JSONObject(params as Map<*, *>), 11
                    )
            } else {
                Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "handleUploadSuccess error", e)
            Toast.makeText(this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
        }
    }

    // ─────────────────── Socket Callbacks ───────────────────

    private fun setupSocketCallbacks() {
        MyApplication.REF_SMART_APPLICATION.socketRequestManager
            .setEmitSuccessCallback_SendSupportMessage { jsonObject ->
                Log.w(TAG, "SendSupportMessage callback: $jsonObject")
            }

        MyApplication.REF_SMART_APPLICATION.socketRequestManager
            .setEmitSuccessCallback_ReceiveSupportMessage { jsonArray ->
                Log.w(TAG, "ReceiveSupportMessage callback: $jsonArray")
                try {
                    if (jsonArray != null && jsonArray.length() > 0) {
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(i)
                            val chatMsg = SupportChatListModel().apply {
                                message = obj.getString("message")
                                senderId = obj.getInt("sender_id")
                                createdAt = obj.getString("created_at")
                                messageType = obj.getInt("message_type")
                                senderType = obj.getInt("sender_type")
                                id = obj.getInt("id")
                            }
                            mMessageList.add(chatMsg)
                        }
                        supportChatAdapter?.notifyDataSetChanged()
                        scrollToBottom()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "ReceiveSupportMessage parse error", e)
                }
            }
    }

    // ─────────────────── EventBus ───────────────────

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CustomerSupportArrivedSocket) {
        Log.e(TAG, "CustomerSupportArrivedSocket: $event")
        if (engagementID.equals(event.data.engagement_id, ignoreCase = true)) {
            if (event.data.senderType.equals("3", ignoreCase = true)) {
                ticketStatus = 0
            }
            val chatMsg = SupportChatListModel().apply {
                message = event.data.message
                senderId = 1
                createdAt = event.data.created_at
                messageType = event.data.messageType
                senderType = 1
            }
            mMessageList.add(0, chatMsg)
            supportChatAdapter?.addAll(mMessageList)
            scrollToBottom()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(data: Map<*, *>) {
        Log.e(TAG, "Map event: $data")
        if (data == null) return
        val message = data["message"]?.toString() ?: return
        try {
            val jsonObj = JSONObject(message)
            if (jsonObj.getString("engagement_id").equals(engagementID, ignoreCase = true)) {
                val chatMsg = SupportChatListModel().apply {
                    this.message = jsonObj.getString("message")
                    senderId = jsonObj.getInt("sender_id")
                    senderType = jsonObj.getInt("sender_type")
                    messageType = jsonObj.getInt("message_type")
                    createdAt = jsonObj.getString("created_at")
                }
                mMessageList.add(0, chatMsg)
                supportChatAdapter?.addAll(mMessageList)
                scrollToBottom()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Map event parse error", e)
        }
    }

    override fun onEmitSuccessCallback_ReceiveSupportMessage(jsonArray: org.json.JSONArray?) {
        // No-op — handled via socket callback in setupSocketCallbacks
    }

    // ─────────────────── Camera / Gallery ───────────────────

    private fun callCropCamera() {
        val options = arrayOf(getString(R.string.lbl_take_camera_picture), getString(R.string.lbl_choose_from_gallery))
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.lbl_set_profile_photo))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> takePhoto()
                    1 -> {
                        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                        galleryLauncher.launch(intent)
                    }
                }
            }
            .create()
            .show()
    }

    private fun takePhoto() {
        val uuid = UUID.randomUUID().toString()
        try {
            mPhotoFile = File.createTempFile(uuid, ".jpg", cacheDir)
        } catch (e: IOException) {
            Log.e(TAG, "takePhoto temp file error", e)
            return
        }
        try {
            photoTakenUri = FileProvider.getUriForFile(
                applicationContext, "${BuildConfig.APPLICATION_ID}.provider", mPhotoFile!!
            )
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "takePhoto uri error", e)
            return
        }
        cameraLauncher.launch(photoTakenUri)
    }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) photoTakenUri?.let { cropImageIntent(it) }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { cropImageIntent(it) }
        }
    }

    private fun cropImageIntent(uri: Uri) {
        val options = CropImageContractOptions(uri, CropImageOptions())
        cropImageLauncher.launch(options)
    }

    private val cropImageLauncher = registerForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            try {
                val selectedUri = result.uriContent ?: return@registerForActivityResult
                val bitmap = BitmapFactory.decodeStream(contentResolver.openInputStream(selectedUri))
                binding.imgProfilee.setImageBitmap(bitmap)
                saveImage(bitmap)
            } catch (e: Exception) {
                Log.e(TAG, "cropImage error", e)
            }
        }
    }

    private fun saveImage(bitmap: android.graphics.Bitmap): String {
        val bytes = ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 30, bytes)
        val dir = File(getExternalFilesDir(null)?.absolutePath.orEmpty())
        if (!dir.exists()) dir.mkdirs()

        return try {
            val file = File(dir, "${Calendar.getInstance().timeInMillis}.jpg")
            file.createNewFile()
            val fos = FileOutputStream(file)
            fos.write(bytes.toByteArray())
            MediaScannerConnection.scanFile(this, arrayOf(file.path), arrayOf("image/jpeg"), null)
            fos.close()
            sendFileToS3(file, "Image")
            file.absolutePath
        } catch (e: IOException) {
            Log.e(TAG, "saveImage error", e)
            ""
        }
    }

    // ─────────────────── Audio Recording ───────────────────

    private fun startRecording() {
        mRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            outPath = makeRingtoneFilename()
            setOutputFile(outPath)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(128000)
            setAudioSamplingRate(44100)
        }
        try {
            mRecorder?.prepare()
            isRecording = true
            mRecorder?.start()
        } catch (e: IOException) {
            Log.e(TAG, "startRecording prepare() failed", e)
        }
    }

    private fun stopRecording() {
        if (mRecorder != null && isRecording) {
            try {
                mRecorder?.stop()
            } catch (e: RuntimeException) {
                Log.e(TAG, "stopRecording error", e)
            } finally {
                mRecorder?.release()
                mRecorder = null
                isRecording = false
            }
        }
    }

    private fun makeRingtoneFilename(): String {
        val parentDir = "${cacheDir.path}/media/audio/music"
        val parentDirFile = File(parentDir)
        parentDirFile.mkdirs()
        val dir = if (parentDirFile.isDirectory) parentDir else cacheDir.path
        return "$dir/${System.currentTimeMillis()}Record.mp4"
    }

    // ─────────────────── Permissions ───────────────────

    private fun checkRecordPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
    }

    private fun requestRecordPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), PERMISSION_REQUEST_CODE)
        }
    }

    // ─────────────────── UI Utilities ───────────────────

    private fun scrollToBottom() {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.recyclerChatList.smoothScrollToPosition(0)
        }, 500)
    }

    private fun animateButton(view: View, scale: Float) {
        view.animate().scaleX(scale).scaleY(scale).setDuration(200).start()
    }

    private fun blink(view: View) {
        Thread {
            try { Thread.sleep(500) } catch (_: Exception) {}
            Handler(Looper.getMainLooper()).post {
                view.visibility = if (view.visibility == View.VISIBLE) View.INVISIBLE else View.VISIBLE
                blink(view)
            }
        }.start()
    }

    // ─────────────────── Lifecycle ───────────────────

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION.socketRequestManager.connectSocket(this)
    }

    override fun onStart() {
        try {
            super.onStart()
            if (!EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().register(this)
            }
        } catch (e: Exception) {
            Log.e(TAG, "onStart EventBus error", e)
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        timerRunnable?.let { timerHandler.removeCallbacks(it) }
        stopRecording()
        super.onDestroy()
    }
}
