package com.cardemo.app_authorization_ims_db2_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Java 1:1 translation of CBPAUP0C.cbl (386 lines, 18 paragraphs).
 * BATCH/IMS — Delete Expired Pending Authorization Messages.
 */
public class CBPAUP0C {
    private static final Logger LOG = LoggerFactory.getLogger(CBPAUP0C.class);
    private static final String PSB_NAME = "PSBPAUTL";
    private static final int PAUT_PCB_NUM = 1;
    private static final int CHECKPOINT_INTERVAL = 100;

    // WS counters & flags (lines 40-80)
    private int wsNoSumryRead = 0, wsNoSumryDeleted = 0;
    private int wsNoDtlRead = 0, wsNoDtlDeleted = 0;
    private int wsNoChkp = 0, wsAuthSmryProcCnt = 0;
    private int wsExpiryDays = 5;
    private int wsAuthDate = 0, wsDayDiff = 0;
    private int currentYyddd = 0;
    private char wsErrFlg = 'N';                           // 88 ERR-FLG-ON/OFF
    private char wsEndOfAuthdb = 'N';                      // 88 END-OF-AUTHDB/NOT
    private char wsNoMoreAuths = 'N';                      // 88 NO-MORE-AUTHS/MORE-AUTHS
    private char wsQualifiedForDelete = 'N';               // 88 QUALIFIED/NOT-QUALIFIED
    // PARM fields
    private int pExpiryDays = 5;
    private int pChkpFreq = 5;
    private int pChkpDisFreq = 10;
    private char pDebugFlag = 'N';
    private String wsCurrAppId = "";
    private String wkChkptId = "CBPAUP0C";
    // IMS segments
    private Map<String, Object> pendingAuthSummary = new HashMap<>();
    private Map<String, Object> pendingAuthDetails = new HashMap<>();
    // Summary accumulators
    private int paApprovedAuthCnt = 0, paDeclinedAuthCnt = 0;
    private BigDecimal paApprovedAuthAmt = BigDecimal.ZERO;
    private BigDecimal paDeclinedAuthAmt = BigDecimal.ZERO;

    private final ImsIO imsIO;
    public interface ImsIO {
        boolean schedulePsb(String psb);
        Map<String, Object> getUnique(int pcb, String seg, String key, Object val);
        Map<String, Object> getNext(int pcb, String seg);
        Map<String, Object> getNextWithin(int pcb, String seg, String pSeg, String pKey, Object pVal);
        boolean delete(int pcb, String seg);
        boolean terminate();
        String getStatus();
        void checkpoint();
    }

    public CBPAUP0C(ImsIO imsIO) { this.imsIO = Objects.requireNonNull(imsIO); }

    /** MAIN-PARA */
    public void execute() {
        initialize1000();
        findNextAuthSummary2000();
        while (wsErrFlg == 'N' && wsEndOfAuthdb == 'N') {
            findNextAuthDtl3000();
            while (wsNoMoreAuths == 'N') {
                checkIfExpired4000();
                if (wsQualifiedForDelete == 'Y') {
                    deleteAuthDtl5000();
                }
                findNextAuthDtl3000();
            }
            if (paApprovedAuthCnt <= 0 && paDeclinedAuthCnt <= 0) {
                deleteAuthSummary6000();
            }
            if (wsAuthSmryProcCnt > pChkpFreq) {
                takeCheckpoint9000();
                wsAuthSmryProcCnt = 0;
            }
            findNextAuthSummary2000();
        }
        takeCheckpoint9000();
        LOG.info(" ");
        LOG.info("*-------------------------------------*");
        LOG.info("# TOTAL SUMMARY READ  :{}", wsNoSumryRead);
        LOG.info("# SUMMARY REC DELETED :{}", wsNoSumryDeleted);
        LOG.info("# TOTAL DETAILS READ  :{}", wsNoDtlRead);
        LOG.info("# DETAILS REC DELETED :{}", wsNoDtlDeleted);
        LOG.info("*-------------------------------------*");
    }

