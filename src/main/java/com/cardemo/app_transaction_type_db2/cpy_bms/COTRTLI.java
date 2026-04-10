package com.cardemo.app_transaction_type_db2.cpy_bms;

/**
 * Java 1:1 translation of cpy-bms/COTRTLI.cpy (500 lines).
 * Generated screen field definitions for COTRTUP list map.
 */
public class COTRTLI {
    public String title01O = "", trnNameO = "", pgmNameO = "";
    public String curDateO = "", curTimeO = "", errMsgO = "";
    public String filterTypeO = "", filterCatO = "";
    // 10 list lines
    public String[] selO = new String[10], typeCodeO = new String[10];
    public String[] catCodeO = new String[10], descriptionO = new String[10];
    // Input
    public String selI = "", filterTypeI = "", filterCatI = "";
    public int selL = 0;
    public byte[] selA = new byte[10];

    public COTRTLI() {
        for (int i = 0; i < 10; i++) {
            selO[i] = ""; typeCodeO[i] = ""; catCodeO[i] = ""; descriptionO[i] = "";
        }
    }
}
