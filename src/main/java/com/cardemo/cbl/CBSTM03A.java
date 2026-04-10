package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.math.BigDecimal;

/**
 * Java translation of CBSTM03A.CBL
 * BATCH - Statement generation program. Reads transactions, xref, customer,
 * account files and produces text + HTML statement files.
 * Paragraphs: PROCEDURE-DIVISION, 0000-START, 1000-MAINLINE,
 *   1000-XREFFILE-GET-NEXT, 2000-CUSTFILE-GET, 3000-ACCTFILE-GET,
 *   4000-TRNXFILE-GET, 5000-CREATE-STATEMENT, 5100-WRITE-HTML-HEADER,
 *   5200-WRITE-HTML-NMADBS, 6000-WRITE-TRANS,
 *   8100-FILE-OPEN, 8100-TRNXFILE-OPEN, 8200-XREFFILE-OPEN,
 *   8300-CUSTFILE-OPEN, 8400-ACCTFILE-OPEN, 8500-READTRNX-READ,
 *   9100-TRNXFILE-CLOSE, 9200-XREFFILE-CLOSE,
 *   9300-CUSTFILE-CLOSE, 9400-ACCTFILE-CLOSE, 9999-ABEND-PROGRAM
 */
public class CBSTM03A {

    private static final Logger LOG = LoggerFactory.getLogger(CBSTM03A.class);

    // File paths (DD names)
    private final String trnxfilePath;
    private final String xreffilePath;
    private final String custfilePath;
    private final String acctfilePath;
    private final String stmtfilePath;
    private final String htmlfilePath;

    // Subroutine for file I/O
    private CBSTM03B cbstm03b;

    // Copybook data areas
    private final CVACT03Y cardXref = new CVACT03Y();   // CARD-XREF-RECORD
    private final CUSTREC customer = new CUSTREC();      // CUSTOMER-RECORD
    private final CVACT01Y account = new CVACT01Y();     // ACCOUNT-RECORD
    private final COSTM01 trnxRecord = new COSTM01();   // TRNX-RECORD

    // Working-storage counters (COMP)
    private int crCnt = 0;   // CR-CNT PIC S9(4)
    private int trCnt = 0;   // TR-CNT PIC S9(4)
    private int crJmp = 0;   // CR-JMP PIC S9(4)
    private int trJmp = 0;   // TR-JMP PIC S9(4)

    // COMP-3 variables
    private BigDecimal wsTotalAmt = BigDecimal.ZERO;  // WS-TOTAL-AMT PIC S9(9)V99

    // Misc variables
    private BigDecimal wsTrnAmt = BigDecimal.ZERO;    // WS-TRN-AMT PIC S9(9)V99
    private String wsSaveCard = "";                    // WS-SAVE-CARD PIC X(16)
    private String endOfFile = "N";                    // END-OF-FILE PIC X(01)

    // 2D transaction table: 51 cards x 10 transactions
    private static final int MAX_CARDS = 51;
    private static final int MAX_TRANS_PER_CARD = 10;
    private final String[] wsCardNum = new String[MAX_CARDS];
    private final String[][] wsTranNum = new String[MAX_CARDS][MAX_TRANS_PER_CARD];
    private final String[][] wsTranRest = new String[MAX_CARDS][MAX_TRANS_PER_CARD];
    private final int[] wsTrct = new int[MAX_CARDS]; // transaction count per card

    // Output writers
    private PrintWriter stmtWriter;
    private PrintWriter htmlWriter;

    // M03B communication area fields
    private String wsM03bDd = "";
    private char wsM03bOper = ' ';
    private String wsM03bRc = "00";
    private String wsM03bKey = "";
    private int wsM03bKeyLn = 0;
    private String wsM03bFldt = "";

