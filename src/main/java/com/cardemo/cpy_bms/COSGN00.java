package com.cardemo.cpy_bms;

/**
 * Java translation of COSGN00.CPY (cpy-bms)
 * Screen I/O data structure for Sign-on screen (COSGN0AI / COSGN0AO)
 */
public class COSGN00 {

    public static class ScreenData {
        /* Header fields */
        public String trnname = "";    // PIC X(4)
        public String title01 = "";    // PIC X(40)
        public String curdate = "";    // PIC X(8)
        public String pgmname = "";    // PIC X(8)
        public String title02 = "";    // PIC X(40)
        public String curtime = "";    // PIC X(9)
        public String applid  = "";    // PIC X(8)
        public String sysid   = "";    // PIC X(8)

        /* Input fields */
        public String userid  = "";    // PIC X(8)
        public String passwd  = "";    // PIC X(8)

        /* Message */
        public String errmsg  = "";    // PIC X(78)

        /* Cursor positions (-1 = default) */
        public int useridCursorPos = -1;
        public int passwdCursorPos = -1;
    }
}
