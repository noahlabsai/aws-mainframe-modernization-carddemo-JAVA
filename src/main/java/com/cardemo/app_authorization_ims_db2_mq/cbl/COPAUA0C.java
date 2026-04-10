package com.cardemo.app_authorization_ims_db2_mq.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of COPAUA0C.cbl (1027 lines, 28 paragraphs).
 * CICS/IMS/MQ — Card Authorization Decision Program.
 * Reads auth requests from MQ, validates card/account/customer via CICS files
 * and IMS DB, makes approve/decline decision, sends MQ response, writes to IMS.
 */
public class COPAUA0C {
    private static final Logger LOG = LoggerFactory.getLogger(COPAUA0C.class);

    // --- WORKING-STORAGE SECTION (WS-VARIABLES) ---
    private static final String WS_PGM_AUTH = "COPAUA0C";
    private static final String WS_CICS_TRANID = "CP00";
    private static final String WS_ACCTFILENAME = "ACCTDAT";
    private static final String WS_CUSTFILENAME = "CUSTDAT";
    private static final String WS_CARDFILENAME = "CARDDAT";
    private static final String WS_CARDFILENAME_ACCT_PATH = "CARDAIX";
    private static final String WS_CCXREF_FILE = "CCXREF";
    private static final int WS_REQSTS_PROCESS_LIMIT = 500;

    private int wsMsgProcessed = 0;
    private String wsRequestQname = "";
    private String wsReplyQname = "";
    private String wsSaveCorrelid = "";
    private int wsRespLength = 1;
    private int wsRespCd = 0;
    private int wsReasCd = 0;
    private long wsAbsTime = 0;
    private int wsWaitInterval = 5000;
    private String wsTransactionAmtAn = "";
    private BigDecimal wsTransactionAmt = BigDecimal.ZERO;
    private BigDecimal wsAvailableAmt = BigDecimal.ZERO;
    private BigDecimal wsApprovedAmt = BigDecimal.ZERO;
    private String wsApprovedAmtDis = "";
    private String wsCurDateX6 = "";
    private String wsCurTimeX6 = "";
    private int wsCurTimeMs = 0;
    private long wsYyddd = 0;
    private long wsCurTimeN6 = 0;
    private long wsTimeWithMs = 0;
    private String wsTriggerData = "";
    private String wsCodeDisplay = "";

    // --- 88-level flags ---
    private boolean noMoreMsgAvailable = false;
    private boolean wsLoopEnd = false;
    private boolean wsRequestMqOpen = false;
    private boolean imsPsbSchd = false;
    private boolean cardFoundXref = true;
    private boolean foundAcctInMstr = true;
    private boolean foundCustInMstr = false;
    private boolean foundPautSmrySeg = false;
    private boolean approveAuth = true;
    private boolean declineAuth = false;
    private boolean authRespApproved = false;
    private boolean authRespDeclined = false;
    private boolean insufficientFund = false;
    private boolean cardNotActive = false;
    private boolean accountClosed = false;
    private boolean cardFraud = false;
    private boolean merchantFraud = false;

    // --- Request fields (PA-RQ-*) ---
    private String paRqAuthDate = "", paRqAuthTime = "", paRqCardNum = "";
    private String paRqAuthType = "", paRqCardExpiryDate = "";
    private String paRqMessageType = "", paRqMessageSource = "";
    private String paRqProcessingCode = "";
    private BigDecimal paRqTransactionAmt = BigDecimal.ZERO;
    private String paRqMerchantCatagoryCode = "", paRqAcqrCountryCode = "";
    private String paRqPosEntryMode = "", paRqMerchantId = "";
    private String paRqMerchantName = "", paRqMerchantCity = "";
    private String paRqMerchantState = "", paRqMerchantZip = "";
    private String paRqTransactionId = "";

