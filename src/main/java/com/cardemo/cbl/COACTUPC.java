package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Java translation of COACTUPC.cbl (4236 lines, 88 paragraphs).
 * ONLINE (CICS) — Accept and process ACCOUNT UPDATE.
 *
 * WORKING-STORAGE SECTION mapping:
 *   01 WS-MISC-STORAGE          -> wsRespCd, wsReasCd, wsTranid, wsUcTrans + all edit flags
 *   01 WS-LITERALS              -> LIT_* constants
 *   01 WS-THIS-PROGCOMMAREA     -> acupChangeAction, acupOld*, acupNew*
 *   COPY CVCRD01Y               -> CVCRD01Y (card record)
 *   COPY CSLKPCDY               -> CSLKPCDY (phone area code lookup)
 *   COPY DFHBMSCA / DFHAID      -> AID key constants
 *   COPY COTTL01Y               -> screen titles
 *   COPY COACTUP                -> screen field map
 *   COPY CSDAT01Y               -> current date
 *   COPY CSMSG01Y / CSMSG02Y    -> messages / abend vars
 *   COPY CSUSR01Y               -> signed-on user
 *   COPY CVACT01Y               -> account record
 *   COPY CVACT03Y               -> card xref record
 *   COPY CVCUS01Y               -> customer record
 *   COPY COCOM01Y               -> application commarea
 *   COPY CSUTLDWY               -> date edit utility
 */
public class COACTUPC {

    private static final Logger LOG = LoggerFactory.getLogger(COACTUPC.class);

    // ================================================================
    // WS-LITERALS (01 WS-LITERALS, lines 534-600)
    // ================================================================
    private static final String LIT_THISPGM = "COACTUPC";
    private static final String LIT_THISTRANID = "CAUP";
    private static final String LIT_THISMAPSET = "COACTUP";
    private static final String LIT_THISMAP = "CACTUPA";
    private static final String LIT_MENUPGM = "COMEN01C";
    private static final String LIT_MENUTRANID = "CM00";
    private static final String LIT_MENUMAPSET = "COMEN01";
    private static final String LIT_MENUMAP = "COMEN1A";
    private static final String LIT_CARDUPDATE_PGM = "COCRDUPC";
    private static final String LIT_CARDUPDATE_TRANID = "CCUP";
    private static final String LIT_CARDUPDATE_MAPSET = "COCRDUP";
    private static final String LIT_CARDUPDATE_MAP = "CCRDUPA";
    private static final String LIT_CCLISTPGM = "COCRDLIC";
    private static final String LIT_CCLISTTRANID = "CCLI";
    private static final String LIT_CCLISTMAPSET = "COCRDLI";
    private static final String LIT_CCLISTMAP = "CCRDSLA";
    private static final String LIT_CARDDTLPGM = "COCRDSLC";
    private static final String LIT_CARDDTLTRANID = "CCDL";
    private static final String LIT_CARDDTLMAPSET = "COCRDSL";
    private static final String LIT_CARDDTLMAP = "CCRDSLA";
    private static final String LIT_ACCTFILENAME = "ACCTDAT";
    private static final String LIT_CUSTFILENAME = "CUSTDAT";
    private static final String LIT_CARDFILENAME = "CARDDAT";
    private static final String LIT_CARDFILENAME_ACCT_PATH = "CARDAIX";
    private static final String LIT_CARDXREFNAME_ACCT_PATH = "CXACAIX";

    // ================================================================
    // Validation patterns (from INSPECT literals, lines 600-610)
    // ================================================================
    private static final Pattern ALPHA_PAT = Pattern.compile("^[A-Za-z ]*$");
    private static final Pattern ALPHANUM_PAT = Pattern.compile("^[A-Za-z0-9 ]*$");
    private static final Pattern NUM_PAT = Pattern.compile("^[0-9]+$");
    private static final Pattern SIGNED_NUM_PAT = Pattern.compile("^[+-]?[0-9,]*\\.?[0-9]*$");
    private static final Set<String> VALID_STATES = new HashSet<>(Arrays.asList(
        "AL","AK","AZ","AR","CA","CO","CT","DE","FL","GA","HI","ID","IL","IN",
        "IA","KS","KY","LA","ME","MD","MA","MI","MN","MS","MO","MT","NE","NV",
        "NH","NJ","NM","NY","NC","ND","OH","OK","OR","PA","RI","SC","SD","TN",
        "TX","UT","VT","VA","WA","WV","WI","WY","DC","PR","VI","GU","AS","MP"));

    // ================================================================
    // WS-MISC-STORAGE: 01 WS-MISC-STORAGE (lines 35-530)
    // ================================================================
    // 05 WS-CICS-PROCESSNG-VARS
    private int wsRespCd;                    // 07 WS-RESP-CD PIC S9(09) COMP
    private int wsReasCd;                    // 07 WS-REAS-CD PIC S9(09) COMP
    private String wsTranid = "";            // 07 WS-TRANID PIC X(4)
    private String wsUcTrans = "";           // 07 WS-UCTRANS PIC X(4)

    // 05 WS-GENERIC-EDITS
    private String wsEditVariableName = "";  // 10 WS-EDIT-VARIABLE-NAME PIC X(25)
    private String wsEditSignedNumber9v2X = ""; // 10 WS-EDIT-SIGNED-NUMBER-9V2-X PIC X(15)
    private char flgSignedNumber = '\0';     // 10 WS-FLG-SIGNED-NUMBER-EDIT PIC X(1)
    private String wsEditAlphanumOnly = "";  // 10 WS-EDIT-ALPHANUM-ONLY PIC X(256)
    private int wsEditAlphanumLength;        // 10 WS-EDIT-ALPHANUM-LENGTH PIC S9(4) COMP-3
    private char flgAlpha = '\0';            // 10 WS-EDIT-ALPHA-ONLY-FLAGS PIC X(1)
    private char flgAlphanum = '\0';         // 10 WS-EDIT-ALPHANUM-ONLY-FLAGS PIC X(1)
    private char flgMandatory = '\0';        // 10 WS-EDIT-MANDATORY-FLAGS PIC X(1)
    private char flgYesNo = '\0';            // 10 WS-EDIT-YES-NO PIC X(1)

    // 10 WS-EDIT-US-PHONE-NUM (phone edit work area)
    private String wsEditUsPhoneNum = "";    // PIC X(15)
    private String wsEditUsPhoneNumA = "";   // 20 WS-EDIT-US-PHONE-NUMA PIC X(3)
    private String wsEditUsPhoneNumB = "";   // 20 WS-EDIT-US-PHONE-NUMB PIC X(3)
    private String wsEditUsPhoneNumC = "";   // 20 WS-EDIT-US-PHONE-NUMC PIC X(4)
    private char flgEditUsPhoneA = '\0';     // 20 WS-EDIT-US-PHONEA-FLG
    private char flgEditUsPhoneB = '\0';     // 20 WS-EDIT-EDIT-US-PHONEB
    private char flgEditUsPhoneC = '\0';     // 20 WS-EDIT-EDIT-PHONEC

    // 10 WS-EDIT-US-SSN (SSN edit work area)
    private String wsEditUsSsnPart1 = "";    // 20 WS-EDIT-US-SSN-PART1 PIC X(3)
    private String wsEditUsSsnPart2 = "";    // 20 WS-EDIT-US-SSN-PART2 PIC X(2)
    private String wsEditUsSsnPart3 = "";    // 20 WS-EDIT-US-SSN-PART3 PIC X(4)
    private char flgEditUsSsnPart1 = '\0';   // 20 WS-EDIT-US-SSN-PART1-FLGS
    private char flgEditUsSsnPart2 = '\0';   // 20 WS-EDIT-US-SSN-PART2-FLGS
    private char flgEditUsSsnPart3 = '\0';   // 20 WS-EDIT-US-SSN-PART3-FLGS

    // 05 WS-CALCULATION-VARS
    private int wsDivBy = 4;                 // 10 WS-DIV-BY PIC S9(4) COMP-3
    private int wsDividend;                  // 10 WS-DIVIDEND PIC S9(4) COMP-3
    private int wsRemainder;                 // 10 WS-REMAINDER PIC S9(4) COMP-3
    private String wsCurrDate = "";          // 10 WS-CURR-DATE PIC X(21)

    // 05 WS-DATACHANGED-FLAG / WS-INPUT-FLAG / WS-RETURN-FLAG / WS-PFK-FLAG
    private boolean changeHasOccurred;       // 05 WS-DATACHANGED-FLAG
    private boolean inputError;              // 05 WS-INPUT-FLAG (88 INPUT-ERROR = '1')
    private boolean inputPending;            // 88 INPUT-PENDING = LOW-VALUES
    private boolean wsReturnFlagOn;          // 05 WS-RETURN-FLAG
    private boolean pfkValid;                // 05 WS-PFK-FLAG

    // 05 WS-EDIT-ACCT-FLAG / WS-EDIT-CUST-FLAG
    private char flgAcctFilter;              // 05 WS-EDIT-ACCT-FLAG
    private char flgCustFilter;              // 05 WS-EDIT-CUST-FLAG

