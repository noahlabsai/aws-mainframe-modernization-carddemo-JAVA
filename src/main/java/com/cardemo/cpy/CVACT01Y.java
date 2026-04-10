package com.cardemo.cpy;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Java translation of CVACT01Y.cpy
 * Data-structure for account entity (RECLN 300)
 * 01 ACCOUNT-RECORD
 */
@Entity
@Table(name = "ACCOUNT")
public class CVACT01Y {

    /** 05 ACCT-ID PIC 9(11) */
    @Id
    @Column(name = "ACCT_ID", nullable = false)
    private long acctId;

    /** 05 ACCT-ACTIVE-STATUS PIC X(01) */
    @Column(name = "ACCT_ACTIVE_STATUS", length = 1, nullable = false)
    @Size(max = 1)
    private String acctActiveStatus = "";

    /** 05 ACCT-CURR-BAL PIC S9(10)V99 */
    @Column(name = "ACCT_CURR_BAL", precision = 12, scale = 2)
    private BigDecimal acctCurrBal = BigDecimal.ZERO;

    /** 05 ACCT-CREDIT-LIMIT PIC S9(10)V99 */
    @Column(name = "ACCT_CREDIT_LIMIT", precision = 12, scale = 2)
    private BigDecimal acctCreditLimit = BigDecimal.ZERO;

    /** 05 ACCT-CASH-CREDIT-LIMIT PIC S9(10)V99 */
    @Column(name = "ACCT_CASH_CREDIT_LIMIT", precision = 12, scale = 2)
    private BigDecimal acctCashCreditLimit = BigDecimal.ZERO;

    /** 05 ACCT-OPEN-DATE PIC X(10) */
    @Column(name = "ACCT_OPEN_DATE", length = 10)
    @Size(max = 10)
    private String acctOpenDate = "";

    /** 05 ACCT-EXPIRAION-DATE PIC X(10) */
    @Column(name = "ACCT_EXPIRAION_DATE", length = 10)
    @Size(max = 10)
    private String acctExpiraionDate = "";

    /** 05 ACCT-REISSUE-DATE PIC X(10) */
    @Column(name = "ACCT_REISSUE_DATE", length = 10)
    @Size(max = 10)
    private String acctReissueDate = "";

    /** 05 ACCT-CURR-CYC-CREDIT PIC S9(10)V99 */
    @Column(name = "ACCT_CURR_CYC_CREDIT", precision = 12, scale = 2)
    private BigDecimal acctCurrCycCredit = BigDecimal.ZERO;

    /** 05 ACCT-CURR-CYC-DEBIT PIC S9(10)V99 */
    @Column(name = "ACCT_CURR_CYC_DEBIT", precision = 12, scale = 2)
    private BigDecimal acctCurrCycDebit = BigDecimal.ZERO;

    /** 05 ACCT-ADDR-ZIP PIC X(10) */
    @Column(name = "ACCT_ADDR_ZIP", length = 10)
    @Size(max = 10)
    private String acctAddrZip = "";

    /** 05 ACCT-GROUP-ID PIC X(10) */
    @Column(name = "ACCT_GROUP_ID", length = 10)
    @Size(max = 10)
    private String acctGroupId = "";

    /** 05 FILLER PIC X(178) - not mapped */

    public CVACT01Y() {}

    // --- Getters and Setters ---
    public long getAcctId() { return acctId; }
    public void setAcctId(long acctId) { this.acctId = acctId; }

    public String getAcctActiveStatus() { return acctActiveStatus; }
    public void setAcctActiveStatus(String v) { this.acctActiveStatus = v != null ? v : ""; }

    public BigDecimal getAcctCurrBal() { return acctCurrBal; }
    public void setAcctCurrBal(BigDecimal v) { this.acctCurrBal = v != null ? v : BigDecimal.ZERO; }

    public BigDecimal getAcctCreditLimit() { return acctCreditLimit; }
    public void setAcctCreditLimit(BigDecimal v) { this.acctCreditLimit = v != null ? v : BigDecimal.ZERO; }

    public BigDecimal getAcctCashCreditLimit() { return acctCashCreditLimit; }
    public void setAcctCashCreditLimit(BigDecimal v) { this.acctCashCreditLimit = v != null ? v : BigDecimal.ZERO; }

    public String getAcctOpenDate() { return acctOpenDate; }
    public void setAcctOpenDate(String v) { this.acctOpenDate = v != null ? v : ""; }

