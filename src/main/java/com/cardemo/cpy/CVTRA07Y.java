package com.cardemo.cpy;

import java.math.BigDecimal;

/**
 * Java translation of CVTRA07Y.cpy
 * Reporting data structure for transaction report
 * 01 REPORT-NAME-HEADER / REPORT-DATE-HEADER / REPORT-HEADER / REPORT-DATA
 */
public class CVTRA07Y {

    // --- 01 REPORT-NAME-HEADER ---
    /** 05 REPT-SHORT-NAME PIC X(38) VALUE 'DALYREPT' */
    public static final String REPT_SHORT_NAME = "DALYREPT";
    /** 05 REPT-LONG-NAME PIC X(40) VALUE 'Daily Transaction Report' */
    public static final String REPT_LONG_NAME = "Daily Transaction Report";
    /** 05 REPT-DATE-HEADER PIC X(16) VALUE 'Report Date:' */
    public static final String REPT_DATE_HEADER = "Report Date:";

    // --- 01 REPORT-HEADER ---
    private String reptHeaderTranId = "Transaction ID  ";
    private String reptHeaderTypeCd = "Tp";
    private String reptHeaderCatCd = "Cat ";
    private String reptHeaderSource = "Source    ";
    private String reptHeaderAmt = "Amount       ";
    private String reptHeaderDesc = "Description";
    private String reptHeaderCardNum = "Card Number     ";
    private String reptHeaderMerchant = "Merchant Name";

    // --- 01 REPORT-DATA (per-line) ---
    private String reptTranId = "";
    private String reptTypeCd = "";
    private int reptCatCd;
    private String reptSource = "";
    private BigDecimal reptAmt = BigDecimal.ZERO;
    private String reptDesc = "";
    private String reptCardNum = "";
    private String reptMerchantName = "";
    private String reptMerchantCity = "";
    private String reptMerchantZip = "";

    // --- Report date ---
    private String reptCurDate = "";
    private String reptCurTime = "";
    private int reptPageNum;

    public CVTRA07Y() {}

    // --- Getters and Setters ---
    public String getReptTranId() { return reptTranId; }
    public void setReptTranId(String v) { this.reptTranId = v != null ? v : ""; }

    public String getReptTypeCd() { return reptTypeCd; }
    public void setReptTypeCd(String v) { this.reptTypeCd = v != null ? v : ""; }

    public int getReptCatCd() { return reptCatCd; }
    public void setReptCatCd(int v) { this.reptCatCd = v; }

    public String getReptSource() { return reptSource; }
    public void setReptSource(String v) { this.reptSource = v != null ? v : ""; }

    public BigDecimal getReptAmt() { return reptAmt; }
    public void setReptAmt(BigDecimal v) { this.reptAmt = v != null ? v : BigDecimal.ZERO; }

    public String getReptDesc() { return reptDesc; }
    public void setReptDesc(String v) { this.reptDesc = v != null ? v : ""; }

    public String getReptCardNum() { return reptCardNum; }
    public void setReptCardNum(String v) { this.reptCardNum = v != null ? v : ""; }

    public String getReptMerchantName() { return reptMerchantName; }
    public void setReptMerchantName(String v) { this.reptMerchantName = v != null ? v : ""; }

    public String getReptMerchantCity() { return reptMerchantCity; }
    public void setReptMerchantCity(String v) { this.reptMerchantCity = v != null ? v : ""; }

    public String getReptMerchantZip() { return reptMerchantZip; }
    public void setReptMerchantZip(String v) { this.reptMerchantZip = v != null ? v : ""; }

    public String getReptCurDate() { return reptCurDate; }
    public void setReptCurDate(String v) { this.reptCurDate = v != null ? v : ""; }

    public String getReptCurTime() { return reptCurTime; }
    public void setReptCurTime(String v) { this.reptCurTime = v != null ? v : ""; }

    public int getReptPageNum() { return reptPageNum; }
    public void setReptPageNum(int v) { this.reptPageNum = v; }

    /** Format a report header line */
    public String formatHeaderLine() {
        return String.format("%-16s %-2s %-4s %-10s %13s %-100s %-16s %-50s",
                reptHeaderTranId, reptHeaderTypeCd, reptHeaderCatCd,
                reptHeaderSource, reptHeaderAmt, reptHeaderDesc,
                reptHeaderCardNum, reptHeaderMerchant);
    }

    /** Format a report data line */
    public String formatDataLine() {
        return String.format("%-16s %-2s %04d %-10s %13.2f %-100s %-16s %-50s",
                reptTranId, reptTypeCd, reptCatCd, reptSource,
                reptAmt, reptDesc, reptCardNum, reptMerchantName);
    }
}
