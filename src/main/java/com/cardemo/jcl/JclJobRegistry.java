package com.cardemo.jcl;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of all 37 JCL files in app/jcl/.
 * Maps each JCL job to its Java equivalent batch/service method.
 * JCL EXEC PGM= → Java class invocation
 * JCL DD statements → Spring datasource/file configurations
 */
public final class JclJobRegistry {

    private JclJobRegistry() { }

    /** All JCL jobs mapped to their Java handler classes */
    public static final Map<String, JobDefinition> JOBS;

    static {
        Map<String, JobDefinition> m = new LinkedHashMap<>();
        // VSAM file definition JCLs
        m.put("ACCTFILE",  new JobDefinition("ACCTFILE",  "Define Account VSAM KSDS", "DataFileInitializer"));
        m.put("CARDFILE",  new JobDefinition("CARDFILE",  "Define Card VSAM KSDS", "DataFileInitializer"));
        m.put("CUSTFILE",  new JobDefinition("CUSTFILE",  "Define Customer VSAM KSDS", "DataFileInitializer"));
        m.put("XREFFILE",  new JobDefinition("XREFFILE",  "Define Cross-Ref VSAM KSDS", "DataFileInitializer"));
        m.put("TRANFILE",  new JobDefinition("TRANFILE",  "Define Transaction VSAM KSDS", "DataFileInitializer"));
        m.put("DISCGRP",   new JobDefinition("DISCGRP",   "Define Discount Group VSAM", "DataFileInitializer"));
        m.put("TCATBALF",  new JobDefinition("TCATBALF",  "Define Tran Cat Balance VSAM", "DataFileInitializer"));
        m.put("TRANCATG",  new JobDefinition("TRANCATG",  "Define Transaction Category", "DataFileInitializer"));
        m.put("TRANTYPE",  new JobDefinition("TRANTYPE",  "Define Transaction Type", "DataFileInitializer"));
        m.put("REPTFILE",  new JobDefinition("REPTFILE",  "Define Report File", "DataFileInitializer"));
        m.put("ESDSRRDS",  new JobDefinition("ESDSRRDS",  "Define ESDS/RRDS files", "DataFileInitializer"));

        // Batch processing JCLs
        m.put("CBEXPORT",  new JobDefinition("CBEXPORT",  "Export batch", "ExportBatchProcessor"));
        m.put("CBIMPORT",  new JobDefinition("CBIMPORT",  "Import batch", "ImportBatchProcessor"));
        m.put("COMBTRAN",  new JobDefinition("COMBTRAN",  "Combine transactions", "TransactionBatchProcessor"));
        m.put("POSTTRAN",  new JobDefinition("POSTTRAN",  "Post transactions", "TransactionBatchProcessor"));
        m.put("INTCALC",   new JobDefinition("INTCALC",   "Interest calculation", "InterestCalcService"));
        m.put("CREASTMT",  new JobDefinition("CREASTMT",  "Create statements", "CBSTM03A"));
        m.put("TRANREPT",  new JobDefinition("TRANREPT",  "Transaction report", "ReportService"));
        m.put("PRTCATBL",  new JobDefinition("PRTCATBL",  "Print category balance", "ReportService"));
        m.put("TRANBKP",   new JobDefinition("TRANBKP",   "Transaction backup", "TransactionBatchProcessor"));
        m.put("DALYREJS",  new JobDefinition("DALYREJS",  "Daily rejects", "TransactionBatchProcessor"));
        m.put("TRANIDX",   new JobDefinition("TRANIDX",   "Transaction index build", "TransactionBatchProcessor"));

        // Utility JCLs
        m.put("CLOSEFIL",  new JobDefinition("CLOSEFIL",  "Close CICS files", "FileUtility"));
        m.put("OPENFIL",   new JobDefinition("OPENFIL",   "Open CICS files", "FileUtility"));
        m.put("DEFCUST",   new JobDefinition("DEFCUST",   "Define customer cluster", "DataFileInitializer"));
        m.put("DEFGDGB",   new JobDefinition("DEFGDGB",   "Define GDG base", "DataFileInitializer"));
        m.put("DEFGDGD",   new JobDefinition("DEFGDGD",   "Define GDG data", "DataFileInitializer"));
        m.put("DUSRSECJ",  new JobDefinition("DUSRSECJ",  "Define user security", "DataFileInitializer"));
        m.put("CBADMCDJ",  new JobDefinition("CBADMCDJ",  "Admin card job", "AccountBatchProcessor"));
        m.put("WAITSTEP",  new JobDefinition("WAITSTEP",  "Wait step", "COBSWAIT"));

        // Read/verify JCLs
        m.put("READACCT",  new JobDefinition("READACCT",  "Read account file", "AccountBatchProcessor"));
        m.put("READCARD",  new JobDefinition("READCARD",  "Read card file", "AccountBatchProcessor"));
        m.put("READCUST",  new JobDefinition("READCUST",  "Read customer file", "AccountBatchProcessor"));
        m.put("READXREF",  new JobDefinition("READXREF",  "Read xref file", "AccountBatchProcessor"));

        // FTP/utility JCLs
        m.put("FTPJCL",    new JobDefinition("FTPJCL",    "FTP transfer", "FileUtility"));
        m.put("TXT2PDF1",  new JobDefinition("TXT2PDF1",  "Text to PDF", "ReportService"));
        m.put("INTRDRJ1",  new JobDefinition("INTRDRJ1",  "Internal reader 1", "FileUtility"));
        m.put("INTRDRJ2",  new JobDefinition("INTRDRJ2",  "Internal reader 2", "FileUtility"));

        JOBS = Collections.unmodifiableMap(m);
    }

    public static class JobDefinition {
        private final String jobName;
        private final String description;
        private final String handlerClass;

        public JobDefinition(String jobName, String description, String handlerClass) {
            this.jobName = jobName;
            this.description = description;
            this.handlerClass = handlerClass;
        }

        public String getJobName() { return jobName; }
        public String getDescription() { return description; }
        public String getHandlerClass() { return handlerClass; }
    }
}
