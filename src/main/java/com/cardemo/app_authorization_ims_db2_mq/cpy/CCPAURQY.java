package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of CCPAURQY.cpy
 * Payment Authorization Request layout
 */
public class CCPAURQY {
    private String requestId = "";
    private String cardNumber = "";
    private String merchantId = "";
    private String merchantName = "";
    private double requestAmount = 0.0;
    private String requestTimestamp = "";
    private String currencyCode = "USD";

    public String getRequestId() { return requestId; }
    public void setRequestId(String v) { this.requestId = v; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String v) { this.cardNumber = v; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String v) { this.merchantId = v; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String v) { this.merchantName = v; }
    public double getRequestAmount() { return requestAmount; }
    public void setRequestAmount(double v) { this.requestAmount = v; }
    public String getRequestTimestamp() { return requestTimestamp; }
    public void setRequestTimestamp(String v) { this.requestTimestamp = v; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String v) { this.currencyCode = v; }
}
