package com.inride.client.presentation.incomingcall

class ChatNotificationRequest {
    var user_id: Int = 0
    var notification_flag: Int = 0
    var notification_title: String? = null
    var notification_message: String? = null
    var access_token: String? = null
    var user_type: Int = 0
    var sender_name: String? = null
    var sender_image: String? = null

    constructor()

    constructor(
        user_id: Int,
        notification_flag: Int,
        notification_title: String?,
        notification_message: String?,
        access_token: String?,
        user_type: Int,
        sender_name: String?,
        sender_image: String?
    ) {
        this.user_id = user_id
        this.notification_flag = notification_flag
        this.notification_title = notification_title
        this.notification_message = notification_message
        this.access_token = access_token
        this.user_type = user_type
        this.sender_name = sender_name
        this.sender_image = sender_image
    }
}
