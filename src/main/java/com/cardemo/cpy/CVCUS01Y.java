package com.cardemo.cpy;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CVCUS01Y.cpy
 * Data-structure for Customer entity (RECLN 500)
 * 01 CUSTOMER-RECORD
 */
@Entity
@Table(name = "CUSTOMER")
public class CVCUS01Y {

    /** 05 CUST-ID PIC 9(09) */
    @Id
    @Column(name = "CUST_ID", nullable = false)
    private int custId;

    /** 05 CUST-FIRST-NAME PIC X(25) */
    @Column(name = "CUST_FIRST_NAME", length = 25)
    @Size(max = 25)
    private String custFirstName = "";

    /** 05 CUST-MIDDLE-NAME PIC X(25) */
    @Column(name = "CUST_MIDDLE_NAME", length = 25)
    @Size(max = 25)
    private String custMiddleName = "";

    /** 05 CUST-LAST-NAME PIC X(25) */
    @Column(name = "CUST_LAST_NAME", length = 25)
    @Size(max = 25)
    private String custLastName = "";

    /** 05 CUST-ADDR-LINE-1 PIC X(50) */
    @Column(name = "CUST_ADDR_LINE_1", length = 50)
    @Size(max = 50)
    private String custAddrLine1 = "";

    /** 05 CUST-ADDR-LINE-2 PIC X(50) */
    @Column(name = "CUST_ADDR_LINE_2", length = 50)
    @Size(max = 50)
    private String custAddrLine2 = "";

    /** 05 CUST-ADDR-LINE-3 PIC X(50) */
    @Column(name = "CUST_ADDR_LINE_3", length = 50)
    @Size(max = 50)
    private String custAddrLine3 = "";

    /** 05 CUST-ADDR-STATE-CD PIC X(02) */
    @Column(name = "CUST_ADDR_STATE_CD", length = 2)
    @Size(max = 2)
    private String custAddrStateCd = "";

    /** 05 CUST-ADDR-COUNTRY-CD PIC X(03) */
    @Column(name = "CUST_ADDR_COUNTRY_CD", length = 3)
    @Size(max = 3)
    private String custAddrCountryCd = "";

    /** 05 CUST-ADDR-ZIP PIC X(10) */
    @Column(name = "CUST_ADDR_ZIP", length = 10)
    @Size(max = 10)
    private String custAddrZip = "";

    /** 05 CUST-PHONE-NUM-1 PIC X(15) */
    @Column(name = "CUST_PHONE_NUM_1", length = 15)
    @Size(max = 15)
    private String custPhoneNum1 = "";

    /** 05 CUST-PHONE-NUM-2 PIC X(15) */
    @Column(name = "CUST_PHONE_NUM_2", length = 15)
    @Size(max = 15)
    private String custPhoneNum2 = "";

    /** 05 CUST-SSN PIC 9(09) */
    @Column(name = "CUST_SSN")
    private int custSsn;

    /** 05 CUST-GOVT-ISSUED-ID PIC X(20) */
    @Column(name = "CUST_GOVT_ISSUED_ID", length = 20)
    @Size(max = 20)
    private String custGovtIssuedId = "";

    /** 05 CUST-DOB-YYYY-MM-DD PIC X(10) */
    @Column(name = "CUST_DOB_YYYY_MM_DD", length = 10)
    @Size(max = 10)
    private String custDobYyyyMmDd = "";

    /** 05 CUST-EFT-ACCOUNT-ID PIC X(10) */
    @Column(name = "CUST_EFT_ACCOUNT_ID", length = 10)
    @Size(max = 10)
    private String custEftAccountId = "";

    /** 05 CUST-PRI-CARD-HOLDER-IND PIC X(01) */
    @Column(name = "CUST_PRI_CARD_HOLDER_IND", length = 1)
    @Size(max = 1)
    private String custPriCardHolderInd = "";

    /** 05 CUST-FICO-CREDIT-SCORE PIC 9(03) */
    @Column(name = "CUST_FICO_CREDIT_SCORE")
    private int custFicoCreditScore;

    /** 05 FILLER PIC X(168) - not mapped */

    public CVCUS01Y() {}

    // --- Getters and Setters ---
    public int getCustId() { return custId; }
    public void setCustId(int v) { this.custId = v; }

    public String getCustFirstName() { return custFirstName; }
    public void setCustFirstName(String v) { this.custFirstName = v != null ? v : ""; }

    public String getCustMiddleName() { return custMiddleName; }
    public void setCustMiddleName(String v) { this.custMiddleName = v != null ? v : ""; }

    public String getCustLastName() { return custLastName; }
    public void setCustLastName(String v) { this.custLastName = v != null ? v : ""; }

