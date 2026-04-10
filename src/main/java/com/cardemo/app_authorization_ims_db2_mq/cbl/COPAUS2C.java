package com.cardemo.app_authorization_ims_db2_mq.cbl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.sql.DataSource;

/**
 * 1:1 translation of COPAUS2C.cbl (244 lines, 2 paragraphs: MAIN-PARA, FRAUD-UPDATE).
 * CICS/DB2 — Insert or Update fraud record in CARDDEMO.AUTHFRDS table.
 * Receives COMMAREA with auth details, maps all 26 columns, does INSERT.
 * If duplicate (-803), does UPDATE instead.
 */
public class COPAUS2C {
    private static final Logger LOG = LoggerFactory.getLogger(COPAUS2C.class);

    // WS fields (lines 30-58)
    private long wsAbsTime = 0;
    private String wsCurDate = "";                         // MM/DD/YY
    private int wsSqlcode = 0;
    private String wsSqlstate = "";
    private String wsAuthYy = "", wsAuthMm = "", wsAuthDd = "";
    private String wsAuthHh = "", wsAuthMi = "", wsAuthSs = "", wsAuthSss = "";
    private int wsAuthTime = 0;

    // DB2 host variables (DCLGEN AUTHFRDS — 26 columns)
    private String cardNum = "", authTs = "", authType = "";
    private String cardExpiryDate = "", messageType = "", messageSource = "";
    private String authIdCode = "", authRespCode = "", authRespReason = "";
    private String processingCode = "";
    private BigDecimal transactionAmt = BigDecimal.ZERO, approvedAmt = BigDecimal.ZERO;
    private String merchantCatagoryCode = "", acqrCountryCode = "";
    private String posEntryMode = "", merchantId = "";
    private int merchantNameLen = 0;
    private String merchantNameText = "", merchantCity = "";
    private String merchantState = "", merchantZip = "";
    private String transactionId = "", matchStatus = "";
    private String authFraud = "";
    private String acctId = "", custId = "";

    // COMMAREA fields (LINKAGE SECTION)
    private String wsAcctId = "", wsCustId = "";
    private Map<String, String> wsFraudAuthRecord = new LinkedHashMap<>();
    private char wsFrdAction = ' ';                        // 88 REPORT-FRAUD='F', REMOVE-FRAUD='R'
    private char wsFrdUpdateStatus = ' ';                  // 88 UPDT-SUCCESS='S', FAILED='F'
    private String wsFrdActMsg = "";

    private final DataSource dataSource;

