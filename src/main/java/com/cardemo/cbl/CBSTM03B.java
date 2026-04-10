package com.cardemo.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Java translation of CBSTM03B.CBL
 * BATCH Subroutine - File I/O handler for statement generation.
 * Called by CBSTM03A to open/close/read TRNXFILE, XREFFILE, CUSTFILE, ACCTFILE.
 * Paragraphs: 0000-START, 1000-TRNXFILE-PROC, 1900-EXIT, 1999-EXIT,
 *   2000-XREFFILE-PROC, 2900-EXIT, 2999-EXIT,
 *   3000-CUSTFILE-PROC, 3900-EXIT, 3999-EXIT,
 *   4000-ACCTFILE-PROC, 4900-EXIT, 4999-EXIT
 */
public class CBSTM03B {

    private static final Logger LOG = LoggerFactory.getLogger(CBSTM03B.class);

    // File paths (DD names mapped to file paths)
    private final Map<String, String> ddPaths = new HashMap<>();

    // Open sequential readers
    private final Map<String, BufferedReader> openReaders = new HashMap<>();

    // Indexed file data loaded into memory (for CUSTFILE, ACCTFILE random access)
    private final Map<String, TreeMap<String, String>> indexedData = new HashMap<>();

    // File status per DD
    private final Map<String, String> fileStatus = new HashMap<>();

    public CBSTM03B(String trnxfilePath, String xreffilePath,
                     String custfilePath, String acctfilePath) {
        ddPaths.put("TRNXFILE", trnxfilePath);
        ddPaths.put("XREFFILE", xreffilePath);
        ddPaths.put("CUSTFILE", custfilePath);
        ddPaths.put("ACCTFILE", acctfilePath);
    }

    /**
     * PROCEDURE DIVISION USING LK-M03B-AREA.
     * 0000-START: Evaluate DD name and dispatch to file proc.
     *
     * @param dd      LK-M03B-DD  PIC X(08) - DD name
     * @param oper    LK-M03B-OPER PIC X(01) - O/C/R/K/W/Z
     * @param key     LK-M03B-KEY  PIC X(25) - key for keyed reads
     * @param keyLen  LK-M03B-KEY-LN PIC S9(4) - key length
     * @return M03BResult with returnCode (LK-M03B-RC) and data (LK-M03B-FLDT)
     */
    public M03BResult call(String dd, char oper, String key, int keyLen) {
        String ddName = dd != null ? dd.trim().toUpperCase() : "";
        switch (ddName) {
            case "TRNXFILE": return trnxfileProc(oper);
            case "XREFFILE": return xreffileProc(oper);
            case "CUSTFILE": return custfileProc(oper, key, keyLen);
            case "ACCTFILE": return acctfileProc(oper, key, keyLen);
            default:
                // 9999-GOBACK
                LOG.error("Unknown DD name: {}", dd);
                return new M03BResult("99", "");
        }
    }

    /** 1000-TRNXFILE-PROC through 1999-EXIT */
    private M03BResult trnxfileProc(char oper) {
        M03BResult result;
        switch (oper) {
            case 'O': // M03B-OPEN: OPEN INPUT TRNX-FILE
                result = openSequentialFile("TRNXFILE");
                break;
            case 'R': // M03B-READ: READ TRNX-FILE INTO LK-M03B-FLDT
                result = readSequentialFile("TRNXFILE");
                break;
            case 'C': // M03B-CLOSE: CLOSE TRNX-FILE
                result = closeSequentialFile("TRNXFILE");
                break;
            default:
                result = new M03BResult("99", "");
        }
        // 1900-EXIT: MOVE TRNXFILE-STATUS TO LK-M03B-RC
        return result;
    }

    /** 2000-XREFFILE-PROC through 2999-EXIT */
    private M03BResult xreffileProc(char oper) {
        M03BResult result;
        switch (oper) {
            case 'O': result = openSequentialFile("XREFFILE"); break;
            case 'R': result = readSequentialFile("XREFFILE"); break;
            case 'C': result = closeSequentialFile("XREFFILE"); break;
            default:  result = new M03BResult("99", "");
        }
        return result;
    }

    /** 3000-CUSTFILE-PROC through 3999-EXIT */
    private M03BResult custfileProc(char oper, String key, int keyLen) {
        M03BResult result;
        switch (oper) {
            case 'O': // OPEN INPUT CUST-FILE
                result = openIndexedFile("CUSTFILE", 9);
                break;
            case 'K': // M03B-READ-K: MOVE KEY TO FD-CUST-ID, READ CUST-FILE
                result = readIndexedFile("CUSTFILE", key, keyLen);
                break;
            case 'C': // CLOSE CUST-FILE
                result = closeIndexedFile("CUSTFILE");
                break;
            default:
                result = new M03BResult("99", "");
        }
        return result;
    }

