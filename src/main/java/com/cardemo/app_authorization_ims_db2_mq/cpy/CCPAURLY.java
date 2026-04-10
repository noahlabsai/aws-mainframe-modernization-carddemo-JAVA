package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of CCPAURLY.cpy
 * Payment Authorization Reply layout
 */
public class CCPAURLY {
    private String replyCode = "";
    private String replyMessage = "";
    private String authorizationId = "";
    private String responseTimestamp = "";

    public String getReplyCode() { return replyCode; }
    public void setReplyCode(String v) { this.replyCode = v; }
    public String getReplyMessage() { return replyMessage; }
    public void setReplyMessage(String v) { this.replyMessage = v; }
    public String getAuthorizationId() { return authorizationId; }
    public void setAuthorizationId(String v) { this.authorizationId = v; }
    public String getResponseTimestamp() { return responseTimestamp; }
    public void setResponseTimestamp(String v) { this.responseTimestamp = v; }
}
