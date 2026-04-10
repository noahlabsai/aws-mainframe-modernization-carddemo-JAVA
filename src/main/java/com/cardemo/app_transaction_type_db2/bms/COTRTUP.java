package com.cardemo.app_transaction_type_db2.bms;

import java.util.*;

/**
 * Java 1:1 translation of COTRTUP.bms (137 lines).
 * BMS screen map for Transaction Type List/Update.
 */
public class COTRTUP {
    public static final String MAPSET = "COTRTUP";
    public static final String MAP_LIST = "COTRTLA";
    public static final String MAP_UPD = "COTRTUA";

    public static class COTRTLA {
        public String title01 = "", trnName = "", pgmName = "";
        public String curDate = "", curTime = "", errMsg = "";
        public String filterType = "", filterCat = "";
        public List<TrnTypeLine> lines = new ArrayList<>();
        public static class TrnTypeLine {
            public String sel = "", typeCode = "", catCode = "", description = "";
        }
    }

    public static class COTRTUA {
        public String title01 = "", trnName = "", pgmName = "";
        public String curDate = "", curTime = "", errMsg = "";
        public String typeCode = "", catCode = "", description = "";
        public int pgmContext = 0;
    }
}
