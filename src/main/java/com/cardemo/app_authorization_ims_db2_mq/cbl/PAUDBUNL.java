package com.cardemo.app_authorization_ims_db2_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of PAUDBUNL.CBL (318 lines, 7 paragraphs).
 * BATCH/IMS — Unload IMS Auth DB to two sequential output files.
 * OPFILE1 = root segments (PAUTSUM0), OPFILE2 = child segments (PAUTDTL1).
 * Uses CBLTDLI calls: FUNC-GN (root), FUNC-GNP (child).
 */
public class PAUDBUNL {
    private static final Logger LOG = LoggerFactory.getLogger(PAUDBUNL.class);

    // ---------------------------------------------------------------
    // Interfaces replacing IMS CBLTDLI and file I/O
    // ---------------------------------------------------------------
    public interface SeqFileIO {
        void open(String fileName, String mode);
        void write(String fileName, String record);
        void close(String fileName);
        String getStatus(String fileName);
    }
    public interface ImsIO {
        /** CBLTDLI FUNC-GN with unqualified SSA */
        Map<String,Object> getNext(String pcbName, String ssaSegName);
        /** CBLTDLI FUNC-GNP with unqualified SSA */
        Map<String,Object> getNextWithinParent(String pcbName, String ssaSegName);
        String getPcbStatus();
        String getSegName();
        String getKeyFeedback();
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
    private int wsAuthDate = 0;           // PIC 9(05)
    private short wsExpiryDays = 0;       // PIC S9(4) COMP
    private short wsDayDiff = 0;          // PIC S9(4) COMP
    private short idx = 0;                // PIC S9(4) COMP
    private long wsCurrAppId = 0;         // PIC 9(11)

    private int wsNoChkp = 0;             // PIC 9(8) VALUE 0
    private int wsAuthSmryProcCnt = 0;    // PIC 9(8) VALUE 0
    private int wsTotRecWritten = 0;      // PIC S9(8) COMP VALUE 0
    private int wsNoSumryRead = 0;        // PIC S9(8) COMP VALUE 0
    private int wsNoSumryDeleted = 0;     // PIC S9(8) COMP VALUE 0
    private int wsNoDtlRead = 0;          // PIC S9(8) COMP VALUE 0
    private int wsNoDtlDeleted = 0;       // PIC S9(8) COMP VALUE 0

    private char wsErrFlg = 'N';
    private char wsEndOfAuthdbFlag = 'N'; // 88 END-OF-AUTHDB='Y'
    private char wsMoreAuthsFlag = 'N';   // 88 MORE-AUTHS='Y'
    private char wsEndOfRootSeg = ' ';    // used in PERFORM UNTIL
    private char wsEndOfChildSeg = ' ';   // used in inner PERFORM UNTIL
    private String wsOutfl1Status = "  ";
    private String wsOutfl2Status = "  ";

    // ---------------------------------------------------------------
    // WS-IMS-VARIABLES — PCB status with level-88 conditions
    // ---------------------------------------------------------------
    private String pautPcbStatus = "  ";
    // 88 STATUS-OK: '  ', 'FW'
    // 88 SEGMENT-NOT-FOUND: 'GE'
    // 88 DUPLICATE-SEGMENT-FOUND: 'II'
    // 88 WRONG-PARENTAGE: 'GP'
    // 88 END-OF-DB: 'GB'
    // 88 DATABASE-UNAVAILABLE: 'BA'
    // 88 PSB-SCHEDULED-MORE-THAN-ONCE: 'TC'
    // 88 COULD-NOT-SCHEDULE-PSB: 'TE'
    // 88 RETRY-CONDITION: 'BA', 'FH', 'TE'
    private char wsImsPsbSchdFlg = 'N';

    // ROOT-UNQUAL-SSA: 'PAUTSUM0 '
    private static final String ROOT_UNQUAL_SSA = "PAUTSUM0";
    // CHILD-UNQUAL-SSA: 'PAUTDTL1 '
    private static final String CHILD_UNQUAL_SSA = "PAUTDTL1";

    // PRM-INFO
    private int pExpiryDays = 0;
    private String pChkpFreq = "";
    private String pChkpDisFreq = "";
    private char pDebugFlag = 'N';

    // IMS SEGMENT LAYOUTS (COPY CIPAUSMY, COPY CIPAUDTY)
    private Map<String,Object> pendingAuthSummary = new HashMap<>();
    private Map<String,Object> pendingAuthDetails = new HashMap<>();

    private String pautSegName = "";
    private String pautKeyfb = "";

    private final SeqFileIO fileIO;
    private final ImsIO imsIO;

    public PAUDBUNL(SeqFileIO fileIO, ImsIO imsIO) {
        this.fileIO = Objects.requireNonNull(fileIO);
        this.imsIO = Objects.requireNonNull(imsIO);
    }

    // ---------------------------------------------------------------
    // PROCEDURE DIVISION USING IO-PCB-MASK PAUTBPCB
    // ---------------------------------------------------------------

