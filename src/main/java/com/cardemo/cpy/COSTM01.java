package com.cardemo.cpy;

import java.math.BigDecimal;

/**
 * Java translation of COSTM01.CPY
 * Transaction altered Layout for use in reporting (RECLN = 350)
 */
public class COSTM01 {
    // 01 TRNX-RECORD
    //   05 TRNX-KEY
    public String trnxCardNum = "";      // PIC X(16)
    public String trnxId = "";           // PIC X(16)
    //   05 TRNX-REST
    public String trnxTypeCd = "";       // PIC X(02)
    public int trnxCatCd = 0;           // PIC 9(04)
    public String trnxSource = "";       // PIC X(10)
    public String trnxDesc = "";         // PIC X(100)
    public BigDecimal trnxAmt = BigDecimal.ZERO; // PIC S9(09)V99
    public int trnxMerchantId = 0;      // PIC 9(09)
    public String trnxMerchantName = ""; // PIC X(50)
    public String trnxMerchantCity = ""; // PIC X(50)
    public String trnxMerchantZip = "";  // PIC X(10)
    public String trnxOrigTs = "";       // PIC X(26)
    public String trnxProcTs = "";       // PIC X(26)
    // FILLER PIC X(20)

    /** Key = TRNX-CARD-NUM + TRNX-ID */
    public String getTrnxKey() {
        return trnxCardNum + trnxId;
    }

    /** Get TRNX-REST portion as concatenated string */
    public String getTrnxRest() {
        return String.format("%-2s%04d%-10s%-100s%+012.2f%09d%-50s%-50s%-10s%-26s%-26s%20s",
            trnxTypeCd, trnxCatCd, trnxSource, trnxDesc, trnxAmt,
            trnxMerchantId, trnxMerchantName, trnxMerchantCity,
            trnxMerchantZip, trnxOrigTs, trnxProcTs, "");
    }

    /** Parse from fixed-length record (350 bytes) */
    public void parseFromRecord(String record) {
        if (record == null) return;
        String padded = String.format("%-350s", record);
        int pos = 0;
        trnxCardNum = padded.substring(pos, pos + 16).trim(); pos += 16;
        trnxId = padded.substring(pos, pos + 16).trim(); pos += 16;
        trnxTypeCd = padded.substring(pos, pos + 2).trim(); pos += 2;
        try { trnxCatCd = Integer.parseInt(padded.substring(pos, pos + 4).trim()); }
        catch (NumberFormatException e) { trnxCatCd = 0; }
        pos += 4;
        trnxSource = padded.substring(pos, pos + 10).trim(); pos += 10;
        trnxDesc = padded.substring(pos, pos + 100).trim(); pos += 100;
        try {
            String amtStr = padded.substring(pos, pos + 11).trim();
            trnxAmt = amtStr.isEmpty() ? BigDecimal.ZERO : new BigDecimal(amtStr);
        } catch (NumberFormatException e) { trnxAmt = BigDecimal.ZERO; }
        pos += 11;
        try { trnxMerchantId = Integer.parseInt(padded.substring(pos, pos + 9).trim()); }
        catch (NumberFormatException e) { trnxMerchantId = 0; }
        pos += 9;
        trnxMerchantName = padded.substring(pos, pos + 50).trim(); pos += 50;
        trnxMerchantCity = padded.substring(pos, pos + 50).trim(); pos += 50;
        trnxMerchantZip = padded.substring(pos, pos + 10).trim(); pos += 10;
        trnxOrigTs = padded.substring(pos, pos + 26).trim(); pos += 26;
        trnxProcTs = padded.substring(pos, pos + 26).trim();
    }
}
