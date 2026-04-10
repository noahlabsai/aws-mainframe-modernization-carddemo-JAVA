package com.cardemo.cbl;

import com.cardemo.cpy.CVACT02Y;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * Java translation of CBACT02C.cbl
 * BATCH - Read and print card data file.
 * Paragraphs: 0000-CARDFILE-OPEN, 1000-CARDFILE-GET-NEXT,
 *   9000-CARDFILE-CLOSE, 9910-DISPLAY-IO-STATUS, 9999-ABEND-PROGRAM
 */
public class CBACT02C {

    private static final Logger LOG = LoggerFactory.getLogger(CBACT02C.class);

    private final String cardfilePath;
    private String cardfileStatus = "00";
    private String ioStatus = "00";
    private int applResult = 0;
    private boolean endOfFile = false;
    private final CVACT02Y cardRecord = new CVACT02Y();
    private BufferedReader cardfileReader;

    private boolean applAok() { return applResult == 0; }
    private boolean applEof() { return applResult == 16; }

    public CBACT02C(String cardfilePath) {
        this.cardfilePath = cardfilePath;
    }

    /** PROCEDURE DIVISION */
    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBACT02C");
        perform0000CardfileOpen();
        while (!endOfFile) {
            perform1000CardfileGetNext();
            if (!endOfFile) {
                LOG.info("{}", cardRecord);
            }
        }
        perform9000CardfileClose();
        LOG.info("END OF EXECUTION OF PROGRAM CBACT02C");
    }

    /** 1000-CARDFILE-GET-NEXT */
    private void perform1000CardfileGetNext() {
        readNextCardRecord();
        if ("00".equals(cardfileStatus)) {
            applResult = 0;
        } else if ("10".equals(cardfileStatus)) {
            applResult = 16;
        } else {
            applResult = 12;
        }
        if (applAok()) {
            // CONTINUE
        } else if (applEof()) {
            endOfFile = true;
        } else {
            LOG.error("ERROR READING CARDFILE");
            ioStatus = cardfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 0000-CARDFILE-OPEN */
    private void perform0000CardfileOpen() {
        applResult = 8;
        try {
            cardfileReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(cardfilePath), StandardCharsets.UTF_8));
            cardfileStatus = "00";
            applResult = 0;
        } catch (FileNotFoundException e) {
            cardfileStatus = "35";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING CARDFILE");
            ioStatus = cardfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 9000-CARDFILE-CLOSE */
    private void perform9000CardfileClose() {
        applResult = 8;
        try {
            if (cardfileReader != null) cardfileReader.close();
            cardfileStatus = "00";
            applResult = 0;
        } catch (IOException e) {
            cardfileStatus = "99";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR CLOSING CARDFILE");
            ioStatus = cardfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 9999-ABEND-PROGRAM */
    private void perform9999AbendProgram() {
        LOG.error("ABENDING PROGRAM");
        throw new RuntimeException("CBACT02C ABEND - ABCODE 999");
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

    private void readNextCardRecord() {
        try {
            String line = cardfileReader.readLine();
            if (line == null) { cardfileStatus = "10"; return; }
            cardfileStatus = "00";
            parseCardRecord(line);
        } catch (IOException e) { cardfileStatus = "99"; }
    }

    private void parseCardRecord(String line) {
        String s = String.format("%-150s", line);
        cardRecord.setCardNum(s.substring(0, 16));
        cardRecord.setCardAcctId(parseLong(s.substring(16, 27)));
        cardRecord.setCardCvvCd(parseInt(s.substring(27, 30)));
        cardRecord.setCardEmbossedName(s.substring(30, 80));
        cardRecord.setCardExpiraionDate(s.substring(80, 90));
        cardRecord.setCardActiveStatus(s.substring(90, 91));
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0L; }
    }
    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
}