    // 05 WS-NON-KEY-FLAGS (all individual field edit flags)
    private char flgAcctStatus;              // 10 WS-EDIT-ACCT-STATUS
    private char flgCreditLimit;             // 10 WS-EDIT-CREDIT-LIMIT
    private char flgCashCreditLimit;         // 10 WS-EDIT-CASH-CREDIT-LIMIT
    private char flgCurrBal;                 // 10 WS-EDIT-CURR-BAL
    private char flgCurrCycCredit;           // 10 WS-EDIT-CURR-CYC-CREDIT
    private char flgCurrCycDebit;            // 10 WS-EDIT-CURR-CYC-DEBIT
    private char flgFicoScore;               // 10 WS-EDIT-FICO-SCORE-FLGS
    private char flgFirstName;               // 20 WS-EDIT-FIRST-NAME-FLGS
    private char flgMiddleName;              // 20 WS-EDIT-MIDDLE-NAME-FLGS
    private char flgLastName;                // 20 WS-EDIT-LAST-NAME-FLGS
    private char flgAddrLine1;               // 20 WS-EDIT-ADDRESS-LINE-1-FLGS
    private char flgAddrLine2;               // 20 WS-EDIT-ADDRESS-LINE-2-FLGS
    private char flgCity;                    // 20 WS-EDIT-CITY-FLGS
    private char flgState;                   // 20 WS-EDIT-STATE-FLGS
    private char flgZipcode;                 // 20 WS-EDIT-ZIPCODE-FLGS
    private char flgCountry;                 // 20 WS-EDIT-COUNTRY-FLGS
    private char flgEftAccountId;            // 10 WS-EFT-ACCOUNT-ID-FLGS
    private char flgPriCardholder;           // 10 WS-EDIT-PRI-CARDHOLDER
    private String flgOpenDate = "000";      // 10 WS-EDIT-OPEN-DATE-FLGS (3 chars: year/month/day)
    private String flgExpiryDate = "000";    // 10 WS-EXPIRY-DATE-FLGS
    private String flgReissueDate = "000";   // 10 WS-EDIT-REISSUE-DATE-FLGS
    private String flgDtOfBirth = "000";     // 10 WS-EDIT-DT-OF-BIRTH-FLGS
    private String flgPhone1 = "000";        // 20 WS-EDIT-PHONE-NUM-1-FLGS
    private String flgPhone2 = "000";        // 20 WS-EDIT-PHONE-NUM-2-FLGS
    private String flgSsn = "000";           // 10 WS-EDIT-US-SSN-FLGS

    // 05 CICS-OUTPUT-EDIT-VARS
    private String custAcctIdX = "";         // 10 CUST-ACCT-ID-X PIC X(11)
    private String wsEditDateX = "";         // 10 WS-EDIT-DATE-X PIC X(10)
    private String wsEditCurrency9v2 = "";   // 10 WS-EDIT-CURRENCY-9-2 PIC X(15)

    // 05 WS-XREF-RID
    private String wsCardRidCardnum = "";    // 10 WS-CARD-RID-CARDNUM PIC X(16)
    private long wsCardRidCustId;            // 10 WS-CARD-RID-CUST-ID PIC 9(09)
    private long wsCardRidAcctId;            // 10 WS-CARD-RID-ACCT-ID PIC 9(11)

    // 05 WS-FILE-READ-FLAGS
    private boolean foundAcctInMaster;       // 88 FOUND-ACCT-IN-MASTER VALUE '1'
    private boolean foundCustInMaster;       // 88 FOUND-CUST-IN-MASTER VALUE '1'

    // 05 WS-FILE-ERROR-MESSAGE
    private String errorOpname = "";         // 10 ERROR-OPNAME PIC X(8)
    private String errorFile = "";           // 10 ERROR-FILE PIC X(9)
    private String errorResp = "";           // 10 ERROR-RESP PIC X(10)
    private String errorResp2 = "";          // 10 ERROR-RESP2 PIC X(10)

    // 05 ALPHA-VARS-FOR-DATA-EDITING
    private String acupNewCreditLimitX = ""; // 15 ACUP-NEW-CREDIT-LIMIT-X PIC X(15)
    private String acupNewCashCreditLimitX = "";
    private String acupNewCurrBalX = "";
    private String acupNewCurrCycCreditX = "";
    private String acupNewCurrCycDebitX = "";

    // 05 WS-LONG-MSG / WS-INFO-MSG / WS-RETURN-MSG
    private String wsLongMsg = "";           // 05 WS-LONG-MSG PIC X(500)
    private String wsInfoMsg = "";           // 05 WS-INFO-MSG PIC X(40)
    private String wsReturnMsg = "";         // 05 WS-RETURN-MSG PIC X(75)

    // 05 ACCT-UPDATE-RECORD (lines 410-425)
    private long acctUpdateId;               // 15 ACCT-UPDATE-ID PIC 9(11)
    private String acctUpdateActiveStatus = ""; // 15 ACCT-UPDATE-ACTIVE-STATUS PIC X(01)
    private BigDecimal acctUpdateCurrBal = BigDecimal.ZERO;
    private BigDecimal acctUpdateCreditLimit = BigDecimal.ZERO;
    private BigDecimal acctUpdateCashCreditLimit = BigDecimal.ZERO;
    private String acctUpdateOpenDate = "";
    private String acctUpdateExpiraionDate = "";
    private String acctUpdateReissueDate = "";
    private BigDecimal acctUpdateCurrCycCredit = BigDecimal.ZERO;
    private BigDecimal acctUpdateCurrCycDebit = BigDecimal.ZERO;
    private String acctUpdateGroupId = "";

    // 05 CUST-UPDATE-RECORD (lines 427-450)
    private long custUpdateId;
    private String custUpdateFirstName = "", custUpdateMiddleName = "", custUpdateLastName = "";
    private String custUpdateAddrLine1 = "", custUpdateAddrLine2 = "", custUpdateAddrLine3 = "";
    private String custUpdateAddrStateCd = "", custUpdateAddrCountryCd = "", custUpdateAddrZip = "";
    private String custUpdatePhoneNum1 = "", custUpdatePhoneNum2 = "";
    private long custUpdateSsn;
    private String custUpdateGovtIssuedId = "", custUpdateDobYyyyMmDd = "";
    private String custUpdateEftAccountId = "", custUpdatePriCardInd = "";
    private int custUpdateFicoCreditScore;

    // ================================================================
    // WS-THIS-PROGCOMMAREA (01 WS-THIS-PROGCOMMAREA, lines 660-857)
    // ================================================================
    private char acupChangeAction = '\0';    // 10 ACUP-CHANGE-ACTION PIC X(1)

    private final AcctData acupOldAcct = new AcctData();
    private final CustData acupOldCust = new CustData();
    private final AcctData acupNewAcct = new AcctData();
    private final CustData acupNewCust = new CustData();
    private final COCOM01Y commarea = new COCOM01Y();
    private final CVACT01Y acctRecord = new CVACT01Y();
    private final CVCUS01Y custRecord = new CVCUS01Y();

    private Map<Long, CVACT01Y> acctFile = new HashMap<>();
    private Map<Long, CVCUS01Y> custFile = new HashMap<>();
    private Map<Long, CVACT03Y> xrefFile = new HashMap<>();
    private Map<String, String> screenIn = new LinkedHashMap<>();
    private Map<String, String> screenOut = new LinkedHashMap<>();

    public COCOM01Y getCommarea() { return commarea; }
    public String getWsReturnMsg() { return wsReturnMsg; }
    public String getWsInfoMsg() { return wsInfoMsg; }
    public Map<String, String> getScreenOut() { return screenOut; }
    public void setAcctFile(Map<Long, CVACT01Y> m) { acctFile = m; }
    public void setCustFile(Map<Long, CVCUS01Y> m) { custFile = m; }
    public void setXrefFile(Map<Long, CVACT03Y> m) { xrefFile = m; }
    public void setScreenIn(Map<String, String> m) { screenIn = m; }

    /** 0000-MAIN */
    public void execute() {
        try {
            wsReturnMsg = ""; wsInfoMsg = ""; wsRespCd = 0;
            if (screenIn.containsKey("AID_PFK03")) { processPf3Exit(); return; }
            if (acupChangeAction == '\0' && !commarea.isCdemoPgmReenter()) {
                resetProgCommarea(); sendMap3000();
                commarea.setCdemoPgmReenter(true); commonReturn(); return;
            }
            if (acupChangeAction == 'C' || acupChangeAction == 'L' || acupChangeAction == 'F') {
                resetProgCommarea(); commarea.setCdemoPgmReenter(true);
                acupChangeAction = '\0'; sendMap3000(); commonReturn(); return;
            }
            processInputs1000(); decideAction2000(); sendMap3000(); commonReturn();
        } catch (Exception e) {
            LOG.error("ABEND in COACTUPC: {}", e.getMessage(), e);
            wsReturnMsg = "Program COACTUPC abended: " + e.getMessage();
        }
    }

    private void commonReturn() {
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
    }

    private void processPf3Exit() {
        String toTranid = commarea.getCdemoFromTranid();
        String toPgm = commarea.getCdemoFromProgram();
        if (toTranid == null || toTranid.trim().isEmpty()) toTranid = LIT_MENUTRANID;
        if (toPgm == null || toPgm.trim().isEmpty()) toPgm = LIT_MENUPGM;
        commarea.setCdemoToTranid(toTranid);
        commarea.setCdemoToProgram(toPgm);
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoPgmReenter(false);
    }

    private void processInputs1000() {
        receiveMap1100(); editMapInputs1200();
        commarea.setCdemoToProgram(LIT_THISPGM);
    }

