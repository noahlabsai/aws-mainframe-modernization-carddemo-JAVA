package com.cardemo.app_transaction_type_db2.ctl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of 7 CTL files in app-transaction-type-db2/ctl/:
 *   DB2CREAT.ctl - DB2 CREATE/BIND control
 *   DB2FREE.ctl  - DB2 FREE PLAN control
 *   DB2LTCAT.ctl - DB2 load TRNTYCAT table control
 *   DB2LTTYP.ctl - DB2 load TRNTYPE table control
 *   DB2TEP41.ctl - DB2 DSNTEP41 utility control
 *   DB2TIAD1.ctl - DB2 DSNTIAD utility control
 *   REPROCT.ctl  - Report control (same as top-level)
 */
public final class TranTypeControl {
    private TranTypeControl() { }

    public static final Map<String, String> CTL_FILES;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("DB2CREAT", "DB2 CREATE/BIND - creates DB2 objects and binds plans");
        m.put("DB2FREE",  "DB2 FREE PLAN - frees existing DB2 plans before rebind");
        m.put("DB2LTCAT", "DB2 LOAD TRNTYCAT - loads transaction category table via DSNTIAUL");
        m.put("DB2LTTYP", "DB2 LOAD TRNTYPE - loads transaction type table via DSNTIAUL");
        m.put("DB2TEP41", "DB2 DSNTEP41 - executes SQL via DSNTEP41 utility");
        m.put("DB2TIAD1", "DB2 DSNTIAD - executes SQL via DSNTIAD utility");
        m.put("REPROCT",  "Report control - defines report generation parameters");
        CTL_FILES = Collections.unmodifiableMap(m);
    }
}
