package com.inride.client.presentation.supportchat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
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
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.google.gson.JsonObject
import com.inride.client.BuildConfig
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.chatscreen.SupportChatListModel
import com.inride.client.R
import com.inride.client.core.util.MyApplication
import com.inride.client.core.common.Preferences
import com.inride.client.core.common.PushFlags
import com.inride.client.core.fcm.FCMEvent
import com.inride.client.core.base.BaseResult
import com.inride.client.presentation.supportchat.ui.SupportChatScreen
import com.inride.client.presentation.supportchat.ui.SupportChatUiState
import com.inride.client.core.network.socket.CustomerSupportArrivedSocket
import com.inride.client.core.network.socket.CustomerRequestSocket
import com.inride.client.core.network.socket.SocketConstant
import com.inride.client.core.network.socket.SocketRequestManager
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
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import com.inride.client.core.base.BaseComposeActivity


@AndroidEntryPoint
class SupportChatActivity : BaseComposeActivity(),
    SocketRequestManager.EmitSuccessCallback_ReceiveSupportMessage {

    private val viewModel: SupportChatViewModel by viewModels()

    // ─── Compose UI State ───
    private var uiState by mutableStateOf(SupportChatUiState())

    // ─── Intent data ───
    private var engagementID: String = ""
    private var issueHeading: String = ""
    private var date: String = ""
    private var supportId: Int = 0
    private var ticketStatus: Int = -1

    // ─── Message list ───
    private var mMessageList: MutableList<SupportChatListModel> = mutableListOf()

    // ─── Camera / Gallery ───
    private var mPhotoFile: File? = null
    private var photoTakenUri: Uri? = null

    // ─── Audio recording ───
    private var mRecorder: MediaRecorder? = null
    private var outPath: String? = null
    private var isRecording = false

    // ─── Recording timer ───
    private val timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    private var startTime = 0L

    // ─── Upload context ───
    private var uploadFileType: String = ""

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
        changeLang()
        
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)

        extractIntentData()
        setupSocketCallbacks()
        observeViewModel()

        getChatHistory()

        // Initial message for new ticket
        if (ticketStatus == -1) {
            sendInitialMessage()
            submitFeedback()
        }

        setThemedContent {
            SupportChatScreen(
                uiState = uiState,
                onBackClick = {
                    val isFromSideMenu = intent.getBooleanExtra("is_from_side_menu", false)
                    if (isFromSideMenu) {
                        finish()
                    } else {
                        val homeIntent = Intent(this, com.inride.client.presentation.home.HomeActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(homeIntent)
                        finish()
                    }
                },
                onSendClick = { onSendClicked() },
                onAttachmentClick = { onAttachmentClicked() },
                onDeleteRecording = { onDeleteRecordingClicked() },
                onMessageChange = { text ->
                    uiState = uiState.copy(messageText = text)
                },
                onRecordStart = { onRecordStarted() },
                onRecordStop = { onRecordStopped() },
                onImageClick = { /* Could open full-screen image viewer */ }
            )
        }
    }

    // ─────────────────── Language ───────────────────

    private fun changeLang() {
        val lang = Preferences.get(this, Preferences.KEY_LANGUAGE) ?: "en"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(resources.configuration)
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    // ─────────────────── Intent Data ───────────────────

    private fun extractIntentData() {
        issueHeading = intent.getStringExtra("Issue").orEmpty()
        date = intent.getStringExtra("date").orEmpty()
        supportId = intent.getIntExtra("support_id", 0)
        ticketStatus = intent.getIntExtra("ticket_status", -1)
        engagementID = intent.getStringExtra("engagementID").orEmpty()
        android.util.Log.d(
            "SUPPORT_CHAT_LOG",
            "extractIntentData: engagementID=$engagementID, issueHeading=$issueHeading, supportId=$supportId, ticketStatus=$ticketStatus"
        )

        uiState = uiState.copy(
            title = "${getString(R.string.team_inride)} #$engagementID",
            ticketStatus = ticketStatus
        )
    }

    // ─────────────────── Send Initial Message ───────────────────

    private fun sendInitialMessage() {
        val params = hashMapOf<String, Any?>(
            "sender_id" to (Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0),
            "receiver_id" to 1,
            "message" to issueHeading,
            "engagement_id" to (engagementID.toIntOrNull() ?: 0),
            "sender_type" to 2,
            "receiver_type" to 1,
            "message_type" to 1,
            "option_id" to supportId,
            "ticket_created_by" to 2,
            "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
        )

        android.util.Log.d("SUPPORT_CHAT_LOG", "sendInitialMessage: params=$params")
        Log.i(TAG, "InitialMessage param=${JSONObject(params as Map<*, *>)}")

        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
            ?.emitSocketEvent_SendSupportMessage(
                SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, JSONObject(params as Map<*, *>), 11
            )

        val initialMsg = SupportChatListModel().apply {
            message = issueHeading
            senderId =
                Preferences.get(this@SupportChatActivity, Preferences.KEY_USER_ID).toIntOrNull()
                    ?: 0
            messageType = 1
            senderType = 2
            createdAt = "now"
        }
        mMessageList.add(0, initialMsg)
        updateMessagesState()
    }

    // ─────────────────── Send / Record / Attach Actions ───────────────────

    private fun onSendClicked() {
        if (uiState.showRecordingPanel) {
            // Send recorded audio
            val path = outPath
            if (path != null) {
                sendFileToS3(File(path), "Audio")
                uiState = uiState.copy(showRecordingPanel = false)
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.something_went_wrong_record_again),
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            // Send text message
            val msg = uiState.messageText.trim()
            if (msg.isNotEmpty()) {
                val params = hashMapOf<String, Any?>(
                    "message" to msg,
                    "engagement_id" to (engagementID.toIntOrNull() ?: 0),
                    "sender_id" to (Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull()
                        ?: 0),
                    "receiver_id" to 1,
                    "sender_type" to 2,
                    "receiver_type" to 1,
                    "message_type" to 1,
                    "ticket_created_by" to 2,
                    "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
                )

                android.util.Log.d("SUPPORT_CHAT_LOG", "onSendClicked: params=$params")
                Log.i(TAG, "SendMessage param=${JSONObject(params as Map<*, *>)}")

                MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
                    ?.emitSocketEvent_SendSupportMessage(
                        SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT,
                        JSONObject(params as Map<*, *>),
                        11
                    )

                val chatMsg = SupportChatListModel().apply {
                    message = msg
                    senderId = Preferences.get(this@SupportChatActivity, Preferences.KEY_USER_ID)
                        .toIntOrNull() ?: 0
                    messageType = 1
                    senderType = 2
                    createdAt = "now"
                }
                mMessageList.add(0, chatMsg)
                updateMessagesState()
            }
            uiState = uiState.copy(messageText = "")
        }
    }

    private fun onDeleteRecordingClicked() {
        uiState = uiState.copy(showRecordingPanel = false, recordingTime = "00:00")
        stopRecording()
    }

    private fun onRecordStarted() {
        if (!checkRecordPermission()) {
            requestRecordPermission()
            return
        }
        uiState = uiState.copy(
            showRecordingPanel = true,
            isRecording = true,
            recordingTime = "00:00"
        )
        startRecording()

        startTime = System.currentTimeMillis()
        timerRunnable = object : Runnable {
            override fun run() {
                val millis = System.currentTimeMillis() - startTime
                val seconds = (millis / 1000).toInt()
                val mins = seconds / 60
                val secs = seconds % 60
                uiState = uiState.copy(recordingTime = String.format("%02d:%02d", mins, secs))
                timerHandler.postDelayed(this, 1000)
            }
        }
        timerHandler.post(timerRunnable!!)
    }

    private fun onRecordStopped() {
        if (!checkRecordPermission()) return
        uiState = uiState.copy(isRecording = false)
        stopRecording()
        timerRunnable?.let { timerHandler.removeCallbacks(it) }
    }

    private fun onAttachmentClicked() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            CAMERA_PERMISSIONS
        } else {
            LEGACY_PERMISSIONS
        }

        if (com.inride.client.core.util.Utils.hasPermissions(this, *perms)) {
            callCropCamera()
        } else {
            Toast.makeText(this, getString(R.string.grant_permission), Toast.LENGTH_SHORT).show()
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
            }
            startActivity(intent)
        }
    }

    // ─────────────────── ViewModel Observers ───────────────────

    private fun observeViewModel() {
        viewModel.supportTicketState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* no-op */
                }

                is BaseResult.Success -> {
                    Log.i(TAG, "Support ticket generated: ${result.data}")
                    // Small delay so server has time to persist the ticket before fetching chat
                    Handler(Looper.getMainLooper()).postDelayed({ getChatHistory() }, 500)
                }

                is BaseResult.Error -> {
                    Log.e(TAG, "Support ticket error: ${result.message}")
                }
            }
        }

        viewModel.chatHistoryState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> {
                    // no-op — loading state is set by getChatHistory()
                }

                is BaseResult.Success -> {
                    if (chatHistoryResolved.compareAndSet(false, true)) {
                        val body = result.data
                        if (body.flag != null && body.flag == 200) {
                            val chatHistory = body.data?.chatHistory
                            if (!chatHistory.isNullOrEmpty()) {
                                mMessageList = chatHistory.toMutableList()
                                updateMessagesState()
                            }
                        }
                        uiState = uiState.copy(isLoading = false)
                        Log.d(TAG, "API chat history loaded: ${mMessageList.size} messages")
                    }
                }

                is BaseResult.Error -> {
                    // Only hide loading if nothing else has resolved
                    if (chatHistoryResolved.compareAndSet(false, true)) {
                        uiState = uiState.copy(isLoading = false)
                    }
                    Log.e(TAG, "Chat history error: ${result.message}")
                }
            }
        }

        viewModel.uploadState.observe(this) { result ->
            when (result) {
                is BaseResult.Loading -> { /* no-op */
                }

                is BaseResult.Success -> handleUploadSuccess(result.data)
                is BaseResult.Error -> {
                    Log.e(TAG, "Upload error: ${result.message}")
                    Toast.makeText(
                        this,
                        getString(R.string.we_are_unable_to_process_your_request),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─────────────────── API Calls ───────────────────

    private fun submitFeedback() {
        if (!MyApplication.getInstance().isOnline()) return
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

    /** Handler for socket timeout */
    private val socketTimeoutHandler = Handler(Looper.getMainLooper())
    private val socketTimeoutRunnable = Runnable {
        // API is already running in parallel; this just logs the socket miss
        Log.w(TAG, "Socket timeout (2s), waiting for API response")
    }

    /**
     * Fetch chat history via socket AND REST API in parallel.
     * Whichever responds first with valid data wins (guarded by chatHistoryResolved).
     * Each call increments chatRequestId to ignore stale responses from previous calls.
     */
    private fun getChatHistory() {
        if (!MyApplication.getInstance().isOnline()) return

        // Increment request ID to invalidate any in-flight stale responses
        chatRequestId++
        chatHistoryResolved.set(false)
        uiState = uiState.copy(isLoading = true)

        // Fire API call in parallel — whichever responds first wins
        getChatHistoryFromApi()

        try {
            val params = JSONObject().apply {
                put("engagement_id", engagementID)
            }
            Log.d(TAG, "Socket getRideChat params=$params")

            MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
                ?.emitSocketEvent_ReceiveSupportMessage(
                    SocketConstant.CHANNEL_GET_SUPPORT_LIST, params
                )

            // Timeout: if socket doesn't respond within 2 seconds, API result will be used
            socketTimeoutHandler.removeCallbacks(socketTimeoutRunnable)
            socketTimeoutHandler.postDelayed(socketTimeoutRunnable, 2000)
        } catch (e: Exception) {
            Log.e(TAG, "Socket getRideChat failed, API already running in parallel", e)
        }
    }

    /**
     * Fallback: fetch chat history from REST API endpoint.
     * Uses relative path — NetworkModule's dynamic interceptor rewrites to Constants.BASE_URL.
     */
    private fun getChatHistoryFromApi() {
        if (!MyApplication.getInstance().isOnline()) return
        val params = hashMapOf(
            "access_token" to Preferences.get(this, Preferences.ACCESS_TOKEN),
            "engagement_id" to engagementID,
            "page" to "1",
            "record_par_page" to "20"
        )
        HomeUtil().putDefaultParams(params)
        viewModel.getRideChat(params)
    }

    private fun sendFileToS3(file: File, type: String) {
        try {
            val imgBody = file.asRequestBody("audio/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, imgBody)
            val params = HashMap<String, RequestBody>()
            val url = "${Preferences.get(this, Preferences.PAYOUT_BASE_URL)}audio/upload_img_to_s3"
            viewModel.uploadVoiceNote(url, params, part)
            uploadFileType = type
        } catch (e: Exception) {
            Log.e(TAG, "sendFileToS3 error", e)
        }
    }

    private fun handleUploadSuccess(response: JsonObject) {
        try {
            val jObj = JSONObject(response.toString())
            if (jObj.getInt("status") == 143) {
                val fileUrl = jObj.getString("url")
                ticketStatus = 0
                uiState = uiState.copy(ticketStatus = 0)

                val msgType = if (uploadFileType.equals("Image", ignoreCase = true)) 2 else 3
                val chatMsg = SupportChatListModel().apply {
                    message = fileUrl
                    senderId = Preferences.get(this@SupportChatActivity, Preferences.KEY_USER_ID)
                        .toIntOrNull() ?: 0
                    createdAt = "now"
                    messageType = msgType
                    senderType = 2
                }
                mMessageList.add(0, chatMsg)
                updateMessagesState()

                // Emit via socket
                val chatDetails = JSONObject().apply {
                    put("length", uiState.recordingTime)
                    put("label", getString(R.string.voice_message_sent))
                }

                val params = hashMapOf<String, Any?>(
                    "sender_id" to (Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull()
                        ?: 0),
                    "receiver_id" to 1,
                    "message" to fileUrl,
                    "engagement_id" to (engagementID.toIntOrNull() ?: 0),
                    "sender_type" to 2,
                    "receiver_type" to 1,
                    "message_type" to msgType,
                    "ticket_created_by" to 2,
                    "chat_details" to chatDetails.toString(),
                    "locale" to Preferences.get(this, Preferences.KEY_LANGUAGE)
                )

                android.util.Log.d("SUPPORT_CHAT_LOG", "handleUploadSuccess: params=$params")
                MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
                    ?.emitSocketEvent_SendSupportMessage(
                        SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT,
                        JSONObject(params as Map<*, *>),
                        11
                    )
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.we_are_unable_to_process_your_request),
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "handleUploadSuccess error", e)
            Toast.makeText(
                this,
                getString(R.string.we_are_unable_to_process_your_request),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ─────────────────── Socket Callbacks ───────────────────

    /** Tracks whether chat history has been resolved (by socket or API) */
    private val chatHistoryResolved = AtomicBoolean(false)

    /** Tracks the current request generation to ignore stale responses */
    @Volatile
    private var chatRequestId = 0

    private fun setupSocketCallbacks() {
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
            ?.setEmitSuccessCallback_SendSupportMessage(object :
                SocketRequestManager.EmitSuccessCallback_SendSupportMessage {
                override fun onEmitSuccessCallback_SendSupportMessage(jsonObject: JSONObject) {
                    Log.w(TAG, "SendSupportMessage callback: $jsonObject")
                }
            })

        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()
            ?.setEmitSuccessCallback_ReceiveSupportMessage(object :
                SocketRequestManager.EmitSuccessCallback_ReceiveSupportMessage {
                override fun onEmitSuccessCallback_ReceiveSupportMessage(jsonArray: org.json.JSONArray) {
                    Log.w(TAG, "ReceiveSupportMessage callback: $jsonArray")
                    val requestId = chatRequestId
                    try {
                        if (jsonArray != null && jsonArray.length() > 0) {
                            val chatList = mutableListOf<SupportChatListModel>()
                            for (i in 0 until jsonArray.length()) {
                                val obj = jsonArray.getJSONObject(i)
                                val chatMsg = SupportChatListModel().apply {
                                    message = obj.optString("message", "")
                                    senderId = obj.optInt("sender_id", 0)
                                    createdAt = obj.optString("created_at", "")
                                    messageType = obj.optInt("message_type", 1)
                                    senderType = obj.optInt("sender_type", 1)
                                    id = obj.optInt("id", 0)
                                    chat_details = obj.optString("chat_details", "")
                                }
                                chatList.add(chatMsg)
                            }

                            // Only apply if this response belongs to the current request
                            if (requestId == chatRequestId && chatHistoryResolved.compareAndSet(
                                    false,
                                    true
                                )
                            ) {
                                socketTimeoutHandler.removeCallbacks(socketTimeoutRunnable)
                                mMessageList = chatList.toMutableList()
                                runOnUiThread {
                                    uiState = uiState.copy(isLoading = false)
                                    updateMessagesState()
                                }
                                Log.d(TAG, "Socket chat history loaded: ${chatList.size} messages")
                            }
                        } else {
                            Log.w(
                                TAG,
                                "Socket returned empty chat, API already running in parallel"
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "ReceiveSupportMessage parse error", e)
                    }
                }
            })
    }

    // ─────────────────── EventBus ───────────────────

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CustomerSupportArrivedSocket) {
        Log.e(TAG, "CustomerSupportArrivedSocket: $event")
        if (engagementID.equals(event.data?.engagementId, ignoreCase = true)) {
            if (event.data?.senderType?.equals("3", ignoreCase = true) == true) {
                ticketStatus = 0
                uiState = uiState.copy(ticketStatus = 0)
            }
            val chatMsg = SupportChatListModel().apply {
                message = event.data?.message.orEmpty()
                senderId = 1
                createdAt = event.data?.createdAt.orEmpty()
                messageType = event.data?.messageType ?: 1
                senderType = 1
            }
            mMessageList.add(0, chatMsg)
            updateMessagesState()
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

                val existingLocalMsg = mMessageList.find {
                    it.message == chatMsg.message &&
                            it.senderId == chatMsg.senderId &&
                            (it.createdAt.isNullOrEmpty() || it.createdAt == "now" || it.id == null || it.id == 0)
                }

                if (existingLocalMsg != null) {
                    Log.d(
                        TAG,
                        "Map event: Updating existing local message with server id and createdAt"
                    )
                    existingLocalMsg.id = chatMsg.id
                    existingLocalMsg.createdAt = chatMsg.createdAt
                    updateMessagesState()
                } else {
                    val isDuplicate = mMessageList.any {
                        (it.id != null && chatMsg.id != null && it.id == chatMsg.id && it.id != 0) ||
                                (it.message == chatMsg.message &&
                                        it.senderId == chatMsg.senderId &&
                                        !it.createdAt.isNullOrEmpty() &&
                                        it.createdAt == chatMsg.createdAt)
                    }
                    if (!isDuplicate) {
                        mMessageList.add(0, chatMsg)
                        updateMessagesState()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Map event parse error", e)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: FCMEvent) {
        Log.e(TAG, "FCMEvent received in SupportChatActivity: $event")
        val data = event.data
        val message = data["message"]?.toString() ?: return
        try {
            val jsonObj = JSONObject(message)
            var flag = jsonObj.optInt("flag", 0)
            if (flag == 0) {
                flag = data["flag"]?.toString()?.toIntOrNull() ?: 0
            }
            Log.d(TAG, "onEvent: Parsed flag=$flag")
            if (flag == PushFlags.SUPPORT_CHAT_MESSAGE.getOrdinal()) {
                val msgEngagementId = if (jsonObj.has("engagement_id")) {
                    jsonObj.opt("engagement_id")?.toString().orEmpty()
                } else {
                    data["engagement_id"]?.toString().orEmpty()
                }

                val currentEngagementId = engagementID.trim()
                val parsedEngagementId = msgEngagementId.trim()

                Log.d(
                    TAG,
                    "onEvent: engagementID comparison: current='$currentEngagementId' vs received='$parsedEngagementId'"
                )

                if (parsedEngagementId.equals(currentEngagementId, ignoreCase = true)) {
                    val chatMsg = SupportChatListModel().apply {
                        id = jsonObj.optInt("id", 0)
                        this.message = jsonObj.optString("message", "")
                        senderId = jsonObj.optInt("sender_id", 1)
                        senderType = jsonObj.optInt("sender_type", 1)
                        messageType = jsonObj.optInt("message_type", 1)
                        createdAt = jsonObj.optString("created_at", "")
                    }

                    // Check if we can update an existing local "now" message
                    val existingLocalMsg = mMessageList.find {
                        it.message == chatMsg.message &&
                                it.senderId == chatMsg.senderId &&
                                (it.createdAt.isNullOrEmpty() || it.createdAt == "now" || it.id == null || it.id == 0)
                    }

                    if (existingLocalMsg != null) {
                        Log.d(
                            TAG,
                            "onEvent FCMEvent: Updating existing local message with server id and createdAt"
                        )
                        existingLocalMsg.id = chatMsg.id
                        existingLocalMsg.createdAt = chatMsg.createdAt
                        updateMessagesState()
                    } else {
                        // Prevent duplicating if already added using ID or unique combo
                        val isDuplicate = mMessageList.any {
                            (it.id != null && chatMsg.id != null && it.id == chatMsg.id && it.id != 0) ||
                                    (it.message == chatMsg.message &&
                                            it.senderId == chatMsg.senderId &&
                                            !it.createdAt.isNullOrEmpty() &&
                                            it.createdAt == chatMsg.createdAt)
                        }
                        Log.d(TAG, "onEvent: Message duplicate check result=$isDuplicate")
                        if (!isDuplicate) {
                            mMessageList.add(0, chatMsg)
                            updateMessagesState()
                            Log.d(
                                TAG,
                                "onEvent: Appended new real-time message successfully. Total messages: ${mMessageList.size}"
                            )
                        }
                    }
                } else {
                    Log.d(TAG, "onEvent: Engagement ID mismatch, ignoring message")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "FCMEvent parse error in SupportChatActivity", e)
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CustomerRequestSocket) {
        Log.e(TAG, "CustomerRequestSocket received in SupportChatActivity: ${event.message}")
        val message = event.message
        if (message.isNullOrEmpty()) return
        try {
            val jsonObj = JSONObject(message)
            var flag = jsonObj.optInt("flag", 0)
            Log.d(TAG, "CustomerRequestSocket: Parsed flag=$flag")
            if (flag == PushFlags.SUPPORT_CHAT_MESSAGE.getOrdinal()) {
                val msgEngagementId = if (jsonObj.has("engagement_id")) {
                    jsonObj.opt("engagement_id")?.toString().orEmpty()
                } else {
                    jsonObj.optString("engagement_id", "")
                }

                val currentEngagementId = engagementID.trim()
                val parsedEngagementId = msgEngagementId.trim()

                Log.d(
                    TAG,
                    "CustomerRequestSocket: engagementID comparison: current='$currentEngagementId' vs received='$parsedEngagementId'"
                )

                if (parsedEngagementId.equals(currentEngagementId, ignoreCase = true)) {
                    val chatMsg = SupportChatListModel().apply {
                        id = jsonObj.optInt("id", 0)
                        this.message = jsonObj.optString("message", "")
                        senderId = jsonObj.optInt("sender_id", 1)
                        senderType = jsonObj.optInt("sender_type", 1)
                        messageType = jsonObj.optInt("message_type", 1)
                        createdAt = jsonObj.optString("created_at", "")
                    }

                    // Check if we can update an existing local "now" message
                    val existingLocalMsg = mMessageList.find {
                        it.message == chatMsg.message &&
                                it.senderId == chatMsg.senderId &&
                                (it.createdAt.isNullOrEmpty() || it.createdAt == "now" || it.id == null || it.id == 0)
                    }

                    if (existingLocalMsg != null) {
                        Log.d(
                            TAG,
                            "CustomerRequestSocket: Updating existing local message with server id and createdAt"
                        )
                        existingLocalMsg.id = chatMsg.id
                        existingLocalMsg.createdAt = chatMsg.createdAt
                        updateMessagesState()
                    } else {
                        // Prevent duplicating if already added using ID or unique combo
                        val isDuplicate = mMessageList.any {
                            (it.id != null && chatMsg.id != null && it.id == chatMsg.id && it.id != 0) ||
                                    (it.message == chatMsg.message &&
                                            it.senderId == chatMsg.senderId &&
                                            !it.createdAt.isNullOrEmpty() &&
                                            it.createdAt == chatMsg.createdAt)
                        }
                        Log.d(
                            TAG,
                            "CustomerRequestSocket: Message duplicate check result=$isDuplicate"
                        )
                        if (!isDuplicate) {
                            mMessageList.add(0, chatMsg)
                            updateMessagesState()
                            Log.d(
                                TAG,
                                "CustomerRequestSocket: Appended new real-time message successfully. Total messages: ${mMessageList.size}"
                            )
                        }
                    }
                } else {
                    Log.d(TAG, "CustomerRequestSocket: Engagement ID mismatch, ignoring message")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "CustomerRequestSocket parse error in SupportChatActivity", e)
        }
    }


    override fun onEmitSuccessCallback_ReceiveSupportMessage(jsonArray: org.json.JSONArray) {
        // No-op — handled via socket callback in setupSocketCallbacks
    }

    // ─────────────────── Camera / Gallery ───────────────────

    private fun callCropCamera() {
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
                        val intent =
                            Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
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

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) photoTakenUri?.let { cropImageIntent(it) }
        }

    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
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
                val bitmap =
                    BitmapFactory.decodeStream(contentResolver.openInputStream(selectedUri))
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

    // ─────────────────── State Helper ───────────────────

    private fun updateMessagesState() {
        uiState = uiState.copy(messages = ArrayList(mMessageList))
    }

    // ─────────────────── Lifecycle ───────────────────

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION?.getSocketRequestManager()?.connectSocket(this)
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
        socketTimeoutHandler.removeCallbacks(socketTimeoutRunnable)
        stopRecording()
        super.onDestroy()
    }
}
