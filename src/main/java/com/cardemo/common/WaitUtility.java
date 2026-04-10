package com.cardemo.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Java translation of COBSWAIT.cbl - Utility program to wait.
 * COBOL accepts PARM-VALUE from SYSIN (centiseconds), calls MVSWAIT.
 * Java equivalent: Thread.sleep with centisecond-to-millisecond conversion.
 */
public final class WaitUtility {

    private static final Logger log = LoggerFactory.getLogger(WaitUtility.class);

    private WaitUtility() {}

    /**
     * Wait for the specified number of centiseconds (1/100th of a second).
     * Mirrors: ACCEPT PARM-VALUE FROM SYSIN / CALL 'MVSWAIT' USING MVSWAIT-TIME.
     *
     * @param centiseconds wait time in centiseconds (PIC 9(8) COMP)
     */
    public static void waitCentiseconds(long centiseconds) {
        if (centiseconds <= 0) {
            return;
        }
        long millis = centiseconds * 10; // 1 centisecond = 10 milliseconds
        log.info("COBSWAIT: Waiting {} centiseconds ({} ms)", centiseconds, millis);
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("COBSWAIT: Wait interrupted after partial sleep");
        }
    }

    /**
     * Convenience: wait with a string parameter (mirrors ACCEPT from SYSIN).
     */
    public static void waitFromParm(String parmValue) {
        if (parmValue == null || parmValue.isBlank()) {
            log.warn("COBSWAIT: No PARM value supplied, skipping wait");
            return;
        }
        try {
            long centiseconds = Long.parseLong(parmValue.trim());
            waitCentiseconds(centiseconds);
        } catch (NumberFormatException e) {
            log.error("COBSWAIT: Invalid PARM value '{}', must be numeric", parmValue);
        }
    }
}
