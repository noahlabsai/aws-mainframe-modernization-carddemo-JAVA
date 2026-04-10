package com.cardemo.catlg;

/**
 * Java translation of LISTCAT.txt
 * VSAM catalog listing — defines all VSAM datasets used by CardDemo.
 * In Java, these map to JPA entities / database tables.
 */
public final class LISTCAT {
    private LISTCAT() {}

    /* CLUSTER: AWS.M2.CARDDEMO.ACCTDATA.PS — Account master */
    public static final String ACCTDATA_CLUSTER  = "AWS.M2.CARDDEMO.ACCTDATA.PS";
    public static final String ACCTDATA_DATA     = "AWS.M2.CARDDEMO.ACCTDATA.PS.DATA";
    public static final String ACCTDATA_INDEX    = "AWS.M2.CARDDEMO.ACCTDATA.PS.INDEX";
    public static final int    ACCTDATA_RECSZ    = 300;

    /* CLUSTER: AWS.M2.CARDDEMO.CARDDATA.PS — Card master */
    public static final String CARDDATA_CLUSTER  = "AWS.M2.CARDDEMO.CARDDATA.PS";
    public static final String CARDDATA_DATA     = "AWS.M2.CARDDEMO.CARDDATA.PS.DATA";
    public static final String CARDDATA_INDEX    = "AWS.M2.CARDDEMO.CARDDATA.PS.INDEX";
    public static final int    CARDDATA_RECSZ    = 150;

    /* CLUSTER: AWS.M2.CARDDEMO.CARDXREF.PS — Card cross-reference */
    public static final String CARDXREF_CLUSTER  = "AWS.M2.CARDDEMO.CARDXREF.PS";
    public static final String CARDXREF_DATA     = "AWS.M2.CARDDEMO.CARDXREF.PS.DATA";
    public static final String CARDXREF_INDEX    = "AWS.M2.CARDDEMO.CARDXREF.PS.INDEX";
    public static final int    CARDXREF_RECSZ    = 50;

    /* CLUSTER: AWS.M2.CARDDEMO.CUSTDATA.PS — Customer master */
    public static final String CUSTDATA_CLUSTER  = "AWS.M2.CARDDEMO.CUSTDATA.PS";
    public static final String CUSTDATA_DATA     = "AWS.M2.CARDDEMO.CUSTDATA.PS.DATA";
    public static final String CUSTDATA_INDEX    = "AWS.M2.CARDDEMO.CUSTDATA.PS.INDEX";
    public static final int    CUSTDATA_RECSZ    = 500;

    /* CLUSTER: AWS.M2.CARDDEMO.TRANSACT.PS — Transaction file */
    public static final String TRANSACT_CLUSTER  = "AWS.M2.CARDDEMO.TRANSACT.PS";
    public static final String TRANSACT_DATA     = "AWS.M2.CARDDEMO.TRANSACT.PS.DATA";
    public static final String TRANSACT_INDEX    = "AWS.M2.CARDDEMO.TRANSACT.PS.INDEX";
    public static final int    TRANSACT_RECSZ    = 350;

    /* CLUSTER: AWS.M2.CARDDEMO.DALYTRAN.PS — Daily transaction */
    public static final String DALYTRAN_CLUSTER  = "AWS.M2.CARDDEMO.DALYTRAN.PS";
    public static final String DALYTRAN_DATA     = "AWS.M2.CARDDEMO.DALYTRAN.PS.DATA";
    public static final String DALYTRAN_INDEX    = "AWS.M2.CARDDEMO.DALYTRAN.PS.INDEX";
    public static final int    DALYTRAN_RECSZ    = 350;

    /* CLUSTER: AWS.M2.CARDDEMO.USRSEC.PS — User security */
    public static final String USRSEC_CLUSTER    = "AWS.M2.CARDDEMO.USRSEC.PS";
    public static final String USRSEC_DATA       = "AWS.M2.CARDDEMO.USRSEC.PS.DATA";
    public static final String USRSEC_INDEX      = "AWS.M2.CARDDEMO.USRSEC.PS.INDEX";
    public static final int    USRSEC_RECSZ      = 80;

    /* CLUSTER: AWS.M2.CARDDEMO.TCATBAL.PS — Transaction category balance */
    public static final String TCATBAL_CLUSTER   = "AWS.M2.CARDDEMO.TCATBAL.PS";
    public static final String TCATBAL_DATA      = "AWS.M2.CARDDEMO.TCATBAL.PS.DATA";
    public static final String TCATBAL_INDEX     = "AWS.M2.CARDDEMO.TCATBAL.PS.INDEX";
    public static final int    TCATBAL_RECSZ     = 100;

    /* CLUSTER: AWS.M2.CARDDEMO.TRANTYPE.PS — Transaction type */
    public static final String TRANTYPE_CLUSTER  = "AWS.M2.CARDDEMO.TRANTYPE.PS";
    public static final String TRANTYPE_DATA     = "AWS.M2.CARDDEMO.TRANTYPE.PS.DATA";
    public static final String TRANTYPE_INDEX    = "AWS.M2.CARDDEMO.TRANTYPE.PS.INDEX";
    public static final int    TRANTYPE_RECSZ    = 60;
}
