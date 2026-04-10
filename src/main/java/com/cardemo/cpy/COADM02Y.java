package com.cardemo.cpy;

/**
 * Java translation of COADM02Y.cpy — 1:1 match.
 * 01 CARDDEMO-ADMIN-MENU-OPTIONS
 *   05 CDEMO-ADMIN-OPT-COUNT PIC 9(02) VALUE 6.
 *   05 CDEMO-ADMIN-OPTIONS REDEFINES ... OCCURS 9 TIMES.
 *     15 CDEMO-ADMIN-OPT-NUM     PIC 9(02).
 *     15 CDEMO-ADMIN-OPT-NAME    PIC X(35).
 *     15 CDEMO-ADMIN-OPT-PGMNAME PIC X(08).
 */
public final class COADM02Y {

    private COADM02Y() {}

    /** CDEMO-ADMIN-OPT-COUNT PIC 9(02) VALUE 6. */
    public static final int CDEMO_ADMIN_OPT_COUNT = 6;

    /** Admin menu option record — matches CDEMO-ADMIN-OPT OCCURS 9 TIMES */
    public static class AdminOption {
        public final int optNum;       // CDEMO-ADMIN-OPT-NUM PIC 9(02)
        public final String optName;   // CDEMO-ADMIN-OPT-NAME PIC X(35)
        public final String pgmName;   // CDEMO-ADMIN-OPT-PGMNAME PIC X(08)

        AdminOption(int num, String name, String pgm) {
            this.optNum = num;
            this.optName = String.format("%-35s", name);
            this.pgmName = String.format("%-8s", pgm);
        }
    }

    /**
     * CDEMO-ADMIN-OPTIONS-DATA — exact match to COBOL FILLER values.
     * 6 real options + 3 empty slots (OCCURS 9).
     */
    private static final AdminOption[] OPTIONS = {
        new AdminOption(1, "User List (Security)",               "COUSR00C"),
        new AdminOption(2, "User Add (Security)",                "COUSR01C"),
        new AdminOption(3, "User Update (Security)",             "COUSR02C"),
        new AdminOption(4, "User Delete (Security)",             "COUSR03C"),
        new AdminOption(5, "Transaction Type List/Update (Db2)", "COTRTLIC"),
        new AdminOption(6, "Transaction Type Maintenance (Db2)", "COTRTUPC"),
        // Slots 7-9 are empty (OCCURS 9 but only 6 defined)
        new AdminOption(0, "",                                   ""),
        new AdminOption(0, "",                                   ""),
        new AdminOption(0, "",                                   ""),
    };

    /**
     * Get admin option by 1-based index.
     * Returns null if out of range.
     */
    public static AdminOption getOption(int optNum) {
        if (optNum < 1 || optNum > CDEMO_ADMIN_OPT_COUNT) return null;
        return OPTIONS[optNum - 1];
    }
}