    // --- Reply fields (PA-RL-*) ---
    private String paRlCardNum = "", paRlTransactionId = "";
    private String paRlAuthIdCode = "", paRlAuthRespCode = "";
    private String paRlAuthRespReason = "";
    private BigDecimal paRlApprovedAmt = BigDecimal.ZERO;

    // --- Auth detail fields ---
    private long paAuthDate9c = 0, paAuthTime9c = 0;
    private String paAuthOrigDate = "", paAuthOrigTime = "";
    private String paCardNum = "", paAuthType = "", paCardExpiryDate = "";
    private String paMessageType = "", paMessageSource = "", paProcessingCode = "";
    private BigDecimal paTransactionAmt = BigDecimal.ZERO;
    private String paMerchantCatagoryCode = "", paAcqrCountryCode = "";
    private String paPosEntryMode = "", paMerchantId = "";
    private String paMerchantName = "", paMerchantCity = "";
    private String paMerchantState = "", paMerchantZip = "";
    private String paTransactionId = "", paAuthIdCode = "";
    private String paAuthRespCode = "", paAuthRespReason = "";
    private BigDecimal paApprovedAmt = BigDecimal.ZERO;
    private boolean paMatchPending = false;
    private boolean paMatchAuthDeclined = false;
    private String paAuthFraud = " ", paFraudRptDate = " ";
    private String paAcctId = "", paCustId = "";

    // --- Summary fields ---
    private BigDecimal paCreditLimit = BigDecimal.ZERO;
    private BigDecimal paCashLimit = BigDecimal.ZERO;
    private BigDecimal paCreditBalance = BigDecimal.ZERO;
    private BigDecimal paCashBalance = BigDecimal.ZERO;
    private int paApprovedAuthCnt = 0;
    private BigDecimal paApprovedAuthAmt = BigDecimal.ZERO;
    private int paDeclinedAuthCnt = 0;
    private BigDecimal paDeclinedAuthAmt = BigDecimal.ZERO;

    // --- Account record fields ---
    private BigDecimal acctCreditLimit = BigDecimal.ZERO;
    private BigDecimal acctCurrBal = BigDecimal.ZERO;
    private BigDecimal acctCashCreditLimit = BigDecimal.ZERO;

    // --- XREF fields ---
    private String xrefCardNum = "", xrefAcctId = "", xrefCustId = "";

    // --- Error log fields ---
    private String errLocation = "", errMessage = "", errEventKey = "";
    private String errCode1 = "", errCode2 = "";
    private String errApplication = "", errProgram = "";
    private String errDate = "", errTime = "";
    private boolean errCritical = false;
    private boolean errWarning = false;
    private String errType = ""; // MQ, IMS, CICS, APP

    // --- Dependencies ---
    private final MqIO mqIO;
    private final FileIO fileIO;
    private final ImsIO imsIO;
    private final CicsIO cicsIO;

    // --- PSB name ---
    private static final String PSB_NAME = "PSBPAUTL";
    private static final int PAUT_PCB_NUM = 1;

    public interface MqIO {
        boolean openQueue(String queueName, String mode);
        Map<String, Object> getMessage(String queueName, int waitInterval);
        boolean putMessage(String queueName, String correlId, String data, int length);
        boolean closeQueue(String queueName);
    }

    public interface FileIO {
        Map<String, Object> read(String fileName, String key);
    }

    public interface ImsIO {
        boolean schedulePsb(String psbName);
        Map<String, Object> getUnique(int pcbNum, String segmentName, String key, Object value);
        boolean replace(int pcbNum, String segmentName, Map<String, Object> data);
        boolean insert(int pcbNum, String segmentName, String parentSeg, String parentKey, Object parentVal, Map<String, Object> data);
        boolean terminate();
        String getStatus();
    }

    public interface CicsIO {
        void retrieve(Map<String, Object> into);
        long askTime();
        Map<String, String> formatTime(long absTime);
        void writeqTd(String queue, String data);
        void syncpoint();
        void returnControl();
    }

