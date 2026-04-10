package com.cardemo.app_authorization_ims_db2_mq.bms;

import java.util.*;

/**
 * Java 1:1 translation of COPAU01.bms (294 lines).
 * BMS screen map for Authorization Detail View (COPAUS1C).
 */
public class COPAU01 {
    public static final String MAPSET = "COPAU01";
    public static final String MAP_A = "COPAU1A";

    public static class COPAU1A {
        public String title01 = "", title02 = "", trnName = "", pgmName = "";
        public String curDate = "", curTime = "";
        public String authDate = "", authTime = "", cardNum = "";
        public String authType = "", expiryDate = "";
        public String messageType = "", messageSource = "";
        public String processingCode = "", transactionAmt = "";
        public String merchantCatCode = "", acqrCountryCode = "";
        public String posEntryMode = "", merchantId = "";
        public String merchantName = "", merchantCity = "";
        public String merchantState = "", merchantZip = "";
        public String transactionId = "", authIdCode = "";
        public String authRespCode = "", authRespReason = "";
        public String approvedAmt = "", fraudFlag = "";
        public String fraudRptDate = "", acctId = "";
        public String errMsg = "";
    }

    public static Map<String, Object> toMap(COPAU1A screen) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("TITLE01", screen.title01); m.put("TRNNAME", screen.trnName);
        m.put("PGMNAME", screen.pgmName); m.put("CURDATE", screen.curDate);
        m.put("AUTH-DATE", screen.authDate); m.put("CARD-NUM", screen.cardNum);
        m.put("TRANSACTION-AMT", screen.transactionAmt);
        m.put("AUTH-RESP-CODE", screen.authRespCode);
        m.put("FRAUD-FLAG", screen.fraudFlag); m.put("ERRMSG", screen.errMsg);
        return m;
    }
}
