package com.cardemo.common;

/**
 * Java translation of CSUTLDWY.cpy - Working Storage for DATE related code.
 *
 * COBOL structure:
 *   01 WS-DATE-WORK-AREA.
 *     05 WS-EDIT-DATE-FROM        PIC X(10)
 *     05 WS-EDIT-DATE-TO          PIC X(10)
 *     05 WS-EDIT-DATE-FORMAT      PIC X(10)
 *     05 WS-EDIT-DATE-RESULT      PIC 9(04)
 *       88 WS-EDIT-DATE-VALID     VALUE 0
 *       88 WS-EDIT-DATE-INVALID   VALUE 4
 *     05 WS-RETURN-MSG            PIC X(80)
 *     05 WS-EDIT-DATE-FLGS.
 *       10 WS-EDIT-YEAR-FLG       PIC X(01)
 *         88 FLG-EDIT-YEAR-NOT-OK VALUE 'N'
 *         88 FLG-EDIT-YEAR-OK     VALUE 'Y'
 *         88 FLG-EDIT-YEAR-BLANK  VALUE ' '
 *       10 WS-EDIT-MONTH-FLG      PIC X(01)
 *         88 FLG-EDIT-MONTH-NOT-OK VALUE 'N'
 *         88 FLG-EDIT-MONTH-OK     VALUE 'Y'
 *         88 FLG-EDIT-MONTH-BLANK  VALUE ' '
 *       10 WS-EDIT-DAY-FLG        PIC X(01)
 *         88 FLG-EDIT-DAY-NOT-OK  VALUE 'N'
 *         88 FLG-EDIT-DAY-OK      VALUE 'Y'
 *         88 FLG-EDIT-DAY-BLANK   VALUE ' '
 */
public class DateWorkArea {

    private String editDateFrom = "";
    private String editDateTo = "";
    private String editDateFormat = "";
    private int editDateResult = 0;
    private String returnMsg = "";

    /* Edit flags — mirrors 88-level conditions */
    private char editYearFlg = ' ';
    private char editMonthFlg = ' ';
    private char editDayFlg = ' ';

    /* 88-level condition checks */
    public boolean isEditDateValid()   { return editDateResult == 0; }
    public boolean isEditDateInvalid() { return editDateResult == 4; }

    public boolean isYearOk()    { return editYearFlg == 'Y'; }
    public boolean isYearNotOk() { return editYearFlg == 'N'; }
    public boolean isYearBlank() { return editYearFlg == ' '; }

    public boolean isMonthOk()    { return editMonthFlg == 'Y'; }
    public boolean isMonthNotOk() { return editMonthFlg == 'N'; }
    public boolean isMonthBlank() { return editMonthFlg == ' '; }

    public boolean isDayOk()    { return editDayFlg == 'Y'; }
    public boolean isDayNotOk() { return editDayFlg == 'N'; }
    public boolean isDayBlank() { return editDayFlg == ' '; }

    /* Setters for flag values */
    public void setYearOk()    { editYearFlg = 'Y'; }
    public void setYearNotOk() { editYearFlg = 'N'; }
    public void setYearBlank() { editYearFlg = ' '; }

    public void setMonthOk()    { editMonthFlg = 'Y'; }
    public void setMonthNotOk() { editMonthFlg = 'N'; }
    public void setMonthBlank() { editMonthFlg = ' '; }

    public void setDayOk()    { editDayFlg = 'Y'; }
    public void setDayNotOk() { editDayFlg = 'N'; }
    public void setDayBlank() { editDayFlg = ' '; }

    /**
     * Reset all fields — mirrors INITIALIZE WS-DATE-WORK-AREA.
     */
    public void initialize() {
        editDateFrom = "";
        editDateTo = "";
        editDateFormat = "";
        editDateResult = 0;
        returnMsg = "";
        editYearFlg = ' ';
        editMonthFlg = ' ';
        editDayFlg = ' ';
    }

    // Standard getters and setters
    public String getEditDateFrom() { return editDateFrom; }
    public void setEditDateFrom(String v) { this.editDateFrom = v; }

    public String getEditDateTo() { return editDateTo; }
    public void setEditDateTo(String v) { this.editDateTo = v; }

    public String getEditDateFormat() { return editDateFormat; }
    public void setEditDateFormat(String v) { this.editDateFormat = v; }

    public int getEditDateResult() { return editDateResult; }
    public void setEditDateResult(int v) { this.editDateResult = v; }

    public String getReturnMsg() { return returnMsg; }
    public void setReturnMsg(String v) { this.returnMsg = v; }
}
