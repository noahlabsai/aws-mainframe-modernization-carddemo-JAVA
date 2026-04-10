package com.cardemo.csd;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of CARDDEMO.CSD
 * CICS System Definition - defines files, programs, transactions, mapsets.
 * In Java/Spring this maps to configuration metadata.
 */
public final class CardDemoCSD {

    private CardDemoCSD() { }

    // VSAM file definitions → Spring Data table/entity mappings
    public static final Map<String, String> FILE_DEFINITIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("ACCTDAT",  "AccountRecord");
        m.put("CARDDAT",  "CardRecord");
        m.put("CARDAIX",  "CardXrefRecord");
        m.put("CUSTDAT",  "CustomerRecord");
        m.put("TRANSACT", "TransactionRecord");
        m.put("XREFDAT",  "CardXrefRecord");
        m.put("DALYTRAN", "DailyTransactionRecord");
        m.put("DISCGRP",  "DisGroupRecord");
        m.put("TCATBAL",  "TranCatBalRecord");
        m.put("TRNXDATA", "TransactionRecord");
        m.put("USRSEC",   "SecUserData");
        FILE_DEFINITIONS = Collections.unmodifiableMap(m);
    }

    // Program definitions → Java class mappings
    public static final Map<String, String> PROGRAM_DEFINITIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COSGN00C", "com.cardemo.cbl.COSGN00C");
        m.put("COMEN01C", "com.cardemo.cbl.COMEN01C");
        m.put("COADM01C", "com.cardemo.cbl.COADM01C");
        m.put("COACTUPC", "com.cardemo.cbl.COACTUPC");
        m.put("COACTVWC", "com.cardemo.cbl.COACTVWC");
        m.put("COBIL00C", "com.cardemo.cbl.COBIL00C");
        m.put("COCRDLIC", "com.cardemo.cbl.COCRDLIC");
        m.put("COCRDSLC", "com.cardemo.cbl.COCRDSLC");
        m.put("COCRDUPC", "com.cardemo.cbl.COCRDUPC");
        m.put("CORPT00C", "com.cardemo.cbl.CORPT00C");
        m.put("COTRN00C", "com.cardemo.cbl.COTRN00C");
        m.put("COTRN01C", "com.cardemo.cbl.COTRN01C");
        m.put("COTRN02C", "com.cardemo.cbl.COTRN02C");
        m.put("COUSR00C", "com.cardemo.cbl.COUSR00C");
        m.put("COUSR01C", "com.cardemo.cbl.COUSR01C");
        m.put("COUSR02C", "com.cardemo.cbl.COUSR02C");
        m.put("COUSR03C", "com.cardemo.cbl.COUSR03C");
        m.put("CSUTLDTC", "com.cardemo.cbl.CSUTLDTC");
        m.put("COBSWAIT", "com.cardemo.cbl.COBSWAIT");
        PROGRAM_DEFINITIONS = Collections.unmodifiableMap(m);
    }

    // Transaction definitions → REST endpoint mappings
    public static final Map<String, String> TRANSACTION_DEFINITIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("CDSG", "COSGN00C");  // Sign-on
        m.put("CDMN", "COMEN01C");  // Main menu
        m.put("CDAD", "COADM01C");  // Admin menu
        m.put("CDAU", "COACTUPC");  // Account update
        m.put("CDAV", "COACTVWC");  // Account view
        m.put("CDBI", "COBIL00C");  // Billing
        m.put("CDCL", "COCRDLIC");  // Card list
        m.put("CDCS", "COCRDSLC");  // Card select
        m.put("CDCU", "COCRDUPC");  // Card update
        m.put("CDRP", "CORPT00C");  // Reports
        m.put("CDTL", "COTRN00C");  // Transaction list
        m.put("CDTA", "COTRN01C");  // Transaction add
        m.put("CDTD", "COTRN02C");  // Transaction detail
        m.put("CDUL", "COUSR00C");  // User list
        m.put("CDUA", "COUSR01C");  // User add
        m.put("CDUU", "COUSR02C");  // User update
        m.put("CDUD", "COUSR03C");  // User delete
        TRANSACTION_DEFINITIONS = Collections.unmodifiableMap(m);
    }

    // Mapset definitions
    public static final Map<String, String> MAPSET_DEFINITIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COSGN00", "com.cardemo.bms.COSGN00");
        m.put("COMEN01", "com.cardemo.bms.COMEN01");
        m.put("COADM01", "com.cardemo.bms.COADM01");
        m.put("COACTUP", "com.cardemo.bms.COACTUP");
        m.put("COACTVW", "com.cardemo.bms.COACTVW");
        m.put("COBIL00", "com.cardemo.bms.COBIL00");
        m.put("COCRDLI", "com.cardemo.bms.COCRDLI");
        m.put("COCRDSL", "com.cardemo.bms.COCRDSL");
        m.put("COCRDUP", "com.cardemo.bms.COCRDUP");
        m.put("CORPT00", "com.cardemo.bms.CORPT00");
        m.put("COTRN00", "com.cardemo.bms.COTRN00");
        m.put("COTRN01", "com.cardemo.bms.COTRN01");
        m.put("COTRN02", "com.cardemo.bms.COTRN02");
        m.put("COUSR00", "com.cardemo.bms.COUSR00");
        m.put("COUSR01", "com.cardemo.bms.COUSR01");
        m.put("COUSR02", "com.cardemo.bms.COUSR02");
        m.put("COUSR03", "com.cardemo.bms.COUSR03");
        MAPSET_DEFINITIONS = Collections.unmodifiableMap(m);
    }
}
