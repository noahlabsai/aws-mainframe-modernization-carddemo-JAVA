package com.cardemo.app_vsam_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of CODATE01.cbl (525 lines, 13 paragraphs).
 * CICS/MQ — Date service via MQ queues.
 * Reads date requests from MQ input queue, formats system date/time,
 * puts reply to MQ output queue. Errors go to error queue.
 */
public class CODATE01 {
    private static final Logger LOG = LoggerFactory.getLogger(CODATE01.class);

    // ---------------------------------------------------------------
    // WORKING-STORAGE SECTION — faithful 1:1 translation
    // ---------------------------------------------------------------

    // WS-MQ-MSG-FLAG / 88 NO-MORE-MSGS
    private char wsMqMsgFlag = 'N';
    private boolean noMoreMsgs() { return wsMqMsgFlag == 'Y'; }
    private void setNoMoreMsgs() { wsMqMsgFlag = 'Y'; }

    // WS-RESP-QUEUE-STS / 88 RESP-QUEUE-OPEN
    private char wsRespQueueSts = 'N';
    private boolean respQueueOpen() { return wsRespQueueSts == 'Y'; }
    private void setRespQueueOpen() { wsRespQueueSts = 'Y'; }

    // WS-ERR-QUEUE-STS / 88 ERR-QUEUE-OPEN
    private char wsErrQueueSts = 'N';
    private boolean errQueueOpen() { return wsErrQueueSts == 'Y'; }
    private void setErrQueueOpen() { wsErrQueueSts = 'Y'; }

    // WS-REPLY-QUEUE-STS / 88 REPLY-QUEUE-OPEN
    private char wsReplyQueueSts = 'N';
    private boolean replyQueueOpen() { return wsReplyQueueSts == 'Y'; }
    private void setReplyQueueOpen() { wsReplyQueueSts = 'Y'; }

    // WS-CICS-RESP-CDS
    private int wsCicsResp1Cd = 0;
    private int wsCicsResp2Cd = 0;
    private int wsCicsResp1CdD = 0;
    private int wsCicsResp2CdD = 0;

    // WS-DATE-TIME
    private long wsAbsTime = 0;
    private String wsMmddyyyy = "";
    private String wsTime = "";

    // MQ fields
    private String mqQueue = "";
    private String mqQueueReply = "";
    private int mqHconn = 0;
    private int mqConditionCode = 0;
    private int mqReasonCode = 0;
    private int mqHobj = 0;
    private int mqOptions = 0;
    private int mqBufferLength = 0;
    private String mqBuffer = "";
    private int mqDataLength = 0;
    private String mqCorrelid = "";
    private String mqMsgId = "";
    private int mqMsgCount = 0;
    private String saveCorelid = "";
    private String saveMsgid = "";
    private String saveReply2q = "";

    // MQ-ERR-DISPLAY
    private String mqErrorPara = "";
    private String mqApplReturnMessage = "";
    private int mqApplConditionCode = 0;
    private int mqApplReasonCode = 0;
    private String mqApplQueueName = "";

    // QUEUE-INFO
    private String qmgrName = "";
    private String inputQueueName = "";
    private String replyQueueName = "";
    private String errorQueueName = "";

    // Queue handles
    private int inputQueueHandle = 0;
    private int outputQueueHandle = 0;
    private int errorQueueHandle = 0;
    private int qmgrHandleConn = 0;

    // Messages
    private String queueMessage = "";
    private String requestMessage = "";
    private String replyMessage = "";
    private String errorMessage = "";

    // REQUEST-MSG-COPY
    private String wsFunc = "";
    private long wsKey = 0;

    // WS-VARIABLES
    private static final String LIT_ACCTFILENAME = "ACCTDAT ";
    private int wsRespCd = 0;
    private int wsReasCd = 0;