    /** MAIN-PARA */
    public void execute() {
        LOG.info("STARTING PAUDBUNL");

        initialize1000();

        // PERFORM 2000-FIND-NEXT-AUTH-SUMMARY THRU 2000-EXIT
        //   UNTIL WS-END-OF-ROOT-SEG = 'Y'
        while (wsEndOfRootSeg != 'Y') {
            findNextAuthSummary2000();
            if (wsEndOfRootSeg != 'Y') {
                // Inner loop: PERFORM 3000-FIND-NEXT-AUTH-DTL THRU 3000-EXIT
                //   UNTIL WS-END-OF-CHILD-SEG = 'Y'
                wsEndOfChildSeg = ' ';
                while (wsEndOfChildSeg != 'Y') {
                    findNextAuthDtl3000();
                }
            }
        }

        fileClose4000();
        LOG.info("PAUDBUNL COMPLETE. SUMMARIES={} DETAILS={}", wsNoSumryRead, wsNoDtlRead);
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

        // OPEN OUTPUT OPFILE1
        fileIO.open("OPFILE1", "OUTPUT");
        wsOutfl1Status = fileIO.getStatus("OPFILE1");
        if ("  ".equals(wsOutfl1Status) || "00".equals(wsOutfl1Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN OPENING OPFILE1:{}", wsOutfl1Status);
            abend9999();
        }

        // OPEN OUTPUT OPFILE2
        fileIO.open("OPFILE2", "OUTPUT");
        wsOutfl2Status = fileIO.getStatus("OPFILE2");
        if ("  ".equals(wsOutfl2Status) || "00".equals(wsOutfl2Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN OPENING OPFILE2:{}", wsOutfl2Status);
            abend9999();
        }
    }
    // 1000-EXIT: EXIT

    /** 2000-FIND-NEXT-AUTH-SUMMARY */
    private void findNextAuthSummary2000() {
        // CALL 'CBLTDLI' USING FUNC-GN PAUTBPCB PENDING-AUTH-SUMMARY ROOT-UNQUAL-SSA
        pendingAuthSummary = imsIO.getNext("PAUTBPCB", ROOT_UNQUAL_SSA);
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
                // PERFORM 2100-INSERT-PARENT-SEG-GSAM THRU 2100-EXIT
                insertParentSegGsam2100();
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

    /** 2100-INSERT-PARENT-SEG-GSAM (write root to OPFILE1) */
    private void insertParentSegGsam2100() {
        // WRITE OPFIL1-REC FROM PENDING-AUTH-SUMMARY
        String rec = pendingAuthSummary != null ? pendingAuthSummary.toString() : "";
        fileIO.write("OPFILE1", rec);
        wsOutfl1Status = fileIO.getStatus("OPFILE1");
        if ("  ".equals(wsOutfl1Status) || "00".equals(wsOutfl1Status)) {
            wsTotRecWritten++;
        } else {
            LOG.error("ERROR WRITING OPFILE1:{}", wsOutfl1Status);
            abend9999();
        }
    }
    // 2100-EXIT: EXIT

    /** 3000-FIND-NEXT-AUTH-DTL */
    private void findNextAuthDtl3000() {
        // CALL 'CBLTDLI' USING FUNC-GNP PAUTBPCB PENDING-AUTH-DETAILS CHILD-UNQUAL-SSA
        pendingAuthDetails = imsIO.getNextWithinParent("PAUTBPCB", CHILD_UNQUAL_SSA);
        pautPcbStatus = imsIO.getPcbStatus();
        if (pautPcbStatus == null) pautPcbStatus = "  ";

        // EVALUATE TRUE
        if ("  ".equals(pautPcbStatus) || pautPcbStatus.trim().isEmpty()) {
            // WHEN STATUS-OK
            wsNoDtlRead++;
            // PERFORM 3100-INSERT-CHILD-SEG-GSAM THRU 3100-EXIT
            insertChildSegGsam3100();
        } else if ("GE".equals(pautPcbStatus)) {
            // WHEN SEGMENT-NOT-FOUND (no more children under this parent)
            wsEndOfChildSeg = 'Y';
        } else {
            // WHEN OTHER
            LOG.error("ERROR IN GNP CALL FOR CHILD:{}", pautPcbStatus);
            abend9999();
        }
    }
    // 3000-EXIT: EXIT

    /** 3100-INSERT-CHILD-SEG-GSAM (write child to OPFILE2) */
    private void insertChildSegGsam3100() {
        // Build OPFIL2-REC: ROOT-SEG-KEY + CHILD-SEG-REC
        String paAcctId = pendingAuthSummary != null ?
                (String) pendingAuthSummary.getOrDefault("PA-ACCT-ID", "0") : "0";
        try { rootSegKey = Long.parseLong(paAcctId.trim()); }
        catch (NumberFormatException e) { rootSegKey = 0; }

        String rec = String.valueOf(rootSegKey) + "|" +
                (pendingAuthDetails != null ? pendingAuthDetails.toString() : "");
        fileIO.write("OPFILE2", rec);
        wsOutfl2Status = fileIO.getStatus("OPFILE2");
        if ("  ".equals(wsOutfl2Status) || "00".equals(wsOutfl2Status)) {
            wsTotRecWritten++;
        } else {
            LOG.error("ERROR WRITING OPFILE2:{}", wsOutfl2Status);
            abend9999();
        }
    }
    // 3100-EXIT: EXIT

    /** 4000-FILE-CLOSE */
    private void fileClose4000() {
        LOG.info("CLOSING THE FILE");

        // CLOSE OPFILE1
        fileIO.close("OPFILE1");
        wsOutfl1Status = fileIO.getStatus("OPFILE1");
        if ("  ".equals(wsOutfl1Status) || "00".equals(wsOutfl1Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN CLOSING 1ST FILE:{}", wsOutfl1Status);
        }

        // CLOSE OPFILE2
        fileIO.close("OPFILE2");
        wsOutfl2Status = fileIO.getStatus("OPFILE2");
        if ("  ".equals(wsOutfl2Status) || "00".equals(wsOutfl2Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN CLOSING 2ND FILE:{}", wsOutfl2Status);
        }
    }
    // 4000-EXIT: EXIT

    /** 9999-ABEND */
    private void abend9999() {
        LOG.error("IMS UNLOAD ABENDING ...");
        // MOVE 16 TO RETURN-CODE
        // GOBACK
        throw new RuntimeException("PAUDBUNL ABEND, RETURN-CODE=16");
    }
    // 9999-EXIT: EXIT
}
