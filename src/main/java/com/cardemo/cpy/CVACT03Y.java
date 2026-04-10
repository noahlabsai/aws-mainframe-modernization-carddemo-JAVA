package com.cardemo.cpy;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CVACT03Y.cpy
 * Data-structure for card xref (RECLN 50)
 * 01 CARD-XREF-RECORD
 */
@Entity
@Table(name = "CARD_XREF")
public class CVACT03Y {

    /** 05 XREF-CARD-NUM PIC X(16) */
    @Id
    @Column(name = "XREF_CARD_NUM", length = 16, nullable = false)
    @NotNull @Size(max = 16)
    private String xrefCardNum = "";

    /** 05 XREF-CUST-ID PIC 9(09) */
    @Column(name = "XREF_CUST_ID", nullable = false)
    private int xrefCustId;

    /** 05 XREF-ACCT-ID PIC 9(11) */
    @Column(name = "XREF_ACCT_ID", nullable = false)
    private long xrefAcctId;

    /** 05 FILLER PIC X(14) - not mapped */

    public CVACT03Y() {}

    // --- Getters and Setters ---
    public String getXrefCardNum() { return xrefCardNum; }
    public void setXrefCardNum(String v) { this.xrefCardNum = v != null ? v : ""; }

    public int getXrefCustId() { return xrefCustId; }
    public void setXrefCustId(int v) { this.xrefCustId = v; }

    public long getXrefAcctId() { return xrefAcctId; }
    public void setXrefAcctId(long v) { this.xrefAcctId = v; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CVACT03Y that)) return false;
        return Objects.equals(xrefCardNum, that.xrefCardNum);
    }

    @Override
    public int hashCode() { return Objects.hash(xrefCardNum); }

    @Override
    public String toString() {
        return "CVACT03Y{xrefCardNum='" + xrefCardNum + "', custId=" + xrefCustId + ", acctId=" + xrefAcctId + "}";
    }

    /** Parse from fixed-length record (50 bytes) */
    public void parseFromRecord(String record) {
        if (record == null) return;
        String padded = String.format("%-50s", record);
        xrefCardNum = padded.substring(0, 16).trim();
        try { xrefCustId = Integer.parseInt(padded.substring(16, 25).trim()); }
        catch (NumberFormatException e) { xrefCustId = 0; }
        try { xrefAcctId = Long.parseLong(padded.substring(25, 36).trim()); }
        catch (NumberFormatException e) { xrefAcctId = 0; }
    }
}
