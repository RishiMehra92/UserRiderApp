package com.inride.client.core.notifications.incomingcall

data class NotificationMessageRequest(
    var myid: String? = null,
    var mypassword: String? = null,
    var domain: String? = null,
    var otheruseruri: String? = null,
    var otherusername: String? = null
)
