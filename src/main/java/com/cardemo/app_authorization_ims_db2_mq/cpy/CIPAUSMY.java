package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of CIPAUSMY.cpy
 * IMS Payment Authorization Summary layout
 */
public class CIPAUSMY {
    private String cardNumber = "";
    private int totalAuths = 0;
    private double totalAmount = 0.0;
    private int approvedCount = 0;
    private int declinedCount = 0;
    private String lastAuthDate = "";

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String v) { this.cardNumber = v; }
    public int getTotalAuths() { return totalAuths; }
    public void setTotalAuths(int v) { this.totalAuths = v; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double v) { this.totalAmount = v; }
    public int getApprovedCount() { return approvedCount; }
    public void setApprovedCount(int v) { this.approvedCount = v; }
    public int getDeclinedCount() { return declinedCount; }
    public void setDeclinedCount(int v) { this.declinedCount = v; }
    public String getLastAuthDate() { return lastAuthDate; }
    public void setLastAuthDate(String v) { this.lastAuthDate = v; }
}
