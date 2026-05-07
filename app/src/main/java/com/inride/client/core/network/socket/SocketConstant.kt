package com.inride.client.core.network.socket

object SocketConstant {
    @JvmField
    var SERVER_URL = "https://api.inride-admin.com"

    @JvmField
    val CHANNEL_NAME_WHILE_RIDE = "update_customer_ride_location"

    @JvmField
    val CHANNEL_NAME = "update_driver_location"

    @JvmField
    val CHANNEL_NAME_SEND_MESSAGE = "send_message"

    @JvmField
    val CHANNEL_CHAT_ON_ENGAGEMENT = "chat_on_engagement"

    @JvmField
    val CHANNEL_GET_SUPPORT_LIST = "getEngagementChatHistory"

    @JvmField
    val CHANNEL_NAME_LIST_MESSAGE = "list_of_message"

    @JvmField
    var SERVER_URL_REQUEST = "http://40.172.238.170:5013"

    /** Socket path for chat / support (from config: "chat_socket_path") */
    @JvmField
    var CHAT_SOCKET_PATH: String? = null

    /** Socket path for rides / driver tracking (from config: "rides_socket_path") */
    @JvmField
    var RIDES_SOCKET_PATH: String? = null

    @JvmField
    val CHANNEL_DRIVER_LOOKUP = "driver_lookup"
}
