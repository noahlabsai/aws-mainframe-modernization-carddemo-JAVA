package com.cardemo.app_authorization_ims_db2_mq.ims;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Java translation of all 8 IMS files in app-authorization-ims-db2-mq/ims/:
 *   DBD: DBPAUTP0.dbd, DBPAUTX0.dbd, PADFLDBD.DBD, PASFLDBD.DBD
 *   PSB: DLIGSAMP.PSB, PAUTBUNL.PSB, PSBPAUTB.psb, PSBPAUTL.psb
 */
public final class AuthImsConfig {
    private AuthImsConfig() { }

    // ---------------------------------------------------------------
    // DBD (Database Description) definitions - 4 files
    // ---------------------------------------------------------------
    public static final Map<String, String> DBD_DEFINITIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        // DBPAUTP0.dbd - HIDAM/VSAM, root=PAUTSUM0(100B), child=PAUTDTL1(200B)
        m.put("DBPAUTP0", "Pending Auth Primary DB (HIDAM/VSAM) - segments: PAUTSUM0(root), PAUTDTL1(child)");
        // DBPAUTX0.dbd - INDEX/VSAM, segment=PAUTINDX(6B), indexes DBPAUTP0.ACCNTID
        m.put("DBPAUTX0", "Pending Auth Index DB (INDEX/VSAM) - segment: PAUTINDX, indexes ACCNTID");
        // PADFLDBD.DBD - GSAM/BSAM, DD1=PADFILIP/DD2=PADFILOP, RECORD=200, RECFM=F
        m.put("PADFLDBD", "Pending Auth Detail Flat File (GSAM/BSAM) - record length 200");
        // PASFLDBD.DBD - GSAM/BSAM, DD1=PASFILIP/DD2=PASFILOP, RECORD=100, RECFM=F
        m.put("PASFLDBD", "Pending Auth Summary Flat File (GSAM/BSAM) - record length 100");
        DBD_DEFINITIONS = Collections.unmodifiableMap(m);
    }

    // ---------------------------------------------------------------
    // PSB (Program Specification Block) definitions - 4 files
    // ---------------------------------------------------------------
    public static final Map<String, String> PSB_DEFINITIONS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        // DLIGSAMP.PSB - PCB(DBPAUTP0,GOTP), SENSEG(PAUTSUM0,PAUTDTL1), GSAM(PASFLDBD,PADFLDBD)
        m.put("DLIGSAMP", "DL/I Sample PSB - DBPAUTP0(GOTP) + GSAM(PASFLDBD/LS, PADFLDBD/LS)");
        // PAUTBUNL.PSB - PCB(DBPAUTP0,GOTP), SENSEG(PAUTSUM0,PAUTDTL1)
        m.put("PAUTBUNL", "Pending Auth Batch Unload PSB - DBPAUTP0(GOTP)");
        // PSBPAUTB.psb - PCB(DBPAUTP0,AP), SENSEG(PAUTSUM0,PAUTDTL1), CMPAT=YES
        m.put("PSBPAUTB", "Pending Auth Batch PSB - DBPAUTP0(AP) COBOL CMPAT=YES");
        // PSBPAUTL.psb - PCB(DBPAUTP0,L), SENSEG(PAUTSUM0,PAUTDTL1), LANG=ASSEM
        m.put("PSBPAUTL", "Pending Auth Load PSB - DBPAUTP0(L) LANG=ASSEM");
        PSB_DEFINITIONS = Collections.unmodifiableMap(m);
    }

    // IMS segment definitions (from DBD)
    public static final String SEG_PAUTSUM0 = "PAUTSUM0"; // Root - Pending Auth Summary, 100 bytes
    public static final String SEG_PAUTDTL1 = "PAUTDTL1"; // Child - Pending Auth Details, 200 bytes
    public static final String SEG_PAUTINDX = "PAUTINDX"; // Index segment, 6 bytes
    public static final String FLD_ACCNTID = "ACCNTID";   // Key field, packed decimal, 6 bytes
    public static final String FLD_PAUT9CTS = "PAUT9CTS"; // Detail key, char, 8 bytes
}
