package com.cardemo.cpy;

import java.math.BigDecimal;

/**
 * Java translation of CVEXPORT.cpy
 * CardDemo Multi-Record Export Layout (Record Length: 500)
 * Uses polymorphic approach instead of COBOL REDEFINES
 */
public class CVEXPORT {

    public static final char TYPE_CUSTOMER    = 'C';
    public static final char TYPE_ACCOUNT     = 'A';
    public static final char TYPE_TRANSACTION = 'T';
    public static final char TYPE_CARD        = 'D';
    public static final char TYPE_XREF        = 'X';

    // --- Header fields (common to all record types) ---
    private char recordType;
    private String branchId = "";
    private String regionCode = "";

    // --- Customer fields (TYPE_CUSTOMER) ---
    private int expCustId;
    private String expCustFirstName = "";
    private String expCustMiddleName = "";
    private String expCustLastName = "";
    private String expCustAddrLine1 = "";
    private String expCustAddrLine2 = "";
    private String expCustAddrLine3 = "";
    private String expCustAddrStateCd = "";
    private String expCustAddrCountryCd = "";
    private String expCustAddrZip = "";
    private String expCustPhoneNum1 = "";
    private String expCustPhoneNum2 = "";
    private int expCustSsn;
    private String expCustGovtIssuedId = "";
    private String expCustDobYyyyMmDd = "";
    private String expCustEftAccountId = "";
    private String expCustPriCardHolderInd = "";
    private int expCustFicoCreditScore;

    // --- Account fields (TYPE_ACCOUNT) ---
    private long expAcctId;
    private String expAcctActiveStatus = "";
    private BigDecimal expAcctCurrBal = BigDecimal.ZERO;
    private BigDecimal expAcctCreditLimit = BigDecimal.ZERO;
    private BigDecimal expAcctCashCreditLimit = BigDecimal.ZERO;
    private String expAcctOpenDate = "";
    private String expAcctExpiraionDate = "";
    private String expAcctReissueDate = "";
    private BigDecimal expAcctCurrCycCredit = BigDecimal.ZERO;
    private BigDecimal expAcctCurrCycDebit = BigDecimal.ZERO;
    private String expAcctAddrZip = "";
    private String expAcctGroupId = "";

    // --- Transaction fields (TYPE_TRANSACTION) ---
    private String expTranId = "";
    private String expTranTypeCd = "";
    private int expTranCatCd;
    private String expTranSource = "";
    private String expTranDesc = "";
    private BigDecimal expTranAmt = BigDecimal.ZERO;
    private int expTranMerchantId;
    private String expTranMerchantName = "";
    private String expTranMerchantCity = "";
    private String expTranMerchantZip = "";
    private String expTranCardNum = "";
    private String expTranOrigTs = "";
    private String expTranProcTs = "";

    // --- Card fields (TYPE_CARD) ---
    private String expCardNum = "";
    private long expCardAcctId;
    private int expCardCvvCd;
    private String expCardEmbossedName = "";
    private String expCardExpiraionDate = "";
    private String expCardActiveStatus = "";

    // --- Xref fields (TYPE_XREF) ---
    private String expXrefCardNum = "";
    private int expXrefCustId;
    private long expXrefAcctId;

    public CVEXPORT() {}

    // --- Getters and Setters ---
    public char getRecordType() { return recordType; }
    public void setRecordType(char v) { this.recordType = v; }
    public String getBranchId() { return branchId; }
    public void setBranchId(String v) { this.branchId = v != null ? v : ""; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String v) { this.regionCode = v != null ? v : ""; }