    public COPAUA0C(MqIO mqIO, FileIO fileIO, ImsIO imsIO, CicsIO cicsIO) {
        this.mqIO = Objects.requireNonNull(mqIO);
        this.fileIO = Objects.requireNonNull(fileIO);
        this.imsIO = Objects.requireNonNull(imsIO);
        this.cicsIO = Objects.requireNonNull(cicsIO);
    }

    /** MAIN-PARA */
    public void execute() {
        initialize1000();
        mainProcess2000();
        terminate9000();
        cicsIO.returnControl();
    }

    /** 1000-INITIALIZE */
    private void initialize1000() {
        Map<String, Object> mqtm = new HashMap<>();
        cicsIO.retrieve(mqtm);
        if (mqtm.containsKey("QNAME")) {
            wsRequestQname = (String) mqtm.get("QNAME");
            wsTriggerData = (String) mqtm.getOrDefault("TRIGGERDATA", "");
        }
        wsWaitInterval = 5000;
        openRequestQueue1100();
        readRequestMq3100();
    }

    /** 1100-OPEN-REQUEST-QUEUE */
    private void openRequestQueue1100() {
        boolean ok = mqIO.openQueue(wsRequestQname, "INPUT_SHARED");
        if (ok) {
            wsRequestMqOpen = true;
        } else {
            errLocation = "M001"; errCritical = true; errType = "MQ";
            errMessage = "REQ MQ OPEN ERROR";
            logError9500();
        }
    }

    /** 1200-SCHEDULE-PSB */
    private void schedulePsb1200() {
        boolean ok = imsIO.schedulePsb(PSB_NAME);
        String status = imsIO.getStatus();
        if ("AI".equals(status)) { // PSB scheduled more than once
            imsIO.terminate();
            ok = imsIO.schedulePsb(PSB_NAME);
            status = imsIO.getStatus();
        }
        if (ok && ("  ".equals(status) || status == null || status.isEmpty())) {
            imsPsbSchd = true;
        } else {
            errLocation = "I001"; errCritical = true; errType = "IMS";
            errCode1 = status != null ? status : "";
            errMessage = "IMS SCHD FAILED";
            logError9500();
        }
    }

    /** 2000-MAIN-PROCESS */
    private void mainProcess2000() {
        while (!noMoreMsgAvailable && !wsLoopEnd) {
            extractRequestMsg2100();
            processAuth5000();
            wsMsgProcessed++;
            cicsIO.syncpoint();
            imsPsbSchd = false;
            if (wsMsgProcessed > WS_REQSTS_PROCESS_LIMIT) {
                wsLoopEnd = true;
            } else {
                readRequestMq3100();
            }
        }
    }

    /** 2100-EXTRACT-REQUEST-MSG */
    private void extractRequestMsg2100() {
        String buffer = (String) lastMqMessage.getOrDefault("DATA", "");
        String[] parts = buffer.split(",", -1);
        int i = 0;
        paRqAuthDate          = i < parts.length ? parts[i++].trim() : "";
        paRqAuthTime          = i < parts.length ? parts[i++].trim() : "";
        paRqCardNum           = i < parts.length ? parts[i++].trim() : "";
        paRqAuthType          = i < parts.length ? parts[i++].trim() : "";
        paRqCardExpiryDate    = i < parts.length ? parts[i++].trim() : "";
        paRqMessageType       = i < parts.length ? parts[i++].trim() : "";
        paRqMessageSource     = i < parts.length ? parts[i++].trim() : "";
        paRqProcessingCode    = i < parts.length ? parts[i++].trim() : "";
        wsTransactionAmtAn    = i < parts.length ? parts[i++].trim() : "0";
        paRqMerchantCatagoryCode = i < parts.length ? parts[i++].trim() : "";
        paRqAcqrCountryCode   = i < parts.length ? parts[i++].trim() : "";
        paRqPosEntryMode      = i < parts.length ? parts[i++].trim() : "";
        paRqMerchantId        = i < parts.length ? parts[i++].trim() : "";
        paRqMerchantName      = i < parts.length ? parts[i++].trim() : "";
        paRqMerchantCity      = i < parts.length ? parts[i++].trim() : "";
        paRqMerchantState     = i < parts.length ? parts[i++].trim() : "";
        paRqMerchantZip       = i < parts.length ? parts[i++].trim() : "";
        paRqTransactionId     = i < parts.length ? parts[i++].trim() : "";

        try {
            paRqTransactionAmt = new BigDecimal(wsTransactionAmtAn);
        } catch (NumberFormatException e) {
            paRqTransactionAmt = BigDecimal.ZERO;
        }
        wsTransactionAmt = paRqTransactionAmt;
    }

