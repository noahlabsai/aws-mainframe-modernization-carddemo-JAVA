package com.cardemo.app_vsam_mq.csd;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of CRDDEMOM.csd
 * CICS System Definition for VSAM-MQ module
 * Source: app-vsam-mq/csd/CRDDEMOM.csd
 */
public final class VsamMqCSD {
    private VsamMqCSD() { }

    // DEFINE PROGRAM entries
    public static final Map<String, String> PROGRAMS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("COACCT01", "Account Processing with MQ, LANGUAGE(COBOL)");
        m.put("CODATE01", "Date Processing with MQ, LANGUAGE(COBOL)");
        PROGRAMS = Collections.unmodifiableMap(m);
    }

    // DEFINE TDQUEUE entries (MQ transient data queues)
    public static final Map<String, String> TD_QUEUES;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("CSSL", "CICS System Log - error logging queue");
        TD_QUEUES = Collections.unmodifiableMap(m);
    }
}
