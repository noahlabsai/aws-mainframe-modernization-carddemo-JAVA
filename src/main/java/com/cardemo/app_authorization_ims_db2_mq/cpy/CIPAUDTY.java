package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of CIPAUDTY.cpy
 * IMS Payment Authorization Detail layout
 */
public class CIPAUDTY {
    private String authId = "";
    private String cardNumber = "";
    private String accountId = "";
    private double authAmount = 0.0;
    private String authDate = "";
    private String authTime = "";
    private String authStatus = "";
    private String merchantId = "";
    private String merchantName = "";
    private String responseCode = "";

    public String getAuthId() { return authId; }
    public void setAuthId(String v) { this.authId = v; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String v) { this.cardNumber = v; }
    public String getAccountId() { return accountId; }
    public void setAccountId(String v) { this.accountId = v; }
    public double getAuthAmount() { return authAmount; }
    public void setAuthAmount(double v) { this.authAmount = v; }
    public String getAuthDate() { return authDate; }
    public void setAuthDate(String v) { this.authDate = v; }
    public String getAuthTime() { return authTime; }
    public void setAuthTime(String v) { this.authTime = v; }
    public String getAuthStatus() { return authStatus; }
    public void setAuthStatus(String v) { this.authStatus = v; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String v) { this.merchantId = v; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String v) { this.merchantName = v; }
    public String getResponseCode() { return responseCode; }
    public void setResponseCode(String v) { this.responseCode = v; }
}
