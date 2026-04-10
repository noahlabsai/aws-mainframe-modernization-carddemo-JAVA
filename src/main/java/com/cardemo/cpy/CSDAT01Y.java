package com.cardemo.cpy;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Java translation of CSDAT01Y.cpy
 * Date/Time data structure
 * 01 WS-CURDATE-DATA
 */
public class CSDAT01Y {

    /** 05 WS-CURDATE PIC 9(08) - CCYYMMDD */
    private int wsCurdate;
    /** 05 WS-CURDATE-YEAR PIC 9(04) */
    private int wsCurdateYear;
    /** 05 WS-CURDATE-MONTH PIC 9(02) */
    private int wsCurdateMonth;
    /** 05 WS-CURDATE-DAY PIC 9(02) */
    private int wsCurdateDay;

    /** 05 WS-CURTIME PIC 9(08) - HHMMSSCC */
    private int wsCurtime;
    /** 05 WS-CURTIME-HOURS PIC 9(02) */
    private int wsCurtimeHours;
    /** 05 WS-CURTIME-MINUTE PIC 9(02) */
    private int wsCurtimeMinute;
    /** 05 WS-CURTIME-SECOND PIC 9(02) */
    private int wsCurtimeSecond;
    /** 05 WS-CURTIME-HUNDREDTH PIC 9(02) */
    private int wsCurtimeHundredth;

    public CSDAT01Y() {}

    /** Populate from current system date/time (equivalent to ACCEPT WS-CURDATE-DATA FROM DATE/TIME) */
    public void acceptCurrentDateTime() {
        LocalDate now = LocalDate.now();
        wsCurdateYear = now.getYear();
        wsCurdateMonth = now.getMonthValue();
        wsCurdateDay = now.getDayOfMonth();
        wsCurdate = wsCurdateYear * 10000 + wsCurdateMonth * 100 + wsCurdateDay;

        LocalTime time = LocalTime.now();
        wsCurtimeHours = time.getHour();
        wsCurtimeMinute = time.getMinute();
        wsCurtimeSecond = time.getSecond();
        wsCurtimeHundredth = time.getNano() / 10_000_000;
        wsCurtime = wsCurtimeHours * 1000000 + wsCurtimeMinute * 10000
                + wsCurtimeSecond * 100 + wsCurtimeHundredth;
    }

    // --- Getters and Setters ---
    public int getWsCurdate() { return wsCurdate; }
    public void setWsCurdate(int v) { this.wsCurdate = v; }

    public int getWsCurdateYear() { return wsCurdateYear; }
    public void setWsCurdateYear(int v) { this.wsCurdateYear = v; }

    public int getWsCurdateMonth() { return wsCurdateMonth; }
    public void setWsCurdateMonth(int v) { this.wsCurdateMonth = v; }

    public int getWsCurdateDay() { return wsCurdateDay; }
    public void setWsCurdateDay(int v) { this.wsCurdateDay = v; }

    public int getWsCurtime() { return wsCurtime; }
    public void setWsCurtime(int v) { this.wsCurtime = v; }

    public int getWsCurtimeHours() { return wsCurtimeHours; }
    public void setWsCurtimeHours(int v) { this.wsCurtimeHours = v; }

    public int getWsCurtimeMinute() { return wsCurtimeMinute; }
    public void setWsCurtimeMinute(int v) { this.wsCurtimeMinute = v; }

    public int getWsCurtimeSecond() { return wsCurtimeSecond; }
    public void setWsCurtimeSecond(int v) { this.wsCurtimeSecond = v; }

    public int getWsCurtimeHundredth() { return wsCurtimeHundredth; }
    public void setWsCurtimeHundredth(int v) { this.wsCurtimeHundredth = v; }
}
