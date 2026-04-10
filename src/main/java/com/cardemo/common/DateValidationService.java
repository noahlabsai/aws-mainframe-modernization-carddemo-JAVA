package com.cardemo.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Java translation of CSUTLDTC.cbl - CALL TO CEEDAYS.
 * The COBOL program accepts a date string, a format mask, and returns
 * a validation result with severity code, message number, and result text.
 *
 * LINKAGE SECTION:
 *   LS-DATE        PIC X(10)
 *   LS-DATE-FORMAT PIC X(10)
 *   LS-RESULT      PIC X(80)
 *
 * This Java class mirrors that exact interface.
 */
public final class DateValidationService {

    private static final Logger log = LoggerFactory.getLogger(DateValidationService.class);

    private DateValidationService() {}

    /**
     * Validate a date string against a format mask.
     * Mirrors CSUTLDTC PROCEDURE DIVISION USING LS-DATE, LS-DATE-FORMAT, LS-RESULT.
     *
     * @param dateStr    the date string (e.g., "20230115" or "2023-01-15")
     * @param dateFormat the format mask (e.g., "YYYYMMDD" or "YYYY-MM-DD")
     * @return DateValidationResult with severity, message code, and result text
     */
    public static DateValidationResult validateDate(String dateStr, String dateFormat) {
        if (dateStr == null || dateStr.isBlank()) {
            return new DateValidationResult(4, 1, "INVALID",
                    dateStr, dateFormat, "Date is blank or null");
        }
        if (dateFormat == null || dateFormat.isBlank()) {
            return new DateValidationResult(4, 2, "INVALID",
                    dateStr, dateFormat, "Format is blank or null");
        }

        String javaPattern = convertCobolFormatToJava(dateFormat.trim());

        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern(javaPattern);
            LocalDate parsed = LocalDate.parse(dateStr.trim(), fmt);

            // CEEDAYS returns severity 0 on success
            return new DateValidationResult(0, 0, "VALID",
                    dateStr.trim(), dateFormat.trim(),
                    "Date is valid: " + parsed);
        } catch (DateTimeParseException e) {
            return new DateValidationResult(4, 3, "INVALID",
                    dateStr.trim(), dateFormat.trim(),
                    "Parse error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return new DateValidationResult(4, 4, "INVALID",
                    dateStr.trim(), dateFormat.trim(),
                    "Bad format: " + e.getMessage());
        }
    }

    /**
     * Convert COBOL date format mask to Java DateTimeFormatter pattern.
     * COBOL uses: YYYYMMDD, YYYY-MM-DD, MMDDYYYY, etc.
     */
    private static String convertCobolFormatToJava(String cobolFormat) {
        return cobolFormat
                .replace("YYYY", "yyyy")
                .replace("MM", "MM")
                .replace("DD", "dd");
    }

    /**
     * Mirrors the LS-RESULT structure from CSUTLDTC linkage section
     * and WS-DATE-VALIDATION-RESULT from CSUTLDWY.cpy.
     *
     * WS-SEVERITY       PIC X(04) / PIC 9(4)
     * WS-MSG-NO          PIC X(04) / PIC 9(4)
     * WS-RESULT          PIC X(15)
     * WS-DATE            PIC X(10)
     * WS-DATE-FMT        PIC X(10)
     */
    public record DateValidationResult(
            int severity,       // WS-SEVERITY-N: 0=OK, 4=error
            int messageNumber,  // WS-MSG-NO-N
            String result,      // WS-RESULT: "VALID" or "INVALID"
            String testDate,    // WS-DATE
            String maskUsed,    // WS-DATE-FMT
            String detail       // additional detail text
    ) {
        /**
         * Format as the COBOL 80-byte result string.
         */
        public String toCobolResultString() {
            return String.format("%-4d Mesg Code:%-4d %-15s TstDate:%-10s Mask used:%-10s",
                    severity, messageNumber, result, testDate, maskUsed);
        }
    }
}
