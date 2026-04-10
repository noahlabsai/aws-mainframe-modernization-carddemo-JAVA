package com.cardemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

/**
 * Java translation of CVCUS01Y.cpy - Customer entity (RECLN 500).
 * Maps exactly to the COBOL CUSTOMER-RECORD data structure.
 */
@Entity
@Table(name = "CUSTOMER")
public class CustomerRecord {

    /** CUST-ID PIC 9(09) */
    @Id
    @Column(name = "CUST_ID", nullable = false)
    @NotNull
    private long custId;

    /** CUST-FIRST-NAME PIC X(25) */
    @Column(name = "CUST_FIRST_NAME", length = 25)
    @Size(max = 25)
    private String custFirstName = "";

    /** CUST-MIDDLE-NAME PIC X(25) */
    @Column(name = "CUST_MIDDLE_NAME", length = 25)
    @Size(max = 25)
    private String custMiddleName = "";

    /** CUST-LAST-NAME PIC X(25) */
    @Column(name = "CUST_LAST_NAME", length = 25)
    @Size(max = 25)
    private String custLastName = "";

    /** CUST-ADDR-LINE-1 PIC X(50) */
    @Column(name = "CUST_ADDR_LINE_1", length = 50)
    @Size(max = 50)
    private String custAddrLine1 = "";

    /** CUST-ADDR-LINE-2 PIC X(50) */
    @Column(name = "CUST_ADDR_LINE_2", length = 50)
    @Size(max = 50)
    private String custAddrLine2 = "";

    /** CUST-ADDR-LINE-3 PIC X(50) */
    @Column(name = "CUST_ADDR_LINE_3", length = 50)
    @Size(max = 50)
    private String custAddrLine3 = "";

    /** CUST-ADDR-STATE-CD PIC X(02) */
    @Column(name = "CUST_ADDR_STATE_CD", length = 2)
    @Size(max = 2)
    private String custAddrStateCd = "";

    /** CUST-ADDR-COUNTRY-CD PIC X(03) */
    @Column(name = "CUST_ADDR_COUNTRY_CD", length = 3)
    @Size(max = 3)
    private String custAddrCountryCd = "";

    /** CUST-ADDR-ZIP PIC X(10) */
    @Column(name = "CUST_ADDR_ZIP", length = 10)
    @Size(max = 10)
    private String custAddrZip = "";

    /** CUST-PHONE-NUM-1 PIC X(15) */
    @Column(name = "CUST_PHONE_NUM_1", length = 15)
    @Size(max = 15)
    private String custPhoneNum1 = "";

    /** CUST-PHONE-NUM-2 PIC X(15) */
    @Column(name = "CUST_PHONE_NUM_2", length = 15)
    @Size(max = 15)
    private String custPhoneNum2 = "";

    /** CUST-SSN PIC 9(09) */
    @Column(name = "CUST_SSN")
    private long custSsn;

    /** CUST-GOVT-ISSUED-ID PIC X(20) */
    @Column(name = "CUST_GOVT_ISSUED_ID", length = 20)
    @Size(max = 20)
    private String custGovtIssuedId = "";

    /** CUST-DOB-YYYY-MM-DD PIC X(10) */
    @Column(name = "CUST_DOB_YYYY_MM_DD", length = 10)
    @Size(max = 10)
    private String custDobYyyyMmDd = "";

    /** CUST-EFT-ACCOUNT-ID PIC X(10) */
    @Column(name = "CUST_EFT_ACCOUNT_ID", length = 10)
    @Size(max = 10)
    private String custEftAccountId = "";

    /** CUST-PRI-CARD-HOLDER-IND PIC X(01) */
    @Column(name = "CUST_PRI_CARD_HOLDER_IND", length = 1)
    @Size(max = 1)
    private String custPriCardHolderInd = "";

    /** CUST-FICO-CREDIT-SCORE PIC 9(03) */
    @Column(name = "CUST_FICO_CREDIT_SCORE")
    private int custFicoCreditScore;

    // FILLER PIC X(168) - not mapped, padding only

    public CustomerRecord() {}

    // --- Getters and Setters ---

    public long getCustId() { return custId; }
    public void setCustId(long custId) { this.custId = custId; }

