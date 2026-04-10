package com.cardemo.maclib;

/**
 * Java translation of ASMWAIT.mac
 * ASM macro that implements the STIMER WAIT interval control.
 * In Java, this delegates to Thread.sleep().
 */
public final class AsmWaitMacro {
    private AsmWaitMacro() { }

    /**
     * ASMWAIT macro equivalent - wait for specified interval
     * @param binlbl binary fullword value in hundredths of seconds
     */
    public static void asmWait(int binlbl) {
        if (binlbl <= 0) return;
        try {
            Thread.sleep((long) binlbl * 10L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