    public CBSTM03A(String trnxfilePath, String xreffilePath,
                     String custfilePath, String acctfilePath,
                     String stmtfilePath, String htmlfilePath) {
        this.trnxfilePath = trnxfilePath;
        this.xreffilePath = xreffilePath;
        this.custfilePath = custfilePath;
        this.acctfilePath = acctfilePath;
        this.stmtfilePath = stmtfilePath;
        this.htmlfilePath = htmlfilePath;
        for (int i = 0; i < MAX_CARDS; i++) {
            wsCardNum[i] = "";
            wsTrct[i] = 0;
            for (int j = 0; j < MAX_TRANS_PER_CARD; j++) {
                wsTranNum[i][j] = "";
                wsTranRest[i][j] = "";
            }
        }
    }

    /** PROCEDURE DIVISION */
    public void execute() {
        LOG.info("Running batch statement generation - CBSTM03A");
        cbstm03b = new CBSTM03B(trnxfilePath, xreffilePath, custfilePath, acctfilePath);
        try {
            stmtWriter = new PrintWriter(new BufferedWriter(new FileWriter(stmtfilePath)));
            htmlWriter = new PrintWriter(new BufferedWriter(new FileWriter(htmlfilePath)));
        } catch (IOException e) {
            LOG.error("Error opening output files: {}", e.getMessage());
            abendProgram();
            return;
        }
        // 0000-START: open files in sequence (ALTER logic → sequential calls)
        openTrnxfile();
        openXreffile();
        openCustfile();
        openAcctfile();
        // 1000-MAINLINE
        mainline();
        LOG.info("END OF EXECUTION OF PROGRAM CBSTM03A");
    }

    /** 1000-MAINLINE */
    private void mainline() {
        while (!"Y".equals(endOfFile)) {
            xreffileGetNext();
            if (!"Y".equals(endOfFile)) {
                custfileGet();
                acctfileGet();
                createStatement();
                crJmp = 1;
                wsTotalAmt = BigDecimal.ZERO;
                trnxfileGet();
            }
        }
        closeTrnxfile();
        closeXreffile();
        closeCustfile();
        closeAcctfile();
        stmtWriter.close();
        htmlWriter.close();
        cbstm03b.closeAll();
    }

    /** 1000-XREFFILE-GET-NEXT */
    private void xreffileGetNext() {
        CBSTM03B.M03BResult r = cbstm03b.call("XREFFILE", 'R', "", 0);
        switch (r.returnCode) {
            case "00": break;
            case "10": endOfFile = "Y"; return;
            default:
                LOG.error("ERROR READING XREFFILE, RC: {}", r.returnCode);
                abendProgram(); return;
        }
        cardXref.parseFromRecord(r.data);
    }

    /** 2000-CUSTFILE-GET */
    private void custfileGet() {
        String key = String.valueOf(cardXref.getXrefCustId());
        int keyLn = key.length();
        CBSTM03B.M03BResult r = cbstm03b.call("CUSTFILE", 'K', key, keyLn);
        if (!"00".equals(r.returnCode)) {
            LOG.error("ERROR READING CUSTFILE, RC: {}", r.returnCode);
            abendProgram(); return;
        }
        customer.parseFromRecord(r.data);
    }

    /** 3000-ACCTFILE-GET */
    private void acctfileGet() {
        String key = String.valueOf(cardXref.getXrefAcctId());
        int keyLn = key.length();
        CBSTM03B.M03BResult r = cbstm03b.call("ACCTFILE", 'K', key, keyLn);
        if (!"00".equals(r.returnCode)) {
            LOG.error("ERROR READING ACCTFILE, RC: {}", r.returnCode);
            abendProgram(); return;
        }
        account.parseFromRecord(r.data);
    }

