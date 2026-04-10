package com.cardemo.cpy;

/**
 * Java translation of COMEN02Y.cpy
 * CardDemo - Main Menu Options (Admin Menu Options)
 * 01 CARDDEMO-MAIN-MENU-OPTIONS
 *
 * Original COBOL structure:
 *   05 CDEMO-MENU-OPT-COUNT        PIC 9(02) VALUE 11.
 *   05 CDEMO-MENU-OPTIONS REDEFINES ... OCCURS 12 TIMES.
 *     15 CDEMO-MENU-OPT-NUM        PIC 9(02).
 *     15 CDEMO-MENU-OPT-NAME       PIC X(35).
 *     15 CDEMO-MENU-OPT-PGMNAME    PIC X(08).
 *     15 CDEMO-MENU-OPT-USRTYPE    PIC X(01).
 */
public final class COMEN02Y {

    private COMEN02Y() {}

    /** 05 CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11 */
    public static final int CDEMO_MENU_OPT_COUNT = 11;

    /** Inner class matching the COBOL OCCURS 12 TIMES structure */
    public static class MenuOption {
        public final int    optNum;      // CDEMO-MENU-OPT-NUM     PIC 9(02)
        public final String optName;     // CDEMO-MENU-OPT-NAME    PIC X(35)
        public final String pgmName;     // CDEMO-MENU-OPT-PGMNAME PIC X(08)
        public final char   usrType;     // CDEMO-MENU-OPT-USRTYPE PIC X(01)

        public MenuOption(int optNum, String optName, String pgmName, char usrType) {
            this.optNum  = optNum;
            this.optName = optName;
            this.pgmName = pgmName;
            this.usrType = usrType;
        }
    }

    /**
     * 05 CDEMO-MENU-OPTIONS REDEFINES CDEMO-MENU-OPTIONS-DATA
     *    OCCURS 12 TIMES.
     * Index 0-10 = options 1-11 from COBOL. Index 11 = filler (OCCURS 12).
     * Exactly matches the original COBOL data values.
     */
    public static final MenuOption[] CDEMO_MENU_OPT = {
        new MenuOption( 1, "Account View                       ", "COACTVWC", 'U'),
        new MenuOption( 2, "Account Update                     ", "COACTUPC", 'U'),
        new MenuOption( 3, "Credit Card List                   ", "COCRDLIC", 'U'),
        new MenuOption( 4, "Credit Card View                   ", "COCRDSLC", 'U'),
        new MenuOption( 5, "Credit Card Update                 ", "COCRDUPC", 'U'),
        new MenuOption( 6, "Transaction List                   ", "COTRN00C", 'U'),
        new MenuOption( 7, "Transaction View                   ", "COTRN01C", 'U'),
        new MenuOption( 8, "Transaction Add                    ", "COTRN02C", 'U'),
        new MenuOption( 9, "Transaction Reports                ", "CORPT00C", 'U'),
        new MenuOption(10, "Bill Payment                       ", "COBIL00C", 'U'),
        new MenuOption(11, "Pending Authorization View         ", "COPAUS0C", 'U'),
        new MenuOption( 0, "                                   ", "        ", ' ')  // filler for OCCURS 12
    };

    /** Get option by 1-based index (CDEMO-MENU-OPT(WS-IDX)) */
    public static MenuOption getOption(int idx) {
        if (idx < 1 || idx > 12) return CDEMO_MENU_OPT[11]; // filler
        return CDEMO_MENU_OPT[idx - 1];
    }

    /** CDEMO-MENU-OPT-NUM(idx) — 1-based */
    public static int getOptNum(int idx) { return getOption(idx).optNum; }

    /** CDEMO-MENU-OPT-NAME(idx) — 1-based */
    public static String getOptName(int idx) { return getOption(idx).optName; }

    /** CDEMO-MENU-OPT-PGMNAME(idx) — 1-based */
    public static String getPgmName(int idx) { return getOption(idx).pgmName; }

    /** CDEMO-MENU-OPT-USRTYPE(idx) — 1-based */
    public static char getUsrType(int idx) { return getOption(idx).usrType; }
}