    public String getCustFirstName() { return custFirstName; }
    public void setCustFirstName(String custFirstName) {
        this.custFirstName = custFirstName != null ? custFirstName : "";
    }

    public String getCustMiddleName() { return custMiddleName; }
    public void setCustMiddleName(String custMiddleName) {
        this.custMiddleName = custMiddleName != null ? custMiddleName : "";
    }

    public String getCustLastName() { return custLastName; }
    public void setCustLastName(String custLastName) {
        this.custLastName = custLastName != null ? custLastName : "";
    }

    public String getCustAddrLine1() { return custAddrLine1; }
    public void setCustAddrLine1(String custAddrLine1) {
        this.custAddrLine1 = custAddrLine1 != null ? custAddrLine1 : "";
    }

    public String getCustAddrLine2() { return custAddrLine2; }
    public void setCustAddrLine2(String custAddrLine2) {
        this.custAddrLine2 = custAddrLine2 != null ? custAddrLine2 : "";
    }

    public String getCustAddrLine3() { return custAddrLine3; }
    public void setCustAddrLine3(String custAddrLine3) {
        this.custAddrLine3 = custAddrLine3 != null ? custAddrLine3 : "";
    }

    public String getCustAddrStateCd() { return custAddrStateCd; }
    public void setCustAddrStateCd(String custAddrStateCd) {
        this.custAddrStateCd = custAddrStateCd != null ? custAddrStateCd : "";
    }

    public String getCustAddrCountryCd() { return custAddrCountryCd; }
    public void setCustAddrCountryCd(String custAddrCountryCd) {
        this.custAddrCountryCd = custAddrCountryCd != null ? custAddrCountryCd : "";
    }

    public String getCustAddrZip() { return custAddrZip; }
    public void setCustAddrZip(String custAddrZip) {
        this.custAddrZip = custAddrZip != null ? custAddrZip : "";
    }

    public String getCustPhoneNum1() { return custPhoneNum1; }
    public void setCustPhoneNum1(String custPhoneNum1) {
        this.custPhoneNum1 = custPhoneNum1 != null ? custPhoneNum1 : "";
    }

    public String getCustPhoneNum2() { return custPhoneNum2; }
    public void setCustPhoneNum2(String custPhoneNum2) {
        this.custPhoneNum2 = custPhoneNum2 != null ? custPhoneNum2 : "";
    }

    public long getCustSsn() { return custSsn; }
    public void setCustSsn(long custSsn) { this.custSsn = custSsn; }

    public String getCustGovtIssuedId() { return custGovtIssuedId; }
    public void setCustGovtIssuedId(String custGovtIssuedId) {
        this.custGovtIssuedId = custGovtIssuedId != null ? custGovtIssuedId : "";
    }

    public String getCustDobYyyyMmDd() { return custDobYyyyMmDd; }
    public void setCustDobYyyyMmDd(String custDobYyyyMmDd) {
        this.custDobYyyyMmDd = custDobYyyyMmDd != null ? custDobYyyyMmDd : "";
    }

    public String getCustEftAccountId() { return custEftAccountId; }
    public void setCustEftAccountId(String custEftAccountId) {
        this.custEftAccountId = custEftAccountId != null ? custEftAccountId : "";
    }

    public String getCustPriCardHolderInd() { return custPriCardHolderInd; }
    public void setCustPriCardHolderInd(String custPriCardHolderInd) {
        this.custPriCardHolderInd = custPriCardHolderInd != null ? custPriCardHolderInd : "";
    }

    public int getCustFicoCreditScore() { return custFicoCreditScore; }
    public void setCustFicoCreditScore(int custFicoCreditScore) {
        this.custFicoCreditScore = custFicoCreditScore;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerRecord that = (CustomerRecord) o;
        return custId == that.custId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(custId);
    }

    @Override
    public String toString() {
        return "CustomerRecord{" +
                "custId=" + custId +
                ", custFirstName='" + custFirstName + '\'' +
                ", custLastName='" + custLastName + '\'' +
                ", custAddrStateCd='" + custAddrStateCd + '\'' +
                ", custAddrZip='" + custAddrZip + '\'' +
                '}';
    }
}
