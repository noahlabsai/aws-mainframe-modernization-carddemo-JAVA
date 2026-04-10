package com.cardemo.common;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Java translation of CSDAT01Y.cpy - Date/Time data structure.
 *
 * COBOL:
 *   01 WS-CURDATE-DATA.
 *     05 WS-CURDATE                PIC 9(08).
 *     05 WS-CURDATE-YEAR           PIC 9(04).
 *     05 WS-CURDATE-MONTH          PIC 9(02).
 *     05 WS-CURDATE-DAY            PIC 9(02).
 *   01 WS-CURTIME-DATA.
 *     05 WS-CURTIME                PIC 9(08).
 *     05 WS-CURTIME-HOURS          PIC 9(02).
 *     05 WS-CURTIME-MINUTE         PIC 9(02).
 *     05 WS-CURTIME-SECOND         PIC 9(02).
 *     05 WS-CURTIME-MILSEC         PIC 9(02).
 *   01 WS-CURDATE-DISPLAY.
 *     05 WS-CURDATE-MONTH-DISP     PIC 9(02).
 *     05 FILLER                    PIC X(01) VALUE '/'.
 *     05 WS-CURDATE-DAY-DISP       PIC 9(02).
 *     05 FILLER                    PIC X(01) VALUE '/'.
 *     05 WS-CURDATE-YEAR-DISP      PIC 9(04).
 *   01 WS-CURTIME-DISPLAY.
 *     05 WS-CURTIME-HOURS-DISP     PIC 9(02).
 *     05 FILLER                    PIC X(01) VALUE ':'.
 *     05 WS-CURTIME-MINUTE-DISP    PIC 9(02).
 *     05 FILLER                    PIC X(01) VALUE ':'.
 *     05 WS-CURTIME-SECOND-DISP    PIC 9(02).
 */
public class DateData {

    /* WS-CURDATE-DATA */
    private int curDateYear;
    private int curDateMonth;
    private int curDateDay;

    /* WS-CURTIME-DATA */
    private int curTimeHours;
    private int curTimeMinute;
    private int curTimeSecond;
    private int curTimeMillisec;

    /**
     * Populate from current system date/time.
     * Mirrors: ACCEPT WS-CURDATE-DATA FROM DATE YYYYMMDD
     *          ACCEPT WS-CURTIME-DATA FROM TIME
     */
    public void acceptCurrentDateTime() {
        LocalDate now = LocalDate.now();
        curDateYear = now.getYear();
        curDateMonth = now.getMonthValue();
        curDateDay = now.getDayOfMonth();

        LocalTime time = LocalTime.now();
        curTimeHours = time.getHour();
        curTimeMinute = time.getMinute();
        curTimeSecond = time.getSecond();
        curTimeMillisec = time.getNano() / 10_000_000; // centiseconds
    }

    /** WS-CURDATE as PIC 9(08) — YYYYMMDD */
    public String getCurDate() {
        return String.format("%04d%02d%02d", curDateYear, curDateMonth, curDateDay);
    }

    /** WS-CURTIME as PIC 9(08) — HHMMSScc */
    public String getCurTime() {
        return String.format("%02d%02d%02d%02d",
                curTimeHours, curTimeMinute, curTimeSecond, curTimeMillisec);
    }

    /** WS-CURDATE-DISPLAY — MM/DD/YYYY */
    public String getCurDateDisplay() {
        return String.format("%02d/%02d/%04d", curDateMonth, curDateDay, curDateYear);
    }

    /** WS-CURTIME-DISPLAY — HH:MM:SS */
    public String getCurTimeDisplay() {
        return String.format("%02d:%02d:%02d", curTimeHours, curTimeMinute, curTimeSecond);
    }

    // Individual field getters
    public int getCurDateYear()    { return curDateYear; }
    public int getCurDateMonth()   { return curDateMonth; }
    public int getCurDateDay()     { return curDateDay; }
    public int getCurTimeHours()   { return curTimeHours; }
    public int getCurTimeMinute()  { return curTimeMinute; }
    public int getCurTimeSecond()  { return curTimeSecond; }
    public int getCurTimeMillisec(){ return curTimeMillisec; }
}
