package com.cardemo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Java translation of CVTRA06Y.cpy - Daily transaction record (RECLN 350).
 * Same structure as TransactionRecord but for daily processing file.
 */
@Entity
@Table(name = "DAILY_TRANSACTION")
public class DailyTransactionRecord {

    @Id
    @Column(name = "DALYTRAN_ID", length = 16, nullable = false)
    private String dalytranId = "";

    @Column(name = "DALYTRAN_TYPE_CD", length = 2)
    private String dalytranTypeCd = "";

    @Column(name = "DALYTRAN_CAT_CD")
    private int dalytranCatCd;

    @Column(name = "DALYTRAN_SOURCE", length = 10)
    private String dalytranSource = "";

    @Column(name = "DALYTRAN_DESC", length = 100)
    private String dalytranDesc = "";

    @Column(name = "DALYTRAN_AMT", precision = 11, scale = 2)
    private BigDecimal dalytranAmt = BigDecimal.ZERO;

    @Column(name = "DALYTRAN_MERCHANT_ID")
    private long dalytranMerchantId;

    @Column(name = "DALYTRAN_MERCHANT_NAME", length = 50)
    private String dalytranMerchantName = "";

    @Column(name = "DALYTRAN_MERCHANT_CITY", length = 50)
    private String dalytranMerchantCity = "";

    @Column(name = "DALYTRAN_MERCHANT_ZIP", length = 10)
    private String dalytranMerchantZip = "";

    @Column(name = "DALYTRAN_CARD_NUM", length = 16)
    private String dalytranCardNum = "";

    @Column(name = "DALYTRAN_ORIG_TS", length = 26)
    private String dalytranOrigTs = "";

    @Column(name = "DALYTRAN_PROC_TS", length = 26)
    private String dalytranProcTs = "";

    public DailyTransactionRecord() {}

    // Getters and setters
    public String getDalytranId() { return dalytranId; }
    public void setDalytranId(String v) { this.dalytranId = v != null ? v : ""; }
    public String getDalytranTypeCd() { return dalytranTypeCd; }
    public void setDalytranTypeCd(String v) { this.dalytranTypeCd = v != null ? v : ""; }
    public int getDalytranCatCd() { return dalytranCatCd; }
    public void setDalytranCatCd(int v) { this.dalytranCatCd = v; }
    public String getDalytranSource() { return dalytranSource; }
    public void setDalytranSource(String v) { this.dalytranSource = v != null ? v : ""; }
    public String getDalytranDesc() { return dalytranDesc; }
    public void setDalytranDesc(String v) { this.dalytranDesc = v != null ? v : ""; }
    public BigDecimal getDalytranAmt() { return dalytranAmt; }
    public void setDalytranAmt(BigDecimal v) { this.dalytranAmt = v != null ? v : BigDecimal.ZERO; }
    public long getDalytranMerchantId() { return dalytranMerchantId; }
    public void setDalytranMerchantId(long v) { this.dalytranMerchantId = v; }
    public String getDalytranMerchantName() { return dalytranMerchantName; }
    public void setDalytranMerchantName(String v) { this.dalytranMerchantName = v != null ? v : ""; }
    public String getDalytranMerchantCity() { return dalytranMerchantCity; }
    public void setDalytranMerchantCity(String v) { this.dalytranMerchantCity = v != null ? v : ""; }
    public String getDalytranMerchantZip() { return dalytranMerchantZip; }
    public void setDalytranMerchantZip(String v) { this.dalytranMerchantZip = v != null ? v : ""; }
    public String getDalytranCardNum() { return dalytranCardNum; }
    public void setDalytranCardNum(String v) { this.dalytranCardNum = v != null ? v : ""; }
    public String getDalytranOrigTs() { return dalytranOrigTs; }
    public void setDalytranOrigTs(String v) { this.dalytranOrigTs = v != null ? v : ""; }
    public String getDalytranProcTs() { return dalytranProcTs; }
    public void setDalytranProcTs(String v) { this.dalytranProcTs = v != null ? v : ""; }
}
