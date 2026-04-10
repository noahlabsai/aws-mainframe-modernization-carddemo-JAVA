package com.cardemo.proc;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of TRANREPT.prc
 * JCL procedure for transaction reporting - multi-step:
 *   STEP1: SORT transactions by date/account
 *   STEP2: CBTRN01C - generate daily transaction report
 *   STEP3: CBTRN02C - generate transaction category summary
 *   STEP4: CBTRN03C - generate transaction detail report
 *   STEP5: SORT output for final report
 *
 * Source: app/proc/TRANREPT.prc
 */
public final class TransactionReportProc {
    private TransactionReportProc() { }

    public static final String PROC_NAME = "TRANREPT";

    // Steps in the procedure
    public static final Map<String, String> STEPS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("SORT1",   "SORT - Sort transactions by date and account");
        m.put("CBTRN01", "CBTRN01C - Generate daily transaction report");
        m.put("CBTRN02", "CBTRN02C - Generate transaction category summary");
        m.put("CBTRN03", "CBTRN03C - Generate transaction detail report");
        m.put("SORT2",   "SORT - Sort output for final report formatting");
        STEPS = Collections.unmodifiableMap(m);
    }

    // DD names used in the procedure
    public static final String DD_TRANFILE = "TRANFILE";   // Input transaction file
    public static final String DD_XREFFILE = "XREFFILE";   // Card cross-reference file
    public static final String DD_ACCTFILE = "ACCTFILE";   // Account file
    public static final String DD_CUSTFILE = "CUSTFILE";    // Customer file
    public static final String DD_CARDFILE = "CARDFILE";    // Card file
    public static final String DD_DALYREJS = "DALYREJS";   // Daily rejects file
    public static final String DD_REPTFILE = "REPTFILE";   // Report output file
    public static final String DD_TCATBALF = "TCATBALF";   // Transaction category balance file
}
