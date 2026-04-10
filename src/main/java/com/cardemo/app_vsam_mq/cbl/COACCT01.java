package com.cardemo.app_vsam_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.util.*;

/**
 * 1:1 translation of COACCT01.cbl (620 lines, 13 paragraphs).
 * CICS/MQ program — Account inquiry via MQ request/reply queues.
 * Paragraphs: 1000-CONTROL, 2100-OPEN-ERROR-QUEUE, 2300-OPEN-INPUT-QUEUE,
 * 2400-OPEN-OUTPUT-QUEUE, 3000-GET-REQUEST, 4000-MAIN-PROCESS,
 * 4000-PROCESS-REQUEST-REPLY, 4100-PUT-REPLY, 5000-CLOSE-INPUT-QUEUE,
 * 5100-CLOSE-OUTPUT-QUEUE, 5200-CLOSE-ERROR-QUEUE, 8000-TERMINATION, 9000-ERROR
 */
public class COACCT01 {
    private static final Logger LOG = LoggerFactory.getLogger(COACCT01.class);
    private static final String LIT_ACCTFILENAME = "ACCTDAT";

    // WS-MQ-MSG-FLAG (line 18)
    private char wsMqMsgFlag = 'N';                        // 88 NO-MORE-MSGS = 'Y'
    // WS-RESP-QUEUE-STS (line 21)
    private char wsRespQueueSts = 'N';                     // 88 RESP-QUEUE-OPEN = 'Y'
    // WS-ERR-QUEUE-STS (line 24)
    private char wsErrQueueSts = 'N';                      // 88 ERR-QUEUE-OPEN = 'Y'
    // WS-REPLY-QUEUE-STS (line 27)
    private char wsReplyQueueSts = 'N';                    // 88 REPLY-QUEUE-OPEN = 'Y'

    // WS-CICS-RESP-CDS (line 38)
    private int wsCicsResp1Cd = 0, wsCicsResp2Cd = 0;
    private int wsRespCd = 0, wsReasCd = 0;

    // WS-DATE-TIME (line 49)
    private long wsAbsTime = 0;
    private String wsMmddyyyy = "", wsTime = "";

    // MQ fields (lines 56-75)
    private String mqQueue = "", mqQueueReply = "";
    private int mqHconn = 0, mqConditionCode = 0, mqReasonCode = 0;
    private int mqHobj = 0, mqOptions = 0;
    private int mqBufferLength = 0, mqDataLength = 0;
    private String mqBuffer = "", mqCorrelid = "", mqMsgId = "";
    private int mqMsgCount = 0;
    private String saveCorelid = "", saveMsgid = "", saveReply2q = "";

    // MQ-ERR-DISPLAY (line 66)
    private String mqErrorPara = "", mqApplReturnMessage = "";
    private int mqApplConditionCode = 0, mqApplReasonCode = 0;
    private String mqApplQueueName = "";

    // QUEUE-INFO (line 100)
    private String qmgrName = "", inputQueueName = "";
    private String replyQueueName = "", errorQueueName = "";
    private int inputQueueHandle = 0, outputQueueHandle = 0, errorQueueHandle = 0;
    private int qmgrHandleConn = 0;

    // REQUEST/REPLY messages
    private String requestMessage = "", requestMsgCopy = "";
    private String replyMessage = "", errorMessage = "";
    private String wsFunc = "", wsKey = "";

    // WS-ACCT-RESPONSE fields (account data for reply)
    private String wsAcctId = "", wsAcctActiveStatus = "";
    private BigDecimal wsAcctCurrBal = BigDecimal.ZERO;
    private BigDecimal wsAcctCreditLimit = BigDecimal.ZERO;
    private BigDecimal wsAcctCashCreditLimit = BigDecimal.ZERO;
    private String wsAcctOpenDate = "", wsAcctExpiraionDate = "";
    private String wsAcctReissueDate = "";
    private BigDecimal wsAcctCurrCycCredit = BigDecimal.ZERO;
    private BigDecimal wsAcctCurrCycDebit = BigDecimal.ZERO;
    private String wsAcctGroupId = "";

    // Dependencies
    private final MqIO mqIO;
    private final CicsIO cicsIO;