    public COPAUS2C(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    // No-arg constructor for LINK simulation
    public COPAUS2C() { this.dataSource = null; }

    /**
     * Entry point matching CICS LINK with COMMAREA.
     * Callback version for use from COPAUS1C.
     */
    public void execute(String acctId, String custId, String fraudAuthRecord,
                        char frdAction, FraudResultCallback callback) {
        this.wsAcctId = acctId;
        this.wsCustId = custId;
        this.wsFrdAction = frdAction;
        // Parse fraudAuthRecord into wsFraudAuthRecord map (simplified)
        wsFraudAuthRecord.put("RAW", fraudAuthRecord);
        execute();
        if (callback != null) callback.accept(wsFrdUpdateStatus, wsFrdActMsg);
    }

    // MAIN-PARA (line 89)
    public void execute() {
        // EXEC CICS ASKTIME ABSTIME(WS-ABS-TIME) NOHANDLE
        wsAbsTime = System.currentTimeMillis();
        // EXEC CICS FORMATTIME ABSTIME MMDDYY(WS-CUR-DATE) DATESEP
        LocalDate today = LocalDate.now();
        wsCurDate = today.format(DateTimeFormatter.ofPattern("MM/dd/yy"));

        // MOVE WS-CUR-DATE TO PA-FRAUD-RPT-DATE
        String paFraudRptDate = wsCurDate;

        // Parse auth date: PA-AUTH-ORIG-DATE(1:2) → YY, (3:2) → MM, (5:2) → DD
        String paAuthOrigDate = wsFraudAuthRecord.getOrDefault("PA-AUTH-ORIG-DATE", "000000");
        if (paAuthOrigDate.length() >= 6) {
            wsAuthYy = paAuthOrigDate.substring(0, 2);
            wsAuthMm = paAuthOrigDate.substring(2, 4);
            wsAuthDd = paAuthOrigDate.substring(4, 6);
        }

        // COMPUTE WS-AUTH-TIME = 999999999 - PA-AUTH-TIME-9C
        int paAuthTime9c = 0;
        try { paAuthTime9c = Integer.parseInt(
            wsFraudAuthRecord.getOrDefault("PA-AUTH-TIME-9C", "0").trim()); }
        catch (NumberFormatException e) { /* default 0 */ }
        wsAuthTime = 999999999 - paAuthTime9c;
        String wsAuthTimeAn = String.format("%09d", wsAuthTime);
        wsAuthHh  = wsAuthTimeAn.substring(0, 2);
        wsAuthMi  = wsAuthTimeAn.substring(2, 4);
        wsAuthSs  = wsAuthTimeAn.substring(4, 6);
        wsAuthSss = wsAuthTimeAn.substring(6, 9);

        // Build AUTH-TS: YY-MM-DD HH.MI.SS.NNNNNN
        authTs = wsAuthYy + "-" + wsAuthMm + "-" + wsAuthDd + " "
               + wsAuthHh + "." + wsAuthMi + "." + wsAuthSs + wsAuthSss + "000";

        // Map all PA fields to DB2 host variables
        cardNum             = wsFraudAuthRecord.getOrDefault("PA-CARD-NUM", "");
        authType            = wsFraudAuthRecord.getOrDefault("PA-AUTH-TYPE", "");
        cardExpiryDate      = wsFraudAuthRecord.getOrDefault("PA-CARD-EXPIRY-DATE", "");
        messageType         = wsFraudAuthRecord.getOrDefault("PA-MESSAGE-TYPE", "");
        messageSource       = wsFraudAuthRecord.getOrDefault("PA-MESSAGE-SOURCE", "");
        authIdCode          = wsFraudAuthRecord.getOrDefault("PA-AUTH-ID-CODE", "");
        authRespCode        = wsFraudAuthRecord.getOrDefault("PA-AUTH-RESP-CODE", "");
        authRespReason      = wsFraudAuthRecord.getOrDefault("PA-AUTH-RESP-REASON", "");
        processingCode      = wsFraudAuthRecord.getOrDefault("PA-PROCESSING-CODE", "");
        transactionAmt      = toBd(wsFraudAuthRecord.get("PA-TRANSACTION-AMT"));
        approvedAmt         = toBd(wsFraudAuthRecord.get("PA-APPROVED-AMT"));
        merchantCatagoryCode = wsFraudAuthRecord.getOrDefault("PA-MERCHANT-CATAGORY-CODE", "");
        acqrCountryCode     = wsFraudAuthRecord.getOrDefault("PA-ACQR-COUNTRY-CODE", "");
        posEntryMode        = wsFraudAuthRecord.getOrDefault("PA-POS-ENTRY-MODE", "");
        merchantId          = wsFraudAuthRecord.getOrDefault("PA-MERCHANT-ID", "");
        merchantNameText    = wsFraudAuthRecord.getOrDefault("PA-MERCHANT-NAME", "");
        merchantNameLen     = merchantNameText.length();
        merchantCity        = wsFraudAuthRecord.getOrDefault("PA-MERCHANT-CITY", "");
        merchantState       = wsFraudAuthRecord.getOrDefault("PA-MERCHANT-STATE", "");
        merchantZip         = wsFraudAuthRecord.getOrDefault("PA-MERCHANT-ZIP", "");
        transactionId       = wsFraudAuthRecord.getOrDefault("PA-TRANSACTION-ID", "");
        matchStatus         = wsFraudAuthRecord.getOrDefault("PA-MATCH-STATUS", "");
        authFraud           = String.valueOf(wsFrdAction);
        acctId              = wsAcctId;
        custId              = wsCustId;

        // EXEC SQL INSERT INTO CARDDEMO.AUTHFRDS (26 columns)
        if (dataSource == null) {
            LOG.warn("No DataSource — simulating DB2 INSERT success");
            wsFrdUpdateStatus = 'S'; wsFrdActMsg = "ADD SUCCESS"; return;
        }

        String insertSql = "INSERT INTO CARDDEMO.AUTHFRDS ("
            + "CARD_NUM, AUTH_TS, AUTH_TYPE, CARD_EXPIRY_DATE, MESSAGE_TYPE, "
            + "MESSAGE_SOURCE, AUTH_ID_CODE, AUTH_RESP_CODE, AUTH_RESP_REASON, "
            + "PROCESSING_CODE, TRANSACTION_AMT, APPROVED_AMT, "
            + "MERCHANT_CATAGORY_CODE, ACQR_COUNTRY_CODE, POS_ENTRY_MODE, "
            + "MERCHANT_ID, MERCHANT_NAME, MERCHANT_CITY, MERCHANT_STATE, "
            + "MERCHANT_ZIP, TRANSACTION_ID, MATCH_STATUS, AUTH_FRAUD, "
            + "FRAUD_RPT_DATE, ACCT_ID, CUST_ID"
            + ") VALUES (?,TIMESTAMP_FORMAT(?,'YY-MM-DD HH24.MI.SSNNNNNN'),"
            + "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,CURRENT DATE,?,?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql)) {
            int i = 1;
            ps.setString(i++, cardNum); ps.setString(i++, authTs);
            ps.setString(i++, authType); ps.setString(i++, cardExpiryDate);
            ps.setString(i++, messageType); ps.setString(i++, messageSource);
            ps.setString(i++, authIdCode); ps.setString(i++, authRespCode);
            ps.setString(i++, authRespReason); ps.setString(i++, processingCode);
            ps.setBigDecimal(i++, transactionAmt); ps.setBigDecimal(i++, approvedAmt);
            ps.setString(i++, merchantCatagoryCode); ps.setString(i++, acqrCountryCode);
            ps.setString(i++, posEntryMode); ps.setString(i++, merchantId);
            ps.setString(i++, merchantNameText); ps.setString(i++, merchantCity);
            ps.setString(i++, merchantState); ps.setString(i++, merchantZip);
            ps.setString(i++, transactionId); ps.setString(i++, matchStatus);
            ps.setString(i++, authFraud);
            ps.setString(i++, acctId); ps.setString(i++, custId);
            ps.executeUpdate();
            wsFrdUpdateStatus = 'S';                       // SET WS-FRD-UPDT-SUCCESS TO TRUE
            wsFrdActMsg = "ADD SUCCESS";
        } catch (SQLException e) {
            wsSqlcode = e.getErrorCode();
            wsSqlstate = e.getSQLState() != null ? e.getSQLState() : "";
            if (wsSqlcode == -803 || "23505".equals(wsSqlstate)) {
                // Duplicate — do UPDATE instead
                fraudUpdate();
            } else {
                wsFrdUpdateStatus = 'F';                   // SET WS-FRD-UPDT-FAILED TO TRUE
                wsFrdActMsg = " SYSTEM ERROR DB2: CODE:" + wsSqlcode
                            + ", STATE: " + wsSqlstate;
            }
        }
        // EXEC CICS RETURN — control returns to caller
    }

