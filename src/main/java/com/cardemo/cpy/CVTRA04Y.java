package com.cardemo.cpy;

/**
 * Java translation of CVTRA04Y.cpy
 * Data-structure for transaction category type (RECLN = 60)
 */
public class CVTRA04Y {
    // TRAN-CAT-KEY
    private String tranTypeCd = "";      // PIC X(02)
    private int tranCatCd;               // PIC 9(04)
    // TRAN-CAT-TYPE-DESC
    private String tranCatTypeDesc = ""; // PIC X(50)

    public CVTRA04Y() {}

    public String getTranTypeCd() { return tranTypeCd; }
    public void setTranTypeCd(String v) { this.tranTypeCd = v; }
    public int getTranCatCd() { return tranCatCd; }
    public void setTranCatCd(int v) { this.tranCatCd = v; }
    public String getTranCatTypeDesc() { return tranCatTypeDesc; }
    public void setTranCatTypeDesc(String v) { this.tranCatTypeDesc = v; }
}
