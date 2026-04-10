package com.cardemo.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Java translation of COBSWAIT.cbl
 * UTILITY PROGRAM TO WAIT (PARM IN CENTISECONDS)
 */
public class COBSWAIT {

    private static final Logger LOG = LoggerFactory.getLogger(COBSWAIT.class);

    /**
     * Wait for the specified number of centiseconds.
     * @param centiseconds wait time in 1/100th of a second
     */
    public static void execute(int centiseconds) {
        if (centiseconds <= 0) return;
        long millis = centiseconds * 10L;
        LOG.info("COBSWAIT: Waiting {} centiseconds ({} ms)", centiseconds, millis);
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.warn("COBSWAIT: Wait interrupted");
        }
    }
}
