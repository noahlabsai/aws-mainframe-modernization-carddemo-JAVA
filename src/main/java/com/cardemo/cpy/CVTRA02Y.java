package com.cardemo.cpy;

import java.math.BigDecimal;

/**
 * Java translation of CVTRA02Y.cpy
 * Data-structure for disclosure group (RECLN = 50)
 */
public class CVTRA02Y {
    // DIS-GROUP-KEY
    private String disAcctGroupId = ""; // PIC X(10)
    private String disTranTypeCd = "";  // PIC X(02)
    private int disTranCatCd;           // PIC 9(04)
    // DIS-INT-RATE
    private BigDecimal disIntRate = BigDecimal.ZERO; // PIC S9(04)V99

    public CVTRA02Y() {}

    public String getDisAcctGroupId() { return disAcctGroupId; }
    public void setDisAcctGroupId(String v) { this.disAcctGroupId = v; }
    public String getDisTranTypeCd() { return disTranTypeCd; }
    public void setDisTranTypeCd(String v) { this.disTranTypeCd = v; }
    public int getDisTranCatCd() { return disTranCatCd; }
    public void setDisTranCatCd(int v) { this.disTranCatCd = v; }
    public BigDecimal getDisIntRate() { return disIntRate; }
    public void setDisIntRate(BigDecimal v) { this.disIntRate = v; }
}
