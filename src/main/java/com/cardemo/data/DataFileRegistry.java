package com.cardemo.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of app/data/ directory.
 * Maps all ASCII and EBCDIC data files used for initial load.
 * In COBOL these are flat files; in Java they are loaded via Spring Batch
 * or DataFileInitializer into the database.
 */
public final class DataFileRegistry {
    private DataFileRegistry() {}

    /* ASCII data files (app/data/ASCII/) */
    public static final String ACCTDATA_ASCII   = "data/ASCII/acctdata.txt";
    public static final String CARDDATA_ASCII   = "data/ASCII/carddata.txt";
    public static final String CARDXREF_ASCII   = "data/ASCII/cardxref.txt";
    public static final String CUSTDATA_ASCII   = "data/ASCII/custdata.txt";
    public static final String DALYTRAN_ASCII   = "data/ASCII/dailytran.txt";
    public static final String DISCGRP_ASCII    = "data/ASCII/discgrp.txt";
    public static final String TCATBAL_ASCII    = "data/ASCII/tcatbalf.txt";
    public static final String TRANCATG_ASCII   = "data/ASCII/trancatg.txt";
    public static final String TRANTYPE_ASCII   = "data/ASCII/trantype.txt";
    public static final String TRANSACT_ASCII   = "data/ASCII/transact.txt";
    public static final String USRSEC_ASCII     = "data/ASCII/usrsec.txt";

    /* EBCDIC data files (app/data/EBCDIC/) */
    public static final String ACCTDATA_EBCDIC  = "data/EBCDIC/ACCTDATA.EBCDIC.txt";
    public static final String CARDDATA_EBCDIC  = "data/EBCDIC/CARDDATA.EBCDIC.txt";
    public static final String CARDXREF_EBCDIC  = "data/EBCDIC/CARDXREF.EBCDIC.txt";
    public static final String CUSTDATA_EBCDIC  = "data/EBCDIC/CUSTDATA.EBCDIC.txt";
    public static final String DALYTRAN_EBCDIC  = "data/EBCDIC/DALYTRAN.EBCDIC.txt";
    public static final String DISCGRP_EBCDIC   = "data/EBCDIC/DISCGRP.EBCDIC.txt";
    public static final String TCATBAL_EBCDIC   = "data/EBCDIC/TCATBALF.EBCDIC.txt";
    public static final String TRANCATG_EBCDIC  = "data/EBCDIC/TRANCATG.EBCDIC.txt";
    public static final String TRANTYPE_EBCDIC  = "data/EBCDIC/TRANTYPE.EBCDIC.txt";
    public static final String TRANSACT_EBCDIC  = "data/EBCDIC/TRANSACT.EBCDIC.txt";
    public static final String USRSEC_EBCDIC    = "data/EBCDIC/USRSEC.EBCDIC.txt";

    /** Returns all ASCII file paths keyed by dataset name. */
    public static Map<String, String> getAsciiFiles() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("ACCTDATA", ACCTDATA_ASCII);
        m.put("CARDDATA", CARDDATA_ASCII);
        m.put("CARDXREF", CARDXREF_ASCII);
        m.put("CUSTDATA", CUSTDATA_ASCII);
        m.put("DALYTRAN", DALYTRAN_ASCII);
        m.put("DISCGRP",  DISCGRP_ASCII);
        m.put("TCATBAL",  TCATBAL_ASCII);
        m.put("TRANCATG", TRANCATG_ASCII);
        m.put("TRANTYPE", TRANTYPE_ASCII);
        m.put("TRANSACT", TRANSACT_ASCII);
        m.put("USRSEC",   USRSEC_ASCII);
        return Collections.unmodifiableMap(m);
    }

    /** Returns all EBCDIC file paths keyed by dataset name. */
    public static Map<String, String> getEbcdicFiles() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("ACCTDATA", ACCTDATA_EBCDIC);
        m.put("CARDDATA", CARDDATA_EBCDIC);
        m.put("CARDXREF", CARDXREF_EBCDIC);
        m.put("CUSTDATA", CUSTDATA_EBCDIC);
        m.put("DALYTRAN", DALYTRAN_EBCDIC);
        m.put("DISCGRP",  DISCGRP_EBCDIC);
        m.put("TCATBAL",  TCATBAL_EBCDIC);
        m.put("TRANCATG", TRANCATG_EBCDIC);
        m.put("TRANTYPE", TRANTYPE_EBCDIC);
        m.put("TRANSACT", TRANSACT_EBCDIC);
        m.put("USRSEC",   USRSEC_EBCDIC);
        return Collections.unmodifiableMap(m);
    }
}
