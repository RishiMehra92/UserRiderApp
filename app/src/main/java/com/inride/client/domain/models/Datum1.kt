package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Datum1 {
    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("freshdesk_ticket_id")
    @Expose
    var freshdeskTicketId: Int? = null

    @SerializedName("engagement_id")
    @Expose
    var engagementId: Int? = null

    @SerializedName("source")
    @Expose
    var source: Int? = null

    @SerializedName("priority")
    @Expose
    var priority: Int? = null

    @SerializedName("requestor_name")
    @Expose
    var requestorName: String? = null

    @SerializedName("subject")
    @Expose
    var subject: String? = null

    @SerializedName("description")
    @Expose
    var description: String? = null

    @SerializedName("user_email")
    @Expose
    var userEmail: String? = null

    @SerializedName("status")
    @Expose
    var status: Int? = null

    @SerializedName("updated_status")
    @Expose
    var updatedStatus: Any? = null

    @SerializedName("updated_by")
    @Expose
    var updatedBy: Any? = null

    @SerializedName("updated_at")
    @Expose
    var updatedAt: Any? = null

    @SerializedName("tags")
    @Expose
    var tags: String? = null

    @SerializedName("support_id")
    @Expose
    var supportId: Int? = null

    @SerializedName("created_at")
    @Expose
    var createdAt: String? = null

    @SerializedName("ticket_from")
    @Expose
    var ticketFrom: Int? = null

    @SerializedName("commit_id")
    @Expose
    var commitId: Any? = null

    @SerializedName("ticket_id")
    @Expose
    var ticketId: Any? = null

    @SerializedName("comment")
    @Expose
    var comment: String? = null

    @SerializedName("comment_date")
    @Expose
    var commentDate: Any? = null

    @SerializedName("created_by")
    @Expose
    var createdBy: Any? = null

    @SerializedName("name")
    @Expose
    var name: Any? = null

    @SerializedName("ticket_status")
    @Expose
    var ticket_status: Int? = null

    @SerializedName("last_message_on")
    @Expose
    var last_message_on: String? = null

    @SerializedName("message_type")
    @Expose
    var message_type: String? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("un_read_message")
    @Expose
    var un_read_message: Int? = null
}
