package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java 1:1 translation of CSDB2RPY.cpy (89 lines).
 * DB2 reply area copybook — SQLCA and response fields.
 */
public class CSDB2RPY {
    private int sqlCode = 0;
    private String sqlState = "00000";
    private String sqlErrMsg = "";
    private int sqlErrml = 0;
    private String sqlErrmc = "";
    private long[] sqlErrd = new long[6];
    private String[] sqlWarn = new String[11];

    public int getSqlCode() { return sqlCode; }
    public void setSqlCode(int v) { this.sqlCode = v; }
    public String getSqlState() { return sqlState; }
    public void setSqlState(String v) { this.sqlState = v; }
    public String getSqlErrMsg() { return sqlErrMsg; }
    public void setSqlErrMsg(String v) { this.sqlErrMsg = v; }
    public long getSqlErrd(int idx) { return sqlErrd[idx]; }
    public void setSqlErrd(int idx, long v) { sqlErrd[idx] = v; }
    public boolean isSuccess() { return sqlCode == 0; }
    public boolean isNotFound() { return sqlCode == 100; }
    public boolean isDuplicate() { return sqlCode == -803; }

    public void initialize() {
        sqlCode = 0; sqlState = "00000"; sqlErrMsg = "";
        sqlErrml = 0; sqlErrmc = "";
        for (int i = 0; i < 6; i++) sqlErrd[i] = 0;
        for (int i = 0; i < 11; i++) sqlWarn[i] = " ";
    }
}
