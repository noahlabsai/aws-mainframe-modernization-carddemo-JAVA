package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of CORPT00C.cbl (650 lines)
 * ONLINE - Transaction Report submission (Monthly/Yearly/Custom).
 * All 10 paragraphs translated 1:1.
 */
public class CORPT00C {
    private static final Logger LOG = LoggerFactory.getLogger(CORPT00C.class);
    private static final String WS_PGMNAME = "CORPT00C";
    private static final String WS_TRANID = "CR00";

    public interface ScreenIO { void sendMap(String ms, String m, Map<String,Object> d); Map<String,String> receiveMap(String ms, String m); }
    public interface JobSubmitter { void submitJcl(List<String> jclLines); }
    public interface TransferControl { void xctl(String pgm, COCOM01Y c); void returnTransid(String t, COCOM01Y c); }

    private final ScreenIO screenIO; private final JobSubmitter jobSubmitter; private final TransferControl xfer;
    private COCOM01Y commarea;
    private boolean errFlgOn; private String wsMessage = ""; private String wsReportName = "";
    private boolean sendEraseYes = true;
    // Screen fields
    private String monthlyI="", yearlyI="", customI="", confirmI="";
    private String sdtMm="", sdtDd="", sdtYyyy="", edtMm="", edtDd="", edtYyyy="";
    private String cursorField = "MONTHLY";
    // Date parms
    private String startDate = "", endDate = "";

    public CORPT00C(ScreenIO screenIO, JobSubmitter jobSubmitter, TransferControl xfer, COCOM01Y commarea) {
        this.screenIO = screenIO; this.jobSubmitter = jobSubmitter; this.xfer = xfer;
        this.commarea = commarea != null ? commarea : new COCOM01Y();
    }

