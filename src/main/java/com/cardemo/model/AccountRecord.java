package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Java translation of CVACT01Y.cpy - Account entity (RECLN 300).
 * Maps exactly to the COBOL ACCOUNT-RECORD data structure.
 */
@Entity
@Table(name = "ACCOUNT")
public class AccountRecord {

    /** ACCT-ID PIC 9(11) */
    @Id
    @Column(name = "ACCT_ID", nullable = false, length = 11)
    @NotNull
    private long acctId;

    /**
     * Optimistic locking — replaces COBOL 9700-CHECK-CHANGE-IN-REC
     * compare-before-update pattern in COACTUPC.cbl.
     */
    @Version
    @Column(name = "VERSION")
    private long version;

    /** ACCT-ACTIVE-STATUS PIC X(01) */
    @Column(name = "ACCT_ACTIVE_STATUS", length = 1, nullable = false)
    @Size(max = 1)
    private String acctActiveStatus = "";

    /** ACCT-CURR-BAL PIC S9(10)V99 */
    @Column(name = "ACCT_CURR_BAL", precision = 12, scale = 2)
    private BigDecimal acctCurrBal = BigDecimal.ZERO;

    /** ACCT-CREDIT-LIMIT PIC S9(10)V99 */
    @Column(name = "ACCT_CREDIT_LIMIT", precision = 12, scale = 2)
    private BigDecimal acctCreditLimit = BigDecimal.ZERO;

    /** ACCT-CASH-CREDIT-LIMIT PIC S9(10)V99 */
    @Column(name = "ACCT_CASH_CREDIT_LIMIT", precision = 12, scale = 2)
    private BigDecimal acctCashCreditLimit = BigDecimal.ZERO;

    /** ACCT-OPEN-DATE PIC X(10) */
    @Column(name = "ACCT_OPEN_DATE", length = 10)
    @Size(max = 10)
    private String acctOpenDate = "";

    /** ACCT-EXPIRAION-DATE PIC X(10) - preserving original COBOL spelling */
    @Column(name = "ACCT_EXPIRAION_DATE", length = 10)
    @Size(max = 10)
    private String acctExpiraionDate = "";

    /** ACCT-REISSUE-DATE PIC X(10) */
    @Column(name = "ACCT_REISSUE_DATE", length = 10)
    @Size(max = 10)
    private String acctReissueDate = "";

    /** ACCT-CURR-CYC-CREDIT PIC S9(10)V99 */
    @Column(name = "ACCT_CURR_CYC_CREDIT", precision = 12, scale = 2)
    private BigDecimal acctCurrCycCredit = BigDecimal.ZERO;

    /** ACCT-CURR-CYC-DEBIT PIC S9(10)V99 */
    @Column(name = "ACCT_CURR_CYC_DEBIT", precision = 12, scale = 2)
    private BigDecimal acctCurrCycDebit = BigDecimal.ZERO;

    /** ACCT-ADDR-ZIP PIC X(10) */
    @Column(name = "ACCT_ADDR_ZIP", length = 10)
    @Size(max = 10)
    private String acctAddrZip = "";

    /** ACCT-GROUP-ID PIC X(10) */
    @Column(name = "ACCT_GROUP_ID", length = 10)
    @Size(max = 10)
    private String acctGroupId = "";

    // FILLER PIC X(178) - not mapped, padding only

    public AccountRecord() {}

    // --- Getters and Setters ---

    public long getAcctId() { return acctId; }
    public void setAcctId(long acctId) { this.acctId = acctId; }

    public String getAcctActiveStatus() { return acctActiveStatus; }
    public void setAcctActiveStatus(String acctActiveStatus) {
        this.acctActiveStatus = acctActiveStatus != null ? acctActiveStatus : "";
    }

    public BigDecimal getAcctCurrBal() { return acctCurrBal; }
    public void setAcctCurrBal(BigDecimal acctCurrBal) {
        this.acctCurrBal = acctCurrBal != null ? acctCurrBal : BigDecimal.ZERO;
    }

    public BigDecimal getAcctCreditLimit() { return acctCreditLimit; }
    public void setAcctCreditLimit(BigDecimal acctCreditLimit) {
        this.acctCreditLimit = acctCreditLimit != null ? acctCreditLimit : BigDecimal.ZERO;
    }

    public BigDecimal getAcctCashCreditLimit() { return acctCashCreditLimit; }
    public void setAcctCashCreditLimit(BigDecimal acctCashCreditLimit) {
        this.acctCashCreditLimit = acctCashCreditLimit != null ? acctCashCreditLimit : BigDecimal.ZERO;
    }

    public String getAcctOpenDate() { return acctOpenDate; }
    public void setAcctOpenDate(String acctOpenDate) {
        this.acctOpenDate = acctOpenDate != null ? acctOpenDate : "";
    }

    public String getAcctExpiraionDate() { return acctExpiraionDate; }
    public void setAcctExpiraionDate(String acctExpiraionDate) {
        this.acctExpiraionDate = acctExpiraionDate != null ? acctExpiraionDate : "";
    }

    public String getAcctReissueDate() { return acctReissueDate; }
    public void setAcctReissueDate(String acctReissueDate) {
        this.acctReissueDate = acctReissueDate != null ? acctReissueDate : "";
    }

    public BigDecimal getAcctCurrCycCredit() { return acctCurrCycCredit; }
    public void setAcctCurrCycCredit(BigDecimal acctCurrCycCredit) {
        this.acctCurrCycCredit = acctCurrCycCredit != null ? acctCurrCycCredit : BigDecimal.ZERO;
    }

    public BigDecimal getAcctCurrCycDebit() { return acctCurrCycDebit; }
    public void setAcctCurrCycDebit(BigDecimal acctCurrCycDebit) {
        this.acctCurrCycDebit = acctCurrCycDebit != null ? acctCurrCycDebit : BigDecimal.ZERO;
    }

    public String getAcctAddrZip() { return acctAddrZip; }
    public void setAcctAddrZip(String acctAddrZip) {
        this.acctAddrZip = acctAddrZip != null ? acctAddrZip : "";
    }

    public String getAcctGroupId() { return acctGroupId; }
    public void setAcctGroupId(String acctGroupId) {
        this.acctGroupId = acctGroupId != null ? acctGroupId : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AccountRecord that = (AccountRecord) o;
        return acctId == that.acctId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(acctId);
    }

    @Override
    public String toString() {
        return "AccountRecord{" +
                "acctId=" + acctId +
                ", acctActiveStatus='" + acctActiveStatus + '\'' +
                ", acctCurrBal=" + acctCurrBal +
                ", acctCreditLimit=" + acctCreditLimit +
                ", acctCashCreditLimit=" + acctCashCreditLimit +
                ", acctOpenDate='" + acctOpenDate + '\'' +
                ", acctExpiraionDate='" + acctExpiraionDate + '\'' +
                ", acctReissueDate='" + acctReissueDate + '\'' +
                ", acctCurrCycCredit=" + acctCurrCycCredit +
                ", acctCurrCycDebit=" + acctCurrCycDebit +
                ", acctAddrZip='" + acctAddrZip + '\'' +
                ", acctGroupId='" + acctGroupId + '\'' +
                '}';
    }
}
