package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CVACT03Y.cpy - Card cross-reference (RECLN 50).
 * Maps exactly to the COBOL CARD-XREF-RECORD data structure.
 */
@Entity
@Table(name = "CARD_XREF")
public class CardXrefRecord {

    /** XREF-CARD-NUM PIC X(16) */
    @Id
    @Column(name = "XREF_CARD_NUM", length = 16, nullable = false)
    @NotNull
    @Size(max = 16)
    private String xrefCardNum = "";

    /** XREF-CUST-ID PIC 9(09) */
    @Column(name = "XREF_CUST_ID", nullable = false)
    private long xrefCustId;

    /** XREF-ACCT-ID PIC 9(11) */
    @Column(name = "XREF_ACCT_ID", nullable = false)
    private long xrefAcctId;

    // FILLER PIC X(14) - not mapped, padding only

    public CardXrefRecord() {}

    // --- Getters and Setters ---

    public String getXrefCardNum() { return xrefCardNum; }
    public void setXrefCardNum(String xrefCardNum) {
        this.xrefCardNum = xrefCardNum != null ? xrefCardNum : "";
    }

    public long getXrefCustId() { return xrefCustId; }
    public void setXrefCustId(long xrefCustId) { this.xrefCustId = xrefCustId; }

    public long getXrefAcctId() { return xrefAcctId; }
    public void setXrefAcctId(long xrefAcctId) { this.xrefAcctId = xrefAcctId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CardXrefRecord that = (CardXrefRecord) o;
        return Objects.equals(xrefCardNum, that.xrefCardNum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(xrefCardNum);
    }

    @Override
    public String toString() {
        return "CardXrefRecord{" +
                "xrefCardNum='" + xrefCardNum + '\'' +
                ", xrefCustId=" + xrefCustId +
                ", xrefAcctId=" + xrefAcctId +
                '}';
    }
}
