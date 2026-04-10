package com.cardemo.app_transaction_type_db2.ddl;

/**
 * Java translation of 4 DDL files in app-transaction-type-db2/ddl/:
 *   TRNTYPE.ddl  - CREATE TABLE CARDDEMO.TRNTYPE
 *   TRNTYCAT.ddl - CREATE TABLE CARDDEMO.TRNTYCAT
 *   XTRNTYPE.ddl - CREATE UNIQUE INDEX on TRNTYPE
 *   XTRNTYCAT.ddl - CREATE UNIQUE INDEX on TRNTYCAT
 */
public final class TranTypeDDL {
    private TranTypeDDL() { }

    // Source: TRNTYPE.ddl
    public static final String CREATE_TRNTYPE =
        "CREATE TABLE CARDDEMO.TRNTYPE (" +
        "TRTYP_CD CHAR(2) NOT NULL," +
        "TRTYP_DESC VARCHAR(50)," +
        "PRIMARY KEY(TRTYP_CD))";

    // Source: TRNTYCAT.ddl
    public static final String CREATE_TRNTYCAT =
        "CREATE TABLE CARDDEMO.TRNTYCAT (" +
        "TRCAT_CD CHAR(4) NOT NULL," +
        "TRTYP_CD CHAR(2) NOT NULL," +
        "TRCAT_DESC VARCHAR(50)," +
        "PRIMARY KEY(TRCAT_CD))";

    // Source: XTRNTYPE.ddl
    public static final String CREATE_XTRNTYPE_INDEX =
        "CREATE UNIQUE INDEX CARDDEMO.XTRNTYPE ON CARDDEMO.TRNTYPE (TRTYP_CD ASC) COPY YES";

    // Source: XTRNTYCAT.ddl
    public static final String CREATE_XTRNTYCAT_INDEX =
        "CREATE UNIQUE INDEX CARDDEMO.XTRNTYCAT ON CARDDEMO.TRNTYCAT (TRCAT_CD ASC) COPY YES";
}