    private Map<String, Object> lastMqMessage = new HashMap<>();

    /** 3100-READ-REQUEST-MQ */
    private void readRequestMq3100() {
        Map<String, Object> msg = mqIO.getMessage(wsRequestQname, wsWaitInterval);
        if (msg != null && msg.containsKey("DATA")) {
            lastMqMessage = msg;
            wsSaveCorrelid = (String) msg.getOrDefault("CORRELID", "");
            wsReplyQname = (String) msg.getOrDefault("REPLYTOQ", "");
        } else {
            if (msg != null && "NO_MSG".equals(msg.get("REASON"))) {
                noMoreMsgAvailable = true;
            } else {
                errLocation = "M003"; errCritical = true; errType = "CICS";
                errMessage = "FAILED TO READ REQUEST MQ";
                errEventKey = paCardNum;
                logError9500();
            }
        }
    }

    /** 5000-PROCESS-AUTH */
    private void processAuth5000() {
        approveAuth = true; declineAuth = false;
        schedulePsb1200();
        cardFoundXref = true;
        foundAcctInMstr = true;

        readXrefRecord5100();

        if (cardFoundXref) {
            readAcctRecord5200();
            readCustRecord5300();
            readAuthSummary5500();
            readProfileData5600();
        }

        makeDecision6000();
        sendResponse7100();

        if (cardFoundXref) {
            writeAuthToDb8000();
        }
    }

    /** 5100-READ-XREF-RECORD */
    private void readXrefRecord5100() {
        xrefCardNum = paRqCardNum;
        Map<String, Object> rec = fileIO.read(WS_CCXREF_FILE, xrefCardNum);
        if (rec != null && !rec.isEmpty()) {
            cardFoundXref = true;
            xrefAcctId = (String) rec.getOrDefault("XREF-ACCT-ID", "");
            xrefCustId = (String) rec.getOrDefault("XREF-CUST-ID", "");
        } else if (rec == null) {
            cardFoundXref = false; foundAcctInMstr = false;
            errLocation = "A001"; errWarning = true; errType = "APP";
            errMessage = "CARD NOT FOUND IN XREF";
            errEventKey = xrefCardNum;
            logError9500();
        } else {
            errLocation = "C001"; errCritical = true; errType = "CICS";
            errMessage = "FAILED TO READ XREF FILE";
            errEventKey = xrefCardNum;
            logError9500();
        }
    }

    /** 5200-READ-ACCT-RECORD */
    private void readAcctRecord5200() {
        String acctKey = xrefAcctId;
        Map<String, Object> rec = fileIO.read(WS_ACCTFILENAME, acctKey);
        if (rec != null && !rec.isEmpty()) {
            foundAcctInMstr = true;
            acctCreditLimit = toBigDecimal(rec.get("ACCT-CREDIT-LIMIT"));
            acctCurrBal = toBigDecimal(rec.get("ACCT-CURR-BAL"));
            acctCashCreditLimit = toBigDecimal(rec.get("ACCT-CASH-CREDIT-LIMIT"));
        } else if (rec == null) {
            foundAcctInMstr = false;
            errLocation = "A002"; errWarning = true; errType = "APP";
            errMessage = "ACCT NOT FOUND IN XREF";
            errEventKey = acctKey;
            logError9500();
        } else {
            errLocation = "C002"; errCritical = true; errType = "CICS";
            errMessage = "FAILED TO READ ACCT FILE";
            errEventKey = acctKey;
            logError9500();
        }
    }

