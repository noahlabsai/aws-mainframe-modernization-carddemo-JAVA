package com.cardemo.app_authorization_ims_db2_mq.csd;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of CRDDEMO2.csd
 * CICS System Definition for auth module - mapsets, programs, transactions, DB2 entries
 */
public final class AuthCSD {
    private AuthCSD() { }

    // DEFINE MAPSET entries
    public static final Map<String, String> MAPSETS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COPAU00", "Credit Card Authorization Summary Map");
        m.put("COPAU01", "Credit Card Authorization Details Map");
        MAPSETS = Collections.unmodifiableMap(m);
    }

    // DEFINE PROGRAM entries (program -> transid)
    public static final Map<String, String> PROGRAMS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COPAUA0C", "CP00");  // Payment Auth Add, LANGUAGE(COBOL)
        m.put("COPAUS0C", "CPVS");  // Payment Auth Search
        m.put("COPAUS1C", "CPVD");  // Payment Auth Detail
        m.put("COPAUS2C", "CPVD");  // Payment Auth Update
        PROGRAMS = Collections.unmodifiableMap(m);
    }

    // DEFINE TRANSACTION entries (transid -> program)
    public static final Map<String, String> TRANSACTIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("CPVD", "COPAUS1C");
        m.put("CPVS", "COPAUS0C");
        m.put("CP00", "COPAUA0C");
        TRANSACTIONS = Collections.unmodifiableMap(m);
    }

    // DEFINE DB2ENTRY
    public static final String DB2_ENTRY_NAME = "AWS01PLN";
    public static final String DB2_PLAN = "AWS01PLN";

    // DEFINE DB2TRAN
    public static final String DB2_TRAN_NAME = "CPVDTRAN";
    public static final String DB2_TRAN_ENTRY = "AWS01PLN";
    public static final String DB2_TRAN_TRANSID = "CPVD";
}