    /** 4000-TRNXFILE-GET: iterate 2D array matching card, write transactions */
    private void trnxfileGet() {
        for (crJmp = 1; crJmp <= crCnt; crJmp++) {
            if (wsCardNum[crJmp - 1].compareTo(cardXref.getXrefCardNum()) > 0) break;
            if (cardXref.getXrefCardNum().equals(wsCardNum[crJmp - 1])) {
                trnxRecord.trnxCardNum = wsCardNum[crJmp - 1];
                for (trJmp = 1; trJmp <= wsTrct[crJmp - 1]; trJmp++) {
                    trnxRecord.trnxId = wsTranNum[crJmp - 1][trJmp - 1];
                    trnxRecord.parseFromRecord(
                        trnxRecord.trnxCardNum + trnxRecord.trnxId
                        + wsTranRest[crJmp - 1][trJmp - 1]);
                    writeTrans();
                    wsTotalAmt = wsTotalAmt.add(trnxRecord.trnxAmt);
                }
            }
        }
        wsTrnAmt = wsTotalAmt;
        String totalFmt = String.format("%12.2f", wsTrnAmt);
        stmtWriter.println(String.format("  TOTAL TRANSACTIONS: %s", totalFmt));
        stmtWriter.println("  " + repeat('-', 60));
        stmtWriter.println("");
        // HTML footer for this statement
        htmlWriter.println("<tr><td colspan=\"3\">");
        htmlWriter.println("<h3>End of Statement</h3>");
        htmlWriter.println("</td></tr>");
        htmlWriter.println("</table>");
        htmlWriter.println("</body>");
        htmlWriter.println("</html>");
    }

    /** 5000-CREATE-STATEMENT: write statement header */
    private void createStatement() {
        stmtWriter.println(repeat('=', 60));
        writeHtmlHeader();
        String fullName = (customer.getCustFirstName().trim() + " "
            + customer.getCustMiddleName().trim() + " "
            + customer.getCustLastName().trim()).trim();
        stmtWriter.println("  Name    : " + fullName);
        stmtWriter.println("  Address : " + customer.getCustAddrLine1().trim());
        stmtWriter.println("            " + customer.getCustAddrLine2().trim());
        String cityStateZip = (customer.getCustAddrLine3().trim() + " "
            + customer.getCustAddrStateCd().trim() + " "
            + customer.getCustAddrCountryCd().trim() + " "
            + customer.getCustAddrZip().trim()).trim();
        stmtWriter.println("            " + cityStateZip);
        stmtWriter.println(repeat('-', 60));
        stmtWriter.println("  Account ID     : " + account.getAcctId());
        stmtWriter.println("  Current Balance: " + String.format("%12.2f", account.getAcctCurrBal()));
        stmtWriter.println("  FICO Score     : " + customer.getCustFicoCreditScore());
        writeHtmlNmadbs(fullName, cityStateZip);
        stmtWriter.println(repeat('-', 60));
        stmtWriter.println("  TRAN ID          DESCRIPTION" + repeat(' ', 40) + "AMOUNT");
        stmtWriter.println(repeat('-', 60));
    }

    /** 5100-WRITE-HTML-HEADER */
    private void writeHtmlHeader() {
        htmlWriter.println("<!DOCTYPE html>");
        htmlWriter.println("<html>");
        htmlWriter.println("<head><title>CardDemo Statement</title></head>");
        htmlWriter.println("<body style=\"font-family:Arial,sans-serif\">");
        htmlWriter.println("<table style=\"width:80%; border-collapse:collapse;\">");
        htmlWriter.println("<tr><td colspan=\"3\" style=\"background-color:#4472C4; color:white; padding:10px;\">");
        htmlWriter.println("<h2>CardDemo - Account Statement</h2>");
        htmlWriter.println("</td></tr>");
        htmlWriter.println("<tr><td colspan=\"3\">");
        htmlWriter.println("<h3>Statement for Account Number: " + account.getAcctId() + "</h3>");
        htmlWriter.println("</td></tr>");
        htmlWriter.println("<tr><td style=\"width:25%; vertical-align:top;\">");
        htmlWriter.println("<p style=\"font-weight:bold;\">Name &amp; Address</p>");
        htmlWriter.println("</td><td style=\"width:25%; vertical-align:top;\">");
        htmlWriter.println("<p style=\"font-weight:bold;\">Account Details</p>");
        htmlWriter.println("</td><td style=\"width:50%; vertical-align:top;\">");
        htmlWriter.println("<p style=\"font-weight:bold;\">Transactions</p>");
        htmlWriter.println("</td></tr>");
        htmlWriter.println("<tr><td style=\"width:25%; vertical-align:top;\">");
    }