    public String getCustAddrLine1() { return custAddrLine1; }
    public void setCustAddrLine1(String v) { this.custAddrLine1 = v != null ? v : ""; }

    public String getCustAddrLine2() { return custAddrLine2; }
    public void setCustAddrLine2(String v) { this.custAddrLine2 = v != null ? v : ""; }

    public String getCustAddrLine3() { return custAddrLine3; }
    public void setCustAddrLine3(String v) { this.custAddrLine3 = v != null ? v : ""; }

    public String getCustAddrStateCd() { return custAddrStateCd; }
    public void setCustAddrStateCd(String v) { this.custAddrStateCd = v != null ? v : ""; }

    public String getCustAddrCountryCd() { return custAddrCountryCd; }
    public void setCustAddrCountryCd(String v) { this.custAddrCountryCd = v != null ? v : ""; }

    public String getCustAddrZip() { return custAddrZip; }
    public void setCustAddrZip(String v) { this.custAddrZip = v != null ? v : ""; }

    public String getCustPhoneNum1() { return custPhoneNum1; }
    public void setCustPhoneNum1(String v) { this.custPhoneNum1 = v != null ? v : ""; }

    public String getCustPhoneNum2() { return custPhoneNum2; }
    public void setCustPhoneNum2(String v) { this.custPhoneNum2 = v != null ? v : ""; }

    public int getCustSsn() { return custSsn; }
    public void setCustSsn(int v) { this.custSsn = v; }

    public String getCustGovtIssuedId() { return custGovtIssuedId; }
    public void setCustGovtIssuedId(String v) { this.custGovtIssuedId = v != null ? v : ""; }

    public String getCustDobYyyyMmDd() { return custDobYyyyMmDd; }
    public void setCustDobYyyyMmDd(String v) { this.custDobYyyyMmDd = v != null ? v : ""; }

    public String getCustEftAccountId() { return custEftAccountId; }
    public void setCustEftAccountId(String v) { this.custEftAccountId = v != null ? v : ""; }

    public String getCustPriCardHolderInd() { return custPriCardHolderInd; }
    public void setCustPriCardHolderInd(String v) { this.custPriCardHolderInd = v != null ? v : ""; }

    public int getCustFicoCreditScore() { return custFicoCreditScore; }
    public void setCustFicoCreditScore(int v) { this.custFicoCreditScore = v; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CVCUS01Y that)) return false;
        return custId == that.custId;
    }

    @Override
    public int hashCode() { return Objects.hash(custId); }

    @Override
    public String toString() {
        return "CVCUS01Y{custId=" + custId + ", name='" + custFirstName + " " + custLastName + "'}";
    }

    /** Parse from fixed-length record (500 bytes) */
    public void parseFromRecord(String record) {
        if (record == null) return;
        String p = String.format("%-500s", record);
        int pos = 0;
        try { custId = Integer.parseInt(p.substring(pos, pos + 9).trim()); } catch (NumberFormatException e) { custId = 0; } pos += 9;
        custFirstName = p.substring(pos, pos + 25).trim(); pos += 25;
        custMiddleName = p.substring(pos, pos + 25).trim(); pos += 25;
        custLastName = p.substring(pos, pos + 25).trim(); pos += 25;
        custAddrLine1 = p.substring(pos, pos + 50).trim(); pos += 50;
        custAddrLine2 = p.substring(pos, pos + 50).trim(); pos += 50;
        custAddrLine3 = p.substring(pos, pos + 50).trim(); pos += 50;
        custAddrStateCd = p.substring(pos, pos + 2).trim(); pos += 2;
        custAddrCountryCd = p.substring(pos, pos + 3).trim(); pos += 3;
        custAddrZip = p.substring(pos, pos + 10).trim(); pos += 10;
        custPhoneNum1 = p.substring(pos, pos + 15).trim(); pos += 15;
        custPhoneNum2 = p.substring(pos, pos + 15).trim(); pos += 15;
        try { custSsn = Integer.parseInt(p.substring(pos, pos + 9).trim()); } catch (NumberFormatException e) { custSsn = 0; } pos += 9;
        custGovtIssuedId = p.substring(pos, pos + 20).trim(); pos += 20;
        custDobYyyyMmDd = p.substring(pos, pos + 10).trim(); pos += 10;
        custEftAccountId = p.substring(pos, pos + 10).trim(); pos += 10;
        custPriCardHolderInd = p.substring(pos, pos + 1).trim(); pos += 1;
        try { custFicoCreditScore = Integer.parseInt(p.substring(pos, pos + 3).trim()); } catch (NumberFormatException e) { custFicoCreditScore = 0; }
    }
}