    public String getAcctExpiraionDate() { return acctExpiraionDate; }
    public void setAcctExpiraionDate(String v) { this.acctExpiraionDate = v != null ? v : ""; }

    // Convenience sub-field accessors for expiration date (YYYY-MM-DD format)
    public String getCardExpiryYear()  { return acctExpiraionDate.length() >= 4 ? acctExpiraionDate.substring(0, 4) : ""; }
    public String getCardExpiryMonth() { return acctExpiraionDate.length() >= 7 ? acctExpiraionDate.substring(5, 7) : ""; }
    public String getCardExpiryDay()   { return acctExpiraionDate.length() >= 10 ? acctExpiraionDate.substring(8, 10) : ""; }
    public void setCardExpiryYear(String v)  { setExpPart(0, 4, v); }
    public void setCardExpiryMonth(String v) { setExpPart(5, 7, v); }
    public void setCardExpiryDay(String v)   { setExpPart(8, 10, v); }
    private void setExpPart(int start, int end, String v) {
        String padded = String.format("%-10s", acctExpiraionDate);
        StringBuilder sb = new StringBuilder(padded);
        String val = v != null ? v : "";
        for (int i = start; i < end && (i - start) < val.length(); i++) sb.setCharAt(i, val.charAt(i - start));
        acctExpiraionDate = sb.toString().trim();
    }

    public String getAcctReissueDate() { return acctReissueDate; }
    public void setAcctReissueDate(String v) { this.acctReissueDate = v != null ? v : ""; }

    public BigDecimal getAcctCurrCycCredit() { return acctCurrCycCredit; }
    public void setAcctCurrCycCredit(BigDecimal v) { this.acctCurrCycCredit = v != null ? v : BigDecimal.ZERO; }

    public BigDecimal getAcctCurrCycDebit() { return acctCurrCycDebit; }
    public void setAcctCurrCycDebit(BigDecimal v) { this.acctCurrCycDebit = v != null ? v : BigDecimal.ZERO; }

    public String getAcctAddrZip() { return acctAddrZip; }
    public void setAcctAddrZip(String v) { this.acctAddrZip = v != null ? v : ""; }

    public String getAcctGroupId() { return acctGroupId; }
    public void setAcctGroupId(String v) { this.acctGroupId = v != null ? v : ""; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CVACT01Y that)) return false;
        return acctId == that.acctId;
    }

    @Override
    public int hashCode() { return Objects.hash(acctId); }

    @Override
    public String toString() {
        return "CVACT01Y{acctId=" + acctId + ", activeStatus='" + acctActiveStatus + "'}";
    }

    /** Parse from fixed-length record (300 bytes) */
    public void parseFromRecord(String record) {
        if (record == null) return;
        String p = String.format("%-300s", record);
        int pos = 0;
        try { acctId = Long.parseLong(p.substring(pos, pos + 11).trim()); } catch (NumberFormatException e) { acctId = 0; } pos += 11;
        acctActiveStatus = p.substring(pos, pos + 1).trim(); pos += 1;
        try { acctCurrBal = new BigDecimal(p.substring(pos, pos + 12).trim()); } catch (Exception e) { acctCurrBal = BigDecimal.ZERO; } pos += 12;
        try { acctCreditLimit = new BigDecimal(p.substring(pos, pos + 12).trim()); } catch (Exception e) { acctCreditLimit = BigDecimal.ZERO; } pos += 12;
        try { acctCashCreditLimit = new BigDecimal(p.substring(pos, pos + 12).trim()); } catch (Exception e) { acctCashCreditLimit = BigDecimal.ZERO; } pos += 12;
        acctOpenDate = p.substring(pos, pos + 10).trim(); pos += 10;
        acctExpiraionDate = p.substring(pos, pos + 10).trim(); pos += 10;
        acctReissueDate = p.substring(pos, pos + 10).trim(); pos += 10;
        try { acctCurrCycCredit = new BigDecimal(p.substring(pos, pos + 12).trim()); } catch (Exception e) { acctCurrCycCredit = BigDecimal.ZERO; } pos += 12;
        try { acctCurrCycDebit = new BigDecimal(p.substring(pos, pos + 12).trim()); } catch (Exception e) { acctCurrCycDebit = BigDecimal.ZERO; } pos += 12;
        acctAddrZip = p.substring(pos, pos + 10).trim(); pos += 10;
        acctGroupId = p.substring(pos, pos + 10).trim();
    }
}
