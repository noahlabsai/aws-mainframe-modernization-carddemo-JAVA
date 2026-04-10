package com.cardemo.cpy;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entity for TRANSACT VSAM file (Transaction record).
 * Maps the TRAN-RECORD copybook fields used by COTRN00C, COTRN01C, COTRN02C.
 */
@Entity
@Table(name = "TRANSACT")
public class CSTRAN01Y {

    @Id
    @Column(name = "TRAN_ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long tranId;

    @Column(name = "TRAN_CARD_NUM")
    private long tranCardNum;

    @Column(name = "TRAN_TYPE_CODE", length = 2)
    private String tranTypeCode;

    @Column(name = "TRAN_CAT_CODE")
    private int tranCatCode;

    @Column(name = "TRAN_SOURCE", length = 10)
    private String tranSource;

    @Column(name = "TRAN_DESC", length = 100)
    private String tranDesc;

    @Column(name = "TRAN_AMT", precision = 11, scale = 2)
    private BigDecimal tranAmt;

    @Column(name = "TRAN_MERCH_ID")
    private int tranMerchId;

    @Column(name = "TRAN_MERCH_NAME", length = 50)
    private String tranMerchName;

    @Column(name = "TRAN_MERCH_CITY", length = 30)
    private String tranMerchCity;

    @Column(name = "TRAN_MERCH_ZIP", length = 10)
    private String tranMerchZip;

    @Column(name = "TRAN_ORIG_TS")
    private Timestamp tranOrigTs;

    @Column(name = "TRAN_PROC_TS")
    private Timestamp tranProcTs;

    public CSTRAN01Y() {}

    // Getters and setters
    public long getTranId() { return tranId; }
    public void setTranId(long v) { this.tranId = v; }

    public long getTranCardNum() { return tranCardNum; }
    public void setTranCardNum(long v) { this.tranCardNum = v; }

    public String getTranTypeCode() { return tranTypeCode; }
    public void setTranTypeCode(String v) { this.tranTypeCode = v; }

    public int getTranCatCode() { return tranCatCode; }
    public void setTranCatCode(int v) { this.tranCatCode = v; }

    public String getTranSource() { return tranSource; }
    public void setTranSource(String v) { this.tranSource = v; }

    public String getTranDesc() { return tranDesc; }
    public void setTranDesc(String v) { this.tranDesc = v; }

    public BigDecimal getTranAmt() { return tranAmt; }
    public void setTranAmt(BigDecimal v) { this.tranAmt = v; }

    public int getTranMerchId() { return tranMerchId; }
    public void setTranMerchId(int v) { this.tranMerchId = v; }

    public String getTranMerchName() { return tranMerchName; }
    public void setTranMerchName(String v) { this.tranMerchName = v; }

    public String getTranMerchCity() { return tranMerchCity; }
    public void setTranMerchCity(String v) { this.tranMerchCity = v; }

    public String getTranMerchZip() { return tranMerchZip; }
    public void setTranMerchZip(String v) { this.tranMerchZip = v; }

    public Timestamp getTranOrigTs() { return tranOrigTs; }
    public void setTranOrigTs(Timestamp v) { this.tranOrigTs = v; }

    public Timestamp getTranProcTs() { return tranProcTs; }
    public void setTranProcTs(Timestamp v) { this.tranProcTs = v; }
}
