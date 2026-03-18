package com.inride.client.incomingcall;

public class NotificationMessageRequest {
    private String myid;
    private String mypassword;
    private String domain;
    private String otheruseruri;
    private String otherusername;

    public NotificationMessageRequest() {

    }

    public String getMyid() {
        return myid;
    }

    public void setMyid(String myid) {
        this.myid = myid;
    }

    public String getMypassword() {
        return mypassword;
    }

    public void setMypassword(String mypassword) {
        this.mypassword = mypassword;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getOtheruseruri() {
        return otheruseruri;
    }

    public void setOtheruseruri(String otheruseruri) {
        this.otheruseruri = otheruseruri;
    }

    public String getOtherusername() {
        return otherusername;
    }

    public void setOtherusername(String otherusername) {
        this.otherusername = otherusername;
    }
}