    /** 5300-READ-CUST-RECORD */
    private void readCustRecord5300() {
        String custKey = xrefCustId;
        Map<String, Object> rec = fileIO.read(WS_CUSTFILENAME, custKey);
        if (rec != null && !rec.isEmpty()) {
            foundCustInMstr = true;
        } else if (rec == null) {
            foundCustInMstr = false;
            errLocation = "A003"; errWarning = true; errType = "APP";
            errMessage = "CUST NOT FOUND IN XREF";
            errEventKey = custKey;
            logError9500();
        } else {
            errLocation = "C003"; errCritical = true; errType = "CICS";
            errMessage = "FAILED TO READ CUST FILE";
            errEventKey = custKey;
            logError9500();
        }
    }

    /** 5500-READ-AUTH-SUMMRY */
    private void readAuthSummary5500() {
        paAcctId = xrefAcctId;
        Map<String, Object> seg = imsIO.getUnique(PAUT_PCB_NUM, "PAUTSUM0", "ACCNTID", paAcctId);
        String status = imsIO.getStatus();
        if (seg != null && (status == null || status.isEmpty() || "  ".equals(status))) {
            foundPautSmrySeg = true;
            paCreditLimit = toBigDecimal(seg.get("PA-CREDIT-LIMIT"));
            paCreditBalance = toBigDecimal(seg.get("PA-CREDIT-BALANCE"));
            paCashLimit = toBigDecimal(seg.get("PA-CASH-LIMIT"));
            paCashBalance = toBigDecimal(seg.get("PA-CASH-BALANCE"));
            paApprovedAuthCnt = toInt(seg.get("PA-APPROVED-AUTH-CNT"));
            paApprovedAuthAmt = toBigDecimal(seg.get("PA-APPROVED-AUTH-AMT"));
            paDeclinedAuthCnt = toInt(seg.get("PA-DECLINED-AUTH-CNT"));
            paDeclinedAuthAmt = toBigDecimal(seg.get("PA-DECLINED-AUTH-AMT"));
        } else if ("GE".equals(status)) {
            foundPautSmrySeg = false;
        } else {
            errLocation = "I002"; errCritical = true; errType = "IMS";
            errCode1 = status != null ? status : "";
            errMessage = "IMS GET SUMMARY FAILED";
            errEventKey = paCardNum;
            logError9500();
        }
    }

    /** 5600-READ-PROFILE-DATA — placeholder in COBOL (CONTINUE) */
    private void readProfileData5600() {
        // CONTINUE — no-op in original COBOL
    }

