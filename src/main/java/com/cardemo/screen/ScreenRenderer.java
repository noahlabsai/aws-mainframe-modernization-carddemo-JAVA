package com.cardemo.screen;

import com.cardemo.cpy.COTTL01Y;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BMS Screen Renderer — translates COBOL SEND MAP to Thymeleaf model population.
 *
 * In COBOL: EXEC CICS SEND MAP('COSGN0A') MAPSET('COSGN00') ...
 * In Java:  screenRenderer.populateHeader(model, "CS00", "COSGN00C");
 *           return "cosgn00";  // → templates/cosgn00.html
 *
 * The Thymeleaf templates render HTML that mimics IBM 3270 green-screen layout:
 * - 80 columns × 24 rows
 * - Green text on black background
 * - Monospace font
 * - Protected/unprotected field semantics via CSS classes
 */
@Service
public class ScreenRenderer {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Populate standard BMS header fields present on every screen.
     * Maps to COBOL: MOVE WS-TRANID TO TRNNAMEO, MOVE CCDA-TITLE01 TO TITLE01O, etc.
     */
    public void populateHeader(Model model, String transId, String programName) {
        LocalDateTime now = LocalDateTime.now();
        model.addAttribute("trnname", transId);
        model.addAttribute("title01", COTTL01Y.CCDA_TITLE01);
        model.addAttribute("title02", COTTL01Y.CCDA_TITLE02);
        model.addAttribute("pgmname", programName);
        model.addAttribute("curdate", now.format(DATE_FMT));
        model.addAttribute("curtime", now.format(TIME_FMT));
        model.addAttribute("applid", System.getProperty("carddemo.applid", "CARDDEMO"));
        model.addAttribute("sysid", System.getProperty("carddemo.sysid", "CD01"));
    }

    /**
     * Set error message with DFHRED attribute (rendered as red text in CSS).
     * Maps to COBOL: MOVE 'error text' TO ERRMSGO, MOVE DFHRED TO ERRMSGC
     */
    public void setError(Model model, String message) {
        model.addAttribute("errmsg", message);
        model.addAttribute("errmsgColor", "red");
    }

    /**
     * Set informational message with DFHGREEN attribute.
     */
    public void setInfo(Model model, String message) {
        model.addAttribute("errmsg", message);
        model.addAttribute("errmsgColor", "green");
    }

    /**
     * Set cursor position on a named field.
     * Maps to COBOL: MOVE -1 TO USERIDL (sets cursor to USERID field)
     */
    public void setCursor(Model model, String fieldName) {
        model.addAttribute("cursorField", fieldName);
    }
}
