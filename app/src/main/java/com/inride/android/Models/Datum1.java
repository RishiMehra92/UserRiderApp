package com.inride.android.Models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum1 {
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("freshdesk_ticket_id")
    @Expose
    private Integer freshdeskTicketId;
    @SerializedName("engagement_id")
    @Expose
    private Integer engagementId;
    @SerializedName("source")
    @Expose
    private Integer source;
    @SerializedName("priority")
    @Expose
    private Integer priority;
    @SerializedName("requestor_name")
    @Expose
    private String requestorName;
    @SerializedName("subject")
    @Expose
    private String subject;
    @SerializedName("description")
    @Expose
    private String description;
    @SerializedName("user_email")
    @Expose
    private String userEmail;
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("updated_status")
    @Expose
    private Object updatedStatus;
    @SerializedName("updated_by")
    @Expose
    private Object updatedBy;
    @SerializedName("updated_at")
    @Expose
    private Object updatedAt;
    @SerializedName("tags")
    @Expose
    private String tags;
    @SerializedName("support_id")
    @Expose
    private Integer supportId;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("ticket_from")
    @Expose
    private Integer ticketFrom;
    @SerializedName("commit_id")
    @Expose
    private Object commitId;
    @SerializedName("ticket_id")
    @Expose
    private Object ticketId;
    @SerializedName("comment")
    @Expose
    private Object comment;
    @SerializedName("comment_date")
    @Expose
    private Object commentDate;
    @SerializedName("created_by")
    @Expose
    private Object createdBy;
    @SerializedName("name")
    @Expose
    private Object name;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFreshdeskTicketId() {
        return freshdeskTicketId;
    }

    public void setFreshdeskTicketId(Integer freshdeskTicketId) {
        this.freshdeskTicketId = freshdeskTicketId;
    }

    public Integer getEngagementId() {
        return engagementId;
    }

    public void setEngagementId(Integer engagementId) {
        this.engagementId = engagementId;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getRequestorName() {
        return requestorName;
    }

    public void setRequestorName(String requestorName) {
        this.requestorName = requestorName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Object getUpdatedStatus() {
        return updatedStatus;
    }

    public void setUpdatedStatus(Object updatedStatus) {
        this.updatedStatus = updatedStatus;
    }

    public Object getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Object updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Object getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Object updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Integer getSupportId() {
        return supportId;
    }

    public void setSupportId(Integer supportId) {
        this.supportId = supportId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getTicketFrom() {
        return ticketFrom;
    }

    public void setTicketFrom(Integer ticketFrom) {
        this.ticketFrom = ticketFrom;
    }

    public Object getCommitId() {
        return commitId;
    }

    public void setCommitId(Object commitId) {
        this.commitId = commitId;
    }

    public Object getTicketId() {
        return ticketId;
    }

    public void setTicketId(Object ticketId) {
        this.ticketId = ticketId;
    }

    public Object getComment() {
        return comment;
    }

    public void setComment(Object comment) {
        this.comment = comment;
    }

    public Object getCommentDate() {
        return commentDate;
    }

    public void setCommentDate(Object commentDate) {
        this.commentDate = commentDate;
    }

    public Object getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Object createdBy) {
        this.createdBy = createdBy;
    }

    public Object getName() {
        return name;
    }

    public void setName(Object name) {
        this.name = name;
    }

}
