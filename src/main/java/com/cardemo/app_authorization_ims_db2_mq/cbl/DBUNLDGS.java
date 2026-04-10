package com.cardemo.app_authorization_ims_db2_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of DBUNLDGS.CBL (366 lines, 9 paragraphs).
 * BATCH/IMS — Unload IMS Auth DB to GSAM sequential files.
 * OPFILE1 = root segments (PAUTSUM0), OPFILE2 = child segments (PAUTDTL1).
 * Uses CBLTDLI: FUNC-GN (root), FUNC-GNP (child), FUNC-ISRT (GSAM write).
 */
public class DBUNLDGS {
    private static final Logger LOG = LoggerFactory.getLogger(DBUNLDGS.class);

    // ---------------------------------------------------------------
    // Interfaces replacing IMS CBLTDLI and GSAM I/O
    // ---------------------------------------------------------------
    public interface ImsIO {
        /** CBLTDLI FUNC-GN with unqualified SSA */
        Map<String,Object> getNext(String pcbName, String ssaSegName);
        /** CBLTDLI FUNC-GNP with unqualified SSA */
        Map<String,Object> getNextWithinParent(String pcbName, String ssaSegName);
        /** CBLTDLI FUNC-ISRT to GSAM PCB */
        String insertGsam(String gsamPcbName, String record);
        String getPcbStatus();
        String getSegName();
        String getKeyFeedback();
        boolean terminate();
    }

    // ---------------------------------------------------------------
    // FILE SECTION
    // FD OPFILE1: OPFIL1-REC PIC X(100)
    // FD OPFILE2: ROOT-SEG-KEY PIC S9(11) COMP-3, CHILD-SEG-REC PIC X(200)
    // ---------------------------------------------------------------
    private String opfil1Rec = "";
    private long rootSegKey = 0;
    private String childSegRec = "";

    // ---------------------------------------------------------------
    // WORKING-STORAGE SECTION — all WS-VARIABLES from COBOL
    // ---------------------------------------------------------------
    private String wsPgmname = "IMSUNLOD";
    private int currentDate = 0;          // PIC 9(06)
    private int currentYyddd = 0;         // PIC 9(05)

    private int wsNoChkp = 0;             // PIC 9(8) VALUE 0
    private int wsAuthSmryProcCnt = 0;    // PIC 9(8) VALUE 0
    private int wsTotRecWritten = 0;      // PIC S9(8) COMP VALUE 0
    private int wsNoSumryRead = 0;        // PIC S9(8) COMP VALUE 0
    private int wsNoSumryDeleted = 0;     // PIC S9(8) COMP VALUE 0
    private int wsNoDtlRead = 0;          // PIC S9(8) COMP VALUE 0
    private int wsNoDtlDeleted = 0;       // PIC S9(8) COMP VALUE 0

    private char wsErrFlg = 'N';
    private char wsEndOfRootSeg = ' ';    // PERFORM UNTIL = 'Y'
    private char wsEndOfChildSeg = ' ';   // inner PERFORM UNTIL = 'Y'

    // ---------------------------------------------------------------
    // WS-IMS-VARIABLES — PCB status with level-88 conditions
    // ---------------------------------------------------------------
    private String pautPcbStatus = "  ";
    // 88 STATUS-OK: '  '
    // 88 SEGMENT-NOT-FOUND: 'GE'
    // 88 END-OF-DB: 'GB'
    // 88 DUPLICATE-SEGMENT-FOUND: 'II'
    // 88 WRONG-PARENTAGE: 'GP'
    // 88 DATABASE-UNAVAILABLE: 'BA'

    private String pasflPcbStatus = "  "; // GSAM PCB status

    // ROOT-UNQUAL-SSA: 'PAUTSUM0 '
    private static final String ROOT_UNQUAL_SSA = "PAUTSUM0";
    // CHILD-UNQUAL-SSA: 'PAUTDTL1 '
    private static final String CHILD_UNQUAL_SSA = "PAUTDTL1";
    // GSAM PCB names
    private static final String PAUT_PCB = "PAUTBPCB";
    private static final String PASFL_PCB = "PASFLPCB";
    private static final String PADFL_PCB = "PADFLPCB";

    // IMS SEGMENT LAYOUTS (COPY CIPAUSMY, COPY CIPAUDTY)
    private Map<String,Object> pendingAuthSummary = new HashMap<>();
    private Map<String,Object> pendingAuthDetails = new HashMap<>();

    private final ImsIO imsIO;

    public DBUNLDGS(ImsIO imsIO) {
        this.imsIO = Objects.requireNonNull(imsIO);
    }

    // ---------------------------------------------------------------
    // PROCEDURE DIVISION USING IO-PCB-MASK PAUTBPCB PASFLPCB PADFLPCB
    // ---------------------------------------------------------------

    /** MAIN-PARA */
    public void execute() {
        LOG.info("STARTING DBUNLDGS");

        initialize1000();

        // PERFORM 2000-FIND-NEXT-AUTH-SUMMARY THRU 2000-EXIT
        //   UNTIL WS-END-OF-ROOT-SEG = 'Y'
        while (wsEndOfRootSeg != 'Y') {
            findNextAuthSummary2000();
        }

        fileClose4000();
        LOG.info("DBUNLDGS COMPLETE. SUMMARIES={} DETAILS={}", wsNoSumryRead, wsNoDtlRead);
        // GOBACK
    }

