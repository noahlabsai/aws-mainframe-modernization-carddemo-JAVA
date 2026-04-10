package com.cardemo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Java translation of CVEXPORT.cpy - CardDemo Multi-Record Export Layout
 * Total Record Length: 500 bytes in COBOL
 * Uses polymorphic approach instead of COBOL REDEFINES
 */
public class ExportRecord {

    public static final char TYPE_CUSTOMER = 'C';
    public static final char TYPE_ACCOUNT = 'A';
    public static final char TYPE_XREF = 'X';
    public static final char TYPE_TRANSACTION = 'T';
    public static final char TYPE_CARD = 'D';

    private char recordType;
    private String timestamp;
    private int sequenceNum;
    private String branchId;
    private String regionCode;

    // Customer fields (when recordType = 'C')
    private int expCustId;
    private String expCustFirstName;
    private String expCustMiddleName;
    private String expCustLastName;
    private String[] expCustAddrLines = new String[3];
    private String expCustAddrStateCd;
    private String expCustAddrCountryCd;
    private String expCustAddrZip;
    private String[] expCustPhoneNums = new String[2];
    private int expCustSsn;
    private String expCustGovtIssuedId;
    private String expCustDobYyyyMmDd;
    private String expCustEftAccountId;
    private String expCustPriCardHolderInd;
    private int expCustFicoCreditScore;

    // Account fields (when recordType = 'A')
    private long expAcctId;
    private String expAcctActiveStatus;
    private BigDecimal expAcctCurrBal;
    private BigDecimal expAcctCreditLimit;
    private BigDecimal expAcctCashCreditLimit;
    private String expAcctOpenDate;
    private String expAcctExpiraionDate;
    private String expAcctReissueDate;
    private BigDecimal expAcctCurrCycCredit;
    private BigDecimal expAcctCurrCycDebit;
    private String expAcctAddrZip;
    private String expAcctGroupId;

    // Transaction fields (when recordType = 'T')
    private String expTranId;
    private String expTranTypeCd;
    private int expTranCatCd;
    private String expTranSource;
    private String expTranDesc;
    private BigDecimal expTranAmt;
    private int expTranMerchantId;
    private String expTranMerchantName;
    private String expTranMerchantCity;
    private String expTranMerchantZip;
    private String expTranCardNum;
    private String expTranOrigTs;
    private String expTranProcTs;

    // Xref fields (when recordType = 'X')
    private String expXrefCardNum;
    private int expXrefCustId;
    private long expXrefAcctId;

    // Card fields (when recordType = 'D')
    private String expCardNum;
    private long expCardAcctId;
    private int expCardCvvCd;
    private String expCardEmbossedName;
    private String expCardExpiraionDate;
    private String expCardActiveStatus;

    public ExportRecord() {
        this.timestamp = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"));
        this.branchId = "0001";
        this.regionCode = "NORTH";
    }

