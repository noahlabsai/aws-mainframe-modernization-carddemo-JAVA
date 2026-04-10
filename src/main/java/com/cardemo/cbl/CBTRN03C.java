package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.util.*;

/**
 * Java translation of CBTRN03C.cbl (650 lines, 24 paragraphs)
 * BATCH - Print transaction detail report.
 * Reads sorted transactions, looks up XREF/type/category, writes report.
 */
public class CBTRN03C {
    private static final Logger LOG = LoggerFactory.getLogger(CBTRN03C.class);

    public interface SeqFileReader { Map<String,Object> readNext(); boolean isEof(); void open(); void close(); String getStatus(); }
    public interface IndexedFileReader { Map<String,Object> read(String key); void open(); void close(); String getStatus(); }
    public interface ReportWriter { void write(String line); void open(); void close(); String getStatus(); }

    private final SeqFileReader transactFile, dateParmFile;
    private final IndexedFileReader xrefFile, tranTypeFile, tranCatgFile;
    private final ReportWriter reportFile;

    private boolean endOfFile = false;
    private boolean firstTime = true;
    private long lineCounter = 0;
    private static final int PAGE_SIZE = 20;
    private BigDecimal pageTotal = BigDecimal.ZERO, accountTotal = BigDecimal.ZERO, grandTotal = BigDecimal.ZERO;
    private String currCardNum = "", wsStartDate = "", wsEndDate = "";
    private Map<String,Object> tranRecord, xrefRecord, tranTypeRecord, tranCatRecord;

    public CBTRN03C(SeqFileReader transactFile, SeqFileReader dateParmFile,
                    IndexedFileReader xrefFile, IndexedFileReader tranTypeFile,
                    IndexedFileReader tranCatgFile, ReportWriter reportFile) {
        this.transactFile = transactFile; this.dateParmFile = dateParmFile;
        this.xrefFile = xrefFile; this.tranTypeFile = tranTypeFile;
        this.tranCatgFile = tranCatgFile; this.reportFile = reportFile;
    }

    /** MAIN-PARA */
    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBTRN03C");
        openTranFile(); openReptFile(); openCardXref(); openTranType(); openTranCatg(); openDateParm();
        dateParmRead();

        while (!endOfFile) {
            tranFileGetNext();
            if (!endOfFile) {
                String procTs = (String) tranRecord.getOrDefault("TRAN-PROC-TS", "");
                String procDate = procTs.length() >= 10 ? procTs.substring(0, 10) : procTs;
                if (procDate.compareTo(wsStartDate) >= 0 && procDate.compareTo(wsEndDate) <= 0) {
                    LOG.info("{}", tranRecord);
                    String cardNum = (String) tranRecord.getOrDefault("TRAN-CARD-NUM", "");
                    if (!currCardNum.equals(cardNum)) {
                        if (!firstTime) writeAccountTotals();
                        currCardNum = cardNum;
                        lookupXref(cardNum);
                    }
                    String typeCd = (String) tranRecord.getOrDefault("TRAN-TYPE-CD", "");
                    lookupTranType(typeCd);
                    int catCd = ((Number) tranRecord.getOrDefault("TRAN-CAT-CD", 0)).intValue();
                    lookupTranCatg(typeCd, catCd);
                    writeTransactionReport();
                }
            } else {
                BigDecimal amt = (BigDecimal) tranRecord.getOrDefault("TRAN-AMT", BigDecimal.ZERO);
                pageTotal = pageTotal.add(amt); accountTotal = accountTotal.add(amt);
                writePageTotals(); writeGrandTotals();
            }
        }

