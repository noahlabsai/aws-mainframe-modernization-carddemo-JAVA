package com.cardemo.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Java translation of CSUTLDTC.cbl (158 lines, 2 paragraphs)
 * UTILITY - Date validation using CEEDAYS equivalent.
 * Called as a sub-program with date, format, and result parameters.
 */
public class CSUTLDTC {
    private static final Logger LOG = LoggerFactory.getLogger(CSUTLDTC.class);

    /**
     * Validate a date string against a format.
     * @param date       date string to validate (e.g. "2024-01-15")
     * @param dateFormat format string (COBOL-style, e.g. "YYYY-MM-DD")
     * @return result message (80 chars). Severity 0 = valid, >0 = invalid.
     */
    public static String validate(String date, String dateFormat) {
        StringBuilder result = new StringBuilder();
        int severity = 0;
        String wsResult;

        try {
            DateTimeFormatter fmt = convertCobolFormat(dateFormat);
            LocalDate.parse(date.trim(), fmt);
            wsResult = "Date is valid  ";
            severity = 0;
        } catch (DateTimeParseException e) {
            wsResult = classifyError(e.getMessage());
            severity = 1;
        } catch (Exception e) {
            wsResult = "Date is invalid";
            severity = 1;
        }

        // Build WS-MESSAGE equivalent: severity(4) + "Mesg Code:" + msgNo(4) + " " + result(15) + " " + "TstDate:" + date(10) + " " + "Mask used:" + fmt(10)
        result.append(String.format("%04d", severity));
        result.append("Mesg Code:");
        result.append(String.format("%04d", severity > 0 ? 2508 : 0));
        result.append(" ");
        result.append(String.format("%-15s", wsResult));
        result.append(" ");
        result.append("TstDate:");
        result.append(String.format("%-10s", date.length() > 10 ? date.substring(0, 10) : date));
        result.append(" ");
        result.append("Mask used:");
        result.append(String.format("%-10s", dateFormat.length() > 10 ? dateFormat.substring(0, 10) : dateFormat));
        result.append("   ");

        return result.toString();
    }

    /** A000-MAIN — convert COBOL date format to Java DateTimeFormatter */
    private static DateTimeFormatter convertCobolFormat(String cobolFmt) {
        String javaFmt = cobolFmt.trim()
                .replace("YYYY", "yyyy").replace("YY", "yy")
                .replace("MM", "MM").replace("DD", "dd");
        return DateTimeFormatter.ofPattern(javaFmt);
    }

    /** Classify parse error into CEEDAYS-style result */
    private static String classifyError(String msg) {
        if (msg == null) return "Date is invalid";
        String lower = msg.toLowerCase();
        if (lower.contains("month")) return "Invalid month  ";
        if (lower.contains("numeric") || lower.contains("number")) return "Nonnumeric data";
        if (lower.contains("could not be parsed")) return "Datevalue error";
        return "Date is invalid";
    }

    /** Convenience: returns severity code (0=valid, >0=invalid) */
    public static int getReturnCode(String result) {
        if (result == null || result.length() < 4) return 1;
        try { return Integer.parseInt(result.substring(0, 4)); }
        catch (NumberFormatException e) { return 1; }
    }
}