    // MQ constants (from CMQV copybook)
    private static final int MQCC_OK = 0;
    private static final int MQOO_INPUT_SHARED = 2;
    private static final int MQOO_SAVE_ALL_CONTEXT = 32;
    private static final int MQOO_FAIL_IF_QUIESCING = 8192;
    private static final int MQOO_OUTPUT = 16;
    private static final int MQOO_PASS_ALL_CONTEXT = 64;
    private static final int MQGMO_SYNCPOINT = 2;
    private static final int MQGMO_FAIL_IF_QUIESCING = 8192;
    private static final int MQGMO_CONVERT = 16384;
    private static final int MQGMO_WAIT = 1;
    private static final int MQPMO_SYNCPOINT = 2;
    private static final int MQPMO_DEFAULT_CONTEXT = 32;
    private static final int MQPMO_FAIL_IF_QUIESCING = 8192;
    private static final int MQCO_NONE = 0;
    private static final int MQRC_NO_MSG_AVAILABLE = 2033;
    private static final int DFHRESP_NORMAL = 0;

    // MQ I/O interface (replaces CALL 'MQOPEN'/'MQGET'/'MQPUT'/'MQCLOSE')
    public interface MqIO {
        MqResult mqOpen(int hconn, String queueName, String qmgrName, int options);
        MqResult mqGet(int hconn, int hobj, int bufferLength, int waitInterval, int options);
        MqResult mqPut(int hconn, int hobj, String buffer, int bufferLength, String msgId, String correlId, String format, int options);
        MqResult mqClose(int hconn, int hobj, int options);
    }

    // CICS I/O interface (replaces EXEC CICS RETRIEVE / ASKTIME / FORMATTIME / SYNCPOINT / RETURN)
    public interface CicsIO {
        CicsResult retrieve();
        long askTime();
        CicsTimeResult formatTime(long absTime);
        void syncpoint();
        void returnControl();
    }

    public static class MqResult {
        public int conditionCode; public int reasonCode; public int hobj;
        public String buffer; public int dataLength;
        public String msgId; public String correlId; public String replyToQ;
    }
    public static class CicsResult {
        public int resp1; public int resp2; public String queueName;
    }
    public static class CicsTimeResult {
        public String mmddyyyy; public String time;
    }

    private final MqIO mqIO;
    private final CicsIO cicsIO;

    public CODATE01(MqIO mqIO, CicsIO cicsIO) {
        this.mqIO = Objects.requireNonNull(mqIO);
        this.cicsIO = Objects.requireNonNull(cicsIO);
    }

    // ---------------------------------------------------------------
    // PROCEDURE DIVISION — 13 paragraphs, 1:1 translation
    // ---------------------------------------------------------------

    /** 1000-CONTROL */
    public void execute() {
        // MOVE SPACES TO INPUT-QUEUE-NAME, QMGR-NAME, QUEUE-MESSAGE
        inputQueueName = "";
        qmgrName = "";
        queueMessage = "";
        // INITIALIZE MQ-ERR-DISPLAY
        mqErrorPara = "";
        mqApplReturnMessage = "";
        mqApplConditionCode = 0;
        mqApplReasonCode = 0;
        mqApplQueueName = "";

        // PERFORM 2100-OPEN-ERROR-QUEUE
        openErrorQueue2100();

        // EXEC CICS RETRIEVE INTO(MQTM) RESP RESP2
        CicsResult retrieveResult = cicsIO.retrieve();
        wsCicsResp1Cd = retrieveResult.resp1;
        wsCicsResp2Cd = retrieveResult.resp2;

        if (wsCicsResp1Cd == DFHRESP_NORMAL) {
            // MOVE MQTM-QNAME TO INPUT-QUEUE-NAME
            inputQueueName = retrieveResult.queueName;
            // MOVE 'CARD.DEMO.REPLY.DATE' TO REPLY-QUEUE-NAME
            replyQueueName = "CARD.DEMO.REPLY.DATE";
        } else {
            mqErrorPara = "CICS RETRIEVE";
            wsCicsResp1CdD = wsCicsResp1Cd;
            wsCicsResp2CdD = wsCicsResp2Cd;
            mqApplReturnMessage = "RESP: " + wsCicsResp1CdD + wsCicsResp2CdD + "END";
            error9000();
            termination8000();
            return;
        }

        // PERFORM 2300-OPEN-INPUT-QUEUE
        openInputQueue2300();
        // PERFORM 2400-OPEN-OUTPUT-QUEUE
        openOutputQueue2400();
        // PERFORM 3000-GET-REQUEST
        getRequest3000();
        // PERFORM 4000-MAIN-PROCESS UNTIL NO-MORE-MSGS
        while (!noMoreMsgs()) {
            mainProcess4000();
        }
        // PERFORM 8000-TERMINATION
        termination8000();
    }

