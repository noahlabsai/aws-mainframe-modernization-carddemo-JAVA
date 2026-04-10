package com.cardemo.cpy_bms;

/**
 * Java translation of COCRDLI.CPY (cpy-bms)
 * Screen I/O for Credit Card List (CCRDL0AI / CCRDL0AO)
 */
public class COCRDLI {
    public static class ScreenData {
        public String trnname = "";
        public String title01 = "";
        public String curdate = "";
        public String pgmname = "";
        public String title02 = "";
        public String curtime = "";
        public String actidin = "";
        public String pagenum = "";
        public String errmsg  = "";
        public int actidinCursorPos = -1;

        /* 7 rows of card list */
        public String[] selFields    = new String[7];
        public String[] cardnumFields = new String[7];
        public String[] acctidFields = new String[7];
        public String[] crdstFields  = new String[7];

        public ScreenData() {
            for (int i = 0; i < 7; i++) {
                selFields[i] = "";
                cardnumFields[i] = "";
                acctidFields[i] = "";
                crdstFields[i] = "";
            }
        }
    }
}
