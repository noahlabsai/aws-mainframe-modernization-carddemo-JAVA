package com.cardemo.cpy;

/**
 * Java translation of CSSETATY.cpy
 * Screen field attribute settings
 * Translates BMS attribute byte constants
 */
public final class CSSETATY {

    private CSSETATY() {}

    // Attribute byte constants (BMS equivalents)
    public static final int ATTR_UNPROT_NORM     = 0x00;  // Unprotected, normal
    public static final int ATTR_UNPROT_BRT      = 0x08;  // Unprotected, bright
    public static final int ATTR_UNPROT_DARK     = 0x0C;  // Unprotected, dark
    public static final int ATTR_UNPROT_MDT      = 0x01;  // Unprotected, MDT
    public static final int ATTR_PROT_NORM       = 0x20;  // Protected, normal
    public static final int ATTR_PROT_BRT        = 0x28;  // Protected, bright
    public static final int ATTR_PROT_DARK       = 0x2C;  // Protected, dark
    public static final int ATTR_NUM_UNPROT_NORM = 0x10;  // Numeric, unprotected, normal
    public static final int ATTR_NUM_UNPROT_BRT  = 0x18;  // Numeric, unprotected, bright
    public static final int ATTR_NUM_UNPROT_DARK = 0x1C;  // Numeric, unprotected, dark

    // Field attribute state enum for Java usage
    public enum FieldAttribute {
        UNPROT_NORM, UNPROT_BRT, UNPROT_DARK, UNPROT_MDT,
        PROT_NORM, PROT_BRT, PROT_DARK,
        NUM_UNPROT_NORM, NUM_UNPROT_BRT, NUM_UNPROT_DARK
    }

    /**
     * Set field to error state (bright, MDT).
     */
    public static FieldAttribute setError() {
        return FieldAttribute.UNPROT_BRT;
    }

    /**
     * Set field to normal state.
     */
    public static FieldAttribute setNormal() {
        return FieldAttribute.UNPROT_NORM;
    }

    /**
     * Set field to protected state.
     */
    public static FieldAttribute setProtected() {
        return FieldAttribute.PROT_NORM;
    }
}
