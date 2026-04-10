package com.cardemo.app_transaction_type_db2.jcl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of transaction type DB2 module JCL files
 */
public final class TranTypeJclRegistry {
    private TranTypeJclRegistry() { }

    public static final Map<String, String> JOBS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("CREADB21", "Create DB2 objects - DDL, BIND, GRANT for TRNTYPE/TRNTYCAT");
        m.put("MNTTRDB2", "Maintain transaction type DB2 tables (COBTUPDT batch program)");
        m.put("TRANEXTR", "Extract transaction data from DB2 to flat file");
        JOBS = Collections.unmodifiableMap(m);
    }
}