    /** 6000-MAKE-DECISION */
    private void makeDecision6000() {
        paRlCardNum = paRqCardNum;
        paRlTransactionId = paRqTransactionId;
        paRlAuthIdCode = paRqAuthTime;

        // Decline if above limit
        if (foundPautSmrySeg) {
            wsAvailableAmt = paCreditLimit.subtract(paCreditBalance);
            if (wsTransactionAmt.compareTo(wsAvailableAmt) > 0) {
                declineAuth = true; approveAuth = false;
                insufficientFund = true;
            }
        } else {
            if (foundAcctInMstr) {
                wsAvailableAmt = acctCreditLimit.subtract(acctCurrBal);
                if (wsTransactionAmt.compareTo(wsAvailableAmt) > 0) {
                    declineAuth = true; approveAuth = false;
                    insufficientFund = true;
                }
            } else {
                declineAuth = true; approveAuth = false;
            }
        }

        if (declineAuth) {
            authRespDeclined = true; authRespApproved = false;
            paRlAuthRespCode = "05";
            paRlApprovedAmt = BigDecimal.ZERO;
            wsApprovedAmt = BigDecimal.ZERO;
        } else {
            authRespApproved = true; authRespDeclined = false;
            paRlAuthRespCode = "00";
            paRlApprovedAmt = paRqTransactionAmt;
            wsApprovedAmt = paRqTransactionAmt;
        }

        paRlAuthRespReason = "0000";
        if (authRespDeclined) {
            if (!cardFoundXref || !foundAcctInMstr || !foundCustInMstr) {
                paRlAuthRespReason = "3100";
            } else if (insufficientFund) {
                paRlAuthRespReason = "4100";
            } else if (cardNotActive) {
                paRlAuthRespReason = "4200";
            } else if (accountClosed) {
                paRlAuthRespReason = "4300";
            } else if (cardFraud) {
                paRlAuthRespReason = "5100";
            } else if (merchantFraud) {
                paRlAuthRespReason = "5200";
            } else {
                paRlAuthRespReason = "9000";
            }
        }

        wsApprovedAmtDis = wsApprovedAmt.toPlainString();

        // Build response buffer
        StringBuilder sb = new StringBuilder();
        sb.append(paRlCardNum).append(",");
        sb.append(paRlTransactionId).append(",");
        sb.append(paRlAuthIdCode).append(",");
        sb.append(paRlAuthRespCode).append(",");
        sb.append(paRlAuthRespReason).append(",");
        sb.append(wsApprovedAmtDis).append(",");
        wsRespLength = sb.length();
        putBuffer = sb.toString();
    }

    private String putBuffer = "";

    /** 7100-SEND-RESPONSE */
    private void sendResponse7100() {
        boolean ok = mqIO.putMessage(wsReplyQname, wsSaveCorrelid, putBuffer, wsRespLength);
        if (!ok) {
            errLocation = "M004"; errCritical = true; errType = "MQ";
            errMessage = "FAILED TO PUT ON REPLY MQ";
            errEventKey = paCardNum;
            logError9500();
        }
    }

    /** 8000-WRITE-AUTH-TO-DB */
    private void writeAuthToDb8000() {
        updateSummary8400();
        insertAuth8500();
    }

    /** 8400-UPDATE-SUMMARY */
    private void updateSummary8400() {
        if (!foundPautSmrySeg) {
            // Initialize summary
            paApprovedAuthCnt = 0; paApprovedAuthAmt = BigDecimal.ZERO;
            paDeclinedAuthCnt = 0; paDeclinedAuthAmt = BigDecimal.ZERO;
            paCreditBalance = BigDecimal.ZERO; paCashBalance = BigDecimal.ZERO;
            paAcctId = xrefAcctId;
            paCustId = xrefCustId;
        }

        paCreditLimit = acctCreditLimit;
        paCashLimit = acctCashCreditLimit;

        if (authRespApproved) {
            paApprovedAuthCnt++;
            paApprovedAuthAmt = paApprovedAuthAmt.add(wsApprovedAmt);
            paCreditBalance = paCreditBalance.add(wsApprovedAmt);
            paCashBalance = BigDecimal.ZERO;
        } else {
            paDeclinedAuthCnt++;
            paDeclinedAuthAmt = paDeclinedAuthAmt.add(paTransactionAmt);
        }

        Map<String, Object> summaryData = buildSummaryMap();
        boolean ok;
        if (foundPautSmrySeg) {
            ok = imsIO.replace(PAUT_PCB_NUM, "PAUTSUM0", summaryData);
        } else {
            ok = imsIO.insert(PAUT_PCB_NUM, "PAUTSUM0", null, null, null, summaryData);
        }
        String status = imsIO.getStatus();
        if (!(ok && (status == null || status.isEmpty() || "  ".equals(status)))) {
            errLocation = "I003"; errCritical = true; errType = "IMS";
            errCode1 = status != null ? status : "";
            errMessage = "IMS UPDATE SUMRY FAILED";
            errEventKey = paCardNum;
            logError9500();
        }
    }