    // MQ constants
    private static final int MQCC_OK = 0;
    private static final int MQRC_NO_MSG_AVAILABLE = 2033;
    private static final int MQOO_INPUT_SHARED = 2;
    private static final int MQOO_OUTPUT = 16;
    private static final int MQOO_SAVE_ALL_CONTEXT = 32;
    private static final int MQOO_PASS_ALL_CONTEXT = 64;
    private static final int MQOO_FAIL_IF_QUIESCING = 8192;
    private static final int MQCO_NONE = 0;
    private static final int DFHRESP_NORMAL = 0;
    private static final int DFHRESP_NOTFND = 13;

    public interface MqIO {
        int mqopen(int hconn, String objName, String qmgr, int options);
        String mqget(int hconn, int hobj, int waitInterval, int options);
        String getMsgId(); String getCorrelId(); String getReplyToQ();
        int mqput(int hconn, int hobj, String msgId, String correlId,
                  String format, int options, String buffer, int len);
        int mqclose(int hconn, int hobj, int options);
        int getConditionCode(); int getReasonCode();
    }
    public interface CicsIO {
        String retrieve();
        int getResp(); int getResp2();
        Map<String, String> readVsam(String dataset, String key);
        void syncpoint();
        void returnControl();
    }

    public COACCT01(MqIO mqIO, CicsIO cicsIO) {
        this.mqIO = Objects.requireNonNull(mqIO);
        this.cicsIO = Objects.requireNonNull(cicsIO);
    }

    // ===============================================================
    // 1000-CONTROL (line 180)
    // ===============================================================
    public void execute() {
        inputQueueName = "";
        qmgrName = "";
        mqErrorPara = ""; mqApplReturnMessage = "";
        mqApplConditionCode = 0; mqApplReasonCode = 0;

        openErrorQueue2100();

        // EXEC CICS RETRIEVE INTO(MQTM) RESP RESP2
        String mqtm = cicsIO.retrieve();
        wsCicsResp1Cd = cicsIO.getResp();
        wsCicsResp2Cd = cicsIO.getResp2();

        if (wsCicsResp1Cd == DFHRESP_NORMAL) {
            inputQueueName = mqtm != null ? mqtm.trim() : "";
            replyQueueName = "CARD.DEMO.REPLY.ACCT";
        } else {
            mqErrorPara = "CICS RETREIVE";
            mqApplReturnMessage = "RESP: " + wsCicsResp1Cd + wsCicsResp2Cd + "END";
            error9000();
            termination8000();
            return;
        }

        openInputQueue2300();
        openOutputQueue2400();
        getRequest3000();

        // PERFORM 4000-MAIN-PROCESS UNTIL NO-MORE-MSGS
        while (wsMqMsgFlag != 'Y') {
            mainProcess4000();
        }

        termination8000();
    }

