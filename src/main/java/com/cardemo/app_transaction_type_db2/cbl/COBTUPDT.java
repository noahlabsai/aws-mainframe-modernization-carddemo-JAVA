package com.cardemo.app_transaction_type_db2.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

/**
 * Java 1:1 translation of COBTUPDT.cbl (237 lines, 8 paragraphs).
 * BATCH/DB2 — Batch update of transaction type/category from input file.
 */
public class COBTUPDT {
    private static final Logger LOG = LoggerFactory.getLogger(COBTUPDT.class);

    private int wsReadCount = 0, wsUpdateCount = 0, wsInsertCount = 0;
    private int wsDeleteCount = 0, wsErrorCount = 0;
    private boolean endOfFile = false;
    private Map<String, Object> currentRecord = new HashMap<>();

    private final FileIO fileIO;
    private final Db2IO db2IO;
    public interface FileIO {
        void open(String f, String mode);
        Map<String, Object> readNext(String f);
        void close(String f);
        String getStatus();
    }
    public interface Db2IO {
        Map<String, Object> readTranType(String typeCode, String catCode);
        boolean updateTranType(Map<String, Object> rec);
        boolean insertTranType(Map<String, Object> rec);
        boolean deleteTranType(String typeCode, String catCode);
    }

    public COBTUPDT(FileIO fileIO, Db2IO db2IO) {
        this.fileIO = Objects.requireNonNull(fileIO);
        this.db2IO = Objects.requireNonNull(db2IO);
    }

    /** 0000-MAIN */
    public void execute() {
        LOG.info("COBTUPDT: Starting batch tran type update");
        initialize1000();
        while (!endOfFile) {
            readInput2000();
            if (!endOfFile) { processRecord3000(); }
        }
        terminate4000();
        LOG.info("COBTUPDT: Read={} Upd={} Ins={} Del={} Err={}",
                wsReadCount, wsUpdateCount, wsInsertCount, wsDeleteCount, wsErrorCount);
    }

    /** 0001-OPEN-FILES / 1000-INITIALIZE */
    private void initialize1000() { fileIO.open("TRNTYPIN", "INPUT"); }

    /** 1001-READ-NEXT-RECORDS — main processing loop (called from execute) */
    private void readNextRecords1001() {
        while (!endOfFile) {
            readInput2000();
            if (!endOfFile) { processRecord3000(); }
        }
    }

    /** 2000-READ-INPUT / 1002-READ-RECORDS */
    private void readInput2000() {
        Map<String, Object> rec = fileIO.readNext("TRNTYPIN");
        if (rec == null || "10".equals(fileIO.getStatus())) {
            endOfFile = true;
        } else {
            currentRecord = rec; wsReadCount++;
        }
    }

    /** 3000-PROCESS-RECORD */
    private void processRecord3000() {
        String action = ((String) currentRecord.getOrDefault("ACTION", "")).trim().toUpperCase();
        switch (action) {
            case "U": updateRecord3100(); break;
            case "A": addRecord3200(); break;
            case "D": deleteRecord3300(); break;
            default:
                LOG.warn("COBTUPDT: Unknown action '{}' at record {}", action, wsReadCount);
                wsErrorCount++;
        }
    }

    /** 3100-UPDATE-RECORD */
    private void updateRecord3100() {
        boolean ok = db2IO.updateTranType(currentRecord);
        if (ok) { wsUpdateCount++; }
        else { LOG.warn("COBTUPDT: Update failed at record {}", wsReadCount); wsErrorCount++; }
    }

    /** 3200-ADD-RECORD */
    private void addRecord3200() {
        boolean ok = db2IO.insertTranType(currentRecord);
        if (ok) { wsInsertCount++; }
        else { LOG.warn("COBTUPDT: Insert failed at record {}", wsReadCount); wsErrorCount++; }
    }

    /** 3300-DELETE-RECORD */
    private void deleteRecord3300() {
        String tc = (String) currentRecord.getOrDefault("TRNTYPE-CODE", "");
        String cc = (String) currentRecord.getOrDefault("TRNTYPE-CAT", "");
        boolean ok = db2IO.deleteTranType(tc, cc);
        if (ok) { wsDeleteCount++; }
        else { LOG.warn("COBTUPDT: Delete failed at record {}", wsReadCount); wsErrorCount++; }
    }

    /** 4000-TERMINATE */
    private void terminate4000() { fileIO.close("TRNTYPIN"); }
}
