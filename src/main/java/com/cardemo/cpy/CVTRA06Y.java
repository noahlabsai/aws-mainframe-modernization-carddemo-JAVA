package com.cardemo.cpy;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Java translation of CVTRA06Y.cpy
 * Data-structure for DALYTRANsaction record (RECLN = 350)
 * 01 DALYTRAN-RECORD
 */
@Entity
@Table(name = "DAILY_TRANSACTION")
public class CVTRA06Y {

    /** 05 DALYTRAN-ID PIC X(16) */
    @Id
    @Column(name = "DALYTRAN_ID", length = 16, nullable = false)
    @NotNull @Size(max = 16)
    private String dalytranId = "";

    /** 05 DALYTRAN-TYPE-CD PIC X(02) */
    @Column(name = "DALYTRAN_TYPE_CD", length = 2)
    @Size(max = 2)
    private String dalytranTypeCd = "";

    /** 05 DALYTRAN-CAT-CD PIC 9(04) */
    @Column(name = "DALYTRAN_CAT_CD")
    private int dalytranCatCd;

    /** 05 DALYTRAN-SOURCE PIC X(10) */
    @Column(name = "DALYTRAN_SOURCE", length = 10)
    @Size(max = 10)
    private String dalytranSource = "";

    /** 05 DALYTRAN-DESC PIC X(100) */
    @Column(name = "DALYTRAN_DESC", length = 100)
    @Size(max = 100)
    private String dalytranDesc = "";

    /** 05 DALYTRAN-AMT PIC S9(09)V99 */
    @Column(name = "DALYTRAN_AMT", precision = 11, scale = 2)
    private BigDecimal dalytranAmt = BigDecimal.ZERO;

    /** 05 DALYTRAN-MERCHANT-ID PIC 9(09) */
    @Column(name = "DALYTRAN_MERCHANT_ID")
    private int dalytranMerchantId;

    /** 05 DALYTRAN-MERCHANT-NAME PIC X(50) */
    @Column(name = "DALYTRAN_MERCHANT_NAME", length = 50)
    @Size(max = 50)
    private String dalytranMerchantName = "";

    /** 05 DALYTRAN-MERCHANT-CITY PIC X(50) */
    @Column(name = "DALYTRAN_MERCHANT_CITY", length = 50)
    @Size(max = 50)
    private String dalytranMerchantCity = "";

    /** 05 DALYTRAN-MERCHANT-ZIP PIC X(10) */
    @Column(name = "DALYTRAN_MERCHANT_ZIP", length = 10)
    @Size(max = 10)
    private String dalytranMerchantZip = "";

    /** 05 DALYTRAN-CARD-NUM PIC X(16) */
    @Column(name = "DALYTRAN_CARD_NUM", length = 16)
    @Size(max = 16)
    private String dalytranCardNum = "";

    /** 05 DALYTRAN-ORIG-TS PIC X(26) */
    @Column(name = "DALYTRAN_ORIG_TS", length = 26)
    @Size(max = 26)
    private String dalytranOrigTs = "";

    /** 05 DALYTRAN-PROC-TS PIC X(26) */
    @Column(name = "DALYTRAN_PROC_TS", length = 26)
    @Size(max = 26)
    private String dalytranProcTs = "";

    /** 05 FILLER PIC X(20) - not mapped */

    public CVTRA06Y() {}

    // --- Getters and Setters ---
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

    public int getDalytranMerchantId() { return dalytranMerchantId; }
    public void setDalytranMerchantId(int v) { this.dalytranMerchantId = v; }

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CVTRA06Y that)) return false;
        return Objects.equals(dalytranId, that.dalytranId);
    }

    @Override
    public int hashCode() { return Objects.hash(dalytranId); }

    @Override
    public String toString() {
        return "CVTRA06Y{dalytranId='" + dalytranId + "', amt=" + dalytranAmt + "}";
    }
}