    /** 1100-RECEIVE-MAP */
    private void receiveMap1100() {
        acupNewAcct.clear(); acupNewCust.clear();
        acupNewAcct.acctIdX = sf("ACCTSIDI");
        if (acupChangeAction == '\0') return;
        acupNewAcct.activeStatus = sf("ACSTTUSI");
        acupNewAcct.creditLimitX = sf("ACRDLIMI");
        acupNewAcct.cashCreditLimitX = sf("ACSHLIMI");
        acupNewAcct.currBalX = sf("ACURBALI");
        acupNewAcct.currCycCreditX = sf("ACRCYCRI");
        acupNewAcct.currCycDebitX = sf("ACRCYDBI");
        acupNewAcct.openYear = sf("OPNYEARI"); acupNewAcct.openMon = sf("OPNMONI"); acupNewAcct.openDay = sf("OPNDAYI");
        acupNewAcct.expYear = sf("EXPYEARI"); acupNewAcct.expMon = sf("EXPMONI"); acupNewAcct.expDay = sf("EXPDAYI");
        acupNewAcct.reissueYear = sf("RISYEARI"); acupNewAcct.reissueMon = sf("RISMONI"); acupNewAcct.reissueDay = sf("RISDAYI");
        acupNewAcct.groupId = sf("AADDGRPI");
        acupNewCust.custIdX = sf("ACSTNUMI");
        acupNewCust.ssn1 = sf("ACTSSN1I"); acupNewCust.ssn2 = sf("ACTSSN2I"); acupNewCust.ssn3 = sf("ACTSSN3I");
        acupNewCust.dobYear = sf("DOBYEARI"); acupNewCust.dobMon = sf("DOBMONI"); acupNewCust.dobDay = sf("DOBDAYI");
        acupNewCust.ficoScoreX = sf("ACSTFCOI");
        acupNewCust.firstName = sf("ACSFNAMI"); acupNewCust.middleName = sf("ACSMNAMI"); acupNewCust.lastName = sf("ACSLNAMI");
        acupNewCust.addrLine1 = sf("ACSADL1I"); acupNewCust.addrLine2 = sf("ACSADL2I");
        acupNewCust.city = sf("ACSCITYI"); acupNewCust.stateCd = sf("ACSSTTEI");
        acupNewCust.countryCd = sf("ACSCTRYI"); acupNewCust.zip = sf("ACSZIPCI");
        acupNewCust.phone1a = sf("ACSPH1AI"); acupNewCust.phone1b = sf("ACSPH1BI"); acupNewCust.phone1c = sf("ACSPH1CI");
        acupNewCust.phone2a = sf("ACSPH2AI"); acupNewCust.phone2b = sf("ACSPH2BI"); acupNewCust.phone2c = sf("ACSPH2CI");
        acupNewCust.govtIssuedId = sf("ACSGOVTI"); acupNewCust.eftAccountId = sf("ACSEFTCI"); acupNewCust.priHolderInd = sf("ACSPFLGI");
        acupNewAcct.creditLimitN = pDec(acupNewAcct.creditLimitX);
        acupNewAcct.cashCreditLimitN = pDec(acupNewAcct.cashCreditLimitX);
        acupNewAcct.currBalN = pDec(acupNewAcct.currBalX);
        acupNewAcct.currCycCreditN = pDec(acupNewAcct.currCycCreditX);
        acupNewAcct.currCycDebitN = pDec(acupNewAcct.currCycDebitX);
    }

    /** 1200-EDIT-MAP-INPUTS */
    private void editMapInputs1200() {
        inputError = false;
        if (acupChangeAction == '\0') {
            editAccount1210(); acupOldAcct.clear();
            if (flgAcctFilter == 'B') wsReturnMsg = "No input received";
            return;
        }
        wsInfoMsg = "Details of selected account shown above";
        compareOldNew1205();
        if (!changeHasOccurred || acupChangeAction == 'N' || acupChangeAction == 'C') { resetNonKeyFlags(); return; }
        acupChangeAction = 'E';
        flgAcctStatus = editYesNo("Account Status", acupNewAcct.activeStatus);
        flgOpenDate = editDate("Open Date", acupNewAcct.getOpenDate());
        flgCreditLimit = editSigned("Credit Limit", acupNewAcct.creditLimitX);
        flgExpiryDate = editDate("Expiry Date", acupNewAcct.getExpDate());
        flgCashCreditLimit = editSigned("Cash Credit Limit", acupNewAcct.cashCreditLimitX);
        flgReissueDate = editDate("Reissue Date", acupNewAcct.getReissueDate());
        flgCurrBal = editSigned("Current Balance", acupNewAcct.currBalX);
        flgCurrCycCredit = editSigned("Current Cycle Credit", acupNewAcct.currCycCreditX);
        flgCurrCycDebit = editSigned("Current Cycle Debit", acupNewAcct.currCycDebitX);
        flgSsn = editSsn();
        flgDtOfBirth = editDate("Date of Birth", acupNewCust.getDob());
        if (isDateOk(flgDtOfBirth)) flgDtOfBirth = editDob(acupNewCust.getDob());
        flgFicoScore = editNumReqd("FICO Score", acupNewCust.ficoScoreX, 3);
        if (flgFicoScore == '\0') flgFicoScore = editFico(acupNewCust.ficoScoreX);
        flgFirstName = editAlphaReqd("First Name", acupNewCust.firstName);
        flgMiddleName = editAlphaOpt("Middle Name", acupNewCust.middleName);
        flgLastName = editAlphaReqd("Last Name", acupNewCust.lastName);
        flgAddrLine1 = editMandatory("Address Line 1", acupNewCust.addrLine1);
        flgState = editAlphaReqd("State", acupNewCust.stateCd);
        if (flgState == '\0') editStateCd(acupNewCust.stateCd);
        flgZipcode = editNumReqd("Zip", acupNewCust.zip, 5);
        flgCity = editAlphaReqd("City", acupNewCust.city);
        flgCountry = editAlphaReqd("Country", acupNewCust.countryCd);
        flgPhone1 = editPhone("Phone Number 1", acupNewCust.phone1a, acupNewCust.phone1b, acupNewCust.phone1c);
        flgPhone2 = editPhone("Phone Number 2", acupNewCust.phone2a, acupNewCust.phone2b, acupNewCust.phone2c);
        flgEftAccountId = editNumReqd("EFT Account Id", acupNewCust.eftAccountId, 10);
        flgPriCardholder = editYesNo("Primary Card Holder", acupNewCust.priHolderInd);
        if (flgState == '\0' && flgZipcode == '\0') LOG.debug("Cross-validate state/zip: {}/{}", acupNewCust.stateCd, acupNewCust.zip);
        if (!inputError) { acupChangeAction = 'N'; wsInfoMsg = "Changes validated. Press F5 to save"; }
    }

    /** 1205-COMPARE-OLD-NEW */
    private void compareOldNew1205() {
        changeHasOccurred = false;
        if (!eq(acupNewAcct.acctIdX, acupOldAcct.acctIdX) || !eqU(acupNewAcct.activeStatus, acupOldAcct.activeStatus)
         || !eq(acupNewAcct.currBalX, acupOldAcct.currBalX) || !eq(acupNewAcct.creditLimitX, acupOldAcct.creditLimitX)
         || !eq(acupNewAcct.cashCreditLimitX, acupOldAcct.cashCreditLimitX)
         || !eq(acupNewAcct.getOpenDate(), acupOldAcct.getOpenDate())
         || !eq(acupNewAcct.getExpDate(), acupOldAcct.getExpDate())
         || !eq(acupNewAcct.getReissueDate(), acupOldAcct.getReissueDate())
         || !eq(acupNewAcct.currCycCreditX, acupOldAcct.currCycCreditX)
         || !eq(acupNewAcct.currCycDebitX, acupOldAcct.currCycDebitX)
         || !eqU(acupNewAcct.groupId, acupOldAcct.groupId)) { changeHasOccurred = true; return; }
        if (!eqU(acupNewCust.custIdX, acupOldCust.custIdX) || !eqU(acupNewCust.firstName, acupOldCust.firstName)
         || !eqU(acupNewCust.middleName, acupOldCust.middleName) || !eqU(acupNewCust.lastName, acupOldCust.lastName)
         || !eqU(acupNewCust.addrLine1, acupOldCust.addrLine1) || !eqU(acupNewCust.addrLine2, acupOldCust.addrLine2)
         || !eqU(acupNewCust.city, acupOldCust.city) || !eqU(acupNewCust.stateCd, acupOldCust.stateCd)
         || !eqU(acupNewCust.countryCd, acupOldCust.countryCd) || !eqU(acupNewCust.zip, acupOldCust.zip)
         || !eq(acupNewCust.phone1a, acupOldCust.phone1a) || !eq(acupNewCust.phone1b, acupOldCust.phone1b)
         || !eq(acupNewCust.phone1c, acupOldCust.phone1c) || !eq(acupNewCust.phone2a, acupOldCust.phone2a)
         || !eq(acupNewCust.phone2b, acupOldCust.phone2b) || !eq(acupNewCust.phone2c, acupOldCust.phone2c)
         || !eq(acupNewCust.getSsn(), acupOldCust.getSsn()) || !eqU(acupNewCust.govtIssuedId, acupOldCust.govtIssuedId)
         || !eq(acupNewCust.getDob(), acupOldCust.getDob()) || !eq(acupNewCust.eftAccountId, acupOldCust.eftAccountId)
         || !eqU(acupNewCust.priHolderInd, acupOldCust.priHolderInd)
         || !eq(acupNewCust.ficoScoreX, acupOldCust.ficoScoreX)) { changeHasOccurred = true; return; }
        wsReturnMsg = "No change detected with respect to values fetched.";
    }

    /** 1210-EDIT-ACCOUNT */
    private void editAccount1210() {
        flgAcctFilter = '0'; String id = acupNewAcct.acctIdX;
        if (isBlank(id)) { inputError = true; flgAcctFilter = 'B'; commarea.setCdemoAcctId(0); return; }
        if (!NUM_PAT.matcher(id.trim()).matches() || Long.parseLong(id.trim()) == 0) {
            inputError = true; if (wsReturnMsg.isEmpty()) wsReturnMsg = "Account Number if supplied must be a 11 digit Non-Zero Number";
            commarea.setCdemoAcctId(0); return;
        }
        commarea.setCdemoAcctId(Long.parseLong(id.trim())); flgAcctFilter = '1';
    }