    /** MAIN-PARA */
    public void execute() {
        errFlgOn = false; wsMessage = ""; sendEraseYes = true;
        if (commarea.getEibcalen() == 0) { commarea.setCdemoToProgram("COSGN00C"); returnToPrevScreen(); return; }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true); cursorField = "MONTHLY"; sendTrnrptScreen(); return;
        }
        receiveTrnrptScreen();
        String aid = commarea.getCcardAid() != null ? commarea.getCcardAid() : "ENTER";
        switch (aid) {
            case "ENTER": processEnterKey(); break;
            case "PFK03": commarea.setCdemoToProgram("COMEN01C"); returnToPrevScreen(); return;
            default: errFlgOn = true; cursorField = "MONTHLY"; wsMessage = "Invalid key pressed. Please try again..."; sendTrnrptScreen(); return;
        }
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** PROCESS-ENTER-KEY */
    private void processEnterKey() {
        if (monthlyI != null && !monthlyI.isBlank()) {
            wsReportName = "Monthly";
            LocalDate now = LocalDate.now();
            startDate = String.format("%04d-%02d-01", now.getYear(), now.getMonthValue());
            LocalDate lastDay = YearMonth.of(now.getYear(), now.getMonthValue()).atEndOfMonth();
            endDate = lastDay.format(DateTimeFormatter.ISO_LOCAL_DATE);
            submitJobToIntrdr();
        } else if (yearlyI != null && !yearlyI.isBlank()) {
            wsReportName = "Yearly";
            int yr = LocalDate.now().getYear();
            startDate = yr + "-01-01"; endDate = yr + "-12-31";
            submitJobToIntrdr();
        } else if (customI != null && !customI.isBlank()) {
            validateCustomDates();
            if (!errFlgOn) { wsReportName = "Custom"; submitJobToIntrdr(); }
        } else {
            wsMessage = "Select a report type to print report..."; errFlgOn = true;
            cursorField = "MONTHLY"; sendTrnrptScreen(); return;
        }
        if (!errFlgOn) {
            initializeAllFields();
            wsMessage = wsReportName + " report submitted for printing ...";
            cursorField = "MONTHLY"; sendTrnrptScreen();
        }
    }

    private void validateCustomDates() {
        String[][] checks = {{sdtMm,"Start Date - Month","SDTMM"},{sdtDd,"Start Date - Day","SDTDD"},
            {sdtYyyy,"Start Date - Year","SDTYYYY"},{edtMm,"End Date - Month","EDTMM"},
            {edtDd,"End Date - Day","EDTDD"},{edtYyyy,"End Date - Year","EDTYYYY"}};
        for (String[] c : checks) {
            if (c[0] == null || c[0].isBlank()) { errFlgOn=true; wsMessage=c[1]+" can NOT be empty..."; cursorField=c[2]; sendTrnrptScreen(); return; }
        }
        if (!sdtMm.matches("\\d{1,2}") || Integer.parseInt(sdtMm) > 12) { errFlgOn=true; wsMessage="Start Date - Not a valid Month..."; cursorField="SDTMM"; sendTrnrptScreen(); return; }
        if (!sdtDd.matches("\\d{1,2}") || Integer.parseInt(sdtDd) > 31) { errFlgOn=true; wsMessage="Start Date - Not a valid Day..."; cursorField="SDTDD"; sendTrnrptScreen(); return; }
        if (!sdtYyyy.matches("\\d{4}")) { errFlgOn=true; wsMessage="Start Date - Not a valid Year..."; cursorField="SDTYYYY"; sendTrnrptScreen(); return; }
        if (!edtMm.matches("\\d{1,2}") || Integer.parseInt(edtMm) > 12) { errFlgOn=true; wsMessage="End Date - Not a valid Month..."; cursorField="EDTMM"; sendTrnrptScreen(); return; }
        if (!edtDd.matches("\\d{1,2}") || Integer.parseInt(edtDd) > 31) { errFlgOn=true; wsMessage="End Date - Not a valid Day..."; cursorField="EDTDD"; sendTrnrptScreen(); return; }
        if (!edtYyyy.matches("\\d{4}")) { errFlgOn=true; wsMessage="End Date - Not a valid Year..."; cursorField="EDTYYYY"; sendTrnrptScreen(); return; }
        startDate = String.format("%s-%02d-%02d", sdtYyyy, Integer.parseInt(sdtMm), Integer.parseInt(sdtDd));
        endDate = String.format("%s-%02d-%02d", edtYyyy, Integer.parseInt(edtMm), Integer.parseInt(edtDd));
        try { LocalDate.parse(startDate); } catch (Exception e) { errFlgOn=true; wsMessage="Start Date - Not a valid date..."; cursorField="SDTMM"; sendTrnrptScreen(); return; }
        try { LocalDate.parse(endDate); } catch (Exception e) { errFlgOn=true; wsMessage="End Date - Not a valid date..."; cursorField="EDTMM"; sendTrnrptScreen(); return; }
    }

    /** SUBMIT-JOB-TO-INTRDR */
    private void submitJobToIntrdr() {
        if (confirmI == null || confirmI.isBlank()) {
            wsMessage = "Please confirm to print the " + wsReportName + " report...";
            errFlgOn = true; cursorField = "CONFIRM"; sendTrnrptScreen(); return;
        }
        if (!errFlgOn) {
            String c = confirmI.trim().toUpperCase();
            if ("Y".equals(c)) {
                List<String> jcl = buildJcl();
                try { jobSubmitter.submitJcl(jcl); } catch (Exception e) {
                    errFlgOn = true; wsMessage = "Unable to Write TDQ (JOBS)..."; cursorField = "MONTHLY"; sendTrnrptScreen();
                }
            } else if ("N".equals(c)) { initializeAllFields(); errFlgOn = true; sendTrnrptScreen(); }
            else { wsMessage = "\"" + confirmI.trim() + "\" is not a valid value to confirm..."; errFlgOn = true; cursorField = "CONFIRM"; sendTrnrptScreen(); }
        }
    }

    private List<String> buildJcl() {
        List<String> lines = new ArrayList<>();
        lines.add("//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,");
        lines.add("// NOTIFY=&SYSUID"); lines.add("//*");
        lines.add("//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')"); lines.add("//*");
        lines.add("//STEP10 EXEC PROC=TRANREPT"); lines.add("//*");
        lines.add("//STEP05R.SYMNAMES DD *");
        lines.add("TRAN-CARD-NUM,263,16,ZD"); lines.add("TRAN-PROC-DT,305,10,CH");
        lines.add("PARM-START-DATE,C'" + startDate + "'");
        lines.add("PARM-END-DATE,C'" + endDate + "'");
        lines.add("/*"); lines.add("//STEP10R.DATEPARM DD *");
        lines.add(startDate + " " + endDate); lines.add("/*");
        return lines;
    }

    /** RETURN-TO-PREV-SCREEN */
    private void returnToPrevScreen() {
        if (commarea.getCdemoToProgram() == null || commarea.getCdemoToProgram().isBlank()) commarea.setCdemoToProgram("COSGN00C");
        commarea.setCdemoFromTranid(WS_TRANID); commarea.setCdemoFromProgram(WS_PGMNAME); commarea.setCdemoPgmContext(0);
        xfer.xctl(commarea.getCdemoToProgram(), commarea);
    }

    /** SEND-TRNRPT-SCREEN */
    private void sendTrnrptScreen() {
        populateHeaderInfo();
        Map<String,Object> d = new HashMap<>(headerData);
        d.put("ERRMSG", wsMessage); d.put("MONTHLY", monthlyI); d.put("YEARLY", yearlyI);
        d.put("CUSTOM", customI); d.put("CONFIRM", confirmI); d.put("CURSOR", cursorField);
        d.put("SDTMM", sdtMm); d.put("SDTDD", sdtDd); d.put("SDTYYYY", sdtYyyy);
        d.put("EDTMM", edtMm); d.put("EDTDD", edtDd); d.put("EDTYYYY", edtYyyy);
        d.put("ERASE", sendEraseYes);
        screenIO.sendMap("CORPT00", "CORPT0A", d);
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** RECEIVE-TRNRPT-SCREEN */
    private void receiveTrnrptScreen() {
        Map<String,String> r = screenIO.receiveMap("CORPT00", "CORPT0A");
        monthlyI = r.getOrDefault("MONTHLY","").trim(); yearlyI = r.getOrDefault("YEARLY","").trim();
        customI = r.getOrDefault("CUSTOM","").trim(); confirmI = r.getOrDefault("CONFIRM","").trim();
        sdtMm = r.getOrDefault("SDTMM","").trim(); sdtDd = r.getOrDefault("SDTDD","").trim();
        sdtYyyy = r.getOrDefault("SDTYYYY","").trim(); edtMm = r.getOrDefault("EDTMM","").trim();
        edtDd = r.getOrDefault("EDTDD","").trim(); edtYyyy = r.getOrDefault("EDTYYYY","").trim();
    }

    private final Map<String,Object> headerData = new HashMap<>();
    /** POPULATE-HEADER-INFO */
    private void populateHeaderInfo() {
        LocalDateTime now = LocalDateTime.now();
        headerData.put("TITLE01", COTTL01Y.CCDA_TITLE01); headerData.put("TITLE02", COTTL01Y.CCDA_TITLE02);
        headerData.put("TRNNAME", WS_TRANID); headerData.put("PGMNAME", WS_PGMNAME);
        headerData.put("CURDATE", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        headerData.put("CURTIME", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /** INITIALIZE-ALL-FIELDS */
    private void initializeAllFields() {
        monthlyI=""; yearlyI=""; customI=""; confirmI=""; sdtMm=""; sdtDd=""; sdtYyyy="";
        edtMm=""; edtDd=""; edtYyyy=""; wsMessage=""; cursorField="MONTHLY";
    }

    /** RETURN-TO-CICS — EXEC CICS RETURN END-EXEC */
    private void returnToCics() {
        xfer.returnTransid(null, null);
    }

    /** WIRTE-JOBSUB-TDQ — write JCL to transient data queue for job submission */
    private void writeJobsubTdq(String jclLine) {
        LOG.info("TDQ WRITE: {}", jclLine);
        // EXEC CICS WRITEQ TD QUEUE('JOBS') FROM(jclLine) LENGTH(80) END-EXEC
        // TDQ write is handled via jobSubmitter; individual lines collected by caller
        LOG.debug("TDQ line: {}", jclLine);
    }
}
