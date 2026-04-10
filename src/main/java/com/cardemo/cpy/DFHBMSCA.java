package com.cardemo.cpy;

/**
 * Java translation of DFHBMSCA — CICS BMS Screen Attribute constants.
 * Original: EXEC CICS DFHBMSCA copybook.
 * Used for field color, protection, intensity attributes on BMS maps.
 */
public final class DFHBMSCA {
    private DFHBMSCA() {}

    // Field attributes (hex values matching COBOL DFHBMSCA)
    public static final byte DFHBMPEM = (byte) 0x00; // Default
    public static final byte DFHBMPRO = (byte) 0xF0; // Protected
    public static final byte DFHBMASK = (byte) 0xF0; // Autoskip (protected + skip)
    public static final byte DFHBMUNP = (byte) 0x40; // Unprotected
    public static final byte DFHBMUNN = (byte) 0x50; // Unprotected numeric
    public static final byte DFHBMBRY = (byte) 0xF8; // Bright (high intensity)
    public static final byte DFHBMDAR = (byte) 0x4C; // Dark (non-display)
    public static final byte DFHBMFSE = (byte) 0xC1; // Field set (MDT on)

    // Color constants
    public static final String DFHDFLT  = "DEFAULT";
    public static final String DFHBLUE  = "BLUE";
    public static final String DFHRED   = "RED";
    public static final String DFHPINK  = "PINK";
    public static final String DFHGREEN = "GREEN";
    public static final String DFHTURQ  = "TURQUOISE";
    public static final String DFHYELLO = "YELLOW";
    public static final String DFHWHITE = "WHITE";

    // Highlight constants
    public static final String DFHOFF   = "OFF";
    public static final String DFHBLINK = "BLINK";
    public static final String DFHREVRS = "REVERSE";
    public static final String DFHUNDLN = "UNDERLINE";
}
