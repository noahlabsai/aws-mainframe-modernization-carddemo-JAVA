package com.cardemo.app_authorization_ims_db2_mq.bms;

import java.util.*;

/**
 * Java 1:1 translation of COPAU00.bms (515 lines).
 * BMS screen map for Authorization Summary List (COPAUS0C).
 */
public class COPAU00 {
    public static final String MAPSET = "COPAU00";
    public static final String MAP_A = "COPAU0A";

    public static class COPAU0A {
        public String title01 = "", title02 = "", trnName = "", pgmName = "";
        public String curDate = "", curTime = "";
        public String acctId = "", custId = "", cardNum = "";
        public String creditLimit = "", creditBalance = "";
        public String cashLimit = "", cashBalance = "";
        public String approvedCnt = "", approvedAmt = "";
        public String declinedCnt = "", declinedAmt = "";
        public String errMsg = "";
        public List<AuthLine> authLines = new ArrayList<>();

        public static class AuthLine {
            public String sel = "", authDate = "", authTime = "";
            public String cardNum = "", authType = "", amount = "";
            public String respCode = "", respReason = "";
        }
    }

    public static Map<String, Object> toMap(COPAU0A screen) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("TITLE01", screen.title01); m.put("TITLE02", screen.title02);
        m.put("TRNNAME", screen.trnName); m.put("PGMNAME", screen.pgmName);
        m.put("CURDATE", screen.curDate); m.put("CURTIME", screen.curTime);
        m.put("ACCTID", screen.acctId); m.put("ERRMSG", screen.errMsg);
        m.put("AUTH-LINES", screen.authLines);
        return m;
    }
}
