package com.inride.client.core.fcm

interface NotificationConstant {
    companion object {
        const val KEY_DEEPINDEX = "deepindex"
        const val KEY_TAB_INDEX = "tab_index"
        const val KEY_PLAY_SOUND = "play_sound"
        const val KEY_URL = "url"
        const val KEY_SHOW_DIALOG = "show_dialog"
        const val KEY_SHOW_PUSH = "show_push"

        const val KEY_FLAG = "flag"
        const val KEY_MESSAGE = "message"
        const val TO_PAY = "to_pay"
        const val KEY_TITLE = "title"
        const val KEY_ERROR = "error"

        const val NOTIF_CHANNEL_DEFAULT = "inride_alerts_v1"
        const val NOTIF_CHANNEL_SILENT = "inride_silent_v1"
        const val NOTIF_CHANNEL_RIDE_CANCELLED = "customer_ride_cancelled_channel_v2"
        // Legacy channel ID — deleted on first run to force re-creation with correct sound
        const val NOTIF_CHANNEL_RIDE_CANCELLED_LEGACY = "customer_ride_cancelled_channel_v1"
        const val KEY_ETA = "eta"
        const val KEY_LATITUDE = "latitude"
        const val KEY_LONGITUDE = "longitude"
        const val KEY_NOTIFICATION_ID = "notification_id"
        const val KEY_PHONE_NO = "phone_no"
        const val KEY_PUSH_CLICKED = "push_clicked"
        const val KEY_PRODUCT_TYPE = "product_type"
        const val KEY_POST_ID = "post_id"
        const val KEY_POST_NOTIFICATION_ID = "post_notification_id"
        const val KEY_DELIVERY_ID = "delivery_id"
        const val RATING_NOTIFICATION_ID = 1001
        const val DRIVER_CANCEL_NOTIFICATION_ID = 3007
        const val KEY_DRIVER_CANCEL_ENGAGEMENT_ID = "KEY_DRIVER_CANCEL_ENGAGEMENT_ID"
        const val CHAT_NOTIFICATION_CLICK = "chat_notification_clicked"
    }
}