    /** 5200-WRITE-HTML-NMADBS */
    private void writeHtmlNmadbs(String fullName, String cityStateZip) {
        htmlWriter.println("<p style=\"font-size:16px\">" + fullName + "</p>");
        htmlWriter.println("<p>" + customer.getCustAddrLine1().trim() + "</p>");
        htmlWriter.println("<p>" + customer.getCustAddrLine2().trim() + "</p>");
        htmlWriter.println("<p>" + cityStateZip + "</p>");
        htmlWriter.println("</td><td style=\"vertical-align:top;\">");
        htmlWriter.println("<p>Account ID         : " + account.getAcctId() + "</p>");
        htmlWriter.println("<p>Current Balance    : " + String.format("%12.2f", account.getAcctCurrBal()) + "</p>");
        htmlWriter.println("<p>FICO Score         : " + customer.getCustFicoCreditScore() + "</p>");
        htmlWriter.println("</td><td style=\"vertical-align:top;\">");
        htmlWriter.println("<table style=\"width:100%; border-collapse:collapse;\">");
        htmlWriter.println("<tr style=\"background-color:#D9E2F3;\">");
        htmlWriter.println("<td style=\"width:25%; padding:5px;\"><b>Tran ID</b></td>");
        htmlWriter.println("<td style=\"width:55%; padding:5px;\"><b>Description</b></td>");
        htmlWriter.println("<td style=\"width:20%; padding:5px; text-align:right;\"><b>Amount</b></td>");
        htmlWriter.println("</tr>");
    }

    /** 6000-WRITE-TRANS: write single transaction line */
    private void writeTrans() {
        String tranId = String.format("%-16s", trnxRecord.trnxId);
        String tranDesc = String.format("%-40s", trnxRecord.trnxDesc);
        String tranAmt = String.format("%12.2f", trnxRecord.trnxAmt);
        stmtWriter.println("  " + tranId + " " + tranDesc + " " + tranAmt);
        // HTML row
        htmlWriter.println("<tr>");
        htmlWriter.println("<td style=\"width:25%; padding:0px 5px; background-color:#f2f2f2;\">");
        htmlWriter.println("<p>" + trnxRecord.trnxId.trim() + "</p></td>");
        htmlWriter.println("<td style=\"width:55%; padding:0px 5px; background-color:#f2f2f2;\">");
        htmlWriter.println("<p>" + trnxRecord.trnxDesc.trim() + "</p></td>");
        htmlWriter.println("<td style=\"width:20%; padding:0px 5px; background-color:#f2f2f2; text-align:right;\">");
        htmlWriter.println("<p>" + tranAmt.trim() + "</p></td>");
        htmlWriter.println("</tr>");
    }

    /** 8100-FILE-OPEN — opens all 4 files */
    private void fileOpen() {
        openTrnxfile();
        openXreffile();
        openCustfile();
        openAcctfile();
    }

    /** 8100-TRNXFILE-OPEN + 8500-READTRNX-READ */
    private void openTrnxfile() {
        CBSTM03B.M03BResult r = cbstm03b.call("TRNXFILE", 'O', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR OPENING TRNXFILE, RC: {}", r.returnCode);
            abendProgram(); return;
        }
        // Read first record
        r = cbstm03b.call("TRNXFILE", 'R', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR READING TRNXFILE, RC: {}", r.returnCode);
            abendProgram(); return;
        }
        trnxRecord.parseFromRecord(r.data);
        wsSaveCard = trnxRecord.trnxCardNum;
        crCnt = 1;
        trCnt = 0;
        // 8500-READTRNX-READ: read all transactions into 2D array
        readAllTransactions();
    }

