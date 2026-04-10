package com.cardemo.cpy;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Java translation of CVTRA05Y.cpy
 * Data-structure for TRANsaction record (RECLN = 350)
 * 01 TRAN-RECORD
 */
@Entity
@Table(name = "TRANSACTION")
public class CVTRA05Y {

    /** 05 TRAN-ID PIC X(16) */
    @Id
    @Column(name = "TRAN_ID", length = 16, nullable = false)
    @NotNull @Size(max = 16)
    private String tranId = "";

    /** 05 TRAN-TYPE-CD PIC X(02) */
    @Column(name = "TRAN_TYPE_CD", length = 2)
    @Size(max = 2)
    private String tranTypeCd = "";

    /** 05 TRAN-CAT-CD PIC 9(04) */
    @Column(name = "TRAN_CAT_CD")
    private int tranCatCd;

    /** 05 TRAN-SOURCE PIC X(10) */
    @Column(name = "TRAN_SOURCE", length = 10)
    @Size(max = 10)
    private String tranSource = "";

    /** 05 TRAN-DESC PIC X(100) */
    @Column(name = "TRAN_DESC", length = 100)
    @Size(max = 100)
    private String tranDesc = "";

    /** 05 TRAN-AMT PIC S9(09)V99 */
    @Column(name = "TRAN_AMT", precision = 11, scale = 2)
    private BigDecimal tranAmt = BigDecimal.ZERO;

    /** 05 TRAN-MERCHANT-ID PIC 9(09) */
    @Column(name = "TRAN_MERCHANT_ID")
    private int tranMerchantId;

    /** 05 TRAN-MERCHANT-NAME PIC X(50) */
    @Column(name = "TRAN_MERCHANT_NAME", length = 50)
    @Size(max = 50)
    private String tranMerchantName = "";

    /** 05 TRAN-MERCHANT-CITY PIC X(50) */
    @Column(name = "TRAN_MERCHANT_CITY", length = 50)
    @Size(max = 50)
    private String tranMerchantCity = "";

    /** 05 TRAN-MERCHANT-ZIP PIC X(10) */
    @Column(name = "TRAN_MERCHANT_ZIP", length = 10)
    @Size(max = 10)
    private String tranMerchantZip = "";

    /** 05 TRAN-CARD-NUM PIC X(16) */
    @Column(name = "TRAN_CARD_NUM", length = 16)
    @Size(max = 16)
    private String tranCardNum = "";

    /** 05 TRAN-ORIG-TS PIC X(26) */
    @Column(name = "TRAN_ORIG_TS", length = 26)
    @Size(max = 26)
    private String tranOrigTs = "";

    /** 05 TRAN-PROC-TS PIC X(26) */
    @Column(name = "TRAN_PROC_TS", length = 26)
    @Size(max = 26)
    private String tranProcTs = "";

    /** 05 FILLER PIC X(20) - not mapped */

    public CVTRA05Y() {}

    // --- Getters and Setters ---
    public String getTranId() { return tranId; }
    public void setTranId(String v) { this.tranId = v != null ? v : ""; }

    public String getTranTypeCd() { return tranTypeCd; }
    public void setTranTypeCd(String v) { this.tranTypeCd = v != null ? v : ""; }

    public int getTranCatCd() { return tranCatCd; }
    public void setTranCatCd(int v) { this.tranCatCd = v; }

    public String getTranSource() { return tranSource; }
    public void setTranSource(String v) { this.tranSource = v != null ? v : ""; }

    public String getTranDesc() { return tranDesc; }
    public void setTranDesc(String v) { this.tranDesc = v != null ? v : ""; }

    public BigDecimal getTranAmt() { return tranAmt; }
    public void setTranAmt(BigDecimal v) { this.tranAmt = v != null ? v : BigDecimal.ZERO; }

    public int getTranMerchantId() { return tranMerchantId; }
    public void setTranMerchantId(int v) { this.tranMerchantId = v; }

    public String getTranMerchantName() { return tranMerchantName; }
    public void setTranMerchantName(String v) { this.tranMerchantName = v != null ? v : ""; }

    public String getTranMerchantCity() { return tranMerchantCity; }
    public void setTranMerchantCity(String v) { this.tranMerchantCity = v != null ? v : ""; }

    public String getTranMerchantZip() { return tranMerchantZip; }
    public void setTranMerchantZip(String v) { this.tranMerchantZip = v != null ? v : ""; }

    public String getTranCardNum() { return tranCardNum; }
    public void setTranCardNum(String v) { this.tranCardNum = v != null ? v : ""; }

    public String getTranOrigTs() { return tranOrigTs; }
    public void setTranOrigTs(String v) { this.tranOrigTs = v != null ? v : ""; }

    public String getTranProcTs() { return tranProcTs; }
    public void setTranProcTs(String v) { this.tranProcTs = v != null ? v : ""; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CVTRA05Y that)) return false;
        return Objects.equals(tranId, that.tranId);
    }

    @Override
    public int hashCode() { return Objects.hash(tranId); }

    @Override
    public String toString() {
        return "CVTRA05Y{tranId='" + tranId + "', amt=" + tranAmt + "}";
    }
}