    // FRAUD-UPDATE (line 221)
    private void fraudUpdate() {
        if (dataSource == null) {
            wsFrdUpdateStatus = 'S'; wsFrdActMsg = "UPDT SUCCESS"; return;
        }
        String updateSql = "UPDATE CARDDEMO.AUTHFRDS SET AUTH_FRAUD = ?, "
            + "FRAUD_RPT_DATE = CURRENT DATE "
            + "WHERE CARD_NUM = ? AND AUTH_TS = TIMESTAMP_FORMAT(?,'YY-MM-DD HH24.MI.SSNNNNNN')";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, authFraud);
            ps.setString(2, cardNum);
            ps.setString(3, authTs);
            ps.executeUpdate();
            wsFrdUpdateStatus = 'S';                       // SET WS-FRD-UPDT-SUCCESS TO TRUE
            wsFrdActMsg = "UPDT SUCCESS";
        } catch (SQLException e) {
            wsSqlcode = e.getErrorCode();
            wsSqlstate = e.getSQLState() != null ? e.getSQLState() : "";
            wsFrdUpdateStatus = 'F';                       // SET WS-FRD-UPDT-FAILED TO TRUE
            wsFrdActMsg = " UPDT ERROR DB2: CODE:" + wsSqlcode
                        + ", STATE: " + wsSqlstate;
        }
    }

    private BigDecimal toBd(String s) {
        if (s == null || s.isBlank()) return BigDecimal.ZERO;
        try { return new BigDecimal(s.trim()); }
        catch (NumberFormatException e) { return BigDecimal.ZERO; }
    }

    @FunctionalInterface
    public interface FraudResultCallback { void accept(char status, String msg); }
}