    /** 8500-INSERT-AUTH */
    private void insertAuth8500() {
        wsAbsTime = cicsIO.askTime();
        Map<String, String> fmt = cicsIO.formatTime(wsAbsTime);
        wsCurDateX6 = fmt.getOrDefault("YYDDD", "00000");
        wsCurTimeX6 = fmt.getOrDefault("TIME", "000000");
        wsCurTimeMs = Integer.parseInt(fmt.getOrDefault("MS", "0"));

        wsYyddd = Long.parseLong(wsCurDateX6.substring(0, Math.min(5, wsCurDateX6.length())));
        wsCurTimeN6 = Long.parseLong(wsCurTimeX6);
        wsTimeWithMs = (wsCurTimeN6 * 1000) + wsCurTimeMs;

        paAuthDate9c = 99999 - wsYyddd;
        paAuthTime9c = 999999999L - wsTimeWithMs;

        paAuthOrigDate = paRqAuthDate;
        paAuthOrigTime = paRqAuthTime;
        paCardNum = paRqCardNum;
        paAuthType = paRqAuthType;
        paCardExpiryDate = paRqCardExpiryDate;
        paMessageType = paRqMessageType;
        paMessageSource = paRqMessageSource;
        paProcessingCode = paRqProcessingCode;
        paTransactionAmt = paRqTransactionAmt;
        paMerchantCatagoryCode = paRqMerchantCatagoryCode;
        paAcqrCountryCode = paRqAcqrCountryCode;
        paPosEntryMode = paRqPosEntryMode;
        paMerchantId = paRqMerchantId;
        paMerchantName = paRqMerchantName;
        paMerchantCity = paRqMerchantCity;
        paMerchantState = paRqMerchantState;
        paMerchantZip = paRqMerchantZip;
        paTransactionId = paRqTransactionId;
        paAuthIdCode = paRlAuthIdCode;
        paAuthRespCode = paRlAuthRespCode;
        paAuthRespReason = paRlAuthRespReason;
        paApprovedAmt = paRlApprovedAmt;

        if (authRespApproved) {
            paMatchPending = true; paMatchAuthDeclined = false;
        } else {
            paMatchAuthDeclined = true; paMatchPending = false;
        }

        paAuthFraud = " ";
        paFraudRptDate = " ";
        paAcctId = xrefAcctId;

        Map<String, Object> detailData = buildDetailMap();
        boolean ok = imsIO.insert(PAUT_PCB_NUM, "PAUTDTL1", "PAUTSUM0", "ACCNTID", paAcctId, detailData);
        String status = imsIO.getStatus();
        if (!(ok && (status == null || status.isEmpty() || "  ".equals(status)))) {
            errLocation = "I004"; errCritical = true; errType = "IMS";
            errCode1 = status != null ? status : "";
            errMessage = "IMS INSERT DETL FAILED";
            errEventKey = paCardNum;
            logError9500();
        }
    }

    /** 9000-TERMINATE */
    private void terminate9000() {
        if (imsPsbSchd) {
            imsIO.terminate();
        }
        closeRequestQueue9100();
    }

    /** 9100-CLOSE-REQUEST-QUEUE */
    private void closeRequestQueue9100() {
        if (wsRequestMqOpen) {
            boolean ok = mqIO.closeQueue(wsRequestQname);
            if (ok) {
                wsRequestMqOpen = false;
            } else {
                errLocation = "M005"; errWarning = true; errType = "MQ";
                errMessage = "FAILED TO CLOSE REQUEST MQ";
                logError9500();
            }
        }
    }

