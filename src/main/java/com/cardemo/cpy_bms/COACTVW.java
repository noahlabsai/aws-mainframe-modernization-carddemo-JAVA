package com.cardemo.cpy_bms;

/**
 * Java translation of COACTVW.CPY (cpy-bms)
 * Screen I/O for Account View (COACTV0AI / COACTV0AO)
 */
public class COACTVW {
    public static class ScreenData {
        public String trnname = "";
        public String title01 = "";
        public String curdate = "";
        public String pgmname = "";
        public String title02 = "";
        public String curtime = "";
        // Account fields matching BMS COACTVW map
        public String acctsid = "";   // ACCTSID - Account ID input
        public String acctsidColor = ""; // BMS attribute color for ACCTSID
        public String acstatus = "";  // ACSTTUS - Account status
        public String adtopen = "";   // ADTOPEN - Open date
        public String acrdlim = "";   // ACRDLIM - Credit limit
        public String aexpdt = "";    // AEXPDT  - Expiry date
        public String acshlim = "";   // ACSHLIM - Cash credit limit
        public String areisdt = "";   // AREISDT - Reissue date
        public String acurbal = "";   // ACURBAL - Current balance
        public String acrcycr = "";   // ACRCYCR - Current cycle credit
        public String acrcydb = "";   // ACRCYDB - Current cycle debit
        public String aaddgrp = "";   // AADDGRP - Group ID
        // Customer fields
        public String acstnum = "";   // ACSTNUM - Customer ID
        public String acstssn = "";   // ACSTSSN - SSN
        public String acstfco = "";   // ACSTFCO - FICO score
        public String acstdob = "";   // ACSTDOB - Date of birth
        public String acsfnam = "";   // ACSFNAM - First name
        public String acsmnam = "";   // ACSMNAM - Middle name
        public String acslnam = "";   // ACSLNAM - Last name
        public String acsadl1 = "";   // ACSADL1 - Address line 1
        public String acsadl2 = "";   // ACSADL2 - Address line 2
        public String acscity = "";   // ACSCITY - City
        public String acsstte = "";   // ACSSTTE - State
        public String acszipc = "";   // ACSZIPC - Zip code
        public String acsctry = "";   // ACSCTRY - Country
        public String acsphn1 = "";   // ACSPHN1 - Phone 1
        public String acsphn2 = "";   // ACSPHN2 - Phone 2
        public String acseftc = "";   // ACSEFTC - EFT account
        public String acsgovt = "";   // ACSGOVT - Govt issued ID
        public String acspflg = "";   // ACSPFLG - Primary card holder flag
        public String infomsg = "";   // INFOMSG - Info message
        public String errmsg  = "";   // ERRMSG  - Error message
        public int acctsidCursorPos = -1;
    }
}