    /** 8500-READTRNX-READ: recursive read into 2D array */
    private void readAllTransactions() {
        while (true) {
            if (wsSaveCard.equals(trnxRecord.trnxCardNum)) {
                trCnt++;
            } else {
                wsTrct[crCnt - 1] = trCnt;
                crCnt++;
                trCnt = 1;
            }
            if (crCnt <= MAX_CARDS && trCnt <= MAX_TRANS_PER_CARD) {
                wsCardNum[crCnt - 1] = trnxRecord.trnxCardNum;
                wsTranNum[crCnt - 1][trCnt - 1] = trnxRecord.trnxId;
                wsTranRest[crCnt - 1][trCnt - 1] = trnxRecord.getTrnxRest();
            }
            wsSaveCard = trnxRecord.trnxCardNum;

            CBSTM03B.M03BResult r = cbstm03b.call("TRNXFILE", 'R', "", 0);
            switch (r.returnCode) {
                case "00":
                    trnxRecord.parseFromRecord(r.data);
                    continue; // GO TO 8500-READTRNX-READ
                case "10": // EOF → 8599-EXIT
                    wsTrct[crCnt - 1] = trCnt;
                    return;
                default:
                    LOG.error("ERROR READING TRNXFILE, RC: {}", r.returnCode);
                    abendProgram(); return;
            }
        }
    }

    /** 8200-XREFFILE-OPEN */
    private void openXreffile() {
        CBSTM03B.M03BResult r = cbstm03b.call("XREFFILE", 'O', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR OPENING XREFFILE, RC: {}", r.returnCode);
            abendProgram();
        }
    }

    /** 8300-CUSTFILE-OPEN */
    private void openCustfile() {
        CBSTM03B.M03BResult r = cbstm03b.call("CUSTFILE", 'O', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR OPENING CUSTFILE, RC: {}", r.returnCode);
            abendProgram();
        }
    }

    /** 8400-ACCTFILE-OPEN */
    private void openAcctfile() {
        CBSTM03B.M03BResult r = cbstm03b.call("ACCTFILE", 'O', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR OPENING ACCTFILE, RC: {}", r.returnCode);
            abendProgram();
        }
    }

    /** 9100-TRNXFILE-CLOSE */
    private void closeTrnxfile() {
        CBSTM03B.M03BResult r = cbstm03b.call("TRNXFILE", 'C', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR CLOSING TRNXFILE, RC: {}", r.returnCode);
        }
    }

    /** 9200-XREFFILE-CLOSE */
    private void closeXreffile() {
        CBSTM03B.M03BResult r = cbstm03b.call("XREFFILE", 'C', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR CLOSING XREFFILE, RC: {}", r.returnCode);
        }
    }

    /** 9300-CUSTFILE-CLOSE */
    private void closeCustfile() {
        CBSTM03B.M03BResult r = cbstm03b.call("CUSTFILE", 'C', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR CLOSING CUSTFILE, RC: {}", r.returnCode);
        }
    }

    /** 9400-ACCTFILE-CLOSE */
    private void closeAcctfile() {
        CBSTM03B.M03BResult r = cbstm03b.call("ACCTFILE", 'C', "", 0);
        if (!"00".equals(r.returnCode) && !"04".equals(r.returnCode)) {
            LOG.error("ERROR CLOSING ACCTFILE, RC: {}", r.returnCode);
        }
    }

    /** 9999-ABEND-PROGRAM */
    private void abendProgram() {
        LOG.error("ABENDING PROGRAM CBSTM03A");
        cbstm03b.closeAll();
        if (stmtWriter != null) stmtWriter.close();
        if (htmlWriter != null) htmlWriter.close();
        throw new RuntimeException("CBSTM03A ABEND");
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) sb.append(c);
        return sb.toString();
    }
}