    /** 9500-LOG-ERROR */
    private void logError9500() {
        wsAbsTime = cicsIO.askTime();
        Map<String, String> fmt = cicsIO.formatTime(wsAbsTime);
        errDate = fmt.getOrDefault("YYMMDD", "");
        errTime = fmt.getOrDefault("TIME", "");
        errApplication = WS_CICS_TRANID;
        errProgram = WS_PGM_AUTH;

        String logRecord = String.format("%-4s %-8s %-6s %-6s %-4s %-80s %-10s %-10s %-3s",
                errApplication, errProgram, errDate, errTime,
                errLocation, errMessage, errCode1, errCode2, errType);
        cicsIO.writeqTd("CSSL", logRecord);
        LOG.warn("COPAUA0C Error: loc={} msg={} key={}", errLocation, errMessage, errEventKey);

        if (errCritical) {
            endRoutine9990();
        }
        // Reset flags
        errCritical = false; errWarning = false;
        errCode1 = ""; errCode2 = ""; errEventKey = "";
    }

    /** 9990-END-ROUTINE */
    private void endRoutine9990() {
        terminate9000();
        cicsIO.returnControl();
    }

    // --- Helper methods ---
    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal) return (BigDecimal) val;
        try { return new BigDecimal(val.toString().trim()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    private int toInt(Object val) {
        if (val == null) return 0;
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(val.toString().trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private Map<String, Object> buildSummaryMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("PA-ACCT-ID", paAcctId); m.put("PA-CUST-ID", paCustId);
        m.put("PA-CREDIT-LIMIT", paCreditLimit); m.put("PA-CASH-LIMIT", paCashLimit);
        m.put("PA-CREDIT-BALANCE", paCreditBalance); m.put("PA-CASH-BALANCE", paCashBalance);
        m.put("PA-APPROVED-AUTH-CNT", paApprovedAuthCnt);
        m.put("PA-APPROVED-AUTH-AMT", paApprovedAuthAmt);
        m.put("PA-DECLINED-AUTH-CNT", paDeclinedAuthCnt);
        m.put("PA-DECLINED-AUTH-AMT", paDeclinedAuthAmt);
        return m;
    }

    private Map<String, Object> buildDetailMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("PA-AUTH-DATE-9C", paAuthDate9c); m.put("PA-AUTH-TIME-9C", paAuthTime9c);
        m.put("PA-AUTH-ORIG-DATE", paAuthOrigDate); m.put("PA-AUTH-ORIG-TIME", paAuthOrigTime);
        m.put("PA-CARD-NUM", paCardNum); m.put("PA-AUTH-TYPE", paAuthType);
        m.put("PA-CARD-EXPIRY-DATE", paCardExpiryDate);
        m.put("PA-MESSAGE-TYPE", paMessageType); m.put("PA-MESSAGE-SOURCE", paMessageSource);
        m.put("PA-PROCESSING-CODE", paProcessingCode);
        m.put("PA-TRANSACTION-AMT", paTransactionAmt);
        m.put("PA-MERCHANT-CATAGORY-CODE", paMerchantCatagoryCode);
        m.put("PA-ACQR-COUNTRY-CODE", paAcqrCountryCode);
        m.put("PA-POS-ENTRY-MODE", paPosEntryMode);
        m.put("PA-MERCHANT-ID", paMerchantId); m.put("PA-MERCHANT-NAME", paMerchantName);
        m.put("PA-MERCHANT-CITY", paMerchantCity); m.put("PA-MERCHANT-STATE", paMerchantState);
        m.put("PA-MERCHANT-ZIP", paMerchantZip);
        m.put("PA-TRANSACTION-ID", paTransactionId);
        m.put("PA-AUTH-ID-CODE", paAuthIdCode);
        m.put("PA-AUTH-RESP-CODE", paAuthRespCode);
        m.put("PA-AUTH-RESP-REASON", paAuthRespReason);
        m.put("PA-APPROVED-AMT", paApprovedAmt);
        m.put("PA-MATCH-PENDING", paMatchPending);
        m.put("PA-MATCH-AUTH-DECLINED", paMatchAuthDeclined);
        m.put("PA-AUTH-FRAUD", paAuthFraud);
        m.put("PA-FRAUD-RPT-DATE", paFraudRptDate);
        m.put("PA-ACCT-ID", paAcctId);
        return m;
    }
}
