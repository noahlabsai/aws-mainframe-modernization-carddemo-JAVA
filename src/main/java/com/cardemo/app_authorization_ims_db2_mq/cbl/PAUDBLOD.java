package com.cardemo.app_authorization_ims_db2_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of PAUDBLOD.CBL (370 lines, 10 paragraphs).
 * BATCH/IMS — Load IMS Auth DB from two sequential input files.
 * INFILE1 = root segments (PAUTSUM0), INFILE2 = child segments (PAUTDTL1).
 * Uses CBLTDLI calls: FUNC-ISRT (root), FUNC-GU + FUNC-ISRT (child).
 */
public class PAUDBLOD {
    private static final Logger LOG = LoggerFactory.getLogger(PAUDBLOD.class);

    // ---------------------------------------------------------------
    // Interfaces replacing IMS CBLTDLI and file I/O
    // ---------------------------------------------------------------
    public interface SeqFileIO {
        void open(String fileName, String mode);
        String readNext(String fileName);  // returns raw record or null at EOF
        void close(String fileName);
        String getStatus(String fileName);
    }
    public interface ImsIO {
        /** CBLTDLI FUNC-ISRT using unqualified SSA */
        String insert(String pcbName, Map<String,Object> segment, String ssaSegName);
        /** CBLTDLI FUNC-GU using qualified SSA */
        String getUnique(String pcbName, Map<String,Object> segment, String ssaSegName,
                         String keyField, String relOper, Object keyValue);
        String getPcbStatus();
        String getSegName();
        String getKeyFeedback();
    }

    // ---------------------------------------------------------------
    // FILE SECTION
    // FD INFILE1: INFIL1-REC PIC X(100)
    // FD INFILE2: ROOT-SEG-KEY PIC S9(11) COMP-3, CHILD-SEG-REC PIC X(200)
    // ---------------------------------------------------------------
    private String infil1Rec = "";
    private long rootSegKey = 0;
    private String childSegRec = "";

    // ---------------------------------------------------------------
    // WORKING-STORAGE SECTION — WS-VARIABLES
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

    private char wsErrFlg = 'N';          // 88 ERR-FLG-ON='Y', ERR-FLG-OFF='N'
    private char wsEndOfAuthdbFlag = 'N'; // 88 END-OF-AUTHDB='Y'
    private char wsMoreAuthsFlag = 'N';   // 88 MORE-AUTHS='Y'
    private char wsEndOfInfile1 = ' ';
    private char wsEndOfInfile2 = ' ';
    private String wsInfileStatus = "  ";
    private String wsInfil1Status = "  ";
    private String wsInfil2Status = "  ";
    private char endRootSegFile = ' ';
    private char endChildSegFile = ' ';
    private String wsCustidStatus = "  ";

    // WK-CHKPT-ID: FILLER 'RMAD' + WK-CHKPT-ID-CTR PIC 9(04)
    private String wkChkptId = "RMAD0000";

    // ---------------------------------------------------------------
    // WS-IMS-VARIABLES
    // ---------------------------------------------------------------
    private String imsReturnCode = "  ";
    // 88 STATUS-OK: '  ', 'FW'
    // 88 SEGMENT-NOT-FOUND: 'GE'
    // 88 DUPLICATE-SEGMENT-FOUND: 'II'
    // 88 WRONG-PARENTAGE: 'GP'
    // 88 END-OF-DB: 'GB'
    // 88 DATABASE-UNAVAILABLE: 'BA'
    // 88 PSB-SCHEDULED-MORE-THAN-ONCE: 'TC'
    // 88 COULD-NOT-SCHEDULE-PSB: 'TE'
    // 88 RETRY-CONDITION: 'BA', 'FH', 'TE'
    private char wsImsPsbSchdFlg = 'N';   // 88 IMS-PSB-SCHD='Y'

    // ---------------------------------------------------------------
    // ROOT-QUAL-SSA (qualified SSA for GU call)
    // ---------------------------------------------------------------
    private static final String QUAL_SSA_SEG_NAME = "PAUTSUM0";
    private static final String QUAL_SSA_KEY_FIELD = "ACCNTID ";
    private static final String QUAL_SSA_REL_OPER = "EQ";
    private long qualSsaKeyValue = 0;  // PIC S9(11) COMP-3

    // ROOT-UNQUAL-SSA: 'PAUTSUM0 '
    private static final String ROOT_UNQUAL_SSA = "PAUTSUM0";
    // CHILD-UNQUAL-SSA: 'PAUTDTL1 '
    private static final String CHILD_UNQUAL_SSA = "PAUTDTL1";

    // ---------------------------------------------------------------
    // PRM-INFO
    // ---------------------------------------------------------------
    private int pExpiryDays = 0;          // PIC 9(02)
    private String pChkpFreq = "";        // PIC X(05)
    private String pChkpDisFreq = "";     // PIC X(05)
    private char pDebugFlag = 'N';        // 88 DEBUG-ON='Y', DEBUG-OFF='N'

