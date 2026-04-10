package com.cardemo.cpy_bms;

/**
 * Java translation of COTRN01.CPY (cpy-bms)
 * Screen I/O for Transaction View (COTRN1AI / COTRN1AO)
 */
public class COTRN01 {
    public static class ScreenData {
        public String trnname = "";
        public String title01 = "";
        public String curdate = "";
        public String pgmname = "";
        public String title02 = "";
        public String curtime = "";
        public String trnidin = "";   // input tran ID
        public String trnid   = "";   // display tran ID
        public String cardnum = "";
        public String ttypcd  = "";
        public String tcatcd  = "";
        public String trnsrc  = "";
        public String trnamt  = "";
        public String tdesc   = "";
        public String torigdt = "";
        public String tprocdt = "";
        public String mid     = "";   // merchant ID
        public String mname   = "";   // merchant name
        public String mcity   = "";   // merchant city
        public String mzip    = "";   // merchant zip
        public String errmsg  = "";
        public int trnidinCursorPos = -1;
    }
}
