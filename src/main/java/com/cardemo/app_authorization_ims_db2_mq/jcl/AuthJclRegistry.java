package com.cardemo.app_authorization_ims_db2_mq.jcl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of 5 JCL files in app-authorization-ims-db2-mq/jcl/:
 *   CBPAUP0J.jcl, DBPAUTP0.jcl, LOADPADB.JCL, UNLDGSAM.JCL, UNLDPADB.JCL
 */
public final class AuthJclRegistry {
    private AuthJclRegistry() { }

    public static final Map<String, String> JOBS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("CBPAUP0J", "Batch program CBPAUP0C - process pending auth requests from MQ");
        m.put("DBPAUTP0", "DBDGEN/PSBGEN - assemble IMS DBD for DBPAUTP0 database");
        m.put("LOADPADB", "Load pending auth IMS database from flat file");
        m.put("UNLDGSAM", "Unload GSAM database to flat file (DBUNLDGS program)");
        m.put("UNLDPADB", "Unload pending auth IMS database (PAUDBUNL program)");
        JOBS = Collections.unmodifiableMap(m);
    }
}