    /** 1000-INITIALIZE */
    private void initialize1000() {
        // ACCEPT CURRENT-DATE FROM DATE
        LocalDate now = LocalDate.now();
        currentDate = Integer.parseInt(now.format(DateTimeFormatter.ofPattern("yyMMdd")));
        // ACCEPT CURRENT-YYDDD FROM DAY
        currentYyddd = Integer.parseInt(now.format(DateTimeFormatter.ofPattern("yyDDD")));

        LOG.info("*-------------------------------------*");
        LOG.info("TODAYS DATE            :{}", currentDate);
        LOG.info(" ");
    }
    // 1000-EXIT: EXIT

    /** 2000-FIND-NEXT-AUTH-SUMMARY */
    private void findNextAuthSummary2000() {
        // CALL 'CBLTDLI' USING FUNC-GN PAUTBPCB PENDING-AUTH-SUMMARY ROOT-UNQUAL-SSA
        pendingAuthSummary = imsIO.getNext(PAUT_PCB, ROOT_UNQUAL_SSA);
        pautPcbStatus = imsIO.getPcbStatus();
        if (pautPcbStatus == null) pautPcbStatus = "  ";

        // EVALUATE TRUE
        if ("  ".equals(pautPcbStatus) || pautPcbStatus.trim().isEmpty()) {
            // WHEN STATUS-OK
            wsNoSumryRead++;
            // Check PA-ACCT-ID IS NUMERIC
            String paAcctId = pendingAuthSummary != null ?
                    (String) pendingAuthSummary.getOrDefault("PA-ACCT-ID", "") : "";
            boolean isNumeric;
            try { Long.parseLong(paAcctId.trim()); isNumeric = true; }
            catch (NumberFormatException e) { isNumeric = false; }

            if (isNumeric) {
                // PERFORM 3100-INSERT-PARENT-SEG-GSAM THRU 3100-EXIT
                insertParentSegGsam3100();
            }

            // Inner loop: PERFORM 3000-FIND-NEXT-AUTH-DTL THRU 3000-EXIT
            //   UNTIL WS-END-OF-CHILD-SEG = 'Y'
            wsEndOfChildSeg = ' ';
            while (wsEndOfChildSeg != 'Y') {
                findNextAuthDtl3000();
            }
        } else if ("GB".equals(pautPcbStatus)) {
            // WHEN END-OF-DB
            wsEndOfRootSeg = 'Y';
        } else {
            // WHEN OTHER
            LOG.error("ERROR IN GN CALL FOR ROOT:{}", pautPcbStatus);
            abend9999();
        }
    }
    // 2000-EXIT: EXIT

    /** 3000-FIND-NEXT-AUTH-DTL */
    private void findNextAuthDtl3000() {
        // CALL 'CBLTDLI' USING FUNC-GNP PAUTBPCB PENDING-AUTH-DETAILS CHILD-UNQUAL-SSA
        pendingAuthDetails = imsIO.getNextWithinParent(PAUT_PCB, CHILD_UNQUAL_SSA);
        pautPcbStatus = imsIO.getPcbStatus();
        if (pautPcbStatus == null) pautPcbStatus = "  ";

        // EVALUATE TRUE
        if ("  ".equals(pautPcbStatus) || pautPcbStatus.trim().isEmpty()) {
            // WHEN STATUS-OK
            wsNoDtlRead++;
            // PERFORM 3200-INSERT-CHILD-SEG-GSAM THRU 3200-EXIT
            insertChildSegGsam3200();
        } else if ("GE".equals(pautPcbStatus)) {
            // WHEN SEGMENT-NOT-FOUND (no more children)
            wsEndOfChildSeg = 'Y';
        } else {
            // WHEN OTHER
            LOG.error("ERROR IN GNP CALL FOR CHILD:{}", pautPcbStatus);
            abend9999();
        }
    }
    // 3000-EXIT: EXIT

    /** 3100-INSERT-PARENT-SEG-GSAM */
    private void insertParentSegGsam3100() {
        // CALL 'CBLTDLI' USING FUNC-ISRT PASFLPCB PENDING-AUTH-SUMMARY
        String rec = pendingAuthSummary != null ? pendingAuthSummary.toString() : "";
        pasflPcbStatus = imsIO.insertGsam(PASFL_PCB, rec);
        if (pasflPcbStatus == null) pasflPcbStatus = "  ";

        if ("  ".equals(pasflPcbStatus) || pasflPcbStatus.trim().isEmpty()) {
            wsTotRecWritten++;
        } else {
            LOG.error("GSAM INSERT PARENT FAILED:{}", pasflPcbStatus);
            abend9999();
        }
    }
    // 3100-EXIT: EXIT

    /** 3200-INSERT-CHILD-SEG-GSAM */
    private void insertChildSegGsam3200() {
        // CALL 'CBLTDLI' USING FUNC-ISRT PADFLPCB PENDING-AUTH-DETAILS
        String rec = pendingAuthDetails != null ? pendingAuthDetails.toString() : "";
        String padflPcbStatus = imsIO.insertGsam(PADFL_PCB, rec);
        if (padflPcbStatus == null) padflPcbStatus = "  ";

        if ("  ".equals(padflPcbStatus) || padflPcbStatus.trim().isEmpty()) {
            wsTotRecWritten++;
        } else {
            LOG.error("GSAM INSERT CHILD FAILED:{}", padflPcbStatus);
            abend9999();
        }
    }
    // 3200-EXIT: EXIT

    /** 4000-FILE-CLOSE */
    private void fileClose4000() {
        LOG.info("CLOSING THE FILE");
        imsIO.terminate();
    }
    // 4000-EXIT: EXIT

    /** 9999-ABEND */
    private void abend9999() {
        LOG.error("IMS UNLOAD GSAM ABENDING ...");
        imsIO.terminate();
        // MOVE 16 TO RETURN-CODE
        // GOBACK
        throw new RuntimeException("DBUNLDGS ABEND, RETURN-CODE=16");
    }
    // 9999-EXIT: EXIT
}