    // ---------------------------------------------------------------
    // IMS SEGMENT LAYOUTS (COPY CIPAUSMY, COPY CIPAUDTY)
    // ---------------------------------------------------------------
    private Map<String,Object> pendingAuthSummary = new HashMap<>();
    private Map<String,Object> pendingAuthDetails = new HashMap<>();

    // PCB status fields (from COPY PAUTBPCB)
    private String pautPcbStatus = "  ";
    private String pautSegName = "";
    private String pautKeyfb = "";

    private final SeqFileIO fileIO;
    private final ImsIO imsIO;

    public PAUDBLOD(SeqFileIO fileIO, ImsIO imsIO) {
        this.fileIO = Objects.requireNonNull(fileIO);
        this.imsIO = Objects.requireNonNull(imsIO);
    }

    // ---------------------------------------------------------------
    // PROCEDURE DIVISION USING IO-PCB-MASK PAUTBPCB
    // ---------------------------------------------------------------

    /** MAIN-PARA */
    public void execute() {
        // ENTRY 'DLITCBL' USING PAUTBPCB
        LOG.info("STARTING PAUDBLOD");

        initialize1000();

        // PERFORM 2000-READ-ROOT-SEG-FILE THRU 2000-EXIT
        // UNTIL END-ROOT-SEG-FILE = 'Y'
        while (endRootSegFile != 'Y') {
            readRootSegFile2000();
        }

        // PERFORM 3000-READ-CHILD-SEG-FILE THRU 3000-EXIT
        // UNTIL END-CHILD-SEG-FILE = 'Y'
        while (endChildSegFile != 'Y') {
            readChildSegFile3000();
        }

        fileClose4000();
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

        // OPEN INPUT INFILE1
        fileIO.open("INFILE1", "INPUT");
        wsInfil1Status = fileIO.getStatus("INFILE1");
        if ("  ".equals(wsInfil1Status) || "00".equals(wsInfil1Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN OPENING INFILE1:{}", wsInfil1Status);
            abend9999();
        }

        // OPEN INPUT INFILE2
        fileIO.open("INFILE2", "INPUT");
        wsInfil2Status = fileIO.getStatus("INFILE2");
        if ("  ".equals(wsInfil2Status) || "00".equals(wsInfil2Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN OPENING INFILE2:{}", wsInfil2Status);
            abend9999();
        }
    }
    // 1000-EXIT: EXIT

    /** 2000-READ-ROOT-SEG-FILE */
    private void readRootSegFile2000() {
        // READ INFILE1
        String rec = fileIO.readNext("INFILE1");
        wsInfil1Status = fileIO.getStatus("INFILE1");

        if ("  ".equals(wsInfil1Status) || "00".equals(wsInfil1Status)) {
            // MOVE INFIL1-REC TO PENDING-AUTH-SUMMARY
            infil1Rec = rec != null ? rec : "";
            pendingAuthSummary.put("RAW", infil1Rec);
            // PERFORM 2100-INSERT-ROOT-SEG THRU 2100-EXIT
            insertRootSeg2100();
        } else {
            if ("10".equals(wsInfil1Status)) {
                // EOF
                endRootSegFile = 'Y';
            } else {
                LOG.error("ERROR READING ROOT SEG INFILE");
            }
        }
    }
    // 2000-EXIT: EXIT

    /** 2100-INSERT-ROOT-SEG */
    private void insertRootSeg2100() {
        // CALL 'CBLTDLI' USING FUNC-ISRT PAUTBPCB PENDING-AUTH-SUMMARY ROOT-UNQUAL-SSA
        pautPcbStatus = imsIO.insert("PAUTBPCB", pendingAuthSummary, ROOT_UNQUAL_SSA);
        if (pautPcbStatus == null) pautPcbStatus = "  ";

        LOG.info(" *******************************");
        LOG.info(" *******************************");

        if ("  ".equals(pautPcbStatus) || pautPcbStatus.trim().isEmpty()) {
            LOG.info("ROOT INSERT SUCCESS    ");
        }
        if ("II".equals(pautPcbStatus)) {
            LOG.info("ROOT SEGMENT ALREADY IN DB");
        }
        if (!"  ".equals(pautPcbStatus) && !pautPcbStatus.trim().isEmpty() && !"II".equals(pautPcbStatus)) {
            LOG.error("ROOT INSERT FAILED  :{}", pautPcbStatus);
            abend9999();
        }
    }
    // 2100-EXIT: EXIT

    /** 3000-READ-CHILD-SEG-FILE */
    private void readChildSegFile3000() {
        // READ INFILE2
        String rec = fileIO.readNext("INFILE2");
        wsInfil2Status = fileIO.getStatus("INFILE2");

        if ("  ".equals(wsInfil2Status) || "00".equals(wsInfil2Status)) {
            if (rec != null && rec.length() >= 6) {
                // ROOT-SEG-KEY PIC S9(11) COMP-3 — first 6 bytes
                try { rootSegKey = Long.parseLong(rec.substring(0, 11).trim()); }
                catch (NumberFormatException e) { rootSegKey = 0; }
                // IF ROOT-SEG-KEY IS NUMERIC
                String keyStr = String.valueOf(rootSegKey);
                boolean isNumeric;
                try { Long.parseLong(keyStr); isNumeric = true; }
                catch (NumberFormatException e) { isNumeric = false; }

                if (isNumeric) {
                    // MOVE ROOT-SEG-KEY TO QUAL-SSA-KEY-VALUE
                    qualSsaKeyValue = rootSegKey;
                    // MOVE CHILD-SEG-REC TO PENDING-AUTH-DETAILS
                    childSegRec = rec.length() > 11 ? rec.substring(11) : "";
                    pendingAuthDetails.put("RAW", childSegRec);
                    // PERFORM 3100-INSERT-CHILD-SEG THRU 3100-EXIT
                    insertChildSeg3100();
                }
            }
        } else {
            if ("10".equals(wsInfil2Status)) {
                endChildSegFile = 'Y';
            } else {
                LOG.error("ERROR READING CHILD SEG INFILE");
            }
        }
    }
    // 3000-EXIT: EXIT

    /** 3100-INSERT-CHILD-SEG */
    private void insertChildSeg3100() {
        // INITIALIZE PAUT-PCB-STATUS
        pautPcbStatus = "  ";

        // CALL 'CBLTDLI' USING FUNC-GU PAUTBPCB PENDING-AUTH-SUMMARY ROOT-QUAL-SSA
        pautPcbStatus = imsIO.getUnique("PAUTBPCB", pendingAuthSummary,
                QUAL_SSA_SEG_NAME, QUAL_SSA_KEY_FIELD, QUAL_SSA_REL_OPER, qualSsaKeyValue);
        if (pautPcbStatus == null) pautPcbStatus = "  ";

        LOG.info("***************************");
        LOG.info("***************************");

        if ("  ".equals(pautPcbStatus) || pautPcbStatus.trim().isEmpty()) {
            LOG.info("GU CALL TO ROOT SEG SUCCESS");
            // PERFORM 3200-INSERT-IMS-CALL THRU 3200-EXIT
            insertImsCall3200();

            // After 3200, check if root GU+child insert caused error
            if (!"  ".equals(pautPcbStatus) && !pautPcbStatus.trim().isEmpty() && !"II".equals(pautPcbStatus)) {
                LOG.error("ROOT GU CALL FAIL:{}", pautPcbStatus);
                LOG.error("KFB AREA IN CHILD:{}", pautKeyfb);
                abend9999();
            }
        }
    }
    // 3100-EXIT: EXIT

    /** 3200-INSERT-IMS-CALL */
    private void insertImsCall3200() {
        // CALL 'CBLTDLI' USING FUNC-ISRT PAUTBPCB PENDING-AUTH-DETAILS CHILD-UNQUAL-SSA
        pautPcbStatus = imsIO.insert("PAUTBPCB", pendingAuthDetails, CHILD_UNQUAL_SSA);
        if (pautPcbStatus == null) pautPcbStatus = "  ";

        if ("  ".equals(pautPcbStatus) || pautPcbStatus.trim().isEmpty()) {
            LOG.info("CHILD SEGMENT INSERTED SUCCESS");
        }
        if ("II".equals(pautPcbStatus)) {
            LOG.info("CHILD SEGMENT ALREADY IN DB");
        }
        if (!"  ".equals(pautPcbStatus) && !pautPcbStatus.trim().isEmpty() && !"II".equals(pautPcbStatus)) {
            LOG.error("INSERT CALL FAIL FOR CHILD:{}", pautPcbStatus);
            LOG.error("KFB AREA IN CHILD:{}", pautKeyfb);
            abend9999();
        }
    }
    // 3200-EXIT: EXIT

    /** 4000-FILE-CLOSE */
    private void fileClose4000() {
        LOG.info("CLOSING THE FILE");

        // CLOSE INFILE1
        fileIO.close("INFILE1");
        wsInfil1Status = fileIO.getStatus("INFILE1");
        if ("  ".equals(wsInfil1Status) || "00".equals(wsInfil1Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN CLOSING 1ST FILE:{}", wsInfil1Status);
        }

        // CLOSE INFILE2
        fileIO.close("INFILE2");
        wsInfil2Status = fileIO.getStatus("INFILE2");
        if ("  ".equals(wsInfil2Status) || "00".equals(wsInfil2Status)) {
            // CONTINUE
        } else {
            LOG.error("ERROR IN CLOSING 2ND FILE:{}", wsInfil2Status);
        }
    }
    // 4000-EXIT: EXIT

    /** 9999-ABEND */
    private void abend9999() {
        LOG.error("IMS LOAD ABENDING ...");
        // MOVE 16 TO RETURN-CODE
        // GOBACK
        throw new RuntimeException("PAUDBLOD ABEND, RETURN-CODE=16");
    }
    // 9999-EXIT: EXIT
}