    /** 1000-INITIALIZE */
    private void initialize1000() {
        // ACCEPT CURRENT-DATE FROM DAY → YYDDD format
        LocalDate today = LocalDate.now();
        currentYyddd = (today.getYear() % 100) * 1000 + today.getDayOfYear();
        LOG.info("STARTING PROGRAM CBPAUP0C::");
        LOG.info("*-------------------------------------*");
        LOG.info("TODAYS DATE            :{}", currentYyddd);
        // Parse PARM: P-EXPIRY-DAYS, P-CHKP-FREQ, P-CHKP-DIS-FREQ, P-DEBUG-FLAG
        // (defaults already set in field declarations)
        wsExpiryDays = pExpiryDays;
        boolean ok = imsIO.schedulePsb(PSB_NAME);
        if (!ok) { LOG.error("CBPAUP0C: PSB schedule failed"); abend9999(); }
    }

    /** 2000-FIND-NEXT-AUTH-SUMMARY */
    private void findNextAuthSummary2000() {
        if (pDebugFlag == 'Y') {
            LOG.info("DEBUG: AUTH SMRY READ : {}", wsNoSumryRead);
        }
        Map<String, Object> seg = imsIO.getNext(PAUT_PCB_NUM, "PAUTSUM0");
        String dibstat = imsIO.getStatus();
        if ("  ".equals(dibstat) || dibstat == null || dibstat.isBlank()) {
            wsEndOfAuthdb = 'N';                           // SET NOT-END-OF-AUTHDB TO TRUE
            wsNoSumryRead++;
            wsAuthSmryProcCnt++;
            pendingAuthSummary = seg != null ? seg : new HashMap<>();
            wsCurrAppId = (String) pendingAuthSummary.getOrDefault("PA-ACCT-ID", "");
            // Load summary accumulators
            paApprovedAuthCnt = toInt(pendingAuthSummary.get("PA-APPROVED-AUTH-CNT"));
            paDeclinedAuthCnt = toInt(pendingAuthSummary.get("PA-DECLINED-AUTH-CNT"));
            paApprovedAuthAmt = toBd(pendingAuthSummary.get("PA-APPROVED-AUTH-AMT"));
            paDeclinedAuthAmt = toBd(pendingAuthSummary.get("PA-DECLINED-AUTH-AMT"));
        } else if ("GB".equals(dibstat)) {
            wsEndOfAuthdb = 'Y';                           // SET END-OF-AUTHDB TO TRUE
        } else {
            LOG.error("AUTH SUMMARY READ FAILED  :{}", dibstat);
            LOG.error("SUMMARY READ BEFORE ABEND :{}", wsNoSumryRead);
            abend9999();
        }
    }

    /** 3000-FIND-NEXT-AUTH-DTL */
    private void findNextAuthDtl3000() {
        if (pDebugFlag == 'Y') {
            LOG.info("DEBUG: AUTH DTL READ : {}", wsNoDtlRead);
        }
        // EXEC DLI GNP USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) INTO(PENDING-AUTH-DETAILS)
        Map<String, Object> seg = imsIO.getNextWithin(PAUT_PCB_NUM, "PAUTDTL1", "PAUTSUM0", "ACCNTID", wsCurrAppId);
        String dibstat = imsIO.getStatus();
        if ("  ".equals(dibstat) || dibstat == null || dibstat.isBlank()) {
            wsNoMoreAuths = 'N';                           // SET MORE-AUTHS TO TRUE
            wsNoDtlRead++;
            pendingAuthDetails = seg != null ? seg : new HashMap<>();
        } else if ("GE".equals(dibstat) || "GB".equals(dibstat)) {
            wsNoMoreAuths = 'Y';                           // SET NO-MORE-AUTHS TO TRUE
        } else {
            LOG.error("AUTH DETAIL READ FAILED  :{}", dibstat);
            LOG.error("SUMMARY AUTH APP ID      :{}", wsCurrAppId);
            LOG.error("DETAIL READ BEFORE ABEND :{}", wsNoDtlRead);
            abend9999();
        }
    }