        closeTranFile(); closeReptFile(); closeCardXref(); closeTranType(); closeTranCatg(); closeDateParm();
        LOG.info("END OF EXECUTION OF PROGRAM CBTRN03C");
    }

    /** 0550-DATEPARM-READ */
    private void dateParmRead() {
        Map<String,Object> rec = dateParmFile.readNext();
        String st = dateParmFile.getStatus();
        if ("00".equals(st)) {
            String line = (String) rec.getOrDefault("RECORD", "");
            wsStartDate = line.length() >= 10 ? line.substring(0, 10) : line;
            wsEndDate = line.length() >= 21 ? line.substring(11, 21) : "";
            LOG.info("Reporting from {} to {}", wsStartDate, wsEndDate);
        } else if ("10".equals(st) || dateParmFile.isEof()) { endOfFile = true; }
        else { LOG.error("ERROR READING DATEPARM FILE"); displayIoStatus(st); abendProgram(); }
    }

    /** 1000-TRANFILE-GET-NEXT */
    private void tranFileGetNext() {
        tranRecord = transactFile.readNext();
        String st = transactFile.getStatus();
        if ("00".equals(st)) { /* ok */ }
        else if ("10".equals(st) || transactFile.isEof()) { endOfFile = true; }
        else { LOG.error("ERROR READING TRANSACTION FILE"); displayIoStatus(st); abendProgram(); }
    }

    /** 1100-WRITE-TRANSACTION-REPORT */
    private void writeTransactionReport() {
        if (firstTime) {
            firstTime = false;
            writeHeaders();
        }
        if (lineCounter % PAGE_SIZE == 0 && lineCounter > 0) { writePageTotals(); writeHeaders(); }
        BigDecimal amt = tranRecord.get("TRAN-AMT") instanceof BigDecimal ? (BigDecimal) tranRecord.get("TRAN-AMT") : BigDecimal.ZERO;
        pageTotal = pageTotal.add(amt); accountTotal = accountTotal.add(amt);
        writeDetail(); lineCounter++;
    }

    /** 1110-WRITE-PAGE-TOTALS */
    private void writePageTotals() {
        writeReportRec(String.format("%-100s PAGE TOTAL: %12s", "", pageTotal.toPlainString()));
        grandTotal = grandTotal.add(pageTotal); pageTotal = BigDecimal.ZERO;
        lineCounter++;
        writeReportRec(String.format("%-133s", "---")); lineCounter++;
    }

    /** 1120-WRITE-ACCOUNT-TOTALS */
    private void writeAccountTotals() {
        writeReportRec(String.format("%-100s ACCT TOTAL: %12s", "", accountTotal.toPlainString()));
        accountTotal = BigDecimal.ZERO; lineCounter++;
        writeReportRec(String.format("%-133s", "---")); lineCounter++;
    }

    /** 1110-WRITE-GRAND-TOTALS */
    private void writeGrandTotals() {
        writeReportRec(String.format("%-100s GRAND TOTAL: %12s", "", grandTotal.toPlainString()));
    }

    /** 1120-WRITE-HEADERS */
    private void writeHeaders() {
        writeReportRec(String.format("TRANSACTION DETAIL REPORT  From: %s  To: %s", wsStartDate, wsEndDate)); lineCounter++;
        writeReportRec(""); lineCounter++;
        writeReportRec(String.format("%-16s %-11s %-2s %-30s %-4s %-30s %-10s %12s",
                "TRANS-ID", "ACCOUNT-ID", "TC", "TYPE-DESC", "CC", "CAT-DESC", "SOURCE", "AMOUNT")); lineCounter++;
        writeReportRec(String.format("%-133s", "---")); lineCounter++;
    }

    /** 1120-WRITE-DETAIL */
    private void writeDetail() {
        String tranId = String.valueOf(tranRecord.getOrDefault("TRAN-ID", ""));
        String acctId = xrefRecord != null ? String.valueOf(xrefRecord.getOrDefault("XREF-ACCT-ID", "")) : "";
        String typeCd = String.valueOf(tranRecord.getOrDefault("TRAN-TYPE-CD", ""));
        String typeDesc = tranTypeRecord != null ? String.valueOf(tranTypeRecord.getOrDefault("TRAN-TYPE-DESC", "")) : "";
        String catCd = String.valueOf(tranRecord.getOrDefault("TRAN-CAT-CD", ""));
        String catDesc = tranCatRecord != null ? String.valueOf(tranCatRecord.getOrDefault("TRAN-CAT-TYPE-DESC", "")) : "";
        String source = String.valueOf(tranRecord.getOrDefault("TRAN-SOURCE", ""));
        BigDecimal amt = tranRecord.get("TRAN-AMT") instanceof BigDecimal ? (BigDecimal) tranRecord.get("TRAN-AMT") : BigDecimal.ZERO;
        writeReportRec(String.format("%-16s %-11s %-2s %-30s %-4s %-30s %-10s %12s",
                tranId, acctId, typeCd, typeDesc, catCd, catDesc, source, amt.toPlainString()));
    }

    /** 1111-WRITE-REPORT-REC */
    private void writeReportRec(String line) {
        reportFile.write(line);
        if (!"00".equals(reportFile.getStatus())) { LOG.error("ERROR WRITING REPTFILE"); displayIoStatus(reportFile.getStatus()); abendProgram(); }
    }

    /** 1500-A-LOOKUP-XREF */
    private void lookupXref(String cardNum) {
        xrefRecord = xrefFile.read(cardNum);
        if (xrefRecord == null || !"00".equals(xrefFile.getStatus())) {
            LOG.error("INVALID CARD NUMBER : {}", cardNum); displayIoStatus("23"); abendProgram();
        }
    }

    /** 1500-B-LOOKUP-TRANTYPE */
    private void lookupTranType(String typeCd) {
        tranTypeRecord = tranTypeFile.read(typeCd);
        if (tranTypeRecord == null || !"00".equals(tranTypeFile.getStatus())) {
            LOG.error("INVALID TRANSACTION TYPE : {}", typeCd); displayIoStatus("23"); abendProgram();
        }
    }

    /** 1500-C-LOOKUP-TRANCATG */
    private void lookupTranCatg(String typeCd, int catCd) {
        String key = typeCd + String.format("%04d", catCd);
        tranCatRecord = tranCatgFile.read(key);
        if (tranCatRecord == null || !"00".equals(tranCatgFile.getStatus())) {
            LOG.error("INVALID TRAN CATG KEY : {}", key); displayIoStatus("23"); abendProgram();
        }
    }

    // Open methods
    private void openTranFile() { transactFile.open(); checkOpen("TRANFILE", transactFile.getStatus()); }
    private void openReptFile() { reportFile.open(); checkOpen("REPTFILE", reportFile.getStatus()); }
    private void openCardXref() { xrefFile.open(); checkOpen("CROSS REF", xrefFile.getStatus()); }
    private void openTranType() { tranTypeFile.open(); checkOpen("TRANSACTION TYPE", tranTypeFile.getStatus()); }
    private void openTranCatg() { tranCatgFile.open(); checkOpen("TRANSACTION CATG", tranCatgFile.getStatus()); }
    private void openDateParm() { dateParmFile.open(); checkOpen("DATE PARM", dateParmFile.getStatus()); }

    private void checkOpen(String name, String status) {
        if (!"00".equals(status)) { LOG.error("ERROR OPENING {} FILE", name); displayIoStatus(status); abendProgram(); }
    }

    // Close methods
    private void closeTranFile() { transactFile.close(); checkClose("POSTED TRANSACTION", transactFile.getStatus()); }
    private void closeReptFile() { reportFile.close(); checkClose("REPORT", reportFile.getStatus()); }
    private void closeCardXref() { xrefFile.close(); checkClose("CROSS REF", xrefFile.getStatus()); }
    private void closeTranType() { tranTypeFile.close(); checkClose("TRANSACTION TYPE", tranTypeFile.getStatus()); }
    private void closeTranCatg() { tranCatgFile.close(); checkClose("TRANSACTION CATG", tranCatgFile.getStatus()); }
    private void closeDateParm() { dateParmFile.close(); checkClose("DATE PARM", dateParmFile.getStatus()); }

    private void checkClose(String name, String status) {
        if (!"00".equals(status)) { LOG.error("ERROR CLOSING {} FILE", name); displayIoStatus(status); abendProgram(); }
    }

    /** 9999-ABEND-PROGRAM */
    private void abendProgram() { LOG.error("ABENDING PROGRAM"); throw new RuntimeException("CBTRN03C: ABEND code 999"); }

    /** 9910-DISPLAY-IO-STATUS */
    private void displayIoStatus(String status) { LOG.error("FILE STATUS IS: {}", status); }
}
