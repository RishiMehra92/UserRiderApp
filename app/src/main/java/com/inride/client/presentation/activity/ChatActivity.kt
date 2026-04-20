package com.inride.client.presentation.activity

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
import org.json.JSONObject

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
                    onBackClick = { onBackPressedDispatcher.onBackPressed() },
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

        // Request message history
        requestMessageHistory()
    }

    // ── Socket Setup ──

    private fun setupSocketListeners() {
        val socketManager = MyApplication.REF_SMART_APPLICATION?.getSocketManager() ?: return

        // Receive messages listener
        socketManager.setEmitSuccessCallback_ReceiveMessage(
            engagementId,
            customerID,
            object : SocketManager.EmitSuccessCallback_ReceiveMessage {
                override fun onEmitSuccessCallback_ReceiveMessage(obj: JSONObject) {
                    runOnUiThread {
                        try {
                            val msgObj = obj.getJSONObject("msg")
                            val chatModel = parseChatMessage(msgObj)
                            if (!isDuplicateMessage(chatModel.chatMessageId)) {
                                mMessageList.add(0, chatModel)
                                refreshUiMessages()
                            }
                        } catch (e: Exception) {
                            Log.e("ChatActivity", "Receive error", e)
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
                            Log.d("ChatActivity", "SendMessage Ack: $obj")
                            if (obj.has("send_message")) {
                                val msgObj = obj.getJSONObject("send_message")
                                val chatModel = parseChatMessage(msgObj)
                                mMessageList.add(0, chatModel)
                                refreshUiMessages()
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
                            Log.d("ChatActivity", "ListOfMessages response: $obj")
                            if (obj.has("thread")) {
                                val jsonArray = obj.getJSONArray("thread")
                                for (i in 0 until jsonArray.length()) {
                                    val msgObj = jsonArray.getJSONObject(i)
                                    val chatModel = parseChatMessage(msgObj)
                                    if (!isDuplicateMessage(chatModel.chatMessageId)) {
                                        mMessageList.add(chatModel)
                                    }
                                }
                                mMessageList.sortByDescending { it.chatMessageId }
                                refreshUiMessages()
                            }
                        } catch (e: Exception) {
                            Log.e("ChatActivity", "List messages error: ${e.message}", e)
                        }
                    }
                }
            }
        )
        
        // Join the engagement room to ensure we are in the loop
        socketManager.joinEngagement(engagementId.toIntOrNull() ?: 0)
    }

    private fun requestMessageHistory() {
        val params = hashMapOf<String, Any>(
            "user_id" to (Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0),
            "thread" to engagementId
        )
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            ?.emitSocketEvent_ListOfMessages(
                SocketConstant.CHANNEL_NAME_LIST_MESSAGE,
                JSONObject(params as Map<*, *>),
                11
            )
    }

    // ── Send Message ──

    private fun sendMessage() {
        val text = uiState.messageText.trim()
        if (text.isEmpty()) return

        val params = hashMapOf<String, Any>(
            "sender_id" to (Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0),
            "receiver_id" to (reciverIDName.toIntOrNull() ?: 0),
            "message" to text,
            "engagement_id" to (engagementId.toIntOrNull() ?: 0),
            "attachment" to "",
            "attachment_type" to "",
            "thumbnail" to ""
        )

        MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            ?.emitSocketEvent_SendMessage(
                SocketConstant.CHANNEL_NAME_SEND_MESSAGE,
                JSONObject(params as Map<*, *>),
                11
            )

        uiState = uiState.copy(messageText = "")
    }

    fun sendDirectMessage(directMsg: String?) {
        if (directMsg.isNullOrEmpty()) return
        val params = hashMapOf<String, Any>(
            "sender_id" to (Preferences.get(this, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0),
            "receiver_id" to (reciverIDName.toIntOrNull() ?: 0),
            "message" to directMsg,
            "engagement_id" to (engagementId.toIntOrNull() ?: 0),
            "attachment" to "",
            "attachment_type" to "",
            "thumbnail" to ""
        )
        MyApplication.REF_SMART_APPLICATION?.getSocketManager()
            ?.emitSocketEvent_SendMessage(
                SocketConstant.CHANNEL_NAME_SEND_MESSAGE,
                JSONObject(params as Map<*, *>),
                11
            )
    }

    // ── Helpers ──

    private fun parseChatMessage(jsonObj: JSONObject): ChatListModel {
        return ChatListModel().apply {
            message = jsonObj.getString("message")
            receiverId = jsonObj.getInt("receiver_id")
            senderId = jsonObj.getInt("sender_id")
            createdAt = jsonObj.getString("created_at")
            chatMessageId = jsonObj.getInt("chat_message_id")
        }
    }

    private fun isDuplicateMessage(messageId: Int?): Boolean {
        return mMessageList.any { it.chatMessageId == messageId }
    }

    private fun refreshUiMessages() {
        uiState = uiState.copy(
            messages = mMessageList.mapNotNull { model ->
                val id = model.chatMessageId ?: return@mapNotNull null
                ChatMessageUi(
                    id = id,
                    message = model.message.orEmpty(),
                    senderId = model.senderId ?: 0,
                    receiverId = model.receiverId ?: 0,
                    createdAt = model.createdAt.orEmpty()
                )
            }
        )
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
    fun onEvent(data: MutableMap<*, *>?) {
        if (data == null) return
        try {
            val message = data["message"]?.toString() ?: return
            val jsonObj = JSONObject(message)
            val chatModel = ChatListModel().apply {
                this.message = jsonObj.getString("message")
                receiverId = Preferences.get(this@ChatActivity, Preferences.KEY_USER_ID)?.toIntOrNull() ?: 0
                senderId = jsonObj.getInt("senderId")
                createdAt = jsonObj.getString("created_at")
                chatMessageId = jsonObj.getInt("chat_message_id")
            }
            if (!isDuplicateMessage(chatModel.chatMessageId)) {
                mMessageList.add(0, chatModel)
                refreshUiMessages()
            }
        } catch (e: Exception) {
            Log.e("ChatActivity", "EventBus error", e)
        }
    }
}
