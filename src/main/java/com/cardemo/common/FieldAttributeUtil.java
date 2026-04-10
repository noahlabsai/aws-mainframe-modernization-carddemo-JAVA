package com.cardemo.common;

/**
 * Java translation of CSSETATY.cpy - Set field attributes for screen validation.
 *
 * COBOL logic:
 *   IF (FLG-(TESTVAR1)-NOT-OK OR FLG-(TESTVAR1)-BLANK)
 *   AND CDEMO-PGM-REENTER
 *       MOVE DFHRED TO (SCRNVAR2)C OF (MAPNAME3)O
 *       IF FLG-(TESTVAR1)-BLANK
 *           MOVE '*' TO (SCRNVAR2)O OF (MAPNAME3)O
 *       END-IF
 *   END-IF
 *
 * In Java REST context, this translates to field-level validation
 * error markers returned in API responses.
 */
public final class FieldAttributeUtil {

    private FieldAttributeUtil() {}

    /** DFHRED equivalent — field is in error */
    public static final String ATTR_ERROR = "ERROR";
    /** DFHGREEN equivalent — field is valid */
    public static final String ATTR_NORMAL = "NORMAL";
    /** Blank marker — COBOL '*' for blank required fields */
    public static final String BLANK_MARKER = "*";

    /**
     * Determine field display attribute based on validation flags.
     * Mirrors the CSSETATY.cpy inline COPY REPLACING logic.
     *
     * @param isNotOk    true if FLG-xxx-NOT-OK
     * @param isBlank    true if FLG-xxx-BLANK
     * @param isReenter  true if CDEMO-PGM-REENTER (user re-entering screen)
     * @return FieldAttribute with color and display value override
     */
    public static FieldAttribute resolveAttribute(boolean isNotOk,
                                                    boolean isBlank,
                                                    boolean isReenter) {
        if ((isNotOk || isBlank) && isReenter) {
            String displayOverride = isBlank ? BLANK_MARKER : null;
            return new FieldAttribute(ATTR_ERROR, displayOverride);
        }
        return new FieldAttribute(ATTR_NORMAL, null);
    }

    /**
     * Mirrors the screen field attribute result.
     * color: "ERROR" (DFHRED) or "NORMAL" (DFHGREEN)
     * displayOverride: "*" if blank field, null otherwise
     */
    public record FieldAttribute(String color, String displayOverride) {
        public boolean isError() {
            return ATTR_ERROR.equals(color);
        }
    }
}