    public int getExpCustId() { return expCustId; }
    public void setExpCustId(int v) { this.expCustId = v; }
    public String getExpCustFirstName() { return expCustFirstName; }
    public void setExpCustFirstName(String v) { this.expCustFirstName = v != null ? v : ""; }
    public String getExpCustMiddleName() { return expCustMiddleName; }
    public void setExpCustMiddleName(String v) { this.expCustMiddleName = v != null ? v : ""; }
    public String getExpCustLastName() { return expCustLastName; }
    public void setExpCustLastName(String v) { this.expCustLastName = v != null ? v : ""; }
    public String getExpCustAddrLine1() { return expCustAddrLine1; }
    public void setExpCustAddrLine1(String v) { this.expCustAddrLine1 = v != null ? v : ""; }
    public String getExpCustAddrLine2() { return expCustAddrLine2; }
    public void setExpCustAddrLine2(String v) { this.expCustAddrLine2 = v != null ? v : ""; }
    public String getExpCustAddrLine3() { return expCustAddrLine3; }
    public void setExpCustAddrLine3(String v) { this.expCustAddrLine3 = v != null ? v : ""; }
    public String getExpCustAddrStateCd() { return expCustAddrStateCd; }
    public void setExpCustAddrStateCd(String v) { this.expCustAddrStateCd = v != null ? v : ""; }
    public String getExpCustAddrCountryCd() { return expCustAddrCountryCd; }
    public void setExpCustAddrCountryCd(String v) { this.expCustAddrCountryCd = v != null ? v : ""; }
    public String getExpCustAddrZip() { return expCustAddrZip; }
    public void setExpCustAddrZip(String v) { this.expCustAddrZip = v != null ? v : ""; }
    public String getExpCustPhoneNum1() { return expCustPhoneNum1; }
    public void setExpCustPhoneNum1(String v) { this.expCustPhoneNum1 = v != null ? v : ""; }
    public String getExpCustPhoneNum2() { return expCustPhoneNum2; }
    public void setExpCustPhoneNum2(String v) { this.expCustPhoneNum2 = v != null ? v : ""; }
    public int getExpCustSsn() { return expCustSsn; }
    public void setExpCustSsn(int v) { this.expCustSsn = v; }
    public String getExpCustGovtIssuedId() { return expCustGovtIssuedId; }
    public void setExpCustGovtIssuedId(String v) { this.expCustGovtIssuedId = v != null ? v : ""; }
    public String getExpCustDobYyyyMmDd() { return expCustDobYyyyMmDd; }
    public void setExpCustDobYyyyMmDd(String v) { this.expCustDobYyyyMmDd = v != null ? v : ""; }
    public String getExpCustEftAccountId() { return expCustEftAccountId; }
    public void setExpCustEftAccountId(String v) { this.expCustEftAccountId = v != null ? v : ""; }
    public String getExpCustPriCardHolderInd() { return expCustPriCardHolderInd; }
    public void setExpCustPriCardHolderInd(String v) { this.expCustPriCardHolderInd = v != null ? v : ""; }
    public int getExpCustFicoCreditScore() { return expCustFicoCreditScore; }
    public void setExpCustFicoCreditScore(int v) { this.expCustFicoCreditScore = v; }

    public long getExpAcctId() { return expAcctId; }
    public void setExpAcctId(long v) { this.expAcctId = v; }
    public String getExpAcctActiveStatus() { return expAcctActiveStatus; }
    public void setExpAcctActiveStatus(String v) { this.expAcctActiveStatus = v != null ? v : ""; }
    public BigDecimal getExpAcctCurrBal() { return expAcctCurrBal; }
    public void setExpAcctCurrBal(BigDecimal v) { this.expAcctCurrBal = v != null ? v : BigDecimal.ZERO; }
    public BigDecimal getExpAcctCreditLimit() { return expAcctCreditLimit; }
    public void setExpAcctCreditLimit(BigDecimal v) { this.expAcctCreditLimit = v != null ? v : BigDecimal.ZERO; }
    public BigDecimal getExpAcctCashCreditLimit() { return expAcctCashCreditLimit; }
    public void setExpAcctCashCreditLimit(BigDecimal v) { this.expAcctCashCreditLimit = v != null ? v : BigDecimal.ZERO; }
    public String getExpAcctOpenDate() { return expAcctOpenDate; }
    public void setExpAcctOpenDate(String v) { this.expAcctOpenDate = v != null ? v : ""; }
    public String getExpAcctExpiraionDate() { return expAcctExpiraionDate; }
    public void setExpAcctExpiraionDate(String v) { this.expAcctExpiraionDate = v != null ? v : ""; }
    public String getExpAcctReissueDate() { return expAcctReissueDate; }
    public void setExpAcctReissueDate(String v) { this.expAcctReissueDate = v != null ? v : ""; }
    public BigDecimal getExpAcctCurrCycCredit() { return expAcctCurrCycCredit; }
    public void setExpAcctCurrCycCredit(BigDecimal v) { this.expAcctCurrCycCredit = v != null ? v : BigDecimal.ZERO; }
    public BigDecimal getExpAcctCurrCycDebit() { return expAcctCurrCycDebit; }
    public void setExpAcctCurrCycDebit(BigDecimal v) { this.expAcctCurrCycDebit = v != null ? v : BigDecimal.ZERO; }
    public String getExpAcctAddrZip() { return expAcctAddrZip; }
    public void setExpAcctAddrZip(String v) { this.expAcctAddrZip = v != null ? v : ""; }
    public String getExpAcctGroupId() { return expAcctGroupId; }
    public void setExpAcctGroupId(String v) { this.expAcctGroupId = v != null ? v : ""; }

