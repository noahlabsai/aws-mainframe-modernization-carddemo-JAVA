package com.cardemo.cpy_bms;

/**
 * Java translation of COUSR00.CPY (cpy-bms)
 * Screen I/O for User List (COUSR0AI / COUSR0AO)
 */
public class COUSR00 {
    public static class ScreenData {
        public String trnname = "";
        public String title01 = "";
        public String curdate = "";
        public String pgmname = "";
        public String title02 = "";
        public String curtime = "";
        public String usridin = "";
        public String pagenum = "";
        public String errmsg  = "";
        public int usridinCursorPos = -1;

        /* 10 rows of user list */
        public String[] selFields  = new String[10];
        public String[] usridFields = new String[10];
        public String[] fnameFields = new String[10];
        public String[] lnameFields = new String[10];
        public String[] utypeFields = new String[10];

        public ScreenData() {
            for (int i = 0; i < 10; i++) {
                selFields[i] = "";
                usridFields[i] = "";
                fnameFields[i] = "";
                lnameFields[i] = "";
                utypeFields[i] = "";
            }
        }
    }
}