    /** 2300-OPEN-INPUT-QUEUE */
    private void openInputQueue2300() {
        int options = MQOO_INPUT_SHARED + MQOO_SAVE_ALL_CONTEXT + MQOO_FAIL_IF_QUIESCING;
        MqResult result = mqIO.mqOpen(qmgrHandleConn, inputQueueName, "", options);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            inputQueueHandle = result.hobj;
            setReplyQueueOpen();
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = inputQueueName;
            mqApplReturnMessage = "INP MQOPEN ERR";
            error9000();
            termination8000();
        }
    }

    /** 2400-OPEN-OUTPUT-QUEUE */
    private void openOutputQueue2400() {
        int options = MQOO_OUTPUT + MQOO_PASS_ALL_CONTEXT + MQOO_FAIL_IF_QUIESCING;
        MqResult result = mqIO.mqOpen(qmgrHandleConn, replyQueueName, "", options);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            outputQueueHandle = result.hobj;
            setRespQueueOpen();
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = replyQueueName;
            mqApplReturnMessage = "OUT MQOPEN ERR";
            error9000();
            termination8000();
        }
    }

    /** 2100-OPEN-ERROR-QUEUE */
    private void openErrorQueue2100() {
        errorQueueName = "CARD.DEMO.ERROR";
        int options = MQOO_OUTPUT + MQOO_PASS_ALL_CONTEXT + MQOO_FAIL_IF_QUIESCING;
        MqResult result = mqIO.mqOpen(qmgrHandleConn, errorQueueName, "", options);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            errorQueueHandle = result.hobj;
            setErrQueueOpen();
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = errorQueueName;
            mqApplReturnMessage = "ERR MQOPEN ERR";
            String errDisplay = mqErrorPara + "  " + mqApplReturnMessage + "  "
                    + mqApplConditionCode + "  " + mqApplReasonCode + "  " + mqApplQueueName;
            LOG.error(errDisplay);
            termination8000();
        }
    }

    /** 4000-MAIN-PROCESS */
    private void mainProcess4000() {
        // EXEC CICS SYNCPOINT
        cicsIO.syncpoint();
        // PERFORM 3000-GET-REQUEST
        getRequest3000();
    }

    /** 3000-GET-REQUEST */
    private void getRequest3000() {
        mqCorrelid = "";
        mqMsgId = "";
        mqQueue = inputQueueName;
        mqHobj = inputQueueHandle;
        mqBufferLength = 1000;
        // INITIALIZE REQUEST-MSG-COPY
        wsFunc = "";
        wsKey = 0;

        int getOptions = MQGMO_SYNCPOINT + MQGMO_FAIL_IF_QUIESCING + MQGMO_CONVERT + MQGMO_WAIT;

        MqResult result = mqIO.mqGet(qmgrHandleConn, inputQueueHandle, 1000, 5000, getOptions);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqMsgId = result.msgId;
            mqCorrelid = result.correlId;
            mqQueueReply = result.replyToQ;
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            requestMessage = result.buffer;
            saveCorelid = mqCorrelid;
            saveReply2q = mqQueueReply;
            saveMsgid = mqMsgId;
            // MOVE REQUEST-MESSAGE TO REQUEST-MSG-COPY
            if (requestMessage != null && requestMessage.length() >= 4) {
                wsFunc = requestMessage.substring(0, 4).trim();
            }
            if (requestMessage != null && requestMessage.length() >= 15) {
                try { wsKey = Long.parseLong(requestMessage.substring(4, 15).trim()); } catch (NumberFormatException e) { wsKey = 0; }
            }
            // PERFORM 4000-PROCESS-REQUEST-REPLY
            processRequestReply4000();
            mqMsgCount++;
        } else {
            if (mqReasonCode == MQRC_NO_MSG_AVAILABLE) {
                setNoMoreMsgs();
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

    /** 4000-PROCESS-REQUEST-REPLY */
    private void processRequestReply4000() {
        replyMessage = "";
        // INITIALIZE WS-DATE-TIME REPLACING NUMERIC BY ZEROES
        wsAbsTime = 0;
        wsMmddyyyy = "";
        wsTime = "";

        // EXEC CICS ASKTIME ABSTIME(WS-ABS-TIME)
        wsAbsTime = cicsIO.askTime();

        // EXEC CICS FORMATTIME ABSTIME MMDDYYYY DATESEP('-') TIME TIMESEP
        CicsTimeResult timeResult = cicsIO.formatTime(wsAbsTime);
        wsMmddyyyy = timeResult.mmddyyyy;
        wsTime = timeResult.time;

        // STRING 'SYSTEM DATE : ' WS-MMDDYYYY 'SYSTEM TIME : ' WS-TIME INTO REPLY-MESSAGE
        replyMessage = "SYSTEM DATE : " + wsMmddyyyy + "SYSTEM TIME : " + wsTime;

        // PERFORM 4100-PUT-REPLY
        putReply4100();
    }

    /** 4100-PUT-REPLY */
    private void putReply4100() {
        mqBuffer = replyMessage;
        mqBufferLength = 1000;

        int putOptions = MQPMO_SYNCPOINT + MQPMO_DEFAULT_CONTEXT + MQPMO_FAIL_IF_QUIESCING;

        MqResult result = mqIO.mqPut(qmgrHandleConn, outputQueueHandle,
                mqBuffer, mqBufferLength, saveMsgid, saveCorelid, "MQSTR", putOptions);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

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

    /** 9000-ERROR */
    private void error9000() {
        String errDisplay = mqErrorPara + "  " + mqApplReturnMessage + "  "
                + mqApplConditionCode + "  " + mqApplReasonCode + "  " + mqApplQueueName;
        errorMessage = errDisplay;
        mqBuffer = errorMessage;
        mqBufferLength = 1000;

        int putOptions = MQPMO_SYNCPOINT + MQPMO_DEFAULT_CONTEXT + MQPMO_FAIL_IF_QUIESCING;

        MqResult result = mqIO.mqPut(qmgrHandleConn, errorQueueHandle,
                mqBuffer, mqBufferLength, "", "", "MQSTR", putOptions);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = errorQueueName;
            mqApplReturnMessage = "MQPUT ERR";
            LOG.error(errDisplay);
            termination8000();
        }
    }

    /** 8000-TERMINATION */
    private void termination8000() {
        if (replyQueueOpen()) {
            closeInputQueue5000();
        }
        if (respQueueOpen()) {
            closeOutputQueue5100();
        }
        if (errQueueOpen()) {
            closeErrorQueue5200();
        }
        // EXEC CICS RETURN
        cicsIO.returnControl();
    }

    /** 5000-CLOSE-INPUT-QUEUE */
    private void closeInputQueue5000() {
        MqResult result = mqIO.mqClose(qmgrHandleConn, inputQueueHandle, MQCO_NONE);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = inputQueueName;
            mqApplReturnMessage = "MQCLOSE ERR";
            termination8000();
        }
    }

    /** 5100-CLOSE-OUTPUT-QUEUE */
    private void closeOutputQueue5100() {
        MqResult result = mqIO.mqClose(qmgrHandleConn, outputQueueHandle, MQCO_NONE);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = inputQueueName;
            mqApplReturnMessage = "MQCLOSE ERR";
            termination8000();
        }
    }

    /** 5200-CLOSE-ERROR-QUEUE */
    private void closeErrorQueue5200() {
        MqResult result = mqIO.mqClose(qmgrHandleConn, errorQueueHandle, MQCO_NONE);
        mqConditionCode = result.conditionCode;
        mqReasonCode = result.reasonCode;

        if (mqConditionCode == MQCC_OK) {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
        } else {
            mqApplConditionCode = mqConditionCode;
            mqApplReasonCode = mqReasonCode;
            mqApplQueueName = errorQueueName;
            mqApplReturnMessage = "MQCLOSE ERR";
            error9000();
            termination8000();
        }
    }
}
