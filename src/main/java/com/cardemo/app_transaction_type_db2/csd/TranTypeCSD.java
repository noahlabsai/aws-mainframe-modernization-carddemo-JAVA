package com.cardemo.app_transaction_type_db2.csd;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of CRDDEMOD.csd
 * CICS System Definition for transaction type DB2 module
 * Source: app-transaction-type-db2/csd/CRDDEMOD.csd
 */
public final class TranTypeCSD {
    private TranTypeCSD() { }

    // DEFINE MAPSET entries
    public static final Map<String, String> MAPSETS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COTRTLI", "Transaction Type List Map");
        m.put("COTRTUP", "Transaction Type Update Map");
        MAPSETS = Collections.unmodifiableMap(m);
    }

    // DEFINE PROGRAM entries
    public static final Map<String, String> PROGRAMS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COTRTLIC", "Transaction Type List, LANGUAGE(COBOL)");
        m.put("COTRTUPC", "Transaction Type Update, LANGUAGE(COBOL)");
        m.put("COBTUPDT", "Transaction Type Batch Update, LANGUAGE(COBOL)");
        PROGRAMS = Collections.unmodifiableMap(m);
    }

    // DEFINE TRANSACTION entries
    public static final Map<String, String> TRANSACTIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("CTTL", "COTRTLIC");
        m.put("CTTU", "COTRTUPC");
        TRANSACTIONS = Collections.unmodifiableMap(m);
    }

    // DEFINE DB2ENTRY
    public static final String DB2_ENTRY_NAME = "AWS01PLN";
    public static final String DB2_PLAN = "AWS01PLN";
}