    /** 4000-ACCTFILE-PROC through 4999-EXIT */
    private M03BResult acctfileProc(char oper, String key, int keyLen) {
        M03BResult result;
        switch (oper) {
            case 'O': result = openIndexedFile("ACCTFILE", 11); break;
            case 'K': result = readIndexedFile("ACCTFILE", key, keyLen); break;
            case 'C': result = closeIndexedFile("ACCTFILE"); break;
            default:  result = new M03BResult("99", "");
        }
        return result;
    }

    // --- Sequential file operations ---

    private M03BResult openSequentialFile(String dd) {
        try {
            String path = ddPaths.get(dd);
            if (path == null) {
                fileStatus.put(dd, "99");
                return new M03BResult("99", "");
            }
            BufferedReader br = new BufferedReader(new FileReader(path));
            openReaders.put(dd, br);
            fileStatus.put(dd, "00");
            return new M03BResult("00", "");
        } catch (IOException e) {
            LOG.error("Error opening {}: {}", dd, e.getMessage());
            fileStatus.put(dd, "99");
            return new M03BResult("99", "");
        }
    }

    private M03BResult readSequentialFile(String dd) {
        try {
            BufferedReader reader = openReaders.get(dd);
            if (reader == null) {
                fileStatus.put(dd, "99");
                return new M03BResult("99", "");
            }
            String line = reader.readLine();
            if (line == null) {
                fileStatus.put(dd, "10"); // EOF
                return new M03BResult("10", "");
            }
            fileStatus.put(dd, "00");
            return new M03BResult("00", line);
        } catch (IOException e) {
            LOG.error("Error reading {}: {}", dd, e.getMessage());
            fileStatus.put(dd, "99");
            return new M03BResult("99", "");
        }
    }

    private M03BResult closeSequentialFile(String dd) {
        try {
            BufferedReader r = openReaders.remove(dd);
            if (r != null) r.close();
            fileStatus.put(dd, "00");
            return new M03BResult("00", "");
        } catch (IOException e) {
            LOG.error("Error closing {}: {}", dd, e.getMessage());
            fileStatus.put(dd, "99");
            return new M03BResult("99", "");
        }
    }

    // --- Indexed file operations ---

    private M03BResult openIndexedFile(String dd, int keyFieldLen) {
        try {
            String path = ddPaths.get(dd);
            if (path == null) {
                fileStatus.put(dd, "99");
                return new M03BResult("99", "");
            }
            TreeMap<String, String> map = new TreeMap<>();
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.length() >= keyFieldLen) {
                        String k = line.substring(0, keyFieldLen).trim();
                        map.put(k, line);
                    }
                }
            }
            indexedData.put(dd, map);
            fileStatus.put(dd, "00");
            return new M03BResult("00", "");
        } catch (IOException e) {
            LOG.error("Error opening indexed {}: {}", dd, e.getMessage());
            fileStatus.put(dd, "99");
            return new M03BResult("99", "");
        }
    }

    private M03BResult readIndexedFile(String dd, String key, int keyLen) {
        TreeMap<String, String> idx = indexedData.get(dd);
        if (idx == null) {
            fileStatus.put(dd, "99");
            return new M03BResult("99", "");
        }
        String lookupKey = "";
        if (key != null && keyLen > 0) {
            lookupKey = key.substring(0, Math.min(keyLen, key.length())).trim();
        } else if (key != null) {
            lookupKey = key.trim();
        }
        String record = idx.get(lookupKey);
        if (record == null) {
            fileStatus.put(dd, "23"); // NOT FOUND
            return new M03BResult("23", "");
        }
        fileStatus.put(dd, "00");
        return new M03BResult("00", record);
    }

    private M03BResult closeIndexedFile(String dd) {
        indexedData.remove(dd);
        fileStatus.put(dd, "00");
        return new M03BResult("00", "");
    }

    /** Close all open resources */
    public void closeAll() {
        for (BufferedReader r : openReaders.values()) {
            try { r.close(); } catch (IOException ignored) {}
        }
        openReaders.clear();
        indexedData.clear();
        fileStatus.clear();
    }

    /** Result object matching LK-M03B-AREA output fields */
    public static class M03BResult {
        public final String returnCode; // LK-M03B-RC PIC X(02)
        public final String data;       // LK-M03B-FLDT PIC X(1000)
        public M03BResult(String rc, String data) {
            this.returnCode = rc;
            this.data = data != null ? data : "";
        }
    }
}
