package com.cardemo.asm;

/**
 * Java translation of MVSWAIT.asm
 * ASM subroutine: Timer wait utility
 * Called from COBOL via CALL 'MVSWAIT' USING delay-value
 * Pauses execution for the specified interval (binary fullword in hundredths of seconds)
 */
public class MVSWAIT {

    /**
     * Execute wait - mirrors ASM ASMWAIT BINLBL macro
     * @param delayHundredths delay in hundredths of a second (matches COBOL COMP field)
     */
    public static void execute(int delayHundredths) {
        if (delayHundredths <= 0) {
            return;
        }
        long millis = (long) delayHundredths * 10L;
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Overload accepting long for larger delay values
     */
    public static void execute(long delayHundredths) {
        if (delayHundredths <= 0) {
            return;
        }
        long millis = delayHundredths * 10L;
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