    public String getExpTranId() { return expTranId; }
    public void setExpTranId(String v) { this.expTranId = v != null ? v : ""; }
    public String getExpTranTypeCd() { return expTranTypeCd; }
    public void setExpTranTypeCd(String v) { this.expTranTypeCd = v != null ? v : ""; }
    public int getExpTranCatCd() { return expTranCatCd; }
    public void setExpTranCatCd(int v) { this.expTranCatCd = v; }
    public String getExpTranSource() { return expTranSource; }
    public void setExpTranSource(String v) { this.expTranSource = v != null ? v : ""; }
    public String getExpTranDesc() { return expTranDesc; }
    public void setExpTranDesc(String v) { this.expTranDesc = v != null ? v : ""; }
    public BigDecimal getExpTranAmt() { return expTranAmt; }
    public void setExpTranAmt(BigDecimal v) { this.expTranAmt = v != null ? v : BigDecimal.ZERO; }
    public int getExpTranMerchantId() { return expTranMerchantId; }
    public void setExpTranMerchantId(int v) { this.expTranMerchantId = v; }
    public String getExpTranMerchantName() { return expTranMerchantName; }
    public void setExpTranMerchantName(String v) { this.expTranMerchantName = v != null ? v : ""; }
    public String getExpTranMerchantCity() { return expTranMerchantCity; }
    public void setExpTranMerchantCity(String v) { this.expTranMerchantCity = v != null ? v : ""; }
    public String getExpTranMerchantZip() { return expTranMerchantZip; }
    public void setExpTranMerchantZip(String v) { this.expTranMerchantZip = v != null ? v : ""; }
    public String getExpTranCardNum() { return expTranCardNum; }
    public void setExpTranCardNum(String v) { this.expTranCardNum = v != null ? v : ""; }
    public String getExpTranOrigTs() { return expTranOrigTs; }
    public void setExpTranOrigTs(String v) { this.expTranOrigTs = v != null ? v : ""; }
    public String getExpTranProcTs() { return expTranProcTs; }
    public void setExpTranProcTs(String v) { this.expTranProcTs = v != null ? v : ""; }

    public String getExpCardNum() { return expCardNum; }
    public void setExpCardNum(String v) { this.expCardNum = v != null ? v : ""; }
    public long getExpCardAcctId() { return expCardAcctId; }
    public void setExpCardAcctId(long v) { this.expCardAcctId = v; }
    public int getExpCardCvvCd() { return expCardCvvCd; }
    public void setExpCardCvvCd(int v) { this.expCardCvvCd = v; }
    public String getExpCardEmbossedName() { return expCardEmbossedName; }
    public void setExpCardEmbossedName(String v) { this.expCardEmbossedName = v != null ? v : ""; }
    public String getExpCardExpiraionDate() { return expCardExpiraionDate; }
    public void setExpCardExpiraionDate(String v) { this.expCardExpiraionDate = v != null ? v : ""; }
    public String getExpCardActiveStatus() { return expCardActiveStatus; }
    public void setExpCardActiveStatus(String v) { this.expCardActiveStatus = v != null ? v : ""; }

    public String getExpXrefCardNum() { return expXrefCardNum; }
    public void setExpXrefCardNum(String v) { this.expXrefCardNum = v != null ? v : ""; }
    public int getExpXrefCustId() { return expXrefCustId; }
    public void setExpXrefCustId(int v) { this.expXrefCustId = v; }
    public long getExpXrefAcctId() { return expXrefAcctId; }
    public void setExpXrefAcctId(long v) { this.expXrefAcctId = v; }
}
