package com.cardemo.common;

/**
 * Custom exception replacing COBOL ABEND handling.
 * Carries the same structured data as CSMSG02Y.cpy ABEND-DATA.
 */
public class CardDemoException extends RuntimeException {

    private final AbendData abendData;

    public CardDemoException(String code, String culprit, String reason) {
        super(String.format("ABEND[%s] Program[%s]: %s", code, culprit, reason));
        this.abendData = new AbendData(code, culprit, reason, getMessage());
    }

    public CardDemoException(String message, Throwable cause) {
        super(message, cause);
        this.abendData = new AbendData("9999", "UNKNOWN", message, message);
    }

    public AbendData getAbendData() { return abendData; }
}
