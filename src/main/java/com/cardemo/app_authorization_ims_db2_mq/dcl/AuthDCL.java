package com.cardemo.app_authorization_ims_db2_mq.dcl;

/**
 * Java translation of AUTHFRDS.dcl
 * DCLGEN TABLE(AWSTSSC.AUTHFRDS) - DB2 DECLARE + COBOL declaration
 * Original: 26 columns declared for CARDDEMO.AUTHFRDS table
 */
public final class AuthDCL {
    private AuthDCL() { }

    // Source: AUTHFRDS.dcl - EXEC SQL DECLARE CARDDEMO.AUTHFRDS TABLE
    public static final String TABLE_NAME = "CARDDEMO.AUTHFRDS";

    // Column names - 1:1 from DCL
    public static final String COL_CARD_NUM = "CARD_NUM";                    // CHAR(16) NOT NULL
    public static final String COL_AUTH_TS = "AUTH_TS";                      // TIMESTAMP NOT NULL
    public static final String COL_AUTH_TYPE = "AUTH_TYPE";                  // CHAR(4)
    public static final String COL_CARD_EXPIRY_DATE = "CARD_EXPIRY_DATE";   // CHAR(4)
    public static final String COL_MESSAGE_TYPE = "MESSAGE_TYPE";            // CHAR(6)
    public static final String COL_MESSAGE_SOURCE = "MESSAGE_SOURCE";        // CHAR(6)
    public static final String COL_AUTH_ID_CODE = "AUTH_ID_CODE";            // CHAR(6)
    public static final String COL_AUTH_RESP_CODE = "AUTH_RESP_CODE";        // CHAR(2)
    public static final String COL_AUTH_RESP_REASON = "AUTH_RESP_REASON";    // CHAR(4)
    public static final String COL_PROCESSING_CODE = "PROCESSING_CODE";      // CHAR(6)
    public static final String COL_TRANSACTION_AMT = "TRANSACTION_AMT";      // DECIMAL(12,2)
    public static final String COL_APPROVED_AMT = "APPROVED_AMT";            // DECIMAL(12,2)
    public static final String COL_MERCHANT_CATAGORY_CODE = "MERCHANT_CATAGORY_CODE"; // CHAR(4)
    public static final String COL_ACQR_COUNTRY_CODE = "ACQR_COUNTRY_CODE"; // CHAR(3)
    public static final String COL_POS_ENTRY_MODE = "POS_ENTRY_MODE";        // SMALLINT
    public static final String COL_MERCHANT_ID = "MERCHANT_ID";              // CHAR(15)
    public static final String COL_MERCHANT_NAME = "MERCHANT_NAME";          // VARCHAR(22)
    public static final String COL_MERCHANT_CITY = "MERCHANT_CITY";          // CHAR(13)
    public static final String COL_MERCHANT_STATE = "MERCHANT_STATE";        // CHAR(2)
    public static final String COL_MERCHANT_ZIP = "MERCHANT_ZIP";            // CHAR(9)
    public static final String COL_TRANSACTION_ID = "TRANSACTION_ID";        // CHAR(15)
    public static final String COL_MATCH_STATUS = "MATCH_STATUS";            // CHAR(1)
    public static final String COL_AUTH_FRAUD = "AUTH_FRAUD";                // CHAR(1)
    public static final String COL_FRAUD_RPT_DATE = "FRAUD_RPT_DATE";        // DATE
    public static final String COL_ACCT_ID = "ACCT_ID";                      // DECIMAL(11,0)
    public static final String COL_CUST_ID = "CUST_ID";                      // DECIMAL(9,0)

    public static final int COLUMN_COUNT = 26;
}