    private char editMandatory(String n, String v) { if (isBlank(v)) { inputError=true; if(wsReturnMsg.isEmpty()) wsReturnMsg=n.trim()+" must be supplied."; return 'B'; } return '\0'; }
    private char editYesNo(String n, String v) { if(isBlank(v)){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be supplied.";return 'B';} String u=v.trim().toUpperCase(); if(!"Y".equals(u)&&!"N".equals(u)){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be Y or N.";return '0';} return '\0'; }
    private char editAlphaReqd(String n, String v) { if(isBlank(v)){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be supplied.";return 'B';} if(!ALPHA_PAT.matcher(v.trim()).matches()){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" can only contain alphabets and spaces";return '0';} return '\0'; }
    private char editAlphaOpt(String n, String v) { if(isBlank(v)) return '\0'; if(!ALPHA_PAT.matcher(v.trim()).matches()){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" can only contain alphabets and spaces";return '0';} return '\0'; }
    private char editNumReqd(String n, String v, int len) { if(isBlank(v)){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be supplied.";return 'B';} if(!NUM_PAT.matcher(v.trim()).matches()){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be numeric.";return '0';} return '\0'; }
    private char editSigned(String n, String v) { if(isBlank(v)){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be supplied";return 'B';} try{new BigDecimal(v.trim().replace(",",""));}catch(NumberFormatException e){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" is not valid";return '0';} return '\0'; }

    private String editPhone(String n, String a, String b, String c) {
        char fa='\0',fb='\0',fc='\0';
        if(isBlank(a)){inputError=true;fa='B';}else if(!NUM_PAT.matcher(a.trim()).matches()){inputError=true;fa='0';}
        if(isBlank(b)){inputError=true;fb='B';}else if(!NUM_PAT.matcher(b.trim()).matches()){inputError=true;fb='0';}
        if(isBlank(c)){inputError=true;fc='B';}else if(!NUM_PAT.matcher(c.trim()).matches()){inputError=true;fc='0';}
        if(inputError&&wsReturnMsg.isEmpty()) wsReturnMsg=n.trim()+" is not valid";
        return ""+fa+fb+fc;
    }

    private String editSsn() {
        char f1='\0',f2='\0',f3='\0';
        if(isBlank(acupNewCust.ssn1)){inputError=true;f1='B';}
        else if(!NUM_PAT.matcher(acupNewCust.ssn1.trim()).matches()){inputError=true;f1='0';}
        else{int p=Integer.parseInt(acupNewCust.ssn1.trim());if(p==0||p==666||p>=900){inputError=true;f1='0';}}
        if(isBlank(acupNewCust.ssn2)){inputError=true;f2='B';}
        else if(!NUM_PAT.matcher(acupNewCust.ssn2.trim()).matches()||Integer.parseInt(acupNewCust.ssn2.trim())==0){inputError=true;f2='0';}
        if(isBlank(acupNewCust.ssn3)){inputError=true;f3='B';}
        else if(!NUM_PAT.matcher(acupNewCust.ssn3.trim()).matches()||Integer.parseInt(acupNewCust.ssn3.trim())==0){inputError=true;f3='0';}
        if(inputError&&wsReturnMsg.isEmpty()) wsReturnMsg="SSN is not valid";
        return ""+f1+f2+f3;
    }

    private void editStateCd(String s) { if(!VALID_STATES.contains(s.trim().toUpperCase())){inputError=true;flgState='0';if(wsReturnMsg.isEmpty())wsReturnMsg="State code is not valid";} }
    private char editFico(String v) { try{int f=Integer.parseInt(v.trim());if(f<300||f>850){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg="FICO score must be between 300 and 850";return '0';}}catch(NumberFormatException e){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg="FICO score must be numeric";return '0';} return '\0'; }

    private String editDate(String n, String d) {
        if(isBlank(d)||d.length()<8){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg=n.trim()+" must be supplied";return "BBB";}
        char fy='\0',fm='\0',fd='\0';
        if(!NUM_PAT.matcher(d.substring(0,4)).matches()){fy='0';inputError=true;}
        try{int m=Integer.parseInt(d.substring(4,6));if(m<1||m>12){fm='0';inputError=true;}}catch(NumberFormatException e){fm='0';inputError=true;}
        try{int dy=Integer.parseInt(d.substring(6,8));if(dy<1||dy>31){fd='0';inputError=true;}}catch(NumberFormatException e){fd='0';inputError=true;}
        if(fy=='\0'&&fm=='\0'&&fd=='\0'){try{LocalDate.parse(d.substring(0,8),DateTimeFormatter.ofPattern("yyyyMMdd"));}catch(DateTimeParseException e){fd='0';inputError=true;}}
        if(inputError&&wsReturnMsg.isEmpty()) wsReturnMsg=n.trim()+" is not a valid date";
        return ""+fy+fm+fd;
    }

    private String editDob(String d) {
        try{LocalDate dob=LocalDate.parse(d.substring(0,8),DateTimeFormatter.ofPattern("yyyyMMdd"));
        if(!dob.isBefore(LocalDate.now())){inputError=true;if(wsReturnMsg.isEmpty())wsReturnMsg="Date of birth must be in the past";return "00\0";}}
        catch(Exception e){inputError=true;return "000";} return "\0\0\0";
    }

    /** 2000-DECIDE-ACTION (line 2562) */
    private void decideAction2000() {
        if (acupChangeAction == '\0') {
            // ACUP-DETAILS-NOT-FETCHED: user entered account ID, fetch data
            if (flgAcctFilter == '1') {
                // 9200: Get card xref by account
                getCardXrefByAcct9200();
                if (wsRespCd != 0) return;
                // 9300: Get account data
                getAcctDataByAcct9300();
                if (wsRespCd != 0) return;
                // 9400: Get customer data
                getCustDataByCust9400();
                if (wsRespCd != 0) return;
                // 9500: Store fetched data into old/new structures
                storeFetchedData9500();
                acupChangeAction = 'S';
                wsInfoMsg = "Details of selected account shown above";
            }
        } else if (acupChangeAction == 'E') {
            // Edits failed — stay in edit mode, show errors
            wsInfoMsg = "Update account details presented above.";
        } else if (acupChangeAction == 'N') {
            // Changes validated — check if user pressed F5 to confirm
            if (screenIn.containsKey("AID_PFK05")) {
                // 9600: Write processing (lock, check, rewrite both records)
                writeProcessing9600();
                if (wsRespCd == 0) {
                    acupChangeAction = 'C';
                    wsInfoMsg = "Changes committed to database";
                } else if (wsRespCd == 14) {
                    // Concurrent modification detected
                    acupChangeAction = 'L';
                    // wsReturnMsg already set by checkChangeInRec9700
                } else {
                    acupChangeAction = 'F';
                    wsReturnMsg = "Update of record failed";
                }
            } else {
                wsInfoMsg = "Changes validated.Press F5 to save";
            }
        } else if (acupChangeAction == 'S') {
            // Show details — user can now make changes
            acupChangeAction = 'E';
            wsInfoMsg = "Update account details presented above.";
        }
    }

    /** 3000-SEND-MAP (line 2649) */
    private void sendMap3000() {
        screenInit3100();
        setupScreenVars3200();
        setupInfomsg3250();
        setupScreenAttrs3300();
        setupInfomsgAttrs3390();
        sendScreen3400();
    }

    /** 3100-SCREEN-INIT (line 2668) */
    private void screenInit3100() {
        screenOut.clear();
        screenOut.put("TRNNAME", LIT_THISTRANID);
        screenOut.put("PGMNAME", LIT_THISPGM);
        screenOut.put("TITLE01", "CREDIT CARD DEMO APPLICATION");
        screenOut.put("TITLE02", "ACCOUNT UPDATE");
        wsCurrDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        screenOut.put("CURDATE", wsCurrDate);
        screenOut.put("INFOMSG", "");
        screenOut.put("ERRMSG", "");
    }

    /** 3200-SETUP-SCREEN-VARS (line 2698) */
    private void setupScreenVars3200() {
        if (acupChangeAction == '\0') {
            showInitialValues3201();
        } else if (acupChangeAction == 'S') {
            showOriginalValues3202();
        } else {
            showUpdatedValues3203();
        }
    }

    /** 3201-SHOW-INITIAL-VALUES (line 2731) — blank screen for fresh entry */
    private void showInitialValues3201() {
        screenOut.put("ACCTSIDO", ""); screenOut.put("ACSTTUSO", "");
        screenOut.put("ACRDLIMO", ""); screenOut.put("ACSHLIMO", "");
        screenOut.put("ACURBALO", ""); screenOut.put("ACRCYCRO", ""); screenOut.put("ACRCYDBO", "");
        screenOut.put("OPNYEARO", ""); screenOut.put("OPNMONO", ""); screenOut.put("OPNDAYO", "");
        screenOut.put("EXPYEARO", ""); screenOut.put("EXPMONO", ""); screenOut.put("EXPDAYO", "");
        screenOut.put("RISYEARO", ""); screenOut.put("RISMONO", ""); screenOut.put("RISDAYO", "");
        screenOut.put("AADDGRPO", ""); screenOut.put("ACSTNUMO", "");
        screenOut.put("ACTSSN1O", ""); screenOut.put("ACTSSN2O", ""); screenOut.put("ACTSSN3O", "");
        screenOut.put("DOBYEARO", ""); screenOut.put("DOBMONO", ""); screenOut.put("DOBDAYO", "");
        screenOut.put("ACSTFCOO", "");
        screenOut.put("ACSFNAMO", ""); screenOut.put("ACSMNAMO", ""); screenOut.put("ACSLNAMO", "");
        screenOut.put("ACSADL1O", ""); screenOut.put("ACSADL2O", "");
        screenOut.put("ACSCITYO", ""); screenOut.put("ACSSTTEO", "");
        screenOut.put("ACSCTRYO", ""); screenOut.put("ACSZIPCO", "");
        screenOut.put("ACSPH1AO", ""); screenOut.put("ACSPH1BO", ""); screenOut.put("ACSPH1CO", "");
        screenOut.put("ACSPH2AO", ""); screenOut.put("ACSPH2BO", ""); screenOut.put("ACSPH2CO", "");
        screenOut.put("ACSGOVTO", ""); screenOut.put("ACSEFTCO", ""); screenOut.put("ACSPFLGO", "");
    }

    /** 3202-SHOW-ORIGINAL-VALUES (line 2787) — show fetched data */
    private void showOriginalValues3202() {
        populateScreenFromAcctCust(acupOldAcct, acupOldCust);
    }

    /** 3203-SHOW-UPDATED-VALUES (line 2870) — show user-modified data */
    private void showUpdatedValues3203() {
        populateScreenFromAcctCust(acupNewAcct, acupNewCust);
    }

    /** Helper: populate screen output from AcctData/CustData */
    private void populateScreenFromAcctCust(AcctData acct, CustData cust) {
        screenOut.put("ACCTSIDO", acct.acctIdX); screenOut.put("ACSTTUSO", acct.activeStatus);
        screenOut.put("ACRDLIMO", fmtCur(acct.creditLimitN)); screenOut.put("ACSHLIMO", fmtCur(acct.cashCreditLimitN));
        screenOut.put("ACURBALO", fmtCur(acct.currBalN)); screenOut.put("ACRCYCRO", fmtCur(acct.currCycCreditN));
        screenOut.put("ACRCYDBO", fmtCur(acct.currCycDebitN));
        screenOut.put("OPNYEARO", acct.openYear); screenOut.put("OPNMONO", acct.openMon); screenOut.put("OPNDAYO", acct.openDay);
        screenOut.put("EXPYEARO", acct.expYear); screenOut.put("EXPMONO", acct.expMon); screenOut.put("EXPDAYO", acct.expDay);
        screenOut.put("RISYEARO", acct.reissueYear); screenOut.put("RISMONO", acct.reissueMon); screenOut.put("RISDAYO", acct.reissueDay);
        screenOut.put("AADDGRPO", acct.groupId); screenOut.put("ACSTNUMO", cust.custIdX);
        screenOut.put("ACTSSN1O", cust.ssn1); screenOut.put("ACTSSN2O", cust.ssn2); screenOut.put("ACTSSN3O", cust.ssn3);
        screenOut.put("DOBYEARO", cust.dobYear); screenOut.put("DOBMONO", cust.dobMon); screenOut.put("DOBDAYO", cust.dobDay);
        screenOut.put("ACSTFCOO", cust.ficoScoreX);
        screenOut.put("ACSFNAMO", cust.firstName); screenOut.put("ACSMNAMO", cust.middleName); screenOut.put("ACSLNAMO", cust.lastName);
        screenOut.put("ACSADL1O", cust.addrLine1); screenOut.put("ACSADL2O", cust.addrLine2);
        screenOut.put("ACSCITYO", cust.city); screenOut.put("ACSSTTEO", cust.stateCd);
        screenOut.put("ACSCTRYO", cust.countryCd); screenOut.put("ACSZIPCO", cust.zip);
        screenOut.put("ACSPH1AO", cust.phone1a); screenOut.put("ACSPH1BO", cust.phone1b); screenOut.put("ACSPH1CO", cust.phone1c);
        screenOut.put("ACSPH2AO", cust.phone2a); screenOut.put("ACSPH2BO", cust.phone2b); screenOut.put("ACSPH2CO", cust.phone2c);
        screenOut.put("ACSGOVTO", cust.govtIssuedId); screenOut.put("ACSEFTCO", cust.eftAccountId); screenOut.put("ACSPFLGO", cust.priHolderInd);
    }

    /** 3250-SETUP-INFOMSG (line 2955) */
    private void setupInfomsg3250() {
        if (acupChangeAction == '\0') {
            wsInfoMsg = "Enter or update id of account to update";
        } else if (acupChangeAction == 'S') {
            wsInfoMsg = "Details of selected account shown above";
        } else if (acupChangeAction == 'E') {
            wsInfoMsg = "Update account details presented above.";
        } else if (acupChangeAction == 'N') {
            wsInfoMsg = "Changes validated.Press F5 to save";
        } else if (acupChangeAction == 'C') {
            wsInfoMsg = "Changes committed to database";
        } else if (acupChangeAction == 'L' || acupChangeAction == 'F') {
            wsInfoMsg = "Changes unsuccessful. Please try again";
        }
        screenOut.put("INFOMSG", wsInfoMsg);
        screenOut.put("ERRMSG", wsReturnMsg);
    }

    /** 3300-SETUP-SCREEN-ATTRS (line 2986) — set field protection attributes */
    private void setupScreenAttrs3300() {
        if (acupChangeAction == '\0') {
            protectAllAttrs3310();
            // Only account ID is unprotected for initial search
            screenOut.put("ACCTSIDA", "UNPROT");
        } else if (acupChangeAction == 'S' || acupChangeAction == 'E') {
            protectAllAttrs3310();
            unprotectFewAttrs3320();
        } else if (acupChangeAction == 'N') {
            protectAllAttrs3310();
            // All protected — waiting for F5 confirmation
        } else {
            protectAllAttrs3310();
        }
        // Set error highlighting on fields with validation errors
        if (inputError) {
            if (flgAcctStatus == '0' || flgAcctStatus == 'B') screenOut.put("ACSTTUSA", "BRT");
            if (flgCreditLimit == '0' || flgCreditLimit == 'B') screenOut.put("ACRDLIMA", "BRT");
            if (flgCashCreditLimit == '0' || flgCashCreditLimit == 'B') screenOut.put("ACSHLIMA", "BRT");
            if (flgCurrBal == '0' || flgCurrBal == 'B') screenOut.put("ACURBALA", "BRT");
            if (flgCurrCycCredit == '0' || flgCurrCycCredit == 'B') screenOut.put("ACRCYCRA", "BRT");
            if (flgCurrCycDebit == '0' || flgCurrCycDebit == 'B') screenOut.put("ACRCYDBA", "BRT");
            if (flgFicoScore == '0' || flgFicoScore == 'B') screenOut.put("ACSTFCOA", "BRT");
            if (flgFirstName == '0' || flgFirstName == 'B') screenOut.put("ACSFNAMA", "BRT");
            if (flgMiddleName == '0') screenOut.put("ACSMNAMA", "BRT");
            if (flgLastName == '0' || flgLastName == 'B') screenOut.put("ACSLNAMA", "BRT");
            if (flgAddrLine1 == '0' || flgAddrLine1 == 'B') screenOut.put("ACSADL1A", "BRT");
            if (flgCity == '0' || flgCity == 'B') screenOut.put("ACSCITYA", "BRT");
            if (flgState == '0' || flgState == 'B') screenOut.put("ACSSTTEA", "BRT");
            if (flgZipcode == '0' || flgZipcode == 'B') screenOut.put("ACSZIPCA", "BRT");
            if (flgCountry == '0' || flgCountry == 'B') screenOut.put("ACSCTRYA", "BRT");
            if (flgEftAccountId == '0' || flgEftAccountId == 'B') screenOut.put("ACSEFTCA", "BRT");
            if (flgPriCardholder == '0' || flgPriCardholder == 'B') screenOut.put("ACSPFLGA", "BRT");
            // Date field highlighting
            if (flgOpenDate.charAt(0) != '\0') screenOut.put("OPNYEARA", "BRT");
            if (flgOpenDate.length() > 1 && flgOpenDate.charAt(1) != '\0') screenOut.put("OPNMONA", "BRT");
            if (flgOpenDate.length() > 2 && flgOpenDate.charAt(2) != '\0') screenOut.put("OPNDAYA", "BRT");
            if (flgExpiryDate.charAt(0) != '\0') screenOut.put("EXPYEARA", "BRT");
            if (flgExpiryDate.length() > 1 && flgExpiryDate.charAt(1) != '\0') screenOut.put("EXPMONA", "BRT");
            if (flgExpiryDate.length() > 2 && flgExpiryDate.charAt(2) != '\0') screenOut.put("EXPDAYA", "BRT");
            if (flgReissueDate.charAt(0) != '\0') screenOut.put("RISYEARA", "BRT");
            if (flgDtOfBirth.charAt(0) != '\0') screenOut.put("DOBYEARA", "BRT");
            // Phone highlighting
            if (flgPhone1.charAt(0) != '\0') screenOut.put("ACSPH1AA", "BRT");
            if (flgPhone1.length() > 1 && flgPhone1.charAt(1) != '\0') screenOut.put("ACSPH1BA", "BRT");
            if (flgPhone1.length() > 2 && flgPhone1.charAt(2) != '\0') screenOut.put("ACSPH1CA", "BRT");
            if (flgPhone2.charAt(0) != '\0') screenOut.put("ACSPH2AA", "BRT");
            // SSN highlighting
            if (flgSsn.charAt(0) != '\0') screenOut.put("ACTSSN1A", "BRT");
            if (flgSsn.length() > 1 && flgSsn.charAt(1) != '\0') screenOut.put("ACTSSN2A", "BRT");
            if (flgSsn.length() > 2 && flgSsn.charAt(2) != '\0') screenOut.put("ACTSSN3A", "BRT");
        }
    }

    /** 3310-PROTECT-ALL-ATTRS (line 3441) — set all fields to protected */
    private void protectAllAttrs3310() {
        String[] fields = {"ACCTSIDA","ACSTTUSA","ACRDLIMA","ACSHLIMA","ACURBALA",
            "ACRCYCRA","ACRCYDBA","OPNYEARA","OPNMONA","OPNDAYA","EXPYEARA","EXPMONA",
            "EXPDAYA","RISYEARA","RISMONA","RISDAYA","AADDGRPA","ACSTNUMA",
            "ACTSSN1A","ACTSSN2A","ACTSSN3A","DOBYEARA","DOBMONA","DOBDAYA",
            "ACSTFCOA","ACSFNAMA","ACSMNAMA","ACSLNAMA","ACSADL1A","ACSADL2A",
            "ACSCITYA","ACSSTTEA","ACSCTRYA","ACSZIPCA",
            "ACSPH1AA","ACSPH1BA","ACSPH1CA","ACSPH2AA","ACSPH2BA","ACSPH2CA",
            "ACSGOVTA","ACSEFTCA","ACSPFLGA"};
        for (String f : fields) screenOut.put(f, "PROT");
    }

    /** 3320-UNPROTECT-FEW-ATTRS (line 3500) — unprotect editable fields */
    private void unprotectFewAttrs3320() {
        String[] fields = {"ACSTTUSA","ACRDLIMA","ACSHLIMA","ACURBALA",
            "ACRCYCRA","ACRCYDBA","OPNYEARA","OPNMONA","OPNDAYA","EXPYEARA","EXPMONA",
            "EXPDAYA","RISYEARA","RISMONA","RISDAYA","AADDGRPA",
            "ACTSSN1A","ACTSSN2A","ACTSSN3A","DOBYEARA","DOBMONA","DOBDAYA",
            "ACSTFCOA","ACSFNAMA","ACSMNAMA","ACSLNAMA","ACSADL1A","ACSADL2A",
            "ACSCITYA","ACSSTTEA","ACSCTRYA","ACSZIPCA",
            "ACSPH1AA","ACSPH1BA","ACSPH1CA","ACSPH2AA","ACSPH2BA","ACSPH2CA",
            "ACSGOVTA","ACSEFTCA","ACSPFLGA"};
        for (String f : fields) screenOut.put(f, "UNPROT");
    }

    /** 3390-SETUP-INFOMSG-ATTRS (line 3566) */
    private void setupInfomsgAttrs3390() {
        if (!wsInfoMsg.isEmpty()) screenOut.put("INFOMSG_ATTR", "BRT");
        if (!wsReturnMsg.isEmpty()) screenOut.put("ERRMSG_ATTR", "BRT");
    }

    /** 3400-SEND-SCREEN (line 3589) — EXEC CICS SEND MAP */
    private void sendScreen3400() {
        LOG.debug("SEND MAP {} MAPSET {}", LIT_THISMAP, LIT_THISMAPSET);
    }

    // ================================================================
    // 9000-SERIES: FILE I/O PARAGRAPHS (lines 3608-4200)
    // ================================================================

    /** 9000-READ-ACCT (line 3608) — READ ACCTDAT with RIDFLD */
    private void readAcct9000() {
        long id = commarea.getCdemoAcctId();
        wsCardRidAcctId = id;
        errorOpname = "READ"; errorFile = LIT_ACCTFILENAME;
        // EXEC CICS READ DATASET(LIT-ACCTFILENAME) INTO(ACCT-UPDATE-RECORD)
        //   RIDFLD(CDEMO-ACCT-ID) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
        CVACT01Y r = acctFile.get(id);
        if (r == null) {
            wsRespCd = 13; wsReasCd = 0;
            wsReturnMsg = "Did not find this account in account master file";
            foundAcctInMaster = false;
            return;
        }
        wsRespCd = 0; wsReasCd = 0; foundAcctInMaster = true;
        // Copy file record to ACCT-UPDATE-RECORD
        acctUpdateId = r.getAcctId();
        acctUpdateActiveStatus = s(r.getAcctActiveStatus());
        acctUpdateCurrBal = r.getAcctCurrBal();
        acctUpdateCreditLimit = r.getAcctCreditLimit();
        acctUpdateCashCreditLimit = r.getAcctCashCreditLimit();
        acctUpdateOpenDate = s(r.getAcctOpenDate());
        acctUpdateExpiraionDate = s(r.getAcctExpiraionDate());
        acctUpdateReissueDate = s(r.getAcctReissueDate());
        acctUpdateCurrCycCredit = r.getAcctCurrCycCredit();
        acctUpdateCurrCycDebit = r.getAcctCurrCycDebit();
        acctUpdateGroupId = s(r.getAcctGroupId());
        // Also copy to acctRecord for downstream use
        acctRecord.setAcctId(r.getAcctId()); acctRecord.setAcctActiveStatus(r.getAcctActiveStatus());
        acctRecord.setAcctCurrBal(r.getAcctCurrBal()); acctRecord.setAcctCreditLimit(r.getAcctCreditLimit());
        acctRecord.setAcctCashCreditLimit(r.getAcctCashCreditLimit()); acctRecord.setAcctOpenDate(r.getAcctOpenDate());
        acctRecord.setAcctExpiraionDate(r.getAcctExpiraionDate()); acctRecord.setAcctReissueDate(r.getAcctReissueDate());
        acctRecord.setAcctCurrCycCredit(r.getAcctCurrCycCredit()); acctRecord.setAcctCurrCycDebit(r.getAcctCurrCycDebit());
        acctRecord.setAcctGroupId(r.getAcctGroupId());
    }

    /** 9200-GETCARDXREF-BYACCT (line 3650) — READ CXACAIX for card xref by account */
    private void getCardXrefByAcct9200() {
        errorOpname = "READ"; errorFile = LIT_CARDXREFNAME_ACCT_PATH;
        wsCardRidAcctId = commarea.getCdemoAcctId();
        // EXEC CICS READ DATASET(LIT-CARDXREFNAME-ACCT-PATH) INTO(CARD-XREF-RECORD)
        //   RIDFLD(WS-CARD-RID-ACCT-ID) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
        CVACT03Y xref = xrefFile.get(wsCardRidAcctId);
        if (xref == null) {
            wsRespCd = 13; wsReasCd = 0;
            wsReturnMsg = "Did not find this account in account card xref file";
            return;
        }
        wsRespCd = 0; wsReasCd = 0;
        wsCardRidCustId = xref.getXrefCustId();
        wsCardRidCardnum = s(xref.getXrefCardNum());
        LOG.debug("9200: Found xref for acct {}: cust={}, card={}", wsCardRidAcctId, wsCardRidCustId, wsCardRidCardnum);
    }

    /** 9300-GETACCTDATA-BYACCT (line 3701) — READ ACCTDAT for account data */
    private void getAcctDataByAcct9300() {
        errorOpname = "READ"; errorFile = LIT_ACCTFILENAME;
        // EXEC CICS READ DATASET(LIT-ACCTFILENAME) INTO(ACCT-UPDATE-RECORD)
        //   RIDFLD(CDEMO-ACCT-ID) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
        CVACT01Y r = acctFile.get(commarea.getCdemoAcctId());
        if (r == null) {
            wsRespCd = 13; wsReasCd = 0;
            wsReturnMsg = "Did not find this account in account master file";
            foundAcctInMaster = false;
            return;
        }
        wsRespCd = 0; wsReasCd = 0; foundAcctInMaster = true;
        acctUpdateId = r.getAcctId();
        acctUpdateActiveStatus = s(r.getAcctActiveStatus());
        acctUpdateCurrBal = r.getAcctCurrBal();
        acctUpdateCreditLimit = r.getAcctCreditLimit();
        acctUpdateCashCreditLimit = r.getAcctCashCreditLimit();
        acctUpdateOpenDate = s(r.getAcctOpenDate());
        acctUpdateExpiraionDate = s(r.getAcctExpiraionDate());
        acctUpdateReissueDate = s(r.getAcctReissueDate());
        acctUpdateCurrCycCredit = r.getAcctCurrCycCredit();
        acctUpdateCurrCycDebit = r.getAcctCurrCycDebit();
        acctUpdateGroupId = s(r.getAcctGroupId());
        acctRecord.setAcctId(r.getAcctId()); acctRecord.setAcctActiveStatus(r.getAcctActiveStatus());
        acctRecord.setAcctCurrBal(r.getAcctCurrBal()); acctRecord.setAcctCreditLimit(r.getAcctCreditLimit());
        acctRecord.setAcctCashCreditLimit(r.getAcctCashCreditLimit()); acctRecord.setAcctOpenDate(r.getAcctOpenDate());
        acctRecord.setAcctExpiraionDate(r.getAcctExpiraionDate()); acctRecord.setAcctReissueDate(r.getAcctReissueDate());
        acctRecord.setAcctCurrCycCredit(r.getAcctCurrCycCredit()); acctRecord.setAcctCurrCycDebit(r.getAcctCurrCycDebit());
        acctRecord.setAcctGroupId(r.getAcctGroupId());
    }

    /** 9400-GETCUSTDATA-BYCUST (line 3752) — READ CUSTDAT for customer data */
    private void getCustDataByCust9400() {
        errorOpname = "READ"; errorFile = LIT_CUSTFILENAME;
        // EXEC CICS READ DATASET(LIT-CUSTFILENAME) INTO(CUST-UPDATE-RECORD)
        //   RIDFLD(WS-CARD-RID-CUST-ID) RESP(WS-RESP-CD) RESP2(WS-REAS-CD)
        CVCUS01Y c = custFile.get(wsCardRidCustId);
        if (c == null) {
            wsRespCd = 13; wsReasCd = 0;
            wsReturnMsg = "Did not find associated customer in master file";
            foundCustInMaster = false;
            return;
        }
        wsRespCd = 0; wsReasCd = 0; foundCustInMaster = true;
        custUpdateId = c.getCustId();
        custUpdateFirstName = s(c.getCustFirstName()); custUpdateMiddleName = s(c.getCustMiddleName());
        custUpdateLastName = s(c.getCustLastName());
        custUpdateAddrLine1 = s(c.getCustAddrLine1()); custUpdateAddrLine2 = s(c.getCustAddrLine2());
        custUpdateAddrLine3 = s(c.getCustAddrLine3());
        custUpdateAddrStateCd = s(c.getCustAddrStateCd()); custUpdateAddrCountryCd = s(c.getCustAddrCountryCd());
        custUpdateAddrZip = s(c.getCustAddrZip());
        custUpdatePhoneNum1 = s(c.getCustPhoneNum1()); custUpdatePhoneNum2 = s(c.getCustPhoneNum2());
        custUpdateSsn = c.getCustSsn();
        custUpdateGovtIssuedId = s(c.getCustGovtIssuedId());
        custUpdateDobYyyyMmDd = s(c.getCustDobYyyyMmDd());
        custUpdateEftAccountId = s(c.getCustEftAccountId());
        custUpdatePriCardInd = s(c.getCustPriCardHolderInd());
        custUpdateFicoCreditScore = c.getCustFicoCreditScore();
        // Also copy to custRecord
        custRecord.setCustId(c.getCustId()); custRecord.setCustFirstName(c.getCustFirstName());
        custRecord.setCustMiddleName(c.getCustMiddleName()); custRecord.setCustLastName(c.getCustLastName());
        custRecord.setCustAddrLine1(c.getCustAddrLine1()); custRecord.setCustAddrLine2(c.getCustAddrLine2());
        custRecord.setCustAddrLine3(c.getCustAddrLine3()); custRecord.setCustAddrStateCd(c.getCustAddrStateCd());
        custRecord.setCustAddrCountryCd(c.getCustAddrCountryCd()); custRecord.setCustAddrZip(c.getCustAddrZip());
        custRecord.setCustPhoneNum1(c.getCustPhoneNum1()); custRecord.setCustPhoneNum2(c.getCustPhoneNum2());
        custRecord.setCustSsn(c.getCustSsn()); custRecord.setCustGovtIssuedId(c.getCustGovtIssuedId());
        custRecord.setCustDobYyyyMmDd(c.getCustDobYyyyMmDd()); custRecord.setCustEftAccountId(c.getCustEftAccountId());
        custRecord.setCustPriCardHolderInd(c.getCustPriCardHolderInd()); custRecord.setCustFicoCreditScore(c.getCustFicoCreditScore());
    }

    /** 9500-STORE-FETCHED-DATA (line 3801) — copy fetched records to old/new structures */
    private void storeFetchedData9500() {
        // Copy ACCT-UPDATE-RECORD to ACUP-OLD-ACCT-DATA
        acupOldAcct.acctIdX = String.format("%011d", acctUpdateId);
        acupOldAcct.activeStatus = acctUpdateActiveStatus;
        acupOldAcct.creditLimitN = acctUpdateCreditLimit;
        acupOldAcct.creditLimitX = acctUpdateCreditLimit.toPlainString();
        acupOldAcct.cashCreditLimitN = acctUpdateCashCreditLimit;
        acupOldAcct.cashCreditLimitX = acctUpdateCashCreditLimit.toPlainString();
        acupOldAcct.currBalN = acctUpdateCurrBal;
        acupOldAcct.currBalX = acctUpdateCurrBal.toPlainString();
        acupOldAcct.currCycCreditN = acctUpdateCurrCycCredit;
        acupOldAcct.currCycCreditX = acctUpdateCurrCycCredit.toPlainString();
        acupOldAcct.currCycDebitN = acctUpdateCurrCycDebit;
        acupOldAcct.currCycDebitX = acctUpdateCurrCycDebit.toPlainString();
        if (acctUpdateOpenDate.length() >= 8) {
            acupOldAcct.openYear = acctUpdateOpenDate.substring(0, 4);
            acupOldAcct.openMon = acctUpdateOpenDate.substring(4, 6);
            acupOldAcct.openDay = acctUpdateOpenDate.substring(6, 8);
        }
        if (acctUpdateExpiraionDate.length() >= 8) {
            acupOldAcct.expYear = acctUpdateExpiraionDate.substring(0, 4);
            acupOldAcct.expMon = acctUpdateExpiraionDate.substring(4, 6);
            acupOldAcct.expDay = acctUpdateExpiraionDate.substring(6, 8);
        }
        if (acctUpdateReissueDate.length() >= 8) {
            acupOldAcct.reissueYear = acctUpdateReissueDate.substring(0, 4);
            acupOldAcct.reissueMon = acctUpdateReissueDate.substring(4, 6);
            acupOldAcct.reissueDay = acctUpdateReissueDate.substring(6, 8);
        }
        acupOldAcct.groupId = acctUpdateGroupId;

        // Copy CUST-UPDATE-RECORD to ACUP-OLD-CUST-DATA
        acupOldCust.custIdX = String.format("%09d", custUpdateId);
        acupOldCust.firstName = custUpdateFirstName;
        acupOldCust.middleName = custUpdateMiddleName;
        acupOldCust.lastName = custUpdateLastName;
        acupOldCust.addrLine1 = custUpdateAddrLine1;
        acupOldCust.addrLine2 = custUpdateAddrLine2;
        acupOldCust.city = custUpdateAddrLine3;
        acupOldCust.stateCd = custUpdateAddrStateCd;
        acupOldCust.countryCd = custUpdateAddrCountryCd;
        acupOldCust.zip = custUpdateAddrZip;
        String ssn = String.format("%09d", custUpdateSsn);
        acupOldCust.ssn1 = ssn.substring(0, 3);
        acupOldCust.ssn2 = ssn.substring(3, 5);
        acupOldCust.ssn3 = ssn.substring(5, 9);
        acupOldCust.govtIssuedId = custUpdateGovtIssuedId;
        if (custUpdateDobYyyyMmDd.length() >= 8) {
            acupOldCust.dobYear = custUpdateDobYyyyMmDd.substring(0, 4);
            acupOldCust.dobMon = custUpdateDobYyyyMmDd.substring(4, 6);
            acupOldCust.dobDay = custUpdateDobYyyyMmDd.substring(6, 8);
        }
        acupOldCust.eftAccountId = custUpdateEftAccountId;
        acupOldCust.priHolderInd = custUpdatePriCardInd;
        acupOldCust.ficoScoreX = String.format("%03d", custUpdateFicoCreditScore);
        parsePhone(custUpdatePhoneNum1, acupOldCust, true);
        parsePhone(custUpdatePhoneNum2, acupOldCust, false);

        // Copy old to new
        acupNewAcct.copyFrom(acupOldAcct);
        acupNewCust.copyFrom(acupOldCust);
    }

    /** 9600-WRITE-PROCESSING (line 3888) — REWRITE both account and customer records */
    private void writeProcessing9600() {
        // Step 1: READ with UPDATE (lock) the account record
        errorOpname = "READ-UPD"; errorFile = LIT_ACCTFILENAME;
        long acctId = commarea.getCdemoAcctId();
        CVACT01Y r = acctFile.get(acctId);
        if (r == null) {
            wsRespCd = 13; wsReasCd = 0;
            wsReturnMsg = "Could not lock account record for update";
            return;
        }
        // Step 2: Check for concurrent modification (9700)
        checkChangeInRec9700(r);
        if (wsRespCd != 0) return;

        // Step 3: REWRITE account record with new values
        errorOpname = "REWRITE"; errorFile = LIT_ACCTFILENAME;
        r.setAcctActiveStatus(s(acupNewAcct.activeStatus));
        r.setAcctCreditLimit(acupNewAcct.creditLimitN);
        r.setAcctCashCreditLimit(acupNewAcct.cashCreditLimitN);
        r.setAcctCurrBal(acupNewAcct.currBalN);
        r.setAcctCurrCycCredit(acupNewAcct.currCycCreditN);
        r.setAcctCurrCycDebit(acupNewAcct.currCycDebitN);
        r.setAcctOpenDate(acupNewAcct.getOpenDate());
        r.setAcctExpiraionDate(acupNewAcct.getExpDate());
        r.setAcctReissueDate(acupNewAcct.getReissueDate());
        r.setAcctGroupId(s(acupNewAcct.groupId));
        acctFile.put(acctId, r);
        LOG.info("9600: Account {} rewritten", acctId);

        // Step 4: READ with UPDATE (lock) the customer record
        errorOpname = "READ-UPD"; errorFile = LIT_CUSTFILENAME;
        CVACT03Y xref = xrefFile.get(acctId);
        if (xref == null) { wsRespCd = 13; wsReturnMsg = "Could not lock customer record for update"; return; }
        long custId = xref.getXrefCustId();
        CVCUS01Y c = custFile.get(custId);
        if (c == null) { wsRespCd = 13; wsReturnMsg = "Could not lock customer record for update"; return; }

        // Step 5: REWRITE customer record with new values
        errorOpname = "REWRITE"; errorFile = LIT_CUSTFILENAME;
        c.setCustFirstName(s(acupNewCust.firstName));
        c.setCustMiddleName(s(acupNewCust.middleName));
        c.setCustLastName(s(acupNewCust.lastName));
        c.setCustAddrLine1(s(acupNewCust.addrLine1));
        c.setCustAddrLine2(s(acupNewCust.addrLine2));
        c.setCustAddrLine3(s(acupNewCust.city));
        c.setCustAddrStateCd(s(acupNewCust.stateCd));
        c.setCustAddrCountryCd(s(acupNewCust.countryCd));
        c.setCustAddrZip(s(acupNewCust.zip));
        c.setCustPhoneNum1("(" + s(acupNewCust.phone1a) + ")" + s(acupNewCust.phone1b) + "-" + s(acupNewCust.phone1c));
        c.setCustPhoneNum2("(" + s(acupNewCust.phone2a) + ")" + s(acupNewCust.phone2b) + "-" + s(acupNewCust.phone2c));
        try { c.setCustSsn(Integer.parseInt(s(acupNewCust.ssn1) + s(acupNewCust.ssn2) + s(acupNewCust.ssn3))); }
        catch (NumberFormatException e) { c.setCustSsn(0); }
        c.setCustGovtIssuedId(s(acupNewCust.govtIssuedId));
        c.setCustDobYyyyMmDd(acupNewCust.getDob());
        c.setCustEftAccountId(s(acupNewCust.eftAccountId));
        c.setCustPriCardHolderInd(s(acupNewCust.priHolderInd));
        try { c.setCustFicoCreditScore(Integer.parseInt(s(acupNewCust.ficoScoreX))); }
        catch (NumberFormatException e) { c.setCustFicoCreditScore(0); }
        custFile.put(custId, c);
        wsRespCd = 0; wsReasCd = 0;
        LOG.info("9600: Customer {} rewritten", custId);
    }

    /** 9700-CHECK-CHANGE-IN-REC (line 4109) — detect concurrent modification */
    private void checkChangeInRec9700(CVACT01Y currentRec) {
        wsRespCd = 0;
        // Compare current DB values against what we originally fetched (acupOldAcct)
        if (!s(currentRec.getAcctActiveStatus()).equals(acupOldAcct.activeStatus)) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (currentRec.getAcctCreditLimit().compareTo(acupOldAcct.creditLimitN) != 0) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (currentRec.getAcctCashCreditLimit().compareTo(acupOldAcct.cashCreditLimitN) != 0) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (currentRec.getAcctCurrBal().compareTo(acupOldAcct.currBalN) != 0) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (!s(currentRec.getAcctOpenDate()).equals(acupOldAcct.getOpenDate())) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (!s(currentRec.getAcctExpiraionDate()).equals(acupOldAcct.getExpDate())) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (!s(currentRec.getAcctReissueDate()).equals(acupOldAcct.getReissueDate())) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (currentRec.getAcctCurrCycCredit().compareTo(acupOldAcct.currCycCreditN) != 0) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (currentRec.getAcctCurrCycDebit().compareTo(acupOldAcct.currCycDebitN) != 0) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
        if (!s(currentRec.getAcctGroupId()).trim().equals(s(acupOldAcct.groupId).trim())) {
            wsRespCd = 14; wsReturnMsg = "Record changed by some one else. Please review"; return;
        }
    }

    /** ABEND-ROUTINE (line 4203) */
    private void abendRoutine(Exception e) {
        LOG.error("ABEND in {}: RESP={}, REAS={}", LIT_THISPGM, wsRespCd, wsReasCd, e);
        wsReturnMsg = "File Error: " + errorOpname + " on " + errorFile
            + " returned RESP " + wsRespCd + ",RESP2 " + wsReasCd;
    }

    private void copyRecordToOld() {
        acupOldAcct.acctIdX = String.valueOf(acctRecord.getAcctId());
        acupOldAcct.activeStatus = acctRecord.getAcctActiveStatus();
        acupOldAcct.creditLimitX = acctRecord.getAcctCreditLimit().toPlainString(); acupOldAcct.creditLimitN = acctRecord.getAcctCreditLimit();
        acupOldAcct.cashCreditLimitX = acctRecord.getAcctCashCreditLimit().toPlainString(); acupOldAcct.cashCreditLimitN = acctRecord.getAcctCashCreditLimit();
        acupOldAcct.currBalX = acctRecord.getAcctCurrBal().toPlainString(); acupOldAcct.currBalN = acctRecord.getAcctCurrBal();
        acupOldAcct.currCycCreditX = acctRecord.getAcctCurrCycCredit().toPlainString(); acupOldAcct.currCycCreditN = acctRecord.getAcctCurrCycCredit();
        acupOldAcct.currCycDebitX = acctRecord.getAcctCurrCycDebit().toPlainString(); acupOldAcct.currCycDebitN = acctRecord.getAcctCurrCycDebit();
        String od = s(acctRecord.getAcctOpenDate()); if (od.length()>=8) { acupOldAcct.openYear=od.substring(0,4); acupOldAcct.openMon=od.substring(4,6); acupOldAcct.openDay=od.substring(6,8); }
        String ed = s(acctRecord.getAcctExpiraionDate()); if (ed.length()>=8) { acupOldAcct.expYear=ed.substring(0,4); acupOldAcct.expMon=ed.substring(4,6); acupOldAcct.expDay=ed.substring(6,8); }
        String rd = s(acctRecord.getAcctReissueDate()); if (rd.length()>=8) { acupOldAcct.reissueYear=rd.substring(0,4); acupOldAcct.reissueMon=rd.substring(4,6); acupOldAcct.reissueDay=rd.substring(6,8); }
        acupOldAcct.groupId = acctRecord.getAcctGroupId();
        acupOldCust.custIdX = String.valueOf(custRecord.getCustId());
        acupOldCust.firstName = custRecord.getCustFirstName(); acupOldCust.middleName = custRecord.getCustMiddleName(); acupOldCust.lastName = custRecord.getCustLastName();
        acupOldCust.addrLine1 = custRecord.getCustAddrLine1(); acupOldCust.addrLine2 = custRecord.getCustAddrLine2(); acupOldCust.city = custRecord.getCustAddrLine3();
        acupOldCust.stateCd = custRecord.getCustAddrStateCd(); acupOldCust.countryCd = custRecord.getCustAddrCountryCd(); acupOldCust.zip = custRecord.getCustAddrZip();
        String ssn = String.format("%09d", custRecord.getCustSsn()); acupOldCust.ssn1=ssn.substring(0,3); acupOldCust.ssn2=ssn.substring(3,5); acupOldCust.ssn3=ssn.substring(5,9);
        acupOldCust.govtIssuedId = custRecord.getCustGovtIssuedId();
        String dob = s(custRecord.getCustDobYyyyMmDd()); if (dob.length()>=8) { acupOldCust.dobYear=dob.substring(0,4); acupOldCust.dobMon=dob.substring(4,6); acupOldCust.dobDay=dob.substring(6,8); }
        acupOldCust.eftAccountId = custRecord.getCustEftAccountId(); acupOldCust.priHolderInd = custRecord.getCustPriCardHolderInd();
        acupOldCust.ficoScoreX = String.format("%03d", custRecord.getCustFicoCreditScore());
        parsePhone(custRecord.getCustPhoneNum1(), acupOldCust, true); parsePhone(custRecord.getCustPhoneNum2(), acupOldCust, false);
    }

    private void copyRecordToNew() { acupNewAcct.copyFrom(acupOldAcct); acupNewCust.copyFrom(acupOldCust); }
    private void resetProgCommarea() { acupChangeAction='\0'; acupOldAcct.clear(); acupOldCust.clear(); acupNewAcct.clear(); acupNewCust.clear(); }
    private void resetNonKeyFlags() { flgAcctStatus='\0'; flgCreditLimit='\0'; flgCashCreditLimit='\0'; flgCurrBal='\0'; flgCurrCycCredit='\0'; flgCurrCycDebit='\0'; flgOpenDate="\0\0\0"; flgExpiryDate="\0\0\0"; flgReissueDate="\0\0\0"; flgDtOfBirth="\0\0\0"; flgFicoScore='\0'; flgFirstName='\0'; flgMiddleName='\0'; flgLastName='\0'; flgAddrLine1='\0'; flgCity='\0'; flgState='\0'; flgZipcode='\0'; flgCountry='\0'; flgPhone1="\0\0\0"; flgPhone2="\0\0\0"; flgEftAccountId='\0'; flgPriCardholder='\0'; flgSsn="\0\0\0"; }

    // --- Utility ---
    private String sf(String name) { return screenIn.getOrDefault(name, ""); }
    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
    private boolean eq(String a, String b) { return s(a).equals(s(b)); }
    private boolean eqU(String a, String b) { return s(a).trim().toUpperCase().equals(s(b).trim().toUpperCase()); }
    private String s(String v) { return v == null ? "" : v; }
    private boolean isDateOk(String f) { return f != null && f.equals("\0\0\0"); }
    private BigDecimal pDec(String v) { if(isBlank(v)) return BigDecimal.ZERO; try{return new BigDecimal(v.trim().replace(",",""));}catch(NumberFormatException e){return BigDecimal.ZERO;} }
    private String fmtCur(BigDecimal v) { return v==null?"":String.format("%,.2f",v); }
    private void parsePhone(String ph, CustData cd, boolean is1) { String a="",b="",c=""; if(ph!=null&&ph.length()>=13){a=ph.substring(1,4);b=ph.substring(5,8);c=ph.substring(9,13);} if(is1){cd.phone1a=a;cd.phone1b=b;cd.phone1c=c;}else{cd.phone2a=a;cd.phone2b=b;cd.phone2c=c;} }

    static class AcctData {
        String acctIdX="", activeStatus="", creditLimitX="", cashCreditLimitX="", currBalX="";
        String currCycCreditX="", currCycDebitX="", groupId="";
        BigDecimal creditLimitN=BigDecimal.ZERO, cashCreditLimitN=BigDecimal.ZERO, currBalN=BigDecimal.ZERO;
        BigDecimal currCycCreditN=BigDecimal.ZERO, currCycDebitN=BigDecimal.ZERO;
        String openYear="", openMon="", openDay="", expYear="", expMon="", expDay="";
        String reissueYear="", reissueMon="", reissueDay="";
        String getOpenDate() { return openYear+openMon+openDay; }
        String getExpDate() { return expYear+expMon+expDay; }
        String getReissueDate() { return reissueYear+reissueMon+reissueDay; }
        void clear() { acctIdX=""; activeStatus=""; creditLimitX=""; cashCreditLimitX=""; currBalX=""; currCycCreditX=""; currCycDebitX=""; groupId=""; creditLimitN=BigDecimal.ZERO; cashCreditLimitN=BigDecimal.ZERO; currBalN=BigDecimal.ZERO; currCycCreditN=BigDecimal.ZERO; currCycDebitN=BigDecimal.ZERO; openYear=""; openMon=""; openDay=""; expYear=""; expMon=""; expDay=""; reissueYear=""; reissueMon=""; reissueDay=""; }
        void copyFrom(AcctData o) { acctIdX=o.acctIdX; activeStatus=o.activeStatus; creditLimitX=o.creditLimitX; cashCreditLimitX=o.cashCreditLimitX; currBalX=o.currBalX; currCycCreditX=o.currCycCreditX; currCycDebitX=o.currCycDebitX; groupId=o.groupId; creditLimitN=o.creditLimitN; cashCreditLimitN=o.cashCreditLimitN; currBalN=o.currBalN; currCycCreditN=o.currCycCreditN; currCycDebitN=o.currCycDebitN; openYear=o.openYear; openMon=o.openMon; openDay=o.openDay; expYear=o.expYear; expMon=o.expMon; expDay=o.expDay; reissueYear=o.reissueYear; reissueMon=o.reissueMon; reissueDay=o.reissueDay; }
    }

    static class CustData {
        String custIdX="", firstName="", middleName="", lastName="";
        String addrLine1="", addrLine2="", city="", stateCd="", countryCd="", zip="";
        String phone1a="", phone1b="", phone1c="", phone2a="", phone2b="", phone2c="";
        String ssn1="", ssn2="", ssn3="", govtIssuedId="", eftAccountId="", priHolderInd="", ficoScoreX="";
        String dobYear="", dobMon="", dobDay="";
        String getSsn() { return ssn1+ssn2+ssn3; }
        String getDob() { return dobYear+dobMon+dobDay; }
        void clear() { custIdX=""; firstName=""; middleName=""; lastName=""; addrLine1=""; addrLine2=""; city=""; stateCd=""; countryCd=""; zip=""; phone1a=""; phone1b=""; phone1c=""; phone2a=""; phone2b=""; phone2c=""; ssn1=""; ssn2=""; ssn3=""; govtIssuedId=""; eftAccountId=""; priHolderInd=""; ficoScoreX=""; dobYear=""; dobMon=""; dobDay=""; }
        void copyFrom(CustData o) { custIdX=o.custIdX; firstName=o.firstName; middleName=o.middleName; lastName=o.lastName; addrLine1=o.addrLine1; addrLine2=o.addrLine2; city=o.city; stateCd=o.stateCd; countryCd=o.countryCd; zip=o.zip; phone1a=o.phone1a; phone1b=o.phone1b; phone1c=o.phone1c; phone2a=o.phone2a; phone2b=o.phone2b; phone2c=o.phone2c; ssn1=o.ssn1; ssn2=o.ssn2; ssn3=o.ssn3; govtIssuedId=o.govtIssuedId; eftAccountId=o.eftAccountId; priHolderInd=o.priHolderInd; ficoScoreX=o.ficoScoreX; dobYear=o.dobYear; dobMon=o.dobMon; dobDay=o.dobDay; }
    }
}
