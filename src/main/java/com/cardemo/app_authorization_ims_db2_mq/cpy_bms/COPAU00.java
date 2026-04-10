package com.cardemo.app_authorization_ims_db2_mq.cpy_bms;

/**
 * Java 1:1 translation of cpy-bms/COPAU00.cpy (764 lines).
 * Generated screen field definitions for COPAU00 BMS map.
 * Input (I) and Output (O) field suffixes.
 */
public class COPAU00 {
    // Output fields (O suffix)
    public String title01O = "", title02O = "", trnNameO = "", pgmNameO = "";
    public String curDateO = "", curTimeO = "", acctIdO = "";
    public String creditLimitO = "", creditBalanceO = "", cashLimitO = "", cashBalanceO = "";
    public String approvedCntO = "", approvedAmtO = "", declinedCntO = "", declinedAmtO = "";
    public String errMsgO = "";
    // 7 auth lines
    public String[] selO = new String[7], authDateO = new String[7], authTimeO = new String[7];
    public String[] cardNumO = new String[7], authTypeO = new String[7], amountO = new String[7];
    public String[] respCodeO = new String[7], respReasonO = new String[7];

    // Input fields (I suffix)
    public String selI = "";
    public int selL = 0;

    // Attribute bytes
    public byte[] selA = new byte[7];

    public COPAU00() {
        for (int i = 0; i < 7; i++) {
            selO[i] = ""; authDateO[i] = ""; authTimeO[i] = "";
            cardNumO[i] = ""; authTypeO[i] = ""; amountO[i] = "";
            respCodeO[i] = ""; respReasonO[i] = "";
        }
    }
}
