package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Java translation of CVTRA05Y.cpy - Transaction record (RECLN 350).
 */
@Entity
@Table(name = "TRANSACTION")
public class TransactionRecord {

    @Id
    @Column(name = "TRAN_ID", length = 16, nullable = false)
    @NotNull @Size(max = 16)
    private String tranId = "";

    @Column(name = "TRAN_TYPE_CD", length = 2)
    @Size(max = 2)
    private String tranTypeCd = "";

    @Column(name = "TRAN_CAT_CD")
    private int tranCatCd;

    @Column(name = "TRAN_SOURCE", length = 10)
    @Size(max = 10)
    private String tranSource = "";

    @Column(name = "TRAN_DESC", length = 100)
    @Size(max = 100)
    private String tranDesc = "";

    @Column(name = "TRAN_AMT", precision = 11, scale = 2)
    private BigDecimal tranAmt = BigDecimal.ZERO;

    @Column(name = "TRAN_MERCHANT_ID")
    private long tranMerchantId;

    @Column(name = "TRAN_MERCHANT_NAME", length = 50)
    @Size(max = 50)
    private String tranMerchantName = "";

    @Column(name = "TRAN_MERCHANT_CITY", length = 50)
    @Size(max = 50)
    private String tranMerchantCity = "";

    @Column(name = "TRAN_MERCHANT_ZIP", length = 10)
    @Size(max = 10)
    private String tranMerchantZip = "";

    @Column(name = "TRAN_CARD_NUM", length = 16)
    @Size(max = 16)
    private String tranCardNum = "";

    @Column(name = "TRAN_ORIG_TS", length = 26)
    @Size(max = 26)
    private String tranOrigTs = "";

    @Column(name = "TRAN_PROC_TS", length = 26)
    @Size(max = 26)
    private String tranProcTs = "";

    public TransactionRecord() {}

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
    public long getTranMerchantId() { return tranMerchantId; }
    public void setTranMerchantId(long v) { this.tranMerchantId = v; }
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
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(tranId, ((TransactionRecord) o).tranId);
    }

    @Override
    public int hashCode() { return Objects.hash(tranId); }
}
