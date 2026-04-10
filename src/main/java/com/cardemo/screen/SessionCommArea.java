package com.cardemo.screen;

import com.cardemo.cpy.COCOM01Y;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Session-scoped COMMAREA — replaces CICS pseudo-conversational model.
 *
 * In COBOL: EXEC CICS RETURN TRANSID('xxxx') COMMAREA(WS-COMMAREA)
 * Each user interaction ends the task; next interaction restarts with COMMAREA.
 *
 * In Java: HttpSession holds the COMMAREA between requests,
 * exactly mirroring the CICS pseudo-conversational lifecycle.
 */
@Component
@SessionScope
public class SessionCommArea {

    private final COCOM01Y commarea = new COCOM01Y();
    private int eibcalen = 0;  // 0 = first entry (no prior COMMAREA)
    private String eibaid = "";  // Last AID key pressed
    private String currentTransId = "";
    private String currentProgram = "";

    public COCOM01Y getCommarea() { return commarea; }

    public int getEibcalen() { return eibcalen; }
    public void setEibcalen(int v) { this.eibcalen = v; }

    public String getEibaid() { return eibaid; }
    public void setEibaid(String v) { this.eibaid = v != null ? v : ""; }

    public String getCurrentTransId() { return currentTransId; }
    public void setCurrentTransId(String v) { this.currentTransId = v != null ? v : ""; }

    public String getCurrentProgram() { return currentProgram; }
    public void setCurrentProgram(String v) { this.currentProgram = v != null ? v : ""; }

    /**
     * Simulate EXEC CICS RETURN TRANSID COMMAREA.
     * Marks the COMMAREA as populated for the next interaction.
     */
    public void returnTransid(String transId) {
        this.currentTransId = transId;
        this.eibcalen = 1;  // Non-zero = COMMAREA present
    }

    /** Reset to initial state (like first CICS task entry). */
    public void reset() {
        commarea.reset();
        eibcalen = 0;
        eibaid = "";
        currentTransId = "";
        currentProgram = "";
    }
}
