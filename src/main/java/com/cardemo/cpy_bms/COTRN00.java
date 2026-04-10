package com.cardemo.cpy_bms;

/**
 * Java translation of COTRN00.CPY (cpy-bms)
 * Screen I/O for Transaction List (COTRN0AI / COTRN0AO)
 */
public class COTRN00 {
    public static class ScreenData {
        public String trnname = "";
        public String title01 = "";
        public String curdate = "";
        public String pgmname = "";
        public String title02 = "";
        public String curtime = "";
        public String trnidin = "";
        public String pagenum = "";
        public String errmsg  = "";
        public int trnidinCursorPos = -1;

        /* 10 rows of transaction list */
        public String[] selFields   = new String[10];
        public String[] trnidFields = new String[10];
        public String[] tdateFields = new String[10];
        public String[] tdescFields = new String[10];
        public String[] tamtFields  = new String[10];

        public ScreenData() {
            for (int i = 0; i < 10; i++) {
                selFields[i] = "";
                trnidFields[i] = "";
                tdateFields[i] = "";
                tdescFields[i] = "";
                tamtFields[i] = "";
            }
        }
    }
}
