package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of IMSFUNCS.cpy
 * IMS function codes and status codes
 */
public final class IMSFUNCS {
    private IMSFUNCS() { }

    // IMS DL/I function codes
    public static final String GU  = "GU ";  // Get Unique
    public static final String GN  = "GN ";  // Get Next
    public static final String GHU = "GHU";  // Get Hold Unique
    public static final String GHN = "GHN";  // Get Hold Next
    public static final String ISRT = "ISRT"; // Insert
    public static final String REPL = "REPL"; // Replace
    public static final String DLET = "DLET"; // Delete

    // IMS status codes
    public static final String STATUS_OK = "  ";
    public static final String STATUS_NOT_FOUND = "GE";
    public static final String STATUS_END_OF_DB = "GB";
    public static final String STATUS_DUPLICATE = "II";
}
