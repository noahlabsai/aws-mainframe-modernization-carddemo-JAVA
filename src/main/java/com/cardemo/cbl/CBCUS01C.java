package com.cardemo.cbl;

import com.cardemo.cpy.CVCUS01Y;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * Java translation of CBCUS01C.cbl
 * BATCH - Read and print customer data file.
 * Paragraphs: 0000-CUSTFILE-OPEN, 1000-CUSTFILE-GET-NEXT,
 *   1100-DISPLAY-CUST-RECORD, 9000-CUSTFILE-CLOSE,
 *   9910-DISPLAY-IO-STATUS, 9999-ABEND-PROGRAM
 */
public class CBCUS01C {

    private static final Logger LOG = LoggerFactory.getLogger(CBCUS01C.class);

    private final String custfilePath;
    private String custfileStatus = "00";
    private String ioStatus = "00";
    private int applResult = 0;
    private boolean endOfFile = false;
    private final CVCUS01Y customerRecord = new CVCUS01Y();
    private BufferedReader custfileReader;

    private boolean applAok() { return applResult == 0; }
    private boolean applEof() { return applResult == 16; }

    public CBCUS01C(String custfilePath) {
        this.custfilePath = custfilePath;
    }

    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBCUS01C");
        perform0000CustfileOpen();
        while (!endOfFile) {
            perform1000CustfileGetNext();
            if (!endOfFile) {
                perform1100DisplayCustRecord();
            }
        }
        perform9000CustfileClose();
        LOG.info("END OF EXECUTION OF PROGRAM CBCUS01C");
    }

    private void perform1000CustfileGetNext() {
        try {
            String line = custfileReader.readLine();
            if (line == null) { custfileStatus = "10"; }
            else { custfileStatus = "00"; parseCustomerRecord(line); }
        } catch (IOException e) { custfileStatus = "99"; }

        if ("00".equals(custfileStatus)) { applResult = 0; }
        else if ("10".equals(custfileStatus)) { applResult = 16; }
        else { applResult = 12; }

        if (applAok()) { /* CONTINUE */ }
        else if (applEof()) { endOfFile = true; }
        else {
            LOG.error("ERROR READING CUSTOMER FILE");
            ioStatus = custfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    private void perform1100DisplayCustRecord() {
        LOG.info("CUST-ID            :{}", customerRecord.getCustId());
        LOG.info("CUST-FIRST-NAME    :{}", customerRecord.getCustFirstName());
        LOG.info("CUST-MIDDLE-NAME   :{}", customerRecord.getCustMiddleName());
        LOG.info("CUST-LAST-NAME     :{}", customerRecord.getCustLastName());
        LOG.info("CUST-ADDR-LINE-1   :{}", customerRecord.getCustAddrLine1());
        LOG.info("CUST-ADDR-LINE-2   :{}", customerRecord.getCustAddrLine2());
        LOG.info("CUST-ADDR-LINE-3   :{}", customerRecord.getCustAddrLine3());
        LOG.info("CUST-ADDR-STATE-CD :{}", customerRecord.getCustAddrStateCd());
        LOG.info("CUST-ADDR-COUNTRY-CD:{}", customerRecord.getCustAddrCountryCd());
        LOG.info("CUST-ADDR-ZIP      :{}", customerRecord.getCustAddrZip());
        LOG.info("CUST-PHONE-NUM-1   :{}", customerRecord.getCustPhoneNum1());
        LOG.info("CUST-PHONE-NUM-2   :{}", customerRecord.getCustPhoneNum2());
        LOG.info("CUST-SSN           :{}", customerRecord.getCustSsn());
        LOG.info("CUST-GOVT-ISSUED-ID:{}", customerRecord.getCustGovtIssuedId());
        LOG.info("CUST-DOB-YYYYMMDD  :{}", customerRecord.getCustDobYyyyMmDd());
        LOG.info("CUST-EFT-ACCOUNT-ID:{}", customerRecord.getCustEftAccountId());
        LOG.info("CUST-PRI-CARD-HOLDER-IND:{}", customerRecord.getCustPriCardHolderInd());
        LOG.info("CUST-FICO-CREDIT-SCORE  :{}", customerRecord.getCustFicoCreditScore());
        LOG.info("-------------------------------------------------");
    }

    private void perform0000CustfileOpen() {
        applResult = 8;
        try {
            custfileReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(custfilePath), StandardCharsets.UTF_8));
            custfileStatus = "00"; applResult = 0;
        } catch (FileNotFoundException e) {
            custfileStatus = "35"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING CUSTOMER FILE");
            ioStatus = custfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    private void perform9000CustfileClose() {
        applResult = 8;
        try { if (custfileReader != null) custfileReader.close(); applResult = 0; }
        catch (IOException e) { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING CUSTOMER FILE");
            ioStatus = custfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    private void perform9999AbendProgram() {
        LOG.error("ABENDING PROGRAM");
        throw new RuntimeException("CBCUS01C ABEND - ABCODE 999");
    }

    private void perform9910DisplayIoStatus() {
        String stat1 = ioStatus.length() > 0 ? ioStatus.substring(0, 1) : "0";
        String stat2 = ioStatus.length() > 1 ? ioStatus.substring(1, 2) : "0";
        boolean isNumeric;
        try { Integer.parseInt(ioStatus); isNumeric = true; }
        catch (NumberFormatException e) { isNumeric = false; }
        String ioStatus04;
        if (!isNumeric || "9".equals(stat1)) {
            int binaryVal = stat2.charAt(0);
            ioStatus04 = stat1 + String.format("%03d", binaryVal);
        } else { ioStatus04 = "00" + ioStatus; }
        LOG.info("FILE STATUS IS: NNNN{}", ioStatus04);
    }

    private void parseCustomerRecord(String line) {
        String s = String.format("%-500s", line);
        customerRecord.setCustId((int) parseLong(s.substring(0, 9)));
        customerRecord.setCustFirstName(s.substring(9, 34));
        customerRecord.setCustMiddleName(s.substring(34, 59));
        customerRecord.setCustLastName(s.substring(59, 84));
        customerRecord.setCustAddrLine1(s.substring(84, 134));
        customerRecord.setCustAddrLine2(s.substring(134, 184));
        customerRecord.setCustAddrLine3(s.substring(184, 234));
        customerRecord.setCustAddrStateCd(s.substring(234, 237));
        customerRecord.setCustAddrCountryCd(s.substring(237, 240));
        customerRecord.setCustAddrZip(s.substring(240, 250));
        customerRecord.setCustPhoneNum1(s.substring(250, 265));
        customerRecord.setCustPhoneNum2(s.substring(265, 280));
        customerRecord.setCustSsn(parseInt(s.substring(280, 289)));
        customerRecord.setCustGovtIssuedId(s.substring(289, 309));
        customerRecord.setCustDobYyyyMmDd(s.substring(309, 319));
        customerRecord.setCustEftAccountId(s.substring(319, 327));
        customerRecord.setCustPriCardHolderInd(s.substring(327, 328));
        customerRecord.setCustFicoCreditScore(parseInt(s.substring(328, 331)));
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0L; }
    }
    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
}