    public char getRecordType() { return recordType; }
    public void setRecordType(char recordType) { this.recordType = recordType; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public int getSequenceNum() { return sequenceNum; }
    public void setSequenceNum(int sequenceNum) { this.sequenceNum = sequenceNum; }
    public String getBranchId() { return branchId; }
    public void setBranchId(String branchId) { this.branchId = branchId; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }

    public int getExpCustId() { return expCustId; }
    public void setExpCustId(int v) { this.expCustId = v; }
    public String getExpCustFirstName() { return expCustFirstName; }
    public void setExpCustFirstName(String v) { this.expCustFirstName = v; }
    public String getExpCustMiddleName() { return expCustMiddleName; }
    public void setExpCustMiddleName(String v) { this.expCustMiddleName = v; }
    public String getExpCustLastName() { return expCustLastName; }
    public void setExpCustLastName(String v) { this.expCustLastName = v; }
    public String[] getExpCustAddrLines() { return expCustAddrLines; }
    public void setExpCustAddrLines(String[] v) { this.expCustAddrLines = v; }
    public String getExpCustAddrStateCd() { return expCustAddrStateCd; }
    public void setExpCustAddrStateCd(String v) { this.expCustAddrStateCd = v; }
    public String getExpCustAddrCountryCd() { return expCustAddrCountryCd; }
    public void setExpCustAddrCountryCd(String v) { this.expCustAddrCountryCd = v; }
    public String getExpCustAddrZip() { return expCustAddrZip; }
    public void setExpCustAddrZip(String v) { this.expCustAddrZip = v; }
    public String[] getExpCustPhoneNums() { return expCustPhoneNums; }
    public void setExpCustPhoneNums(String[] v) { this.expCustPhoneNums = v; }
    public int getExpCustSsn() { return expCustSsn; }
    public void setExpCustSsn(int v) { this.expCustSsn = v; }
    public String getExpCustGovtIssuedId() { return expCustGovtIssuedId; }
    public void setExpCustGovtIssuedId(String v) { this.expCustGovtIssuedId = v; }
    public String getExpCustDobYyyyMmDd() { return expCustDobYyyyMmDd; }
    public void setExpCustDobYyyyMmDd(String v) { this.expCustDobYyyyMmDd = v; }
    public String getExpCustEftAccountId() { return expCustEftAccountId; }
    public void setExpCustEftAccountId(String v) { this.expCustEftAccountId = v; }
    public String getExpCustPriCardHolderInd() { return expCustPriCardHolderInd; }
    public void setExpCustPriCardHolderInd(String v) { this.expCustPriCardHolderInd = v; }
    public int getExpCustFicoCreditScore() { return expCustFicoCreditScore; }
    public void setExpCustFicoCreditScore(int v) { this.expCustFicoCreditScore = v; }

    public long getExpAcctId() { return expAcctId; }
    public void setExpAcctId(long v) { this.expAcctId = v; }
    public String getExpAcctActiveStatus() { return expAcctActiveStatus; }
    public void setExpAcctActiveStatus(String v) { this.expAcctActiveStatus = v; }
    public BigDecimal getExpAcctCurrBal() { return expAcctCurrBal; }
    public void setExpAcctCurrBal(BigDecimal v) { this.expAcctCurrBal = v; }
    public BigDecimal getExpAcctCreditLimit() { return expAcctCreditLimit; }
    public void setExpAcctCreditLimit(BigDecimal v) { this.expAcctCreditLimit = v; }
    public BigDecimal getExpAcctCashCreditLimit() { return expAcctCashCreditLimit; }
    public void setExpAcctCashCreditLimit(BigDecimal v) { this.expAcctCashCreditLimit = v; }
    public String getExpAcctOpenDate() { return expAcctOpenDate; }
    public void setExpAcctOpenDate(String v) { this.expAcctOpenDate = v; }
    public String getExpAcctExpiraionDate() { return expAcctExpiraionDate; }
    public void setExpAcctExpiraionDate(String v) { this.expAcctExpiraionDate = v; }
    public String getExpAcctReissueDate() { return expAcctReissueDate; }
    public void setExpAcctReissueDate(String v) { this.expAcctReissueDate = v; }
    public BigDecimal getExpAcctCurrCycCredit() { return expAcctCurrCycCredit; }
    public void setExpAcctCurrCycCredit(BigDecimal v) { this.expAcctCurrCycCredit = v; }
    public BigDecimal getExpAcctCurrCycDebit() { return expAcctCurrCycDebit; }
    public void setExpAcctCurrCycDebit(BigDecimal v) { this.expAcctCurrCycDebit = v; }
    public String getExpAcctAddrZip() { return expAcctAddrZip; }
    public void setExpAcctAddrZip(String v) { this.expAcctAddrZip = v; }
    public String getExpAcctGroupId() { return expAcctGroupId; }
    public void setExpAcctGroupId(String v) { this.expAcctGroupId = v; }

    public String getExpTranId() { return expTranId; }
    public void setExpTranId(String v) { this.expTranId = v; }
    public String getExpTranTypeCd() { return expTranTypeCd; }
    public void setExpTranTypeCd(String v) { this.expTranTypeCd = v; }
    public int getExpTranCatCd() { return expTranCatCd; }
    public void setExpTranCatCd(int v) { this.expTranCatCd = v; }
    public String getExpTranSource() { return expTranSource; }
    public void setExpTranSource(String v) { this.expTranSource = v; }
    public String getExpTranDesc() { return expTranDesc; }
    public void setExpTranDesc(String v) { this.expTranDesc = v; }
    public BigDecimal getExpTranAmt() { return expTranAmt; }
    public void setExpTranAmt(BigDecimal v) { this.expTranAmt = v; }
    public int getExpTranMerchantId() { return expTranMerchantId; }
    public void setExpTranMerchantId(int v) { this.expTranMerchantId = v; }
    public String getExpTranMerchantName() { return expTranMerchantName; }
    public void setExpTranMerchantName(String v) { this.expTranMerchantName = v; }
    public String getExpTranMerchantCity() { return expTranMerchantCity; }
    public void setExpTranMerchantCity(String v) { this.expTranMerchantCity = v; }
    public String getExpTranMerchantZip() { return expTranMerchantZip; }
    public void setExpTranMerchantZip(String v) { this.expTranMerchantZip = v; }
    public String getExpTranCardNum() { return expTranCardNum; }
    public void setExpTranCardNum(String v) { this.expTranCardNum = v; }
    public String getExpTranOrigTs() { return expTranOrigTs; }
    public void setExpTranOrigTs(String v) { this.expTranOrigTs = v; }
    public String getExpTranProcTs() { return expTranProcTs; }
    public void setExpTranProcTs(String v) { this.expTranProcTs = v; }

    public String getExpXrefCardNum() { return expXrefCardNum; }
    public void setExpXrefCardNum(String v) { this.expXrefCardNum = v; }
    public int getExpXrefCustId() { return expXrefCustId; }
    public void setExpXrefCustId(int v) { this.expXrefCustId = v; }
    public long getExpXrefAcctId() { return expXrefAcctId; }
    public void setExpXrefAcctId(long v) { this.expXrefAcctId = v; }

    public String getExpCardNum() { return expCardNum; }
    public void setExpCardNum(String v) { this.expCardNum = v; }
    public long getExpCardAcctId() { return expCardAcctId; }
    public void setExpCardAcctId(long v) { this.expCardAcctId = v; }
    public int getExpCardCvvCd() { return expCardCvvCd; }
    public void setExpCardCvvCd(int v) { this.expCardCvvCd = v; }
    public String getExpCardEmbossedName() { return expCardEmbossedName; }
    public void setExpCardEmbossedName(String v) { this.expCardEmbossedName = v; }
    public String getExpCardExpiraionDate() { return expCardExpiraionDate; }
    public void setExpCardExpiraionDate(String v) { this.expCardExpiraionDate = v; }
    public String getExpCardActiveStatus() { return expCardActiveStatus; }
    public void setExpCardActiveStatus(String v) { this.expCardActiveStatus = v; }

    /* Convenience setters used by ExportBatchProcessor */
    public void setRecType(String type) {
        this.recordType = (type != null && !type.isEmpty()) ? type.charAt(0) : ' ';
    }
    public void setSequenceNum(long seq) { this.sequenceNum = (int) seq; }

    /* Individual address line accessors */
    public String getExpCustAddrLine1() { return expCustAddrLines[0]; }
    public void setExpCustAddrLine1(String v) { expCustAddrLines[0] = v; }
    public String getExpCustAddrLine2() { return expCustAddrLines[1]; }
    public void setExpCustAddrLine2(String v) { expCustAddrLines[1] = v; }
    public String getExpCustAddrLine3() { return expCustAddrLines[2]; }
    public void setExpCustAddrLine3(String v) { expCustAddrLines[2] = v; }
    public String getExpCustPhoneNum1() { return expCustPhoneNums[0]; }
    public void setExpCustPhoneNum1(String v) { expCustPhoneNums[0] = v; }
    public String getExpCustPhoneNum2() { return expCustPhoneNums[1]; }
    public void setExpCustPhoneNum2(String v) { expCustPhoneNums[1] = v; }

    /* ------------------------------------------------------------------ */
    /* Fixed-length record I/O — mirrors COBOL WRITE/READ of 500-byte rec */
    /* ------------------------------------------------------------------ */

    private static String pad(String s, int len) {
        if (s == null) s = "";
        if (s.length() >= len) return s.substring(0, len);
        return String.format("%-" + len + "s", s);
    }

    private static String padNum(long n, int len) {
        String s = String.valueOf(n);
        if (s.length() >= len) return s.substring(0, len);
        return String.format("%" + len + "d", n).replace(' ', '0');
    }

    private static String padDec(BigDecimal d, int intLen, int decLen) {
        if (d == null) d = BigDecimal.ZERO;
        String formatted = d.setScale(decLen, java.math.RoundingMode.HALF_UP)
                .toPlainString().replace(".", "").replace("-", "");
        return pad(formatted, intLen + decLen);
    }

    /**
     * Serialize to 500-byte fixed-length record.
     * Mirrors COBOL: WRITE EXPORT-OUTPUT-RECORD.
     */
    public String toFixedLengthRecord() {
        StringBuilder sb = new StringBuilder(500);
        sb.append(recordType);                          // 1
        sb.append(pad(timestamp, 26));                  // 27
        sb.append(padNum(sequenceNum, 10));             // 37
        sb.append(pad(branchId, 4));                    // 41
        sb.append(pad(regionCode, 10));                 // 51
        // Remaining 449 bytes: type-specific payload
        sb.append(pad(buildPayload(), 449));
        return sb.toString();
    }

    private String buildPayload() {
        return switch (recordType) {
            case 'C' -> buildCustomerPayload();
            case 'A' -> buildAccountPayload();
            case 'X' -> buildXrefPayload();
            case 'T' -> buildTransactionPayload();
            case 'D' -> buildCardPayload();
            default -> "";
        };
    }

    private String buildCustomerPayload() {
        return padNum(expCustId, 9) + pad(expCustFirstName, 25)
                + pad(expCustMiddleName, 25) + pad(expCustLastName, 25)
                + pad(expCustAddrLines[0], 50) + pad(expCustAddrLines[1], 50)
                + pad(expCustAddrLines[2], 50) + pad(expCustAddrStateCd, 2)
                + pad(expCustAddrCountryCd, 3) + pad(expCustAddrZip, 10)
                + pad(expCustPhoneNums[0], 15) + pad(expCustPhoneNums[1], 15)
                + padNum(expCustSsn, 9) + pad(expCustGovtIssuedId, 20)
                + pad(expCustDobYyyyMmDd, 10) + pad(expCustEftAccountId, 10)
                + pad(expCustPriCardHolderInd, 1) + padNum(expCustFicoCreditScore, 3);
    }

    private String buildAccountPayload() {
        return padNum(expAcctId, 11) + pad(expAcctActiveStatus, 1)
                + padDec(expAcctCurrBal, 9, 2) + padDec(expAcctCreditLimit, 9, 2)
                + padDec(expAcctCashCreditLimit, 9, 2) + pad(expAcctOpenDate, 10)
                + pad(expAcctExpiraionDate, 10) + pad(expAcctReissueDate, 10)
                + padDec(expAcctCurrCycCredit, 9, 2) + padDec(expAcctCurrCycDebit, 9, 2)
                + pad(expAcctAddrZip, 10) + pad(expAcctGroupId, 10);
        }

    private String buildXrefPayload() {
        return pad(expXrefCardNum, 16) + padNum(expXrefCustId, 9)
                + padNum(expXrefAcctId, 11);
    }

    private String buildTransactionPayload() {
        return pad(expTranId, 16) + pad(expTranTypeCd, 2)
                + padNum(expTranCatCd, 4) + pad(expTranSource, 10)
                + pad(expTranDesc, 100) + padDec(expTranAmt, 9, 2)
                + padNum(expTranMerchantId, 9) + pad(expTranMerchantName, 50)
                + pad(expTranMerchantCity, 50) + pad(expTranMerchantZip, 10)
                + pad(expTranCardNum, 16) + pad(expTranOrigTs, 26)
                + pad(expTranProcTs, 26);
    }

    private String buildCardPayload() {
        return pad(expCardNum, 16) + padNum(expCardAcctId, 11)
                + padNum(expCardCvvCd, 3) + pad(expCardEmbossedName, 50)
                + pad(expCardExpiraionDate, 10) + pad(expCardActiveStatus, 1);
    }

    /**
     * Deserialize from 500-byte fixed-length record.
     * Mirrors COBOL: READ IMPORT-INPUT INTO EXPORT-RECORD.
     */
    public static ExportRecord fromFixedLengthRecord(String line) {
        if (line == null || line.length() < 51) {
            throw new IllegalArgumentException("Record too short: " + (line == null ? 0 : line.length()));
        }
        String padded = line.length() >= 500 ? line : String.format("%-500s", line);
        ExportRecord rec = new ExportRecord();
        rec.recordType = padded.charAt(0);
        rec.timestamp = padded.substring(1, 27).trim();
        try { rec.sequenceNum = Integer.parseInt(padded.substring(27, 37).trim()); }
        catch (NumberFormatException e) { rec.sequenceNum = 0; }
        rec.branchId = padded.substring(37, 41).trim();
        rec.regionCode = padded.substring(41, 51).trim();

        String payload = padded.substring(51);
        switch (rec.recordType) {
            case 'C' -> rec.parseCustomerPayload(payload);
            case 'A' -> rec.parseAccountPayload(payload);
            case 'X' -> rec.parseXrefPayload(payload);
            case 'T' -> rec.parseTransactionPayload(payload);
            case 'D' -> rec.parseCardPayload(payload);
        }
        return rec;
    }

    private void parseCustomerPayload(String p) {
        int pos = 0;
        expCustId = safeInt(p, pos, pos + 9); pos += 9;
        expCustFirstName = p.substring(pos, pos + 25).trim(); pos += 25;
        expCustMiddleName = p.substring(pos, pos + 25).trim(); pos += 25;
        expCustLastName = p.substring(pos, pos + 25).trim(); pos += 25;
        expCustAddrLines[0] = p.substring(pos, pos + 50).trim(); pos += 50;
        expCustAddrLines[1] = p.substring(pos, pos + 50).trim(); pos += 50;
        expCustAddrLines[2] = p.substring(pos, pos + 50).trim(); pos += 50;
        expCustAddrStateCd = p.substring(pos, pos + 2).trim(); pos += 2;
        expCustAddrCountryCd = p.substring(pos, pos + 3).trim(); pos += 3;
        expCustAddrZip = p.substring(pos, pos + 10).trim(); pos += 10;
        expCustPhoneNums[0] = p.substring(pos, pos + 15).trim(); pos += 15;
        expCustPhoneNums[1] = p.substring(pos, pos + 15).trim(); pos += 15;
        expCustSsn = safeInt(p, pos, pos + 9); pos += 9;
        expCustGovtIssuedId = p.substring(pos, pos + 20).trim(); pos += 20;
        expCustDobYyyyMmDd = p.substring(pos, pos + 10).trim(); pos += 10;
        expCustEftAccountId = p.substring(pos, pos + 10).trim(); pos += 10;
        expCustPriCardHolderInd = p.substring(pos, pos + 1).trim(); pos += 1;
        expCustFicoCreditScore = safeInt(p, pos, pos + 3);
    }

    private void parseAccountPayload(String p) {
        int pos = 0;
        expAcctId = safeLong(p, pos, pos + 11); pos += 11;
        expAcctActiveStatus = p.substring(pos, pos + 1).trim(); pos += 1;
        expAcctCurrBal = safeBigDec(p, pos, pos + 11, 2); pos += 11;
        expAcctCreditLimit = safeBigDec(p, pos, pos + 11, 2); pos += 11;
        expAcctCashCreditLimit = safeBigDec(p, pos, pos + 11, 2); pos += 11;
        expAcctOpenDate = p.substring(pos, pos + 10).trim(); pos += 10;
        expAcctExpiraionDate = p.substring(pos, pos + 10).trim(); pos += 10;
        expAcctReissueDate = p.substring(pos, pos + 10).trim(); pos += 10;
        expAcctCurrCycCredit = safeBigDec(p, pos, pos + 11, 2); pos += 11;
        expAcctCurrCycDebit = safeBigDec(p, pos, pos + 11, 2); pos += 11;
        expAcctAddrZip = p.substring(pos, pos + 10).trim(); pos += 10;
        expAcctGroupId = p.substring(pos, pos + 10).trim();
    }

    private void parseXrefPayload(String p) {
        expXrefCardNum = p.substring(0, 16).trim();
        expXrefCustId = safeInt(p, 16, 25);
        expXrefAcctId = safeLong(p, 25, 36);
    }

    private void parseTransactionPayload(String p) {
        int pos = 0;
        expTranId = p.substring(pos, pos + 16).trim(); pos += 16;
        expTranTypeCd = p.substring(pos, pos + 2).trim(); pos += 2;
        expTranCatCd = safeInt(p, pos, pos + 4); pos += 4;
        expTranSource = p.substring(pos, pos + 10).trim(); pos += 10;
        expTranDesc = p.substring(pos, pos + 100).trim(); pos += 100;
        expTranAmt = safeBigDec(p, pos, pos + 11, 2); pos += 11;
        expTranMerchantId = safeInt(p, pos, pos + 9); pos += 9;
        expTranMerchantName = p.substring(pos, pos + 50).trim(); pos += 50;
        expTranMerchantCity = p.substring(pos, pos + 50).trim(); pos += 50;
        expTranMerchantZip = p.substring(pos, pos + 10).trim(); pos += 10;
        expTranCardNum = p.substring(pos, pos + 16).trim(); pos += 16;
        expTranOrigTs = p.substring(pos, pos + 26).trim(); pos += 26;
        expTranProcTs = p.substring(pos, pos + 26).trim();
    }

    private void parseCardPayload(String p) {
        expCardNum = p.substring(0, 16).trim();
        expCardAcctId = safeLong(p, 16, 27);
        expCardCvvCd = safeInt(p, 27, 30);
        expCardEmbossedName = p.substring(30, 80).trim();
        expCardExpiraionDate = p.substring(80, 90).trim();
        expCardActiveStatus = p.substring(90, 91).trim();
    }

    private static int safeInt(String s, int from, int to) {
        try { return Integer.parseInt(s.substring(from, to).trim()); }
        catch (Exception e) { return 0; }
    }

    private static long safeLong(String s, int from, int to) {
        try { return Long.parseLong(s.substring(from, to).trim()); }
        catch (Exception e) { return 0L; }
    }

    private static BigDecimal safeBigDec(String s, int from, int to, int scale) {
        try {
            String raw = s.substring(from, to).trim();
            if (raw.isEmpty()) return BigDecimal.ZERO;
            BigDecimal val = new BigDecimal(raw);
            return val.movePointLeft(scale);
        } catch (Exception e) { return BigDecimal.ZERO; }
    }
}
