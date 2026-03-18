package com.inride.client.presentation.incomingcall

class NotificationMessageRequest {
    var myid: String? = null
    var mypassword: String? = null
    var domain: String? = null
    var otheruseruri: String? = null
    var otherusername: String? = null

    constructor()

    constructor(
        myid: String?,
        mypassword: String?,
        domain: String?,
        otheruseruri: String?,
        otherusername: String?
    ) {
        this.myid = myid
        this.mypassword = mypassword
        this.domain = domain
        this.otheruseruri = otheruseruri
        this.otherusername = otherusername
    }
}