    /** 4000-CHECK-IF-EXPIRED — uses 9's complement date math per COBOL */
    private void checkIfExpired4000() {
        // COMPUTE WS-AUTH-DATE = 99999 - PA-AUTH-DATE-9C
        int paAuthDate9c = toInt(pendingAuthDetails.get("PA-AUTH-DATE-9C"));
        wsAuthDate = 99999 - paAuthDate9c;
        // COMPUTE WS-DAY-DIFF = CURRENT-YYDDD - WS-AUTH-DATE
        wsDayDiff = currentYyddd - wsAuthDate;
        if (wsDayDiff >= wsExpiryDays) {
            wsQualifiedForDelete = 'Y';                    // SET QUALIFIED-FOR-DELETE TO TRUE
            String respCode = (String) pendingAuthDetails.getOrDefault("PA-AUTH-RESP-CODE", "");
            if ("00".equals(respCode)) {
                paApprovedAuthCnt--;
                BigDecimal approvedAmt = toBd(pendingAuthDetails.get("PA-APPROVED-AMT"));
                paApprovedAuthAmt = paApprovedAuthAmt.subtract(approvedAmt);
            } else {
                paDeclinedAuthCnt--;
                BigDecimal tranAmt = toBd(pendingAuthDetails.get("PA-TRANSACTION-AMT"));
                paDeclinedAuthAmt = paDeclinedAuthAmt.subtract(tranAmt);
            }
        } else {
            wsQualifiedForDelete = 'N';                    // SET NOT-QUALIFIED-FOR-DELETE TO TRUE
        }
    }

    /** 5000-DELETE-AUTH-DTL */
    private void deleteAuthDtl5000() {
        if (pDebugFlag == 'Y') {
            LOG.info("DEBUG: AUTH DTL DLET : {}", wsCurrAppId);
        }
        // EXEC DLI DLET USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTDTL1) FROM(PENDING-AUTH-DETAILS)
        boolean ok = imsIO.delete(PAUT_PCB_NUM, "PAUTDTL1");
        String dibstat = imsIO.getStatus();
        if ("  ".equals(dibstat) || dibstat == null || dibstat.isBlank()) {
            wsNoDtlDeleted++;
        } else {
            LOG.error("AUTH DETAIL DELETE FAILED :{}", dibstat);
            LOG.error("AUTH APP ID               :{}", wsCurrAppId);
            abend9999();
        }
    }

    /** 6000-DELETE-AUTH-SUMMARY */
    private void deleteAuthSummary6000() {
        if (pDebugFlag == 'Y') {
            LOG.info("DEBUG: AUTH SMRY DLET : {}", wsCurrAppId);
        }
        // EXEC DLI DLET USING PCB(PAUT-PCB-NUM) SEGMENT(PAUTSUM0) FROM(PENDING-AUTH-SUMMARY)
        boolean ok = imsIO.delete(PAUT_PCB_NUM, "PAUTSUM0");
        String dibstat = imsIO.getStatus();
        if ("  ".equals(dibstat) || dibstat == null || dibstat.isBlank()) {
            wsNoSumryDeleted++;
        } else {
            LOG.error("AUTH SUMMARY DELETE FAILED :{}", dibstat);
            LOG.error("AUTH APP ID                :{}", wsCurrAppId);
            abend9999();
        }
    }

    /** 9000-TAKE-CHECKPOINT */
    private void takeCheckpoint9000() {
        // EXEC DLI CHKP ID(WK-CHKPT-ID)
        imsIO.checkpoint();
        String dibstat = imsIO.getStatus();
        if ("  ".equals(dibstat) || dibstat == null || dibstat.isBlank()) {
            wsNoChkp++;
            if (wsNoChkp >= pChkpDisFreq) {
                wsNoChkp = 0;
                LOG.info("CHKP SUCCESS: AUTH COUNT - {}, APP ID - {}", wsNoSumryRead, wsCurrAppId);
            }
        } else {
            LOG.error("CHKP FAILED: DIBSTAT - {}, REC COUNT - {}, APP ID - {}",
                       dibstat, wsNoSumryRead, wsCurrAppId);
            abend9999();
        }
    }

    /** 9999-ABEND */
    private void abend9999() {
        LOG.error("CBPAUP0C ABENDING ...");
        throw new RuntimeException("CBPAUP0C ABEND - RETURN-CODE 16");
    }

    // Utility: safe int parse
    private int toInt(Object o) {
        if (o == null) return 0;
        try { return Integer.parseInt(o.toString().trim()); }
        catch (NumberFormatException e) { return 0; }
    }
    // Utility: safe BigDecimal parse
    private BigDecimal toBd(Object o) {
        if (o == null) return BigDecimal.ZERO;
        try { return new BigDecimal(o.toString().trim()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }
}
