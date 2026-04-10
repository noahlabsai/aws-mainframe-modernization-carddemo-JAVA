package com.cardemo.app_transaction_type_db2.dcl;

/**
 * Java translation of 2 DCL files in app-transaction-type-db2/dcl/:
 *   DCLTRCAT.dcl - DCLGEN for CARDDEMO.TRNTYCAT (transaction category)
 *   DCLTRTYP.dcl - DCLGEN for CARDDEMO.TRNTYPE (transaction type)
 */
public final class TranTypeDCL {
    private TranTypeDCL() { }

    // Source: DCLTRTYP.dcl - EXEC SQL DECLARE CARDDEMO.TRNTYPE TABLE
    public static final String TABLE_TRNTYPE = "CARDDEMO.TRNTYPE";
    public static final String TRNTYPE_COL_TRTYP_CD = "TRTYP_CD";           // CHAR(2) NOT NULL
    public static final String TRNTYPE_COL_TRTYP_DESC = "TRTYP_DESC";       // VARCHAR(50)
    public static final int TRNTYPE_COLUMN_COUNT = 2;

    // Source: DCLTRCAT.dcl - EXEC SQL DECLARE CARDDEMO.TRNTYCAT TABLE
    public static final String TABLE_TRNTYCAT = "CARDDEMO.TRNTYCAT";
    public static final String TRNTYCAT_COL_TRCAT_CD = "TRCAT_CD";          // CHAR(4) NOT NULL
    public static final String TRNTYCAT_COL_TRTYP_CD = "TRTYP_CD";          // CHAR(2) NOT NULL
    public static final String TRNTYCAT_COL_TRCAT_DESC = "TRCAT_DESC";      // VARCHAR(50)
    public static final int TRNTYCAT_COLUMN_COUNT = 3;
}
