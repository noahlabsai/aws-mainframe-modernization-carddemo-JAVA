package com.cardemo.cpy;

import java.math.BigDecimal;

/**
 * Java translation of CVTRA01Y.cpy
 * Data-structure for transaction category balance (RECLN = 50)
 */
public class CVTRA01Y {
    // TRAN-CAT-KEY
    private long trancatAcctId;       // PIC 9(11)
    private String trancatTypeCd = ""; // PIC X(02)
    private int trancatCd;            // PIC 9(04)
    // TRAN-CAT-BAL
    private BigDecimal tranCatBal = BigDecimal.ZERO; // PIC S9(09)V99

    public CVTRA01Y() {}

    public long getTrancatAcctId() { return trancatAcctId; }
    public void setTrancatAcctId(long v) { this.trancatAcctId = v; }
    public String getTrancatTypeCd() { return trancatTypeCd; }
    public void setTrancatTypeCd(String v) { this.trancatTypeCd = v; }
    public int getTrancatCd() { return trancatCd; }
    public void setTrancatCd(int v) { this.trancatCd = v; }
    public BigDecimal getTranCatBal() { return tranCatBal; }
    public void setTranCatBal(BigDecimal v) { this.tranCatBal = v; }
}
