package com.inride.client.presentation.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.inride.client.R
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.socket.SocketConstant
import com.inride.client.core.network.socket.SocketManager
import com.inride.client.core.util.MyApplication
import com.inride.client.domain.models.chatscreen.ChatListModel
import com.inride.client.presentation.activity.ui.ChatMessageUi
import com.inride.client.presentation.activity.ui.ChatScreen
import com.inride.client.presentation.activity.ui.ChatUiState
import com.inride.client.presentation.theme.InRideTheme
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import com.inride.client.core.network.socket.CustomerRequestSocket
import com.inride.client.core.network.socket.SocketConnectionStatusEvent
import com.inride.client.presentation.home.HomeActivity
import com.inride.client.presentation.rating.RatingScreenActivity
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : BaseActivity() {

    private var uiState by mutableStateOf(ChatUiState())

    private var engagementId: String = ""
    private var customerID: String = ""
    private var reciverIDName: String = ""
    private val mMessageList = mutableListOf<ChatListModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fix: Theme.Bee has android:windowBackground = dark_blue.
        // Override it to white so no dark flash/bleed during activity load or transitions.
        window.setBackgroundDrawableResource(android.R.color.white)
        
        // Enable edge-to-edge for Compose so insets (status bar, nav bar, IME) work correctly
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)

        // Read intent extras
        engagementId = intent.getStringExtra("engagementId").orEmpty()
        customerID = intent.getStringExtra("customerID").orEmpty()
        val customerName = intent.getStringExtra("customerName").orEmpty()
        reciverIDName = intent.getStringExtra("DriverID").orEmpty()
        val userImage = intent.getStringExtra("userImage")
        val vehicleDetail = intent.getStringExtra("vehicle_detail").orEmpty()
        val currentUserId = Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0

        // Quick messages
        val quickMessages = listOf(
            "\uD83D\uDC4B",
            getString(R.string.where_are_you),
            getString(R.string.i_m_here),
            getString(R.string.how_long),
            getString(R.string.i_m_on_my_way)
        )

        uiState = uiState.copy(
            userName = customerName,
            vehicleDetail = vehicleDetail,
            userImage = userImage,
            quickMessages = quickMessages,
            currentUserId = currentUserId
        )

        // Set Compose content
        setContent {
            InRideTheme {
                ChatScreen(
                    state = uiState,
                    onBackClick = { handleBackNavigation() },
                    onMessageTextChanged = { uiState = uiState.copy(messageText = it) },
                    onSendClick = { sendMessage() },
                    onQuickMessageClick = { msg ->
                        sendDirectMessage(msg)
                    }
                )
            }
        }

        // Ensure socket is connected and listeners are attached
        val socketManager = MyApplication.REF_SMART_APPLICATION?.getSocketManager()
        socketManager?.connectSocket(this)

        // Setup socket listeners
        setupSocketListeners()
        
        // Check socket status and request history
        checkSocketAndRequestHistory()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        super.onBackPressed()
        handleBackNavigation()
    }

    private fun handleBackNavigation() {
        val homeIntent = Intent(this, HomeActivity::class.java).apply {
            putExtra("CallSetupComposeRidePanel", true)
            putExtra("RestoreActiveRide", true)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(homeIntent)
        finish()
    }

    private fun checkSocketAndRequestHistory() {
        val socketManager = MyApplication.REF_SMART_APPLICATION?.getSocketManager()
        val isSocketActive = socketManager?.isSocketConnected() ?: false
        Log.d("ChatActivity", "Connection Check - Socket Active: $isSocketActive (port 5009)")
        
        if (isSocketActive) {
            requestMessageHistory()
        } else {
            Log.w("ChatActivity", "Socket not connected yet. Attempting connection...")
            socketManager?.connectSocket(this)
            // The SocketManager will trigger onConnected which we could listen to,
            // but for simplicity and since we are in ChatActivity, let's just 
            // wait a bit or use a more robust way if it doesn't connect.
            // Actually, requestMessageHistory() calls emit, which usually queues if it's connecting.
            requestMessageHistory() 
        }
    }

    // ── Socket Setup ──

    private fun setupSocketListeners() {
        val socketManager = MyApplication.REF_SMART_APPLICATION?.getSocketManager() ?: return

        // Receive messages listener
        val myUserId = Preferences.get(this, Preferences.KEY_USER_ID) ?: ""
        socketManager.setEmitSuccessCallback_ReceiveMessage(
            engagementId,
            myUserId,
            object : SocketManager.EmitSuccessCallback_ReceiveMessage {
                override fun onEmitSuccessCallback_ReceiveMessage(obj: JSONObject) {
                    runOnUiThread {
                        try {
                            Log.d("ChatActivity", "CHAT_DEBUG: >>> MESSAGE RECEIVED (LISTEN) <<< Data: $obj")
                            val msgObj = if (obj.has("msg")) obj.optJSONObject("msg") else obj
                            if (msgObj != null) {
                                val chatModel = parseChatMessage(msgObj)
                                if (chatModel.chatMessageId != null && !isDuplicateMessage(chatModel.chatMessageId)) {
                                    mMessageList.add(0, chatModel)
                                    refreshUiMessages()
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("ChatActivity", "CHAT_DEBUG: !!! Receive error !!! ${e.message}", e)
                        }
                    }
                }
            }
        )

        // Send message callback
        socketManager.setEmitSuccessCallback_SendMessage(
            object : SocketManager.EmitSuccessCallback_SendMessage {
                override fun onEmitSuccessCallback_SendMessage(obj: JSONObject) {
                    runOnUiThread {
                        try {
                            Log.d("ChatActivity", "CHAT_DEBUG: >>> SEND MESSAGE ACK RECEIVED <<< Data: $obj")
                            val msgObj = when {
                                obj.has("send_message") -> obj.optJSONObject("send_message")
                                obj.has("msg") -> obj.optJSONObject("msg")
                                else -> obj
                            }
                            if (msgObj != null) {
                                val chatModel = parseChatMessage(msgObj)
                                if (chatModel.chatMessageId != null && !isDuplicateMessage(chatModel.chatMessageId)) {
                                    mMessageList.add(0, chatModel)
                                    refreshUiMessages()
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("ChatActivity", "Send callback error: ${e.message}", e)
                        }
                    }
                }
            }
        )

        // Message list callback
        socketManager.setEmitSuccessCallback_ListOfMessages(
            object : SocketManager.EmitSuccessCallback_ListOfMessages {
                override fun onEmitSuccessCallback_ListOfMessages(obj: JSONObject) {
                    runOnUiThread {
                        try {
                            Log.d("ChatActivity", "CHAT_DEBUG: >>> ListOfMessages callback triggered. Data: $obj")
                            
                            val jsonArray = when {
                                obj.has("thread") -> obj.optJSONArray("thread")
                                obj.has("data") -> obj.optJSONArray("data")
                                obj.has("msg") -> obj.optJSONArray("msg")
                                else -> null
                            }

                            if (jsonArray != null) {
                                // Clear before adding history to avoid duplicates on refresh
                                mMessageList.clear()
                                
                                for (i in 0 until jsonArray.length()) {
                                    val msgObj = jsonArray.getJSONObject(i)
                                    val chatModel = parseChatMessage(msgObj)
                                    if (chatModel.chatMessageId != null && !isDuplicateMessage(chatModel.chatMessageId)) {
                                        mMessageList.add(chatModel)
                                    }
                                }
                                mMessageList.sortByDescending { it.chatMessageId ?: 0 }
                                Log.d("ChatActivity", "CHAT_DEBUG: >>> Message list updated. Total count: ${mMessageList.size}")
                                refreshUiMessages()
                            } else {
                                Log.w("ChatActivity", "CHAT_DEBUG: >>> ListOfMessages response missing valid array key (thread/data/msg)")
                            }
                        } catch (e: Exception) {
                            Log.e("ChatActivity", "History callback error: ${e.message}", e)
                        }
                    }
                }
            }
        )
        
        // Join the engagement room to ensure we are in the loop
        socketManager.joinEngagement(engagementId.toIntOrNull() ?: 0)
    }

    private fun requestMessageHistory() {
        val uId = Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0
        val eId = engagementId.toIntOrNull() ?: 0
        
        // Use the exact params specified: user_id and thread (which is engagement_id)
        val params = hashMapOf<String, Any>(
            "user_id" to uId,
            "thread" to eId
        )
        
        Log.w("ChatActivity", "CHAT_DEBUG: >>> REQUESTING HISTORY <<< Params: $params")
        
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            ?.emitSocketEvent_ListOfMessages(
                SocketConstant.CHANNEL_NAME_LIST_MESSAGE,
                JSONObject(params as Map<*, *>),
                11
            )
    }

    // ── Send Message ──

    private fun sendMessage() {
        val msg = uiState.messageText.trim()
        if (msg.isEmpty()) {
            uiState = uiState.copy(messageText = "")
            return
        }
        
        Log.w("ChatActivity", "CHAT_DEBUG: >>> ATTEMPTING TO SEND MESSAGE <<< Msg: $msg")
        
        val currentUserId = Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0
        
        val params = hashMapOf<String, Any>(
            "sender_id" to currentUserId,
            "receiver_id" to (reciverIDName.toIntOrNull() ?: 0),
            "message" to msg,
            "engagement_id" to (engagementId.toIntOrNull() ?: 0),
            "attachment" to "",
            "attachment_type" to "",
            "thumbnail" to ""
        )

        // Optimistic Update: Add to list immediately
        val tempModel = ChatListModel().apply {
            chatMessageId = -(System.currentTimeMillis() % 1000000).toInt() // Temporary unique negative ID
            message = msg
            senderId = currentUserId
            createdAt = SimpleDateFormat("dd MMM,yyyy hh:mm a", Locale.getDefault()).format(Date())
            engagementId = this@ChatActivity.engagementId.toIntOrNull()
        }
        mMessageList.add(0, tempModel)
        refreshUiMessages()

        val jsonParams = JSONObject(params as Map<*, *>)
        Log.d("ChatActivity", "CHAT_DEBUG: >>> EMITTING MESSAGE <<< Body: $jsonParams")
        
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            ?.emitSocketEvent_SendMessage(
                SocketConstant.CHANNEL_NAME_SEND_MESSAGE,
                jsonParams,
                11
            )

        uiState = uiState.copy(messageText = "")
    }

    fun sendDirectMessage(directMsg: String?) {
        if (directMsg.isNullOrBlank()) return
        
        val currentUserId = Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0
        
        val params = hashMapOf<String, Any>(
            "sender_id" to currentUserId,
            "receiver_id" to (reciverIDName.toIntOrNull() ?: 0),
            "message" to directMsg,
            "engagement_id" to (engagementId.toIntOrNull() ?: 0),
            "attachment" to "",
            "attachment_type" to "",
            "thumbnail" to ""
        )

        val jsonParams = JSONObject(params as Map<*, *>)
        Log.d("ChatActivity", "CHAT_DEBUG: >>> EMITTING DIRECT MESSAGE <<< Body: $jsonParams")

        // Optimistic Update
        val tempModel = ChatListModel().apply {
            chatMessageId = -(System.currentTimeMillis() % 1000000).toInt()
            message = directMsg
            senderId = currentUserId
            createdAt = SimpleDateFormat("dd MMM,yyyy hh:mm a", Locale.getDefault()).format(Date())
            engagementId = this@ChatActivity.engagementId.toIntOrNull()
        }
        mMessageList.add(0, tempModel)
        refreshUiMessages()

        MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            ?.emitSocketEvent_SendMessage(
                SocketConstant.CHANNEL_NAME_SEND_MESSAGE,
                jsonParams,
                11
            )
    }

    // ── Helpers ──

    private fun parseChatMessage(jsonObj: JSONObject): ChatListModel {
        val model = ChatListModel()
        try {
            model.message = jsonObj.optString("message", "")
            
            // Support both snake_case and camelCase for IDs
            model.senderId = if (jsonObj.has("sender_id")) jsonObj.optInt("sender_id") else jsonObj.optInt("senderId")
            model.receiverId = if (jsonObj.has("receiver_id")) jsonObj.optInt("receiver_id") else jsonObj.optInt("receiverId")
            
            model.createdAt = jsonObj.optString("created_at", "")
            
            // Try different ID keys
            model.chatMessageId = when {
                jsonObj.has("chat_message_id") -> jsonObj.optInt("chat_message_id")
                jsonObj.has("id") -> jsonObj.optInt("id")
                else -> null
            }
            
            Log.d("ChatActivity", "Parsed message: ID=${model.chatMessageId}, Text=${model.message?.take(20)}")
        } catch (e: Exception) {
            Log.e("ChatActivity", "Error parsing message object", e)
        }
        return model
    }

    private fun isDuplicateMessage(messageId: Int?): Boolean {
        if (messageId == null || messageId <= 0) return false
        return mMessageList.any { it.chatMessageId == messageId }
    }

    private fun refreshUiMessages() {
        // Prepare list for UI
        // Filter out temporary messages if a real message with same content from same sender exists
        val confirmedMessages = mMessageList.filter { (it.chatMessageId ?: 0) > 0 }
        val finalDisplayList = mMessageList.filter { model ->
            val id = model.chatMessageId ?: 0
            if (id < 0) {
                // It's a temp message. Only keep it if no confirmed message with same content exists
                !confirmedMessages.any { it.message == model.message && it.senderId == model.senderId }
            } else {
                true
            }
        }

        val displayMessages = finalDisplayList.mapNotNull { model ->
            val id = model.chatMessageId ?: return@mapNotNull null
            ChatMessageUi(
                id = id,
                message = model.message.orEmpty(),
                senderId = model.senderId ?: 0,
                receiverId = model.receiverId ?: 0,
                createdAt = model.createdAt.orEmpty(),
                isPending = id < 0 // Negative ID means it's an optimistic temporary message
            )
        }
        Log.d("ChatActivity", "CHAT_DEBUG: Updating UI with ${displayMessages.size} messages (Filtered from ${mMessageList.size})")
        uiState = uiState.copy(messages = displayMessages)
    }

    override fun onResume() {
        super.onResume()
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()?.connectSocket(this)
    }

    // ── EventBus (for push notification messages) ──

    override fun onStart() {
        try {
            super.onStart()
            if (!EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().register(this)
            }
        } catch (e: Exception) {
            Log.e("ChatActivity", "EventBus register error", e)
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CustomerRequestSocket) {
        try {
            Log.d("ChatActivity", "CHAT_DEBUG: >>> RIDE NOTIFICATION RECEIVED <<< Msg: ${event.message}")
            val json = JSONObject(event.message)
            val flag = json.optInt("flag", 0)
            
            when (flag) {
                4, 134, 305 -> { // RIDE_ENDED / LAST_RIDE / COMPLETED
                    Log.d("ChatActivity", "CHAT_DEBUG: Ride Ended (Flag $flag). Saving data and navigating to Rating Screen.")
                    // Save ride data for rating screen if available
                    Preferences.save(this, Preferences.LAST_RIDE_DATA, event.message)
                    
                    val intent = Intent(this, RatingScreenActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finishAffinity()
                }
                2, 7, 20, 105, 402, 328, 109, 112, 118 -> { // RIDE_CANCELLED / REJECTED / REALLOCATING
                    Log.d("ChatActivity", "CHAT_DEBUG: Ride Cancelled/Reallocated (Flag $flag). Finishing chat screen.")
                    finish()
                }
            }
        } catch (e: Exception) {
            Log.e("ChatActivity", "Error handling ride notification: ${e.message}")
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: com.inride.client.core.fcm.FCMEvent) {
        val data = event.data
        try {
            val message = data["message"]?.toString() ?: return
            Log.d("ChatActivity", "EventBus message received: $message")
            val jsonObj = JSONObject(message)
            val flag = jsonObj.optInt("flag", 0)
            
            if (flag == 2 || flag == 7 || flag == 20 || flag == 105 || flag == 402 || flag == 328 || flag == 109 || flag == 112 || flag == 118) {
                Log.d("ChatActivity", "CHAT_DEBUG: Ride Cancelled/Reallocated via Push (Flag $flag). Finishing chat screen.")
                finish()
                return
            }
            
            val chatModel = parseChatMessage(jsonObj)
            
            if (chatModel.chatMessageId != null && !isDuplicateMessage(chatModel.chatMessageId)) {
                // If it's a message for this engagement, add it
                val currentEngId = engagementId.toIntOrNull() ?: 0
                val msgEngId = chatModel.engagementId ?: 0
                
                if (currentEngId == msgEngId || msgEngId == 0) {
                    mMessageList.add(0, chatModel)
                    refreshUiMessages()
                }
            }
        } catch (e: Exception) {
            Log.e("ChatActivity", "EventBus error", e)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: SocketConnectionStatusEvent) {
        if (event.port == 5009 && event.isConnected) {
            Log.d("ChatActivity", "CHAT_DEBUG: >>> Socket Connected Event! Re-requesting history... <<<")
            val socketManager = MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            socketManager?.joinEngagement(engagementId.toIntOrNull() ?: 0)
            requestMessageHistory()
        }
    }

    override fun onStop() {
        super.onStop()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }
}
