package com.cardemo.maclib;

import com.cardemo.asm.COBDATFT;

/**
 * Java translation of COCDATFT.mac
 * ASM macro that sets up the parameter list for COBDATFT date conversion.
 * In Java, this is a convenience wrapper around COBDATFT.
 */
public final class CobDateFormatMacro {
    private CobDateFormatMacro() { }

    /**
     * COCDATFT macro equivalent
     * @param funcCode function code (01-06)
     * @param inputDate input date string
     * @return converted date string, or empty on error
     */
    public static String convertDate(String funcCode, String inputDate) {
        COBDATFT converter = new COBDATFT();
        converter.setFunctionCode(funcCode);
        converter.setInputDate(inputDate);
        converter.execute();
        if (converter.getReturnCode() != 0) {
            return "";
        }
        return converter.getOutputDate();
    }
}
