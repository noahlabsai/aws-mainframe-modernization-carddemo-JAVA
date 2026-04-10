package com.cardemo.cpy;

/**
 * Java translation of CVTRA03Y.cpy
 * Data-structure for transaction type (RECLN = 60)
 */
public class CVTRA03Y {
    private String tranType = "";     // PIC X(02)
    private String tranTypeDesc = ""; // PIC X(50)

    public CVTRA03Y() {}

    public String getTranType() { return tranType; }
    public void setTranType(String v) { this.tranType = v; }
    public String getTranTypeDesc() { return tranTypeDesc; }
    public void setTranTypeDesc(String v) { this.tranTypeDesc = v; }
}
