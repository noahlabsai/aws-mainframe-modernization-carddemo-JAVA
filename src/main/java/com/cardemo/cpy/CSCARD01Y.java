package com.cardemo.cpy;

import jakarta.persistence.*;

/**
 * Entity for CARDDATA VSAM file (Card Cross-Reference record).
 * Maps the CARD-XREF-RECORD copybook fields used by COTRN02C etc.
 */
@Entity
@Table(name = "CARD_XREF")
public class CSCARD01Y {

    @Id
    @Column(name = "XREF_CARD_NUM", length = 16)
    private long xrefCardNum;

    @Column(name = "XREF_CUST_ID")
    private long xrefCustId;

    @Column(name = "XREF_ACCT_ID")
    private long xrefAcctId;

    public CSCARD01Y() {}

    public long getXrefCardNum()  { return xrefCardNum; }
    public void setXrefCardNum(long v) { this.xrefCardNum = v; }

    public long getXrefCustId()   { return xrefCustId; }
    public void setXrefCustId(long v) { this.xrefCustId = v; }

    public long getXrefAcctId()   { return xrefAcctId; }
    public void setXrefAcctId(long v) { this.xrefAcctId = v; }
}
