
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class APP_TEXT {

    @SerializedName("SESSION_TEXT")
    @Expose
    private SESSION_TEXT session_text;

    @SerializedName("MORE_OFFER")
    @Expose
    private MORE_OFFER more_offer;

    public MORE_OFFER getMore_offer() {
        return more_offer;
    }

    public void setMore_offer(MORE_OFFER more_offer) {
        this.more_offer = more_offer;
    }

    public SESSION_TEXT getSession_text() {
        return session_text;
    }

    public void setSession_text(SESSION_TEXT session_text) {
        this.session_text = session_text;
    }
}
