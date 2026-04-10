package com.cardemo.cbl;

import com.cardemo.cpy.CVACT03Y;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * Java translation of CBACT03C.cbl
 * BATCH - Read and print account cross reference data file.
 * Paragraphs: 0000-XREFFILE-OPEN, 1000-XREFFILE-GET-NEXT,
 *   9000-XREFFILE-CLOSE, 9910-DISPLAY-IO-STATUS, 9999-ABEND-PROGRAM
 */
public class CBACT03C {

    private static final Logger LOG = LoggerFactory.getLogger(CBACT03C.class);

    private final String xreffilePath;
    private String xreffileStatus = "00";
    private String ioStatus = "00";
    private int applResult = 0;
    private boolean endOfFile = false;
    private final CVACT03Y cardXrefRecord = new CVACT03Y();
    private BufferedReader xreffileReader;

    private boolean applAok() { return applResult == 0; }
    private boolean applEof() { return applResult == 16; }

    public CBACT03C(String xreffilePath) {
        this.xreffilePath = xreffilePath;
    }

    /** PROCEDURE DIVISION */
    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBACT03C");
        perform0000XreffileOpen();
        while (!endOfFile) {
            perform1000XreffileGetNext();
            if (!endOfFile) {
                LOG.info("{}", cardXrefRecord);
            }
        }
        perform9000XreffileClose();
        LOG.info("END OF EXECUTION OF PROGRAM CBACT03C");
    }

    /** 1000-XREFFILE-GET-NEXT */
    private void perform1000XreffileGetNext() {
        readNextXrefRecord();
        if ("00".equals(xreffileStatus)) {
            applResult = 0;
            LOG.info("{}", cardXrefRecord);
        } else if ("10".equals(xreffileStatus)) {
            applResult = 16;
        } else {
            applResult = 12;
        }
        if (applAok()) {
            // CONTINUE
        } else if (applEof()) {
            endOfFile = true;
        } else {
            LOG.error("ERROR READING XREFFILE");
            ioStatus = xreffileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 0000-XREFFILE-OPEN */
    private void perform0000XreffileOpen() {
        applResult = 8;
        try {
            xreffileReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(xreffilePath), StandardCharsets.UTF_8));
            xreffileStatus = "00";
            applResult = 0;
        } catch (FileNotFoundException e) {
            xreffileStatus = "35";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING XREFFILE");
            ioStatus = xreffileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 9000-XREFFILE-CLOSE */
    private void perform9000XreffileClose() {
        applResult = 8;
        try {
            if (xreffileReader != null) xreffileReader.close();
            xreffileStatus = "00";
            applResult = 0;
        } catch (IOException e) {
            xreffileStatus = "99";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR CLOSING XREFFILE");
            ioStatus = xreffileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 9999-ABEND-PROGRAM */
    private void perform9999AbendProgram() {
        LOG.error("ABENDING PROGRAM");
        throw new RuntimeException("CBACT03C ABEND - ABCODE 999");
    }

    /** 9910-DISPLAY-IO-STATUS */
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
        } else {
            ioStatus04 = "00" + ioStatus;
        }
        LOG.info("FILE STATUS IS: NNNN{}", ioStatus04);
    }

    private void readNextXrefRecord() {
        try {
            String line = xreffileReader.readLine();
            if (line == null) { xreffileStatus = "10"; return; }
            xreffileStatus = "00";
            parseXrefRecord(line);
        } catch (IOException e) { xreffileStatus = "99"; }
    }

    private void parseXrefRecord(String line) {
        String s = String.format("%-50s", line);
        cardXrefRecord.setXrefCardNum(s.substring(0, 16));
        cardXrefRecord.setXrefAcctId(parseLong(s.substring(16, 27)));
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0L; }
    }
}
