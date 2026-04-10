package com.cardemo.app_authorization_ims_db2_mq.ddl;

/**
 * Java translation of DDL files:
 *   AUTHFRDS.ddl - CREATE TABLE CARDDEMO.AUTHFRDS (26 columns)
 *   XAUTHFRD.ddl - CREATE UNIQUE INDEX CARDDEMO.XAUTHFRD
 */
public final class AuthDDL {
    private AuthDDL() { }

    // Source: AUTHFRDS.ddl
    public static final String CREATE_AUTHFRDS_TABLE =
        "CREATE TABLE CARDDEMO.AUTHFRDS (" +
        "CARD_NUM              CHAR(16)    NOT NULL," +
        "AUTH_TS               TIMESTAMP   NOT NULL," +
        "AUTH_TYPE             CHAR(4)             ," +
        "CARD_EXPIRY_DATE      CHAR(4)             ," +
        "MESSAGE_TYPE          CHAR(6)             ," +
        "MESSAGE_SOURCE        CHAR(6)             ," +
        "AUTH_ID_CODE          CHAR(6)             ," +
        "AUTH_RESP_CODE        CHAR(2)             ," +
        "AUTH_RESP_REASON      CHAR(4)             ," +
        "PROCESSING_CODE       CHAR(6)             ," +
        "TRANSACTION_AMT       DECIMAL(12,2)       ," +
        "APPROVED_AMT          DECIMAL(12,2)       ," +
        "MERCHANT_CATAGORY_CODE CHAR(4)            ," +
        "ACQR_COUNTRY_CODE     CHAR(3)             ," +
        "POS_ENTRY_MODE        SMALLINT            ," +
        "MERCHANT_ID           CHAR(15)            ," +
        "MERCHANT_NAME         VARCHAR(22)         ," +
        "MERCHANT_CITY         CHAR(13)            ," +
        "MERCHANT_STATE        CHAR(02)            ," +
        "MERCHANT_ZIP          CHAR(09)            ," +
        "TRANSACTION_ID        CHAR(15)            ," +
        "MATCH_STATUS          CHAR(1)             ," +
        "AUTH_FRAUD            CHAR(1)             ," +
        "FRAUD_RPT_DATE        DATE                ," +
        "ACCT_ID               DECIMAL(11)         ," +
        "CUST_ID               DECIMAL(9)          ," +
        "PRIMARY KEY(CARD_NUM, AUTH_TS))";

    // Source: XAUTHFRD.ddl
    public static final String CREATE_XAUTHFRD_INDEX =
        "CREATE UNIQUE INDEX CARDDEMO.XAUTHFRD " +
        "ON CARDDEMO.AUTHFRDS (CARD_NUM ASC, AUTH_TS DESC) COPY YES";
}