    // ===============================================================
    // 2100-OPEN-ERROR-QUEUE (line 251)
    // ===============================================================
    private void openErrorQueue2100() {
        errorQueueName = "CARD.DEMO.ERROR";
        int options = MQOO_OUTPUT + MQOO_PASS_ALL_CONTEXT + MQOO_FAIL_IF_QUIESCING;
        int hobj = mqIO.mqopen(qmgrHandleConn, errorQueueName, "", options);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            errorQueueHandle = hobj;
            wsErrQueueSts = 'Y';                           // SET ERR-QUEUE-OPEN TO TRUE
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = errorQueueName;
            mqApplReturnMessage = "ERR MQOPEN ERR";
            LOG.error("{} {} {} {} {}", mqErrorPara, mqApplReturnMessage,
                      mqApplConditionCode, mqApplReasonCode, mqApplQueueName);
            termination8000();
        }
    }

    // ===============================================================
    // 2300-OPEN-INPUT-QUEUE (line 178)
    // ===============================================================
    private void openInputQueue2300() {
        int options = MQOO_INPUT_SHARED + MQOO_SAVE_ALL_CONTEXT + MQOO_FAIL_IF_QUIESCING;
        int hobj = mqIO.mqopen(qmgrHandleConn, inputQueueName, "", options);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            inputQueueHandle = hobj;
            wsReplyQueueSts = 'Y';                         // SET REPLY-QUEUE-OPEN TO TRUE
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = inputQueueName;
            mqApplReturnMessage = "INP MQOPEN ERR";
            error9000();
            termination8000();
        }
    }

    // ===============================================================
    // 2400-OPEN-OUTPUT-QUEUE (line 214)
    // ===============================================================
    private void openOutputQueue2400() {
        int options = MQOO_OUTPUT + MQOO_PASS_ALL_CONTEXT + MQOO_FAIL_IF_QUIESCING;
        int hobj = mqIO.mqopen(qmgrHandleConn, replyQueueName, "", options);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            outputQueueHandle = hobj;
            wsRespQueueSts = 'Y';                          // SET RESP-QUEUE-OPEN TO TRUE
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = replyQueueName;
            mqApplReturnMessage = "OUT MQOPEN ERR";
            error9000();
            termination8000();
        }
    }

    // ===============================================================
    // 3000-GET-REQUEST (line 299)
    // ===============================================================
    private void getRequest3000() {
        requestMsgCopy = "";
        mqBuffer = mqIO.mqget(mqHconn, inputQueueHandle, 5000,
                              0 /* MQGMO-SYNCPOINT + WAIT + CONVERT + FAIL-IF-QUIESCING */);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();

        if (mqConditionCode == MQCC_OK) {
            mqMsgId = mqIO.getMsgId();
            mqCorrelid = mqIO.getCorrelId();
            mqQueueReply = mqIO.getReplyToQ();
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            requestMessage = mqBuffer != null ? mqBuffer : "";
            saveCorelid = mqCorrelid;
            saveReply2q = mqQueueReply;
            saveMsgid = mqMsgId;
            requestMsgCopy = requestMessage;
            processRequestReply4000();
            mqMsgCount++;
        } else {
            if (mqReasonCode == MQRC_NO_MSG_AVAILABLE) {
                wsMqMsgFlag = 'Y';                         // SET NO-MORE-MSGS TO TRUE
            } else {
                mqApplConditionCode = mqConditionCode;
                mqApplReasonCode = mqReasonCode;
                mqApplQueueName = inputQueueName;
                mqApplReturnMessage = "INP MQGET ERR:";
                error9000();
                termination8000();
            }
        }
    }

    // ===============================================================
    // 4000-MAIN-PROCESS (line 290)
    // ===============================================================
    private void mainProcess4000() {
        // EXEC CICS SYNCPOINT
        cicsIO.syncpoint();
        getRequest3000();
    }

    // ===============================================================
    // 4000-PROCESS-REQUEST-REPLY (line 360)
    // ===============================================================
    private void processRequestReply4000() {
        replyMessage = "";
        wsAbsTime = 0; wsMmddyyyy = ""; wsTime = "";

        // Parse request: WS-FUNC and WS-KEY from requestMessage
        if (requestMessage.length() >= 4) wsFunc = requestMessage.substring(0, 4).trim();
        if (requestMessage.length() >= 15) wsKey = requestMessage.substring(4, 15).trim();

        if ("INQA".equals(wsFunc) && wsKey != null && !wsKey.isBlank()
                && wsKey.chars().anyMatch(c -> c > '0')) {
            String wsCardRidAcctId = wsKey;

            // EXEC CICS READ DATASET(LIT-ACCTFILENAME) RIDFLD INTO(ACCOUNT-RECORD)
            Map<String, String> acctRec = cicsIO.readVsam(LIT_ACCTFILENAME, wsCardRidAcctId);
            wsRespCd = cicsIO.getResp();
            wsReasCd = cicsIO.getResp2();

            if (wsRespCd == DFHRESP_NORMAL) {
                wsAcctId              = acctRec.getOrDefault("ACCT-ID", "");
                wsAcctActiveStatus    = acctRec.getOrDefault("ACCT-ACTIVE-STATUS", "");
                wsAcctCurrBal         = toBd(acctRec.get("ACCT-CURR-BAL"));
                wsAcctCreditLimit     = toBd(acctRec.get("ACCT-CREDIT-LIMIT"));
                wsAcctCashCreditLimit = toBd(acctRec.get("ACCT-CASH-CREDIT-LIMIT"));
                wsAcctOpenDate        = acctRec.getOrDefault("ACCT-OPEN-DATE", "");
                wsAcctExpiraionDate   = acctRec.getOrDefault("ACCT-EXPIRAION-DATE", "");
                wsAcctReissueDate     = acctRec.getOrDefault("ACCT-REISSUE-DATE", "");
                wsAcctCurrCycCredit   = toBd(acctRec.get("ACCT-CURR-CYC-CREDIT"));
                wsAcctCurrCycDebit    = toBd(acctRec.get("ACCT-CURR-CYC-DEBIT"));
                wsAcctGroupId         = acctRec.getOrDefault("ACCT-GROUP-ID", "");

                // MOVE WS-ACCT-RESPONSE TO REPLY-MESSAGE
                replyMessage = buildAcctResponse();
                putReply4100();

            } else if (wsRespCd == DFHRESP_NOTFND) {
                replyMessage = "INVALID REQUEST PARAMETERS ACCT ID : " + wsKey;
                putReply4100();

            } else {
                mqApplConditionCode = wsRespCd;
                mqApplReasonCode = wsReasCd;
                mqApplQueueName = inputQueueName;
                mqApplReturnMessage = "ERROR WHILE READING ACCTFILE";
                error9000();
                termination8000();
            }
        } else {
            replyMessage = "INVALID REQUEST PARAMETERS ACCT ID : " + wsKey
                         + " FUNCTION : " + wsFunc;
            putReply4100();
        }
    }

    // ===============================================================
    // 4100-PUT-REPLY (line 370)
    // ===============================================================
    private void putReply4100() {
        int rc = mqIO.mqput(mqHconn, outputQueueHandle, saveMsgid, saveCorelid,
                            "MQSTR", 0 /* MQPMO options */, replyMessage, 1000);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = replyQueueName;
            mqApplReturnMessage = "MQPUT ERR";
            error9000();
            termination8000();
        }
    }

    // ===============================================================
    // 9000-ERROR (line 411)
    // ===============================================================
    private void error9000() {
        errorMessage = mqErrorPara + "  " + mqApplReturnMessage + "  "
                     + mqApplConditionCode + "  " + mqApplReasonCode + "  " + mqApplQueueName;
        String errBuf = errorMessage;
        int rc = mqIO.mqput(mqHconn, errorQueueHandle, "", "", "MQSTR", 0, errBuf, 1000);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = errorQueueName;
            mqApplReturnMessage = "MQPUT ERR";
            LOG.error("{} {} {} {} {}", mqErrorPara, mqApplReturnMessage,
                      mqApplConditionCode, mqApplReasonCode, mqApplQueueName);
            termination8000();
        }
    }

    // ===============================================================
    // 8000-TERMINATION (line 452)
    // ===============================================================
    private void termination8000() {
        if (wsReplyQueueSts == 'Y') closeInputQueue5000();
        if (wsRespQueueSts == 'Y')  closeOutputQueue5100();
        if (wsErrQueueSts == 'Y')   closeErrorQueue5200();
        // EXEC CICS RETURN
        cicsIO.returnControl();
    }

    // ===============================================================
    // 5000-CLOSE-INPUT-QUEUE (line 466)
    // ===============================================================
    private void closeInputQueue5000() {
        mqIO.mqclose(mqHconn, inputQueueHandle, MQCO_NONE);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();
        if (mqConditionCode != MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = inputQueueName;
            mqApplReturnMessage = "MQCLOSE ERR";
            termination8000();
        }
    }

    // ===============================================================
    // 5100-CLOSE-OUTPUT-QUEUE (line 488)
    // ===============================================================
    private void closeOutputQueue5100() {
        mqIO.mqclose(mqHconn, outputQueueHandle, MQCO_NONE);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();
        if (mqConditionCode != MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = replyQueueName;
            mqApplReturnMessage = "MQCLOSE ERR";
            termination8000();
        }
    }

    // ===============================================================
    // 5200-CLOSE-ERROR-QUEUE (line 511)
    // ===============================================================
    private void closeErrorQueue5200() {
        mqIO.mqclose(mqHconn, errorQueueHandle, MQCO_NONE);
        mqConditionCode = mqIO.getConditionCode();
        mqReasonCode = mqIO.getReasonCode();
        if (mqConditionCode != MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = errorQueueName;
            mqApplReturnMessage = "MQCLOSE ERR";
            error9000();
            termination8000();
        }
    }

    /** SEND-LONG-TEXT — EXEC CICS SEND TEXT equivalent for error display */
    private void sendLongText(String text) {
        LOG.info("SEND-LONG-TEXT: {}", text);
    }

    // Utility
    private BigDecimal toBd(String s) {
        if (s == null || s.isBlank()) return BigDecimal.ZERO;
        try { return new BigDecimal(s.trim()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    private String buildAcctResponse() {
        return wsAcctId + "|" + wsAcctActiveStatus + "|" + wsAcctCurrBal + "|"
             + wsAcctCreditLimit + "|" + wsAcctCashCreditLimit + "|"
             + wsAcctOpenDate + "|" + wsAcctExpiraionDate + "|"
             + wsAcctReissueDate + "|" + wsAcctCurrCycCredit + "|"
             + wsAcctCurrCycDebit + "|" + wsAcctGroupId;
    }
}
