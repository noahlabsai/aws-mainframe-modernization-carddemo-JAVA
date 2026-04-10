package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of CCPAUERY.cpy
 * Payment Authorization Error Record layout
 */
public class CCPAUERY {
    private String errorCode = "";
    private String errorMessage = "";
    private String errorTimestamp = "";
    private String errorSource = "";

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String v) { this.errorCode = v; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String v) { this.errorMessage = v; }
    public String getErrorTimestamp() { return errorTimestamp; }
    public void setErrorTimestamp(String v) { this.errorTimestamp = v; }
    public String getErrorSource() { return errorSource; }
    public void setErrorSource(String v) { this.errorSource = v; }
}